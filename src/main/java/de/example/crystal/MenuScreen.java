package de.example.crystal;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    private static final int WIDTH = 360;
    private static final int HEIGHT = 222;
    private static final int SIDE = 86;
    private static Config.Category selected = Config.Category.CHEATS;

    public MenuScreen() {
        super(Text.literal("Crystal Client"));
    }

    @Override
    protected void init() {
        int left = (width - WIDTH) / 2;
        int top = (height - HEIGHT) / 2;

        int y = top + 34;
        for (Config.Category category : Config.Category.values()) {
            String name = category.name().charAt(0) + category.name().substring(1).toLowerCase();
            addDrawableChild(new Card(left + 6, y, SIDE - 12, 22, () -> name,
                    () -> category == selected, true, () -> {
                selected = category;
                clearAndInit();
            }));
            y += 26;
        }

        int cardWidth = (WIDTH - SIDE - 18) / 2;
        int index = 0;
        for (Config.Toggle toggle : Config.Toggle.values()) {
            if (toggle.category != selected) continue;
            addDrawableChild(new Card(cardX(left, index, cardWidth), top + 34 + (index / 2) * 32, cardWidth, 28,
                    () -> toggle.label, () -> toggle.on, false, () -> {
                toggle.on = !toggle.on;
                Config.save();
            }));
            index++;
        }

        if (selected == Config.Category.VISUALS) {
            addDrawableChild(new Card(cardX(left, index, cardWidth), top + 34 + (index / 2) * 32, cardWidth, 28,
                    () -> "Farbe: " + Config.COLOR_NAMES[Config.color], null, false, () -> {
                Config.color = (Config.color + 1) % Config.COLORS.length;
                Config.save();
            }));
        }
    }

    private static int cardX(int left, int index, int cardWidth) {
        return left + SIDE + 6 + (index % 2) * (cardWidth + 6);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int left = (width - WIDTH) / 2;
        int top = (height - HEIGHT) / 2;
        Card.rounded(context, left - 1, top - 1, WIDTH + 2, HEIGHT + 2, Config.accent());
        Card.rounded(context, left, top, WIDTH, HEIGHT, 0xF5121219);
        context.fill(left, top + 27, left + WIDTH, top + 28, 0xFF2A2A3A);
        context.fill(left + SIDE, top + 28, left + SIDE + 1, top + HEIGHT - 2, 0xFF2A2A3A);
        context.drawTextWithShadow(textRenderer, "CRYSTAL CLIENT", left + 10, top + 10, Config.accent());
        context.drawTextWithShadow(textRenderer, "v2.1", left + WIDTH - 30, top + 10, 0xFF70708A);

        boolean allowed = client != null && Cheats.allowed(client);
        context.drawTextWithShadow(textRenderer, allowed ? "Singleplayer: Cheats aktiv" : "Server/LAN: Cheats gesperrt",
                left + SIDE + 8, top + HEIGHT - 13, allowed ? 0xFF55FF88 : 0xFFFF6666);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
