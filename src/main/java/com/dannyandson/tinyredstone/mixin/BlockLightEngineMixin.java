package com.dannyandson.tinyredstone.mixin;

import com.dannyandson.tinyredstone.blocks.PanelBlock;
import com.dannyandson.tinyredstone.blocks.PanelTile;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.BlockLightEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** NeoForge's AuxiliaryLightManager has no Fabric equivalent; read panel light from the BE. */
@Mixin(BlockLightEngine.class)
public abstract class BlockLightEngineMixin {
    @Inject(method = "getEmission", at = @At("HEAD"), cancellable = true)
    private void tinyredstone$panelEmission(long pos, BlockState state, CallbackInfoReturnable<Integer> cir) {
        if (state.getBlock() instanceof PanelBlock) {
            BlockGetter level = ((LightEngineAccessor) this).tinyredstone$chunkSource().getLevel();
            BlockEntity be = level.getBlockEntity(BlockPos.of(pos));
            if (be instanceof PanelTile panelTile) {
                cir.setReturnValue(Math.min(panelTile.getLightOutput(), 15));
            }
        }
    }
}
