package com.dannyandson.tinyredstone.items;

import com.dannyandson.tinyredstone.blocks.RenderHelper;
import com.dannyandson.tinyredstone.blocks.panelcovers.DarkCover;
import com.dannyandson.tinyredstone.blocks.panelcovers.LightCover;
import com.dannyandson.tinyredstone.render.SubmittingBufferSource;
import com.dannyandson.tinyredstone.setup.Registration;
import com.dannyandson.tinyredstone.util.ItemStackHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class PanelCoverItemRenderer {

    public static void submit(ItemStack stack, PoseStack poseStack, SubmitNodeCollector collector,
                              int combinedLight, int combinedOverlay, boolean hasFoil, int flags) {
        SubmittingBufferSource buffer = new SubmittingBufferSource(collector);
        boolean isTransparent = stack.getItem() == Registration.PANEL_COVER_LIGHT.get();
        Identifier madeFrom = null;

        if (ItemStackHelper.getCustomTag(stack) != null) {
            CompoundTag itemNBT = ItemStackHelper.getCustomTag(stack);
            CompoundTag madeFromTag = itemNBT.getCompoundOrEmpty("made_from");
            if (madeFromTag.contains("namespace")) {
                madeFrom = Identifier.fromNamespaceAndPath(madeFromTag.getStringOr("namespace", ""), madeFromTag.getStringOr("path", ""));
            }
        }

        if (madeFrom != null) {
            BlockState blockState = BuiltInRegistries.BLOCK.get(madeFrom).map(block -> block.value().defaultBlockState()).orElse(null);
            if (blockState != null && !blockState.isAir()) {
                VertexConsumer builder = buffer.getBuffer(isTransparent
                        ? SubmittingBufferSource.TRANSLUCENT : SubmittingBufferSource.SOLID);
                poseStack.pushPose();
                poseStack.translate(1.0, -1.0, -1.0);
                RenderHelper.renderBlockModel(poseStack, builder, blockState, combinedLight, combinedOverlay, 1.0f);
                poseStack.popPose();
                buffer.flush();
                return;
            }
        }

        TextureAtlasSprite sprite = RenderHelper.getSprite(isTransparent
                ? LightCover.TEXTURE_LIGHT_COVER : DarkCover.TEXTURE_DEFAULT_COVER);
        VertexConsumer builder = buffer.getBuffer(isTransparent
                ? SubmittingBufferSource.TRANSLUCENT : SubmittingBufferSource.SOLID);
        float alpha = isTransparent ? .99f : 1.0f;

        poseStack.pushPose();
        poseStack.mulPose(Axis.XP.rotationDegrees(-90));
        poseStack.translate(1, 0, 0);
        RenderHelper.drawCube(poseStack, builder, sprite, sprite, sprite, sprite, sprite, sprite,
                combinedLight, 0xFFFFFFFF, alpha);
        poseStack.popPose();
        buffer.flush();
    }
}
