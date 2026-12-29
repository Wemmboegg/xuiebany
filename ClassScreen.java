package ru.wizorigins;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ClassScreen extends Screen {
    private static final int GOLD = 0xFFFFC83D, BLUE = 0xFF1E5FC4, DARK = 0xFF0B1638, WHITE = 0xFFFFFFFF;
    private int cardW, left, top;

    public ClassScreen() {
        super(Component.literal("Wizard Origins"));
    }

    @Override
    protected void init() {
        cardW = Math.min(90, (width - 40) / 4);
        left = (width - (cardW * 4 + 18)) / 2;
        top = Math.max(34, height / 2 - 75);
        for (MageClass c : MageClass.values()) {
            addRenderableWidget(Button.builder(Component.literal("Выбрать"), b -> {
                ClientPlayNetworking.send(new Payloads.Choose(c.name()));
                onClose();
            }).bounds(cardX(c) + 4, top + 88, cardW - 8, 20).build());
        }
    }

    private int cardX(MageClass c) {
        return left + c.ordinal() * (cardW + 6);
    }

    private void frame(GuiGraphicsExtractor g, int x, int y, int w, int h, int border) {
        g.fill(x - 2, y - 2, x + w + 2, y + h + 2, border);
        g.fillGradient(x, y, x + w, y + h, BLUE, DARK);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        frame(g, width / 2 - 90, top - 28, 180, 18, GOLD);
        g.centeredText(font, "ВЫБЕРИ СВОЙ ПУТЬ", width / 2, top - 23, GOLD);

        MageClass hovered = null;
        for (MageClass c : MageClass.values()) {
            int x = cardX(c), mid = x + cardW / 2;
            boolean over = g.mouseX() >= x && g.mouseX() < x + cardW && g.mouseY() >= top && g.mouseY() < top + 112;
            if (over) hovered = c;
            frame(g, x, top, cardW, 112, over ? WHITE : GOLD);
            // пиксельная шляпа мага
            for (int i = 0; i < 9; i++) g.fill(mid - 3 - i, top + 12 + i * 4, mid + 3 + i, top + 16 + i * 4, c.color);
            g.fill(mid - 18, top + 48, mid + 18, top + 54, c.color);
            g.fill(mid - 10, top + 42, mid + 10, top + 46, GOLD);
            g.fill(mid - 2, top + 28, mid + 2, top + 32, WHITE);
            g.centeredText(font, c.title, mid, top + 68, WHITE);
        }

        if (hovered != null) {
            g.centeredText(font, hovered.passive, width / 2, top + 122, WHITE);
            g.centeredText(font, hovered.active + " (раз в " + hovered.cooldown + " с)", width / 2, top + 134, hovered.color);
        } else {
            g.centeredText(font, "Наведи на карточку, чтобы узнать силы", width / 2, top + 128, GOLD);
        }
        super.extractRenderState(g);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
