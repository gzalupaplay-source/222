package com.kuznia;

import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = Kuznia.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    @SubscribeEvent
    public static void setup(FMLClientSetupEvent e) {
        e.enqueueWork(() -> {
            net.minecraft.client.gui.screens.MenuScreens.register(Kuznia.SMITH_MENU.get(), SmithScreen::new);
            prop("level", (stack, world, entity, seed) -> LevelPickaxe.level(stack) / 10F);
            for (Upgrade up : Upgrade.values())
                prop(up.key.toLowerCase(java.util.Locale.ROOT),
                        (stack, world, entity, seed) -> up.tier(stack) > 0 ? 1F : 0F);
        });
    }

    private static void prop(String name, net.minecraft.client.renderer.item.ClampedItemPropertyFunction f) {
        ItemProperties.register(Kuznia.RED_PICKAXE.get(), new ResourceLocation(Kuznia.ID, name), f);
    }
}
