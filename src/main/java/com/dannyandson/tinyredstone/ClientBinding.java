package com.dannyandson.tinyredstone;

import com.dannyandson.tinyredstone.api.AbstractPanelCellItem;
import com.dannyandson.tinyredstone.api.IPanelCell;
import com.dannyandson.tinyredstone.blocks.PanelBlock;
import com.dannyandson.tinyredstone.blocks.PanelTile;
import com.dannyandson.tinyredstone.blocks.RotationLock;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import com.mojang.blaze3d.platform.InputConstants;

import java.lang.reflect.InvocationTargetException;

public class ClientBinding {

    public static KeyMapping rotationLock;

    public static void registerKeyBindings() {
        // Both entry points call this; register the mapping only once.
        if (rotationLock == null) {
            rotationLock = new KeyMapping("key." + TinyRedstone.MODID + ".rotation_lock", InputConstants.KEY_LALT,
                    KeyMapping.Category.register(Identifier.fromNamespaceAndPath(TinyRedstone.MODID, "key_category")));
            KeyMappingHelper.registerKeyMapping(rotationLock);
        }
    }

    public static void register() {
        registerKeyBindings();
    }

    public static void onKeyInput(int keyCode) {
        int numberKey = keyCode - InputConstants.KEY_0;
        if (numberKey > 0 && numberKey <= 9) {
            final Player player = Minecraft.getInstance().player;
            if (player == null) return;
            if (player.getInventory().getSelectedSlot() + 1 == numberKey) return;
            final ItemStack mainHand = player.getMainHandItem();
            final Item mainHandItem = mainHand.getItem();

            if (mainHandItem instanceof AbstractPanelCellItem) {
                RotationLock.removeLock();
            }
        }
    }

    public static boolean onMouseScroll(double scrollDelta) {
        if (scrollDelta == 0) return false;
        final Player player = Minecraft.getInstance().player;
        if (player == null) return false;
        Level world = Minecraft.getInstance().level;
        final ItemStack mainHand = player.getMainHandItem();
        final Item mainHandItem = mainHand.getItem();

        if (mainHandItem instanceof AbstractPanelCellItem) {
            if (rotationLock.isDown()) {
                Vec3 lookVector = Minecraft.getInstance().hitResult.getLocation();
                BlockPos blockPos = BlockPos.containing(lookVector.x, lookVector.y, lookVector.z);
                BlockEntity te = world.getBlockEntity(blockPos);
                if (te instanceof PanelTile) {
                    try {
                        IPanelCell panelCell = (IPanelCell) PanelBlock.getPanelCellClassFromItem(mainHandItem).getConstructors()[0].newInstance();
                        RotationLock.lockRotation((PanelTile) te, player, panelCell.canPlaceVertical(), scrollDelta < 0);
                    } catch (InstantiationException | IllegalAccessException | InvocationTargetException e) {
                        TinyRedstone.LOGGER.error("Exception thrown when attempting to lock rotation: " + e.getMessage());
                    }
                } else {
                    try {
                        IPanelCell panelCell = (IPanelCell) PanelBlock.getPanelCellClassFromItem(mainHandItem).getConstructors()[0].newInstance();
                        RotationLock.lockRotation(panelCell.canPlaceVertical(), scrollDelta < 0);
                    } catch (InstantiationException | IllegalAccessException | InvocationTargetException e) {
                        TinyRedstone.LOGGER.error("Exception thrown when attempting to lock rotation: " + e.getMessage());
                    }
                }
                return true;
            } else {
                RotationLock.removeLock();
            }
        }
        return false;
    }
}
