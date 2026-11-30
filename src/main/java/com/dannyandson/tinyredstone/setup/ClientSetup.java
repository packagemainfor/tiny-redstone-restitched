package com.dannyandson.tinyredstone.setup;

import com.dannyandson.tinyredstone.ClientBinding;
import com.dannyandson.tinyredstone.CommonBinding;
import com.dannyandson.tinyredstone.TinyRedstone;
import com.dannyandson.tinyredstone.blocks.PanelTileColor;
import com.dannyandson.tinyredstone.blocks.PanelTileRenderer;
import com.dannyandson.tinyredstone.gui.ChopperScreen;
import com.dannyandson.tinyredstone.gui.ToolbarOverlay;
import com.dannyandson.tinyredstone.items.PanelItemColor;
import com.dannyandson.tinyredstone.network.ModNetworkHandler;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.item.CuboidItemModelWrapper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

import java.util.List;

public class ClientSetup implements ClientModInitializer {

    public static final Identifier TRANSPARENT_TEXTURE_LOC = Identifier.fromNamespaceAndPath(TinyRedstone.MODID, "textures/gui/transparent.png");

    @Override
    public void onInitializeClient() {
        BlockColorRegistry.register(List.of(new PanelTileColor()), Registration.REDSTONE_PANEL_BLOCK.get());

        ModelLoadingPlugin.register(context -> context.modifyItemModelBeforeBake().register((model, itemContext) -> {
            if (itemContext.itemId().equals(BuiltInRegistries.ITEM.getKey(Registration.REDSTONE_PANEL_ITEM.get()))
                    && model instanceof CuboidItemModelWrapper.Unbaked unbaked) {
                return new CuboidItemModelWrapper.Unbaked(
                        unbaked.model(), unbaked.transformation(), List.of(new PanelItemColor()));
            }
            return model;
        }));

        MenuScreens.register(Registration.CUTTER_MENU_TYPE.get(), ChopperScreen::new);
        BlockEntityRendererRegistry.register(Registration.REDSTONE_PANEL_TILE.get(), PanelTileRenderer::new);

        ClientBinding.registerKeyBindings();
        ClientBinding.register();
        ToolbarOverlay.register();
        ModNetworkHandler.registerClient();
        CommonBinding.registerClient();
    }
}
