package com.dannyandson.tinyredstone.items;

import com.dannyandson.tinyredstone.api.AbstractPanelCellItem;
import com.dannyandson.tinyredstone.setup.ModSetup;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

public class PanelCellItem extends AbstractPanelCellItem {
    public PanelCellItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flags) {
        if (Minecraft.getInstance().hasShiftDown()) {
            tooltip.accept(Component.translatable("message.item.redstone_panel_cell").withStyle(ChatFormatting.GRAY));
            tooltip.accept(Component.translatable("message." + this.getDescriptionId()).withStyle(ChatFormatting.RED));
        } else
            tooltip.accept(Component.translatable("tinyredstone.tooltip.press_shift").withStyle(ChatFormatting.DARK_GRAY));
    }
}
