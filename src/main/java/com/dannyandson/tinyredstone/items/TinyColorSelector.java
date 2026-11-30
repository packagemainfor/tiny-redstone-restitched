package com.dannyandson.tinyredstone.items;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

public class TinyColorSelector extends RedstoneWrench {

    public TinyColorSelector(Item.Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flags)
    {
        tooltip.accept(Component.translatable("message.item.tiny_color_selector").withStyle(ChatFormatting.GRAY));
    }
}
