package com.dannyandson.tinyredstone;

import com.dannyandson.tinyredstone.api.AbstractPanelCellItem;
import com.dannyandson.tinyredstone.blocks.PanelBlock;
import com.dannyandson.tinyredstone.blocks.PanelTile;
import com.dannyandson.tinyredstone.blocks.RotationLock;
import com.dannyandson.tinyredstone.setup.Registration;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class CommonBinding {

    public static void register() {
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                RotationLock.removeServerLock(handler.getPlayer()));

        AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) -> {
            //allow creative players to remove cells by left clicking with wrench or cell item
            if (player.isCreative() &&
                    level.getBlockState(pos).getBlock() instanceof PanelBlock &&
                    (
                            player.getMainHandItem().getItem() == Registration.REDSTONE_WRENCH.get() ||
                                    player.getMainHandItem().getItem() instanceof AbstractPanelCellItem
                    )) {
                BlockState blockState = level.getBlockState(pos);
                PanelBlock panelBlock = (PanelBlock) blockState.getBlock();
                panelBlock.attack(blockState, level, pos, player);
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        });

        // 26.2 no longer reliably forwards Item.useOn to the block, so handle panel
        // interactions here with the real BlockHitResult, matching the original mod's flow.
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            ItemStack stack = player.getItemInHand(hand);
            if (PanelBlock.isPanelCellItem(stack.getItem())) {
                BlockEntity te = level.getBlockEntity(hit.getBlockPos());
                if (te instanceof PanelTile panelTile) {
                    InteractionResult result = panelTile.getBlockState().useItemOn(stack, level, player, hand, hit);
                    return result.consumesAction() ? InteractionResult.SUCCESS : InteractionResult.PASS;
                }
            }
            return InteractionResult.PASS;
        });
    }

    public static void registerClient() {
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
                RotationLock.removeLock(false));
    }
}
