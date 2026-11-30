package com.dannyandson.tinyredstone.mixin;

import com.dannyandson.tinyredstone.items.PanelCoverItemRenderer;
import com.dannyandson.tinyredstone.items.PanelItemRenderer;
import com.dannyandson.tinyredstone.items.TinyBlockItemRenderer;
import com.dannyandson.tinyredstone.setup.Registration;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.CuboidItemModelWrapper;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;
import java.util.function.Supplier;

// shortcut: intercepts the default cuboid item models; add a resolver-level hook if other model types must render custom geometry.
@Mixin(CuboidItemModelWrapper.class)
public abstract class ItemStackRenderStateMixin {
    @Shadow
    @Final
    private ModelRenderProperties properties;

    @Shadow
    @Final
    private Matrix4fc transformation;

    private static final Vector3fc[] EXTENTS = {
            new Vector3f(0, 0, 0), new Vector3f(1, 0, 0),
            new Vector3f(0, 1, 0), new Vector3f(1, 1, 0),
            new Vector3f(0, 0, 1), new Vector3f(1, 0, 1),
            new Vector3f(0, 1, 1), new Vector3f(1, 1, 1)
    };
    private static final Supplier<Vector3fc[]> EXTENTS_SUPPLIER = () -> EXTENTS;
    private static final SpecialModelRenderer<ItemStack> RENDERER = new SpecialModelRenderer<>() {
        @Override
        public void submit(ItemStack stack, PoseStack poseStack, SubmitNodeCollector collector,
                           int light, int overlay, boolean hasFoil, int flags) {
            if (stack.getItem() == Registration.REDSTONE_PANEL_ITEM.get()) {
                PanelItemRenderer.submit(stack, poseStack, collector, light, overlay, hasFoil, flags);
            } else if (stack.getItem() == Registration.PANEL_COVER_DARK.get()
                    || stack.getItem() == Registration.PANEL_COVER_LIGHT.get()
                    || stack.getItem() == Registration.PANEL_COVER_TRIM.get()) {
                PanelCoverItemRenderer.submit(stack, poseStack, collector, light, overlay, hasFoil, flags);
            } else {
                TinyBlockItemRenderer.submit(stack, poseStack, collector, light, overlay, hasFoil, flags);
            }
        }

        @Override
        public void getExtents(Consumer<Vector3fc> consumer) {
            for (Vector3fc extent : EXTENTS) {
                consumer.accept(extent);
            }
        }

        @Override
        public ItemStack extractArgument(ItemStack stack) {
            return stack;
        }
    };

    @Inject(
            method = "update(Lnet/minecraft/client/renderer/item/ItemStackRenderState;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/client/renderer/item/ItemModelResolver;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/client/multiplayer/ClientLevel;Lnet/minecraft/world/entity/ItemOwner;I)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void tinyredstone$useCustomItemRenderer(ItemStackRenderState state, ItemStack stack,
                                                     ItemModelResolver resolver, ItemDisplayContext displayContext,
                                                     ClientLevel level, ItemOwner owner, int seed, CallbackInfo ci) {
        if (!isCustomItem(stack)) {
            return;
        }

        state.appendModelIdentityElement(this);
        ItemStackRenderState.LayerRenderState layer = state.newLayer();
        if (stack.hasFoil()) {
            layer.setFoilType(ItemStackRenderState.FoilType.STANDARD);
            state.setAnimated();
            state.appendModelIdentityElement(ItemStackRenderState.FoilType.STANDARD);
        }
        layer.setExtents(EXTENTS_SUPPLIER);
        layer.setLocalTransform(transformation);
        properties.applyToLayer(layer, displayContext);
        layer.setupSpecialModel(RENDERER, stack);
        state.appendModelIdentityElement(stack);
        ci.cancel();
    }

    private static boolean isCustomItem(ItemStack stack) {
        return stack.getItem() == Registration.REDSTONE_PANEL_ITEM.get()
                || stack.getItem() == Registration.PANEL_COVER_DARK.get()
                || stack.getItem() == Registration.PANEL_COVER_LIGHT.get()
                || stack.getItem() == Registration.PANEL_COVER_TRIM.get()
                || stack.getItem() == Registration.TINY_SOLID_BLOCK.get()
                || stack.getItem() == Registration.TINY_TRANSPARENT_BLOCK.get();
    }
}
