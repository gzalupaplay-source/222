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

    public Kuznia() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus);
        ITEMS.register(bus);
        bus.addListener(this::tabs);
    }

    private void tabs(BuildCreativeModeTabContentsEvent e) {
        if (e.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            e.accept(RED_PICKAXE);
            e.accept(RED_ORE_ITEM);
            e.accept(RAW_RED);
            e.accept(RED_INGOT);
        }
    }
}
