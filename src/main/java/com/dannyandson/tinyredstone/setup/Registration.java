package com.dannyandson.tinyredstone.setup;

import com.dannyandson.tinyredstone.TinyRedstone;
import com.dannyandson.tinyredstone.blocks.ChopperBlock;
import com.dannyandson.tinyredstone.blocks.ChopperBlockEntity;
import com.dannyandson.tinyredstone.blocks.PanelBlock;
import com.dannyandson.tinyredstone.blocks.PanelTile;
import com.dannyandson.tinyredstone.blocks.panelcells.*;
import com.dannyandson.tinyredstone.blocks.panelcovers.DarkCover;
import com.dannyandson.tinyredstone.blocks.panelcovers.LightCover;
import com.dannyandson.tinyredstone.blocks.panelcovers.TrimCover;
import com.dannyandson.tinyredstone.codec.CodecTinyBlockOverrides;
import com.dannyandson.tinyredstone.codec.TinyBlockData;
import com.dannyandson.tinyredstone.gui.ChopperMenu;
import com.dannyandson.tinyredstone.items.*;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Unit;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

import java.util.Set;

public class Registration {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(BuiltInRegistries.BLOCK, TinyRedstone.MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(BuiltInRegistries.ITEM, TinyRedstone.MODID);
    private static final DeferredRegister<BlockEntityType<?>> TILES = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, TinyRedstone.MODID);
    private static final DeferredRegister<MenuType<?>> MENU_TYPES = DeferredRegister.create(BuiltInRegistries.MENU, TinyRedstone.MODID);

    public static void register() {
        BLOCKS.register();
        ITEMS.register();
        TILES.register();
        MENU_TYPES.register();
    }

    public static Item.Properties itemProperties(String name) {
        return new Item.Properties().setId(ResourceKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath(TinyRedstone.MODID, name)));
    }

    //called from ModSetup.init()
    public static void registerPanelCells(){
        TinyRedstone.registerPanelCell(RedstoneDust.class,TINY_REDSTONE_ITEM.get());
        TinyRedstone.registerPanelCell(Repeater.class, TINY_REPEATER.get());
        TinyRedstone.registerPanelCell(Torch.class,TINY_REDSTONE_TORCH.get());
        TinyRedstone.registerPanelCell(Comparator.class,TINY_COMPARATOR.get());
        TinyRedstone.registerPanelCell(RedstoneBlock.class,TINY_REDSTONE_BLOCK.get());
        TinyRedstone.registerPanelCell(TinyBlock.class, TINY_SOLID_BLOCK.get());
        TinyRedstone.registerPanelCell(Piston.class, TINY_PISTON.get());
        TinyRedstone.registerPanelCell(StickyPiston.class, TINY_STICKY_PISTON.get());
        TinyRedstone.registerPanelCell(RedstoneLamp.class,TINY_REDSTONE_LAMP.get());
        TinyRedstone.registerPanelCell(TransparentBlock.class,TINY_TRANSPARENT_BLOCK.get());
        TinyRedstone.registerPanelCell(Button.class,TINY_BUTTON.get());
        TinyRedstone.registerPanelCell(StoneButton.class,TINY_STONE_BUTTON.get());
        TinyRedstone.registerPanelCell(Observer.class,TINY_OBSERVER.get());
        TinyRedstone.registerPanelCell(SuperRepeater.class,TINY_SUPER_REPEATER.get());
        TinyRedstone.registerPanelCell(Lever.class,TINY_LEVER.get());
        TinyRedstone.registerPanelCell(RedstoneBridge.class,TINY_REDSTONE_BRIDGE.get());
        TinyRedstone.registerPanelCell(NoteBlock.class,TINY_NOTE_BLOCK.get());

        TinyRedstone.registerPanelCover(DarkCover.class,PANEL_COVER_DARK.get());
        TinyRedstone.registerPanelCover(LightCover.class,PANEL_COVER_LIGHT.get());
        TinyRedstone.registerPanelCover(TrimCover.class,PANEL_COVER_TRIM.get());
    }

    public static final DeferredHolder<Block, PanelBlock> REDSTONE_PANEL_BLOCK = BLOCKS.register("redstone_panel",
            () -> new PanelBlock(Identifier.fromNamespaceAndPath(TinyRedstone.MODID, "redstone_panel")));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PanelTile>> REDSTONE_PANEL_TILE =
            TILES.register("redstone_panel", () -> new BlockEntityType<>(PanelTile::new, Set.of(REDSTONE_PANEL_BLOCK.get())));
    public static final DeferredHolder<Item, Item> REDSTONE_PANEL_ITEM = ITEMS.register("redstone_panel",
            () -> new PanelItem(itemProperties("redstone_panel")));

    public static final DeferredHolder<Block, ChopperBlock> CUTTER_BLOCK = BLOCKS.register("block_chopper",
            () -> new ChopperBlock(Identifier.fromNamespaceAndPath(TinyRedstone.MODID, "block_chopper")));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ChopperBlockEntity>> CUTTER_BLOCK_ENTITY =
            TILES.register("block_chopper", () -> new BlockEntityType<>(ChopperBlockEntity::new, Set.of(CUTTER_BLOCK.get())));
    public static final DeferredHolder<Item, Item> CUTTER_BLOCK_ITEM = ITEMS.register("block_chopper",
            () -> new ChopperBlockItem(itemProperties("block_chopper")));
    public static final DeferredHolder<MenuType<?>, MenuType<ChopperMenu>> CUTTER_MENU_TYPE = MENU_TYPES.register("block_chopper", () -> new ExtendedMenuType<>(ChopperMenu::createChopperMenu, StreamCodec.unit(Unit.INSTANCE)));

    public static final DeferredHolder<Item, Item> TINY_SOLID_BLOCK = ITEMS.register("tiny_solid_block",
            () -> new TinyBlockItem(itemProperties("tiny_solid_block")));
    public static final DeferredHolder<Item, Item> TINY_TRANSPARENT_BLOCK = ITEMS.register("tiny_transparent_block",
            () -> new TinyBlockItem(itemProperties("tiny_transparent_block")));

    public static final DeferredHolder<Item, Item> TINY_REDSTONE_ITEM = ITEMS.register("tiny_redstone",
            () -> new PanelCellItem(itemProperties("tiny_redstone")));
    public static final DeferredHolder<Item, Item> TINY_REDSTONE_TORCH = ITEMS.register("tiny_redstone_torch",
            () -> new PanelCellItem(itemProperties("tiny_redstone_torch")));
    public static final DeferredHolder<Item, Item> TINY_REPEATER = ITEMS.register("tiny_repeater",
            () -> new PanelCellItem(itemProperties("tiny_repeater")));
    public static final DeferredHolder<Item, Item> TINY_REDSTONE_BLOCK = ITEMS.register("tiny_redstone_block",
            () -> new PanelCellItem(itemProperties("tiny_redstone_block")));
    public static final DeferredHolder<Item, Item> TINY_COMPARATOR = ITEMS.register("tiny_comparator",
            () -> new PanelCellItem(itemProperties("tiny_comparator")));
    public static final DeferredHolder<Item, Item> TINY_PISTON = ITEMS.register("tiny_piston",
            () -> new PanelCellItem(itemProperties("tiny_piston")));
    public static final DeferredHolder<Item, Item> TINY_STICKY_PISTON = ITEMS.register("tiny_sticky_piston",
            () -> new PanelCellItem(itemProperties("tiny_sticky_piston")));
    public static final DeferredHolder<Item, Item> TINY_REDSTONE_LAMP = ITEMS.register("tiny_redstone_lamp",
            () -> new PanelCellItem(itemProperties("tiny_redstone_lamp")));
    public static final DeferredHolder<Item, Item> TINY_BUTTON = ITEMS.register("tiny_button",
            () -> new PanelCellItem(itemProperties("tiny_button")));
    public static final DeferredHolder<Item, Item> TINY_STONE_BUTTON = ITEMS.register("tiny_stone_button",
            () -> new PanelCellItem(itemProperties("tiny_stone_button")));
    public static final DeferredHolder<Item, Item> TINY_OBSERVER = ITEMS.register("tiny_observer",
            () -> new PanelCellItem(itemProperties("tiny_observer")));
    public static final DeferredHolder<Item, Item> TINY_SUPER_REPEATER = ITEMS.register("tiny_super_repeater",
            () -> new PanelCellItem(itemProperties("tiny_super_repeater")));
    public static final DeferredHolder<Item, Item> TINY_LEVER = ITEMS.register("tiny_lever",
            () -> new PanelCellItem(itemProperties("tiny_lever")));
    public static final DeferredHolder<Item, Item> TINY_REDSTONE_BRIDGE = ITEMS.register("tiny_redstone_bridge",
            () -> new PanelCellItem(itemProperties("tiny_redstone_bridge")));
    public static final DeferredHolder<Item, Item> TINY_NOTE_BLOCK = ITEMS.register("tiny_note_block",
            () -> new PanelCellItem(itemProperties("tiny_note_block")));

    public static final DeferredHolder<Item, Item> BLUEPRINT = ITEMS.register("blueprint",
            () -> new Blueprint(itemProperties("blueprint")));

    public static final DeferredHolder<Item, Item> SILICON = ITEMS.register("silicon",
            () -> new Item(itemProperties("silicon")));
    public static final DeferredHolder<Item, Item> SILICON_COMPOUND = ITEMS.register("silicon_compound",
            () -> new Item(itemProperties("silicon_compound")));

    public static final DeferredHolder<Item, RedstoneWrench> REDSTONE_WRENCH = ITEMS.register("redstone_wrench",
            () -> new RedstoneWrench(itemProperties("redstone_wrench")));
    public static final DeferredHolder<Item, RedstoneWrench> TINY_COLOR_SELECTOR = ITEMS.register("tiny_color_selector",
            () -> new TinyColorSelector(itemProperties("tiny_color_selector")));

    public static final DeferredHolder<Item, Item> PANEL_COVER_DARK = ITEMS.register("dark_panel_cover",
            () -> new PanelCoverItem(itemProperties("dark_panel_cover")));
    public static final DeferredHolder<Item, Item> PANEL_COVER_LIGHT = ITEMS.register("light_panel_cover",
            () -> new PanelCoverItem(itemProperties("light_panel_cover")));
    public static final DeferredHolder<Item, Item> PANEL_COVER_TRIM = ITEMS.register("trim_panel_cover",
            () -> new PanelCoverItem(itemProperties("trim_panel_cover")));

    public static final CodecTinyBlockOverrides TINY_BLOCK_OVERRIDES = new CodecTinyBlockOverrides("tiny_block_overrides", TinyBlockData.CODEC);

    public static final BooleanProperty HAS_PANEL_BASE = PanelBlock.HAS_PANEL_BASE;


    public static final CreativeModeTab CREATIVE_TAB = FabricCreativeModeTab.builder()
            .title(Component.translatable("tinyredstone"))
            .icon(() -> new ItemStack(Registration.REDSTONE_PANEL_BLOCK.get()))
            .displayItems((parameters, output) -> Registration.ITEMS.getEntries().forEach(o -> output.accept(o.get())))
            .build();

    public static void registerCreativeTab() {
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB,
                ResourceKey.create(Registries.CREATIVE_MODE_TAB,
                        Identifier.fromNamespaceAndPath(TinyRedstone.MODID, "tinyredstone_tab")),
                CREATIVE_TAB);
    }
}
