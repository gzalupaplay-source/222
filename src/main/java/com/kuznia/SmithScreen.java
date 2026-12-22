package com.kuznia;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public class SmithScreen extends AbstractContainerScreen<SmithMenu> {
    private final Button[] buttons = new Button[Upgrade.values().length];

    public SmithScreen(SmithMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageHeight = 184;
        inventoryLabelY = 91;
    }

    @Override
    protected void init() {
        super.init();
        for (int i = 0; i < buttons.length; i++) {
            final int id = i;
            buttons[i] = addRenderableWidget(Button.builder(Component.empty(),
                    b -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id))
                    .bounds(leftPos + 44, topPos + 18 + i * 23, 124, 20).build());
        }
        refresh();
    }

    private void refresh() {
        ItemStack pick = menu.pickaxe();
        for (int i = 0; i < buttons.length; i++) {
            Upgrade up = Upgrade.values()[i];
            int tier = up.tier(pick);
            String roman = new String[]{"I", "II", "III"}[Math.min(tier, 2)];
            buttons[i].setMessage(Component.literal(tier >= 3 ? up.title + " МАКС" : up.title + " " + roman));
            buttons[i].active = SmithMenu.canBuy(minecraft.player, pick, up);
            StringBuilder tip = new StringBuilder();
            if (pick.isEmpty()) {
                tip.append("Положи кирку в слот слева");
            } else if (tier >= 3) {
                tip.append("Прокачано полностью");
            } else {
                tip.append("Нужен уровень кирки: ").append(Upgrade.NEED_LEVEL[tier]);
                for (ItemStack need : up.cost(tier))
                    tip.append("\n").append(need.getHoverName().getString()).append(": ")
                            .append(SmithMenu.count(minecraft.player, need)).append("/").append(need.getCount());
            }
            buttons[i].setTooltip(Tooltip.create(Component.literal(tip.toString())));
        }
    }

    @Override
    protected void containerTick() {
        refresh();
    }

    @Override
    protected void renderBg(GuiGraphics g, float partial, int mouseX, int mouseY) {
        g.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFFC6C6C6);
        for (var slot : menu.slots) {
            int x = leftPos + slot.x, y = topPos + slot.y;
            g.fill(x - 1, y - 1, x + 17, y + 17, 0xFF373737);
            g.fill(x, y, x + 16, y + 16, 0xFF8B8B8B);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderBackground(g);
        super.render(g, mouseX, mouseY, partial);
        renderTooltip(g, mouseX, mouseY);
    }
}
