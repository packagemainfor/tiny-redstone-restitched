package com.dannyandson.tinyredstone.items;

import com.dannyandson.tinyredstone.setup.Registration;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

public class PanelItem extends BlockItem {



    public PanelItem(Item.Properties properties) {
        super(Registration.REDSTONE_PANEL_BLOCK.get(), properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flags)
    {
        tooltip.accept(Component.translatable("message.item.redstone_panel").withStyle(ChatFormatting.GRAY));
    }


}
