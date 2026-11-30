package com.dannyandson.tinyredstone.blocks;

import com.dannyandson.tinyredstone.blocks.panelcovers.DarkCover;
import com.dannyandson.tinyredstone.render.SubmittingBufferSource;
import com.dannyandson.tinyredstone.render.SubmittingBufferSource.CapturedVertex;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/**
 * Caches pre-built vertex data for a PanelTile's cells.
 * Vertex calls are captured in panel-local space and replayed through the
 * 26.2 submit-node adapter on subsequent frames.
 */
public class CachedPanelRenderer {

    private boolean dirty = true;
    private int lastCombinedLight = -1;
    private boolean isCamouflageCache = false;

    private List<CapturedVertex> solidVertices = new ArrayList<>();
    private List<CapturedVertex> translucentVertices = new ArrayList<>();

    public void markDirty() {
        this.dirty = true;
    }

    public boolean isDirty() {
        return dirty;
    }

    public boolean lightChanged(int combinedLight) {
        return this.lastCombinedLight != combinedLight;
    }

    /**
     * Camouflage geometry is in block-local space and must not receive the
     * panel-facing rotation during replay.
     */
    public boolean isCamouflageCache() {
        return isCamouflageCache;
    }

    public void rebuild(PanelTile tile, PoseStack matrixStack, int combinedLight, int combinedOverlay) {
        solidVertices.clear();
        translucentVertices.clear();
        isCamouflageCache = false;

        SubmittingBufferSource captureSource = new SubmittingBufferSource();

        if (tile.isCovered()) {
            if (tile.panelCover instanceof DarkCover darkCover && darkCover.getMadeFrom() != null) {
                Identifier madeFrom = darkCover.getMadeFrom();
                BlockState camouflageState = BuiltInRegistries.BLOCK.get(madeFrom).map(block -> block.value().defaultBlockState()).orElse(null);
                ClientLevel level = tile.getLevel() instanceof ClientLevel clientLevel ? clientLevel : null;
                if (camouflageState != null && !camouflageState.isAir() && level != null) {
                    BlockStateModel model = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(camouflageState);
                    VertexConsumer builder = captureSource.getBuffer(SubmittingBufferSource.SOLID);
                    ModelBlockRenderer modelRenderer = new ModelBlockRenderer(true, true, Minecraft.getInstance().getBlockColors());
                    modelRenderer.tesselateBlock(
                            (x, y, z, quad, quadInstance) -> builder.putBlockBakedQuad(x, y, z, quad, quadInstance),
                            0, 0, 0, level, tile.getBlockPos(), camouflageState, model,
                            camouflageState.getSeed(tile.getBlockPos())
                    );
                    isCamouflageCache = true;
                }
            } else {
                matrixStack.pushPose();
                tile.panelCover.render(matrixStack, captureSource, combinedLight, combinedOverlay, tile.getColor());
                matrixStack.popPose();
            }
        } else {
            boolean hasBase = tile.hasBase();

            if (hasBase) {
                renderPanelBase(tile, matrixStack, captureSource, combinedLight);
            }

            for (PanelCellPos pos : tile.getCellPositions()) {
                if (pos.getIPanelCell() != null) {
                    PanelTileRenderer.renderCellStatic(matrixStack, pos, captureSource,
                            tile.isCrashed() ? 0 : combinedLight, combinedOverlay,
                            tile.isCrashed() ? 0.5f : 1.0f, hasBase);
                }
            }

            if (tile.isCrashed() || tile.isOverflown()) {
                renderCrashOverlay(matrixStack, captureSource, combinedLight);
            }
        }

        captureSource.flush();
        solidVertices = captureSource.getVertices(SubmittingBufferSource.SOLID);
        translucentVertices = captureSource.getVertices(SubmittingBufferSource.TRANSLUCENT);
        this.lastCombinedLight = combinedLight;
        this.dirty = false;
    }

    /**
     * Replay cached geometry. The supplied stack already contains the panel's
     * world-space transform and, except for camouflage, its facing rotation.
     */
    public void replay(PoseStack matrixStack, SubmittingBufferSource buffer, int combinedLight) {
        if (!solidVertices.isEmpty()) {
            VertexConsumer builder = buffer.getBuffer(SubmittingBufferSource.SOLID);
            for (CapturedVertex vertex : solidVertices) {
                vertex.emit(matrixStack.last(), builder);
            }
        }

        if (!translucentVertices.isEmpty()) {
            VertexConsumer builder = buffer.getBuffer(SubmittingBufferSource.TRANSLUCENT);
            for (CapturedVertex vertex : translucentVertices) {
                vertex.emit(matrixStack.last(), builder);
            }
        }
    }

    private void renderPanelBase(PanelTile tileEntity, PoseStack matrixStack,
                                 SubmittingBufferSource buffer, int combinedLight) {
        int topTextureIndex =
                ((tileEntity.getConnectedPanelNeighbor(Side.FRONT)) ? 2 : 0)
                        + ((tileEntity.getConnectedPanelNeighbor(Side.RIGHT)) ? 1 : 0)
                        + ((tileEntity.getConnectedPanelNeighbor(Side.BACK)) ? 8 : 0)
                        + ((tileEntity.getConnectedPanelNeighbor(Side.LEFT)) ? 4 : 0);

        TextureAtlasSprite sprite = RenderHelper.getSprite(PanelTileRenderer.TEXTURE);
        TextureAtlasSprite topSprite = topTextureIndex == 0 ? sprite : RenderHelper.getSprite(PanelTileRenderer.TEXTURES[topTextureIndex]);
        int color = tileEntity.getColor();
        VertexConsumer builder = buffer.getBuffer(SubmittingBufferSource.SOLID);

        matrixStack.pushPose();
        matrixStack.mulPose(Axis.XP.rotationDegrees(270));
        matrixStack.translate(0, -1, 0.125);
        RenderHelper.drawRectangle(builder, matrixStack, 0, 1, 0, 1, topSprite, combinedLight, color, 1.0f);

        matrixStack.mulPose(Axis.XP.rotationDegrees(90));
        matrixStack.translate(0, -0.125, 0);
        RenderHelper.drawRectangle(builder, matrixStack, 0, 1, 0, .125f, sprite, combinedLight, color, 1.0f);

        matrixStack.mulPose(Axis.YP.rotationDegrees(90));
        matrixStack.translate(0, 0, 1);
        RenderHelper.drawRectangle(builder, matrixStack, 0, 1, 0, .125f, sprite, combinedLight, color, 1.0f);

        matrixStack.mulPose(Axis.YP.rotationDegrees(90));
        matrixStack.translate(0, 0, 1);
        RenderHelper.drawRectangle(builder, matrixStack, 0, 1, 0, .125f, sprite, combinedLight, color, 1.0f);

        matrixStack.mulPose(Axis.YP.rotationDegrees(90));
        matrixStack.translate(0, 0, 1);
        RenderHelper.drawRectangle(builder, matrixStack, 0, 1, 0, .125f, sprite, combinedLight, color, 1.0f);

        matrixStack.mulPose(Axis.XP.rotationDegrees(90));
        matrixStack.translate(0, -1, 0);
        RenderHelper.drawRectangle(builder, matrixStack, 0, 1, 0, 1, sprite, combinedLight, color, 1.0f);
        matrixStack.popPose();
    }

    private void renderCrashOverlay(PoseStack matrixStack, SubmittingBufferSource buffer, int combinedLight) {
        matrixStack.pushPose();
        matrixStack.translate(0, 0.126, 1);
        matrixStack.mulPose(Axis.XP.rotationDegrees(270f));

        TextureAtlasSprite sprite = RenderHelper.getSprite(PanelTileRenderer.TEXTURE_CRASHED);
        RenderHelper.drawRectangle(
                buffer.getBuffer(Minecraft.getInstance().gameRenderer.gameRenderState().useShaderTransparency()
                        ? SubmittingBufferSource.SOLID : SubmittingBufferSource.TRANSLUCENT),
                matrixStack, 0, 1, 0, 1, sprite, combinedLight, 0.9f);
        matrixStack.popPose();
    }

    public void close() {
        solidVertices.clear();
        translucentVertices.clear();
    }
}
