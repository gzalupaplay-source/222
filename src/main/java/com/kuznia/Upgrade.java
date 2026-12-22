package com.kuznia;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public enum Upgrade {
    SPEED("Speed", "Скорость"), LUCK("Luck", "Удача"), DURABILITY("Durability", "Прочность");

    public static final int[] NEED_LEVEL = {1, 3, 6};
    public final String key;
    public final String title;

    Upgrade(String key, String title) {
        this.key = key;
        this.title = title;
    }

    public int tier(ItemStack s) {
        return s.hasTag() ? s.getTag().getInt(key) : 0;
    }

    /** Цена следующей ступени (next: 0, 1, 2). */
    public ItemStack[] cost(int next) {
        return switch (this) {
            case SPEED -> switch (next) {
                case 0 -> of(Items.REDSTONE, 32, Items.SUGAR, 8);
                case 1 -> of(Items.REDSTONE, 64, Items.RABBIT_FOOT, 4);
                default -> new ItemStack[]{new ItemStack(Kuznia.RED_INGOT.get(), 8)};
            };
            case LUCK -> new ItemStack[]{next == 0 ? new ItemStack(Items.LAPIS_LAZULI, 32)
                    : next == 1 ? new ItemStack(Items.EMERALD, 8) : new ItemStack(Items.GOLDEN_APPLE, 1)};
            case DURABILITY -> new ItemStack[]{next == 0 ? new ItemStack(Items.IRON_INGOT, 16)
                    : next == 1 ? new ItemStack(Items.OBSIDIAN, 8) : new ItemStack(Items.NETHERITE_SCRAP, 4)};
        };
    }

    private static ItemStack[] of(Item a, int na, Item b, int nb) {
        return new ItemStack[]{new ItemStack(a, na), new ItemStack(b, nb)};
    }
}
