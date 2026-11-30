package com.dannyandson.tinyredstone.setup;

import com.dannyandson.tinyredstone.ClientBinding;
import com.dannyandson.tinyredstone.CommonBinding;
import com.dannyandson.tinyredstone.TinyRedstone;
import com.dannyandson.tinyredstone.blocks.PanelTileColor;
import com.dannyandson.tinyredstone.blocks.PanelTileRenderer;
import com.dannyandson.tinyredstone.gui.ChopperScreen;
import com.dannyandson.tinyredstone.gui.ToolbarOverlay;
import com.dannyandson.tinyredstone.items.PanelCoverItemRenderer;
import com.dannyandson.tinyredstone.items.PanelItemColor;
import com.dannyandson.tinyredstone.items.PanelItemRenderer;
import com.dannyandson.tinyredstone.items.TinyBlockItemRenderer;
import com.dannyandson.tinyredstone.network.ModNetworkHandler;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.resources.ResourceLocation;

public class ClientSetup implements ClientModInitializer {

    public static final ResourceLocation TRANSPARENT_TEXTURE_LOC = ResourceLocation.fromNamespaceAndPath(TinyRedstone.MODID, "textures/gui/transparent.png");

    // Renderers must be constructed lazily: their static/atlas lookups need ModelManager,
    // which does not exist yet when the client entrypoint runs.
    private static PanelItemRenderer panelItemRenderer;
    private static PanelCoverItemRenderer panelCoverItemRenderer;
    private static TinyBlockItemRenderer tinyBlockItemRenderer;

    @Override
    public void onInitializeClient() {
        ColorProviderRegistry.BLOCK.register(new PanelTileColor(), Registration.REDSTONE_PANEL_BLOCK.get());
        ColorProviderRegistry.ITEM.register(new PanelItemColor(), Registration.REDSTONE_PANEL_ITEM.get());

        MenuScreens.register(Registration.CUTTER_MENU_TYPE.get(), ChopperScreen::new);
        BlockEntityRendererRegistry.register(Registration.REDSTONE_PANEL_TILE.get(), PanelTileRenderer::new);

        ClientBinding.registerKeyBindings();
        ClientBinding.register();
        ToolbarOverlay.register();
        ModNetworkHandler.registerClient();
        CommonBinding.registerClient();

        BuiltinItemRendererRegistry.INSTANCE.register(Registration.REDSTONE_PANEL_ITEM.get(),
                (stack, ctx, poseStack, buffers, light, overlay) ->
                        panelItemRenderer().renderByItem(stack, ctx, poseStack, buffers, light, overlay));

        BuiltinItemRendererRegistry.INSTANCE.register(Registration.PANEL_COVER_DARK.get(),
                (stack, ctx, poseStack, buffers, light, overlay) ->
                        panelCoverItemRenderer().renderByItem(stack, ctx, poseStack, buffers, light, overlay));
        BuiltinItemRendererRegistry.INSTANCE.register(Registration.PANEL_COVER_LIGHT.get(),
                (stack, ctx, poseStack, buffers, light, overlay) ->
                        panelCoverItemRenderer().renderByItem(stack, ctx, poseStack, buffers, light, overlay));
        BuiltinItemRendererRegistry.INSTANCE.register(Registration.PANEL_COVER_TRIM.get(),
                (stack, ctx, poseStack, buffers, light, overlay) ->
                        panelCoverItemRenderer().renderByItem(stack, ctx, poseStack, buffers, light, overlay));

        BuiltinItemRendererRegistry.INSTANCE.register(Registration.TINY_SOLID_BLOCK.get(),
                (stack, ctx, poseStack, buffers, light, overlay) ->
                        tinyBlockItemRenderer().renderByItem(stack, ctx, poseStack, buffers, light, overlay));
        BuiltinItemRendererRegistry.INSTANCE.register(Registration.TINY_TRANSPARENT_BLOCK.get(),
                (stack, ctx, poseStack, buffers, light, overlay) ->
                        tinyBlockItemRenderer().renderByItem(stack, ctx, poseStack, buffers, light, overlay));
    }

    private static PanelItemRenderer panelItemRenderer() {
        if (panelItemRenderer == null) {
            panelItemRenderer = new PanelItemRenderer(
                    Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
        }
        return panelItemRenderer;
    }

    private static PanelCoverItemRenderer panelCoverItemRenderer() {
        if (panelCoverItemRenderer == null) {
            panelCoverItemRenderer = new PanelCoverItemRenderer(
                    Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
        }
        return panelCoverItemRenderer;
    }

    private static TinyBlockItemRenderer tinyBlockItemRenderer() {
        if (tinyBlockItemRenderer == null) {
            tinyBlockItemRenderer = new TinyBlockItemRenderer(
                    Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
        }
        return tinyBlockItemRenderer;
    }
}
