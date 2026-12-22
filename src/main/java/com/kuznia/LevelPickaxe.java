package com.kuznia;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3f;

public class LevelPickaxe extends PickaxeItem {
    private static final int PER_LEVEL = 50;
    private static final int[] NEED = {1, 3, 5, 10};
    private static final String[] NAMES = {"Алое пламя", "Золотые искры", "Ледяной след", "Дыхание Края"};
    private static final Vector3f[] COLORS = {
            new Vector3f(1F, 0.15F, 0.1F), new Vector3f(1F, 0.8F, 0.1F),
            new Vector3f(0.3F, 0.8F, 1F), new Vector3f(0.7F, 0.2F, 1F)};

    public LevelPickaxe(Tier tier, int damage, float speed, Item.Properties props) {
        super(tier, damage, speed, props);
    }

    @Override
    public float getDestroySpeed(ItemStack s, BlockState state) {
        float base = super.getDestroySpeed(s, state);
        return base > 1F ? base * (1F + 0.3F * Upgrade.SPEED.tier(s)) : base;
    }

    public static int level(ItemStack s) {
        int xp = s.hasTag() ? s.getTag().getInt("Xp") : 0;
        return Math.min(10, 1 + xp / PER_LEVEL);
    }

    private static int style(ItemStack s) {
        return s.hasTag() ? s.getTag().getInt("Style") : 0;
    }

    @Override
    public boolean mineBlock(ItemStack s, Level world, BlockState state, BlockPos pos, LivingEntity user) {
        if (world instanceof ServerLevel server && state.getDestroySpeed(world, pos) > 0
                && isCorrectToolForDrops(s, state)) {
            int before = level(s);
            s.getOrCreateTag().putInt("Xp", s.getOrCreateTag().getInt("Xp") + 1);
            int now = level(s);
            double x = pos.getX() + 0.5, y = pos.getY() + 0.5, z = pos.getZ() + 0.5;
            server.sendParticles(new DustParticleOptions(COLORS[style(s)], 1.2F),
                    x, y, z, 6 + now * 2, 0.35, 0.35, 0.35, 0);
            if (now > before) {
                server.playSound(null, pos, SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.7F, 1.2F);
                user.sendSystemMessage(Component.literal("Кирка достигла уровня " + now)
                        .withStyle(ChatFormatting.GOLD));
            }
        }
        return super.mineBlock(s, world, state, pos, user);
    }

    // Присесть + ПКМ: сменить цвет частиц
    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
        ItemStack s = player.getItemInHand(hand);
        if (!player.isShiftKeyDown()) return InteractionResultHolder.pass(s);
        if (!world.isClientSide) {
            int next = (style(s) + 1) % NAMES.length;
            if (level(s) < NEED[next]) next = 0;
            s.getOrCreateTag().putInt("Style", next);
            player.displayClientMessage(Component.literal("След: " + NAMES[next]), true);
        }
        return InteractionResultHolder.sidedSuccess(s, world.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack s, Level world, List<Component> tip, TooltipFlag flag) {
        int lvl = level(s);
        String title = lvl >= 10 ? "Легенда шахт" : lvl >= 5 ? "Бывалая" : "Новичок";
        tip.add(Component.literal("Уровень " + lvl + " · " + title).withStyle(ChatFormatting.GOLD));
        if (lvl < 10) {
            int xp = s.hasTag() ? s.getTag().getInt("Xp") : 0;
            tip.add(Component.literal("Опыт: " + xp % PER_LEVEL + "/" + PER_LEVEL).withStyle(ChatFormatting.GRAY));
        }
        for (Upgrade up : Upgrade.values())
            if (up.tier(s) > 0)
                tip.add(Component.literal(up.title + " " + up.tier(s) + "/3").withStyle(ChatFormatting.GREEN));
        tip.add(Component.literal("След: " + NAMES[style(s)]).withStyle(ChatFormatting.AQUA));
    }
}
