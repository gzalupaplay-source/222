package com.kuznia;

import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.tags.BlockTags;
import net.minecraftforge.common.ForgeTier;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.*;

@Mod(Kuznia.ID)
public class Kuznia {
    public static final String ID = "kuznia";
    static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ID);

    static final Tier RED_TIER = new ForgeTier(2, 800, 7.0F, 2.5F, 14,
            BlockTags.NEEDS_IRON_TOOL, () -> Ingredient.of(Kuznia.RED_INGOT.get()));

    public static final RegistryObject<Block> RED_ORE = BLOCKS.register("red_ore",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.IRON_ORE)));
    public static final RegistryObject<Item> RED_ORE_ITEM = ITEMS.register("red_ore",
            () -> new BlockItem(RED_ORE.get(), new Item.Properties()));
    public static final RegistryObject<Item> RAW_RED = ITEMS.register("raw_red",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> RED_INGOT = ITEMS.register("red_ingot",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> RED_PICKAXE = ITEMS.register("red_pickaxe",
            () -> new LevelPickaxe(RED_TIER, 1, -2.8F, new Item.Properties()));

    static final DeferredRegister<net.minecraft.world.inventory.MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, ID);
    public static final RegistryObject<Block> SMITH_TABLE = BLOCKS.register("smith_table",
            () -> new SmithTableBlock(BlockBehaviour.Properties.copy(Blocks.SMITHING_TABLE)));
    public static final RegistryObject<Item> SMITH_TABLE_ITEM = ITEMS.register("smith_table",
            () -> new BlockItem(SMITH_TABLE.get(), new Item.Properties()));
    public static final RegistryObject<net.minecraft.world.inventory.MenuType<SmithMenu>> SMITH_MENU =
            MENUS.register("smith_table", () -> new net.minecraft.world.inventory.MenuType<>(
                     SmithMenu::new, net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS));

    public Kuznia() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus);
        ITEMS.register(bus);
        MENUS.register(bus);
        bus.addListener(this::tabs);
    }

    private void tabs(BuildCreativeModeTabContentsEvent e) {
        if (e.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            e.accept(RED_PICKAXE);
            e.accept(SMITH_TABLE_ITEM);
            e.accept(RED_ORE_ITEM);
            e.accept(RAW_RED);
            e.accept(RED_INGOT);
        }
    }
}
