package com.dannyandson.tinyredstone.blocks;

import com.dannyandson.tinyredstone.TinyRedstone;
import com.dannyandson.tinyredstone.api.IPanelCell;
import com.dannyandson.tinyredstone.blocks.panelcells.GhostRenderer;
import com.dannyandson.tinyredstone.blocks.panelcells.RedstoneDust;
import com.dannyandson.tinyredstone.blocks.panelcells.TinyBlock;
import com.dannyandson.tinyredstone.blocks.panelcells.TransparentBlock;
import com.dannyandson.tinyredstone.render.SubmittingBufferSource;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.CheckForNull;
import java.lang.reflect.InvocationTargetException;

public class PanelTileRenderer implements BlockEntityRenderer<PanelTile, PanelTileRenderer.RenderState> {

    public static Identifier[] TEXTURES = {
            Identifier.fromNamespaceAndPath(TinyRedstone.MODID,"block/redstone_panel"),
            Identifier.fromNamespaceAndPath(TinyRedstone.MODID,"block/redstone_panel_0001"),
            Identifier.fromNamespaceAndPath(TinyRedstone.MODID,"block/redstone_panel_0010"),
            Identifier.fromNamespaceAndPath(TinyRedstone.MODID,"block/redstone_panel_0011"),
            Identifier.fromNamespaceAndPath(TinyRedstone.MODID,"block/redstone_panel_0100"),
            Identifier.fromNamespaceAndPath(TinyRedstone.MODID,"block/redstone_panel_0101"),
            Identifier.fromNamespaceAndPath(TinyRedstone.MODID,"block/redstone_panel_0110"),
            Identifier.fromNamespaceAndPath(TinyRedstone.MODID,"block/redstone_panel_0111"),
            Identifier.fromNamespaceAndPath(TinyRedstone.MODID,"block/redstone_panel_1000"),
            Identifier.fromNamespaceAndPath(TinyRedstone.MODID,"block/redstone_panel_1001"),
            Identifier.fromNamespaceAndPath(TinyRedstone.MODID,"block/redstone_panel_1010"),
            Identifier.fromNamespaceAndPath(TinyRedstone.MODID,"block/redstone_panel_1011"),
            Identifier.fromNamespaceAndPath(TinyRedstone.MODID,"block/redstone_panel_1100"),
            Identifier.fromNamespaceAndPath(TinyRedstone.MODID,"block/redstone_panel_1101"),
            Identifier.fromNamespaceAndPath(TinyRedstone.MODID,"block/redstone_panel_1110"),
            Identifier.fromNamespaceAndPath(TinyRedstone.MODID,"block/redstone_panel_1111")
    };
    public static Identifier TEXTURE = TEXTURES[0];
    public static Identifier TEXTURE_BORDER = Identifier.fromNamespaceAndPath(TinyRedstone.MODID,"block/redstone_panel_border");
    public static Identifier TEXTURE_CRASHED = Identifier.fromNamespaceAndPath(TinyRedstone.MODID,"block/redstone_panel_crashed");

    private static final float SCALE = 0.125f;
    private static final float T2X = 0.0f;
    private static final float T2Y = -1.0f;
    private static final float T2Z = 0.0f;
    private static final float ROTATION1 = 270f;
    private static final double CELL_SIZE = 1d/8d;

    public static class RenderState extends BlockEntityRenderState {
        PanelTile tile;
    }

    public PanelTileRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public RenderState createRenderState() {
        return new RenderState();
    }

    @Override
    public void extractRenderState(PanelTile tile, RenderState state, float partialTick, Vec3 cameraPos,
                                   ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderState.extractBase(tile, state, breakProgress);
        state.tile = tile;
    }

    @Override
    public void submit(RenderState state, PoseStack matrixStack, SubmitNodeCollector collector, CameraRenderState cameraRenderState) {
        PanelTile tileEntity = state.tile;
        int combinedLight = state.lightCoords;
        int combinedOverlay = OverlayTexture.NO_OVERLAY;
        CachedPanelRenderer cache = tileEntity.getCachedRenderer();
        SubmittingBufferSource buffer = new SubmittingBufferSource(collector);

        // Rebuild cache if dirty or if lighting changed
        if (cache.isDirty() || cache.lightChanged(combinedLight)) {
            PoseStack buildStack = new PoseStack();
            cache.rebuild(tileEntity, buildStack, combinedLight, combinedOverlay);
        }

        matrixStack.pushPose();

        // Camouflage covers render in block-local space (tesselateBlock output),
        // so they must NOT have the panel-facing rotation applied.
        // Everything else (cells, manual covers, panel base) is captured in panel-space
        // and needs the facing rotation during replay.
        if (!cache.isCamouflageCache()) {
            switch (tileEntity.getBlockState().getValue(BlockStateProperties.FACING))
            {
                case UP:
                    matrixStack.mulPose(Axis.XP.XP.rotationDegrees(180));
                    matrixStack.translate(0,-1,-1);
                    break;
                case NORTH:
                    matrixStack.mulPose(Axis.XP.XP.rotationDegrees(90));
                    matrixStack.translate(0,0,-1);
                    break;
                case EAST:
                    matrixStack.mulPose(Axis.XP.ZP.rotationDegrees(90));
                    matrixStack.translate(0,-1,0);
                    break;
                case SOUTH:
                    matrixStack.mulPose(Axis.XP.XP.rotationDegrees(-90));
                    matrixStack.translate(0,-1,0);
                    break;
                case WEST:
                    matrixStack.mulPose(Axis.XP.ZP.rotationDegrees(-90));
                    matrixStack.translate(-1,0,0);
                    break;
            }
        }

        // Replay cached geometry
        cache.replay(matrixStack, buffer, combinedLight);

        // Ghost preview is always dynamic — changes with mouse position every frame
        if (!tileEntity.isCovered() && tileEntity.panelCellGhostPos != null) {
            renderCellStatic(matrixStack, tileEntity.panelCellGhostPos, buffer, combinedLight, combinedOverlay, 0.5f, tileEntity.hasBase());
        }

        matrixStack.popPose();
        buffer.flush();
    }

    /**
     * Render a single cell. This is a static method so it can be called both from the
     * live render path (ghost preview) and from CachedPanelRenderer during cache rebuilds.
     */
    static void renderCellStatic(PoseStack matrixStack, PanelCellPos pos, SubmittingBufferSource buffer, int combinedLight, int combinedOverlay, float alpha, boolean hasBase)
    {
        alpha = Minecraft.getInstance().gameRenderer.gameRenderState().useShaderTransparency() ? 1.0f : alpha;

        matrixStack.pushPose();

        matrixStack.translate(CELL_SIZE*(double)pos.getRow(), ((hasBase)?0.125:0)+(pos.getLevel()*0.125), CELL_SIZE*(pos.getColumn()));

        IPanelCell cell = pos.getIPanelCell();

        // TinyBlock/TransparentBlock model quads expect standard Y-up orientation,
        // so this must happen before the cell's X-270 rotation.
        if (cell instanceof TinyBlock tinyBlock && tinyBlock.getMadeFrom() != null) {
            Identifier madeFrom = tinyBlock.getMadeFrom();
            BlockState blockState = BuiltInRegistries.BLOCK.get(madeFrom).map(block -> block.value().defaultBlockState()).orElse(null);
            PanelTile panelTile = pos.getPanelTile();
            if (blockState != null && !blockState.isAir() && panelTile.getLevel() != null) {
                matrixStack.scale(SCALE, SCALE, SCALE);
                VertexConsumer builder = buffer.getBuffer(cell instanceof TransparentBlock || alpha < 1.0f
                        ? SubmittingBufferSource.TRANSLUCENT : SubmittingBufferSource.SOLID);
                RenderHelper.renderBlockModel(matrixStack, builder, blockState, combinedLight, combinedOverlay, alpha);
                matrixStack.popPose();
                return;
            }
        }

        matrixStack.mulPose(Axis.XP.rotationDegrees(ROTATION1));

        Side facing = pos.getCellFacing();

        if (facing == Side.LEFT)
        {
            matrixStack.translate(0,-CELL_SIZE,0);
            matrixStack.mulPose(Axis.ZP.rotationDegrees(90));
        }
        else if (facing == Side.BACK)
        {
            matrixStack.translate(CELL_SIZE,-CELL_SIZE,0);
            matrixStack.mulPose(Axis.ZP.rotationDegrees(180));
        }
        else if (facing == Side.RIGHT)
        {
            matrixStack.translate(CELL_SIZE,0,0);
            matrixStack.mulPose(Axis.ZP.rotationDegrees(270));
        }
        else if (pos.getCellFacing()==Side.BOTTOM)
        {
            matrixStack.translate(0,-CELL_SIZE,0);
            matrixStack.mulPose(Axis.XP.rotationDegrees(-90));
        }
        else if (pos.getCellFacing()==Side.TOP)
        {
            matrixStack.translate(0,0,CELL_SIZE);
            matrixStack.mulPose(Axis.XP.rotationDegrees(90));
        }

        matrixStack.scale(SCALE, SCALE, SCALE);

        // Default path: use cell's own render method
        matrixStack.translate(T2X, T2Y, T2Z);
        cell.render(matrixStack, buffer, combinedLight, combinedOverlay, alpha);

        matrixStack.popPose();

    }

    /**
     * Cheap pre-filter so that only the panel actually being looked at runs a clip,
     * and so hover tracks the standard block interaction range rather
     * than a fixed radius.
     */
    private static boolean isVanillaTarget(BlockPos blockPos) {
        return Minecraft.getInstance().hitResult instanceof BlockHitResult hit
                && hit.getType() == HitResult.Type.BLOCK
                && hit.getBlockPos().equals(blockPos);
    }

    @CheckForNull
    public static PanelCellGhostPos getPlayerLookingAtCell(PanelTile panelTile) {
        LocalPlayer player = Minecraft.getInstance().player;
        BlockPos blockPos = panelTile.getBlockPos();
        if (player != null) {
            //Also run for a panel still holding a hover, so it gets cleared.
            if (isVanillaTarget(blockPos) || panelTile.panelCellHovering != null) {
                BlockHitResult blockHitResult = panelTile.getPlayerCollisionHitResult(player);
                if (blockHitResult.getType() != HitResult.Type.BLOCK || !blockHitResult.getBlockPos().equals(blockPos)) {
                    panelTile.panelCellHovering = null;
                    return null;
                }
                PanelCellPos cellPos1 = PosInPanelCell.fromHitVec(panelTile, blockPos, blockHitResult);
                panelTile.panelCellHovering = cellPos1;

                if (PanelBlock.isPanelCellItem(player.getMainHandItem().getItem())) {
                    if (cellPos1 != null) {
                        PanelCellPos cellPos = cellPos1;
                        if (cellPos.getIPanelCell() != null && (!cellPos.getIPanelCell().hasActivation(player) || player.isCrouching())) {
                            cellPos = cellPos.offset(panelTile.getSideFromDirection(blockHitResult.getDirection()));
                        }
                        if (cellPos != null && cellPos.getIPanelCell() == null) {
                            try {
                                IPanelCell panelCell = (IPanelCell) PanelBlock.getPanelCellClassFromItem(player.getMainHandItem().getItem()).getConstructors()[0].newInstance();
                                Side rotationLock = RotationLock.getRotationLock();
                                Side cellFacing = rotationLock == null ?
                                        panelTile.getSideFromDirection(panelTile.getPlayerDirectionFacing(player, panelCell.canPlaceVertical()))
                                        : rotationLock;

                                if (panelCell.needsSolidBase()) {
                                    Side attachingSideDir = panelTile.getSideFromDirection(blockHitResult.getDirection()).getOpposite();
                                    Side attachingSideRel = (attachingSideDir == Side.TOP || attachingSideDir == Side.BOTTOM) ? attachingSideDir : Side.FRONT;

                                    if (
                                        //check if the cell can attach to the side of the block facing
                                            !panelCell.canAttachToBaseOnSide(attachingSideRel) || (
                                                    //if so, check if it's being placed against a full block
                                                    !cellPos1.equals(cellPos) && (
                                                            cellPos1.getIPanelCell() == null
                                                                    || !cellPos1.getIPanelCell().isPushable()
                                                    )
                                            )
                                    ) {
                                        return null;
                                    } else {
                                        panelCell.setBaseSide(attachingSideRel);
                                        if (attachingSideRel == Side.FRONT)
                                            cellFacing = attachingSideDir;
                                    }
                                }

                                panelCell.onPlace(cellPos, player);
                                return PanelCellGhostPos.fromPosInPanelCell(
                                        cellPos,
                                        panelCell,
                                        cellFacing
                                );
                            } catch (InstantiationException | IllegalAccessException | InvocationTargetException e) {
                                TinyRedstone.LOGGER.error("Exception thrown when attempting to draw ghost cell: " + e.getMessage());
                            }
                        }
                    }
                }

                //if we are not rendering a ghost component, check if we are hovering over a tiny redstone dust
                PosInPanelCell posInPanelCell = PosInPanelCell.fromHitVec(panelTile, blockPos, blockHitResult);
                if (posInPanelCell != null && posInPanelCell.getIPanelCell() instanceof RedstoneDust) {
                    PanelCellSegment segmentHovering = posInPanelCell.getSegment();
                    return PanelCellGhostPos.fromPosInPanelCell(
                            posInPanelCell,
                            new GhostRenderer(segmentHovering),
                            posInPanelCell.getCellFacing()
                    );

                }
            }
        }
        return null;
    }


}