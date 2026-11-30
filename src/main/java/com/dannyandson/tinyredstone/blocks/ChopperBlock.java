package com.dannyandson.tinyredstone.blocks;

import com.dannyandson.tinyredstone.TinyRedstone;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import javax.annotation.Nullable;

public class ChopperBlock extends BaseEntityBlock {

    // Fix for 1.21: BaseEntityBlock now requires codec() to be implemented.
    // A simple no-data codec is sufficient for blocks that don't serialize extra properties.
    public static final MapCodec<ChopperBlock> CODEC = MapCodec.unit(ChopperBlock::new);

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    public ChopperBlock() {
        this(Identifier.fromNamespaceAndPath(TinyRedstone.MODID, "block_chopper"));
    }

    public ChopperBlock(Identifier id) {
        super(
                Properties.of()
                        .setId(ResourceKey.create(Registries.BLOCK, id))
                        .sound(SoundType.STONE)
                        .strength(2.0f)
        );
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ChopperBlockEntity(pos, state);
    }

    @Override
    public RenderShape getRenderShape(BlockState p_49232_) {
        return RenderShape.MODEL;
    }

    @SuppressWarnings("deprecation")
    @Override
    @Deprecated
    // Fix for 1.21: use() is renamed to useWithoutItem() / the interaction pipeline changed.
    // Use useWithoutItem for right-click with empty hand (no item context).
    protected InteractionResult useWithoutItem(BlockState blockState, Level level, BlockPos blockPos, Player player, BlockHitResult blockHitResult) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        } else {
            MenuProvider menuProvider = this.getMenuProvider(blockState, level, blockPos);

            if (menuProvider != null) {
                player.openMenu(menuProvider);
            }

            return InteractionResult.CONSUME;
        }
    }
}
