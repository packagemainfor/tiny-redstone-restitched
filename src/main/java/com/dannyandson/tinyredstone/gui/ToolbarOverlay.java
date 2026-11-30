package com.dannyandson.tinyredstone.gui;

import com.dannyandson.tinyredstone.TinyRedstone;
import com.dannyandson.tinyredstone.api.AbstractPanelCellItem;
import com.dannyandson.tinyredstone.blocks.RenderHelper;
import com.dannyandson.tinyredstone.blocks.RotationLock;
import com.dannyandson.tinyredstone.blocks.Side;
import com.mojang.blaze3d.platform.Window;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public class ToolbarOverlay {

    public static Identifier TEXTURE_ROTATION_LOCK = Identifier.fromNamespaceAndPath(TinyRedstone.MODID, "block/rotation_lock");

    public static void register() {
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(TinyRedstone.MODID, "rotation_lock"),
                (guiGraphics, deltaTracker) -> {
                    final Minecraft mcInstance = Minecraft.getInstance();
                    final LocalPlayer player = mcInstance.player;

                    if (player != null && !player.isSpectator()) {
                        final int currentSlot = player.getInventory().getSelectedSlot();
                        final ItemStack stack = player.getInventory().getItem(currentSlot);
                        if (stack.getItem() instanceof AbstractPanelCellItem) {
                            final Window window = Minecraft.getInstance().getWindow();
                            final Side rotationLock = RotationLock.getRotationLock();

                            if (rotationLock != null) {
                                // top-left corner of selected slot + 1/2 border + 1 padding
                                final int x = (window.getGuiScaledWidth() / 2 - 180 / 2 + currentSlot * 20) + 2 + 1;
                                final int y = (window.getGuiScaledHeight() - 20) + 1 + 1;

                                TextureAtlasSprite sprite = RenderHelper.getSprite(TEXTURE_ROTATION_LOCK);
                                guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, 5, 5);
                            }
                        }
                    }
                });
    }
}
