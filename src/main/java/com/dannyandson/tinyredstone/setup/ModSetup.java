package com.dannyandson.tinyredstone.setup;

import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.server.packs.PackType;

public class ModSetup {

    public static void init() {
        Registration.registerPanelCells();
        ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(Registration.TINY_BLOCK_OVERRIDES);
    }
}
