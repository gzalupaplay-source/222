package com.kuznia;

import java.util.Map;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

public class SmithMenu extends AbstractContainerMenu {
    private final Container box = new SimpleContainer(1);
    private final ContainerLevelAccess access;

    public SmithMenu(int id, Inventory inv) {
        this(id, inv, ContainerLevelAccess.NULL);
    }

    public SmithMenu(int id, Inventory inv, ContainerLevelAccess access) {
        super(Kuznia.SMITH_MENU.get(), id);
        this.access = access;
        addSlot(new Slot(box, 0, 17, 35) {
            @Override
            public boolean mayPlace(ItemStack s) {
                return s.getItem() instanceof LevelPickaxe;
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(inv, 9 + row * 9 + col, 8 + col * 18, 102 + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(inv, col, 8 + col * 18, 160));
    }

    public ItemStack pickaxe() {
        return box.getItem(0);
    }

    public static int count(Player player, ItemStack need) {
        int n = 0;
        for (ItemStack s : player.getInventory().items)
            if (s.is(need.getItem())) n += s.getCount();
        return n;
    }

    public static boolean canBuy(Player player, ItemStack pick, Upgrade up) {
        if (pick.isEmpty()) return false;
        int tier = up.tier(pick);
        if (tier >= 3 || LevelPickaxe.level(pick) < Upgrade.NEED_LEVEL[tier]) return false;
        if (player.getAbilities().instabuild) return true;
        for (ItemStack need : up.cost(tier))
            if (count(player, need) < need.getCount()) return false;
        return true;
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (button < 0 || button >= Upgrade.values().length) return false;
        Upgrade up = Upgrade.values()[button];
        ItemStack pick = pickaxe();
        if (!canBuy(player, pick, up)) return false;
        int tier = up.tier(pick);
        if (!player.getAbilities().instabuild) {
            for (ItemStack need : up.cost(tier)) {
                int left = need.getCount();
                for (ItemStack s : player.getInventory().items) {
                    if (left > 0 && s.is(need.getItem())) {
                        int take = Math.min(left, s.getCount());
                        s.shrink(take);
                        left -= take;
                    }
                }
            }
        }
        pick.getOrCreateTag().putInt(up.key, tier + 1);
        if (up == Upgrade.LUCK) enchant(pick, Enchantments.BLOCK_FORTUNE, tier + 1);
        if (up == Upgrade.DURABILITY) enchant(pick, Enchantments.UNBREAKING, tier + 1);
        box.setChanged();
        access.execute((level, pos) -> level.playSound(null, pos, SoundEvents.ANVIL_USE,
                SoundSource.BLOCKS, 0.8F, 1.2F));
        broadcastChanges();
        return true;
    }

    private static void enchant(ItemStack s, Enchantment e, int lvl) {
        Map<Enchantment, Integer> map = EnchantmentHelper.getEnchantments(s);
        map.merge(e, lvl, Math::max);
        EnchantmentHelper.setEnchantments(map, s);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index == 0) {
            if (!moveItemStackTo(stack, 1, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, 1, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        return copy;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        access.execute((level, pos) -> clearContainer(player, box));
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, Kuznia.SMITH_TABLE.get());
    }
}
