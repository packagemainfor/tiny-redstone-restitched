package com.dannyandson.tinyredstone.api;

import com.dannyandson.tinyredstone.Config;
import com.dannyandson.tinyredstone.blocks.PanelBlock;
import com.dannyandson.tinyredstone.blocks.PanelTile;
import com.dannyandson.tinyredstone.setup.Registration;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Helpful abstract class for panel cell items to inherit.
 */
public abstract class AbstractPanelCellItem extends Item {
    public AbstractPanelCellItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;

        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockEntity blockEntity = level.getBlockEntity(pos);

        // Directly target the panel; 26.2 no longer routes this through BlockItem.useOn.
        if (blockEntity instanceof PanelTile panelTile) {
            ItemStack itemStackCopy = context.getItemInHand().copy();
            BlockHitResult hitResult = new BlockHitResult(context.getClickLocation(), context.getClickedFace(), pos, context.isInside());
            InteractionResult result = placeOnPanel(context, level, pos, panelTile, player, hitResult);
            player.setItemInHand(context.getHand(), itemStackCopy);
            return result;
        }

        if (Config.ALLOW_WORLD_PLACEMENT.get()) {
            ItemStack itemStackCopy = context.getItemInHand().copy();
            InteractionResult result = Registration.REDSTONE_PANEL_ITEM.get().useOn(context);
            player.setItemInHand(context.getHand(), itemStackCopy);
            BlockPos placedPos = pos.offset(context.getClickedFace().getUnitVec3i());
            if (level.getBlockEntity(placedPos) instanceof PanelTile panelTile) {
                placeOnPanel(context, level, placedPos, panelTile, player, panelTile.getPlayerCollisionHitResult(player));
            }
            return result;
        }
        return super.useOn(context);
    }

    private InteractionResult placeOnPanel(UseOnContext context, Level level, BlockPos pos, PanelTile panelTile,
                                           Player player, BlockHitResult hitResult) {
        return ((PanelBlock) panelTile.getBlockState().getBlock()).useItemOn(
                context.getItemInHand(),
                panelTile.getBlockState(),
                level,
                pos,
                player,
                context.getHand(),
                hitResult
        );
    }
    /**
     * Called before a block is broken. Return true to prevent default block harvesting.
     */
    public boolean onBlockStartBreak(ItemStack itemstack, BlockPos pos, Player player) {
        return player.level().getBlockState(pos).getBlock() instanceof PanelBlock;
    }
}
