package com.dannyandson.tinyredstone.items;

import com.dannyandson.tinyredstone.util.ItemStackHelper;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;

public class PanelItemColor implements ItemTintSource {

    public static final MapCodec<PanelItemColor> MAP_CODEC = MapCodec.unit(new PanelItemColor());

    @Override
    public int calculate(ItemStack stack, ClientLevel level, LivingEntity entity) {
        CompoundTag blockEntityTag = ItemStackHelper.getBlockEntityTag(stack);
        if (blockEntityTag != null && blockEntityTag.contains("color")) {
            return blockEntityTag.getIntOr("color", DyeColor.GRAY.getTextColor());
        }
        return DyeColor.GRAY.getTextColor();
    }

    @Override
    public MapCodec<? extends ItemTintSource> type() {
        return MAP_CODEC;
    }
}
