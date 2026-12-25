package de.example.crystal;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class MenuScreen extends Screen {
    private static final int WIDTH = 300;
    private static final int HEIGHT = 170;
    private static Config.Category selected = Config.Category.CHEATS;

    public MenuScreen() {
        super(Text.literal("Crystal Client"));
    }

    @Override
    protected void init() {
        int left = (width - WIDTH) / 2;
        int top = (height - HEIGHT) / 2;

        int y = top + 30;
        for (Config.Category category : Config.Category.values()) {
            String name = category.name().charAt(0) + category.name().substring(1).toLowerCase();
            ButtonWidget tab = ButtonWidget.builder(Text.literal(name), button -> {
                selected = category;
                clearAndInit();
            }).dimensions(left + 8, y, 70, 20).build();
            tab.active = category != selected;
            addDrawableChild(tab);
            y += 24;
        }

        y = top + 30;
        for (Config.Toggle toggle : Config.Toggle.values()) {
            if (toggle.category != selected) continue;
            addDrawableChild(ButtonWidget.builder(label(toggle), button -> {
                toggle.on = !toggle.on;
                button.setMessage(label(toggle));
                Config.save();
            }).dimensions(left + 90, y, 202, 20).build());
            y += 24;
        }

        if (selected == Config.Category.VISUALS) {
            addDrawableChild(ButtonWidget.builder(colorLabel(), button -> {
                Config.color = (Config.color + 1) % Config.COLORS.length;
                button.setMessage(colorLabel());
                Config.save();
            }).dimensions(left + 90, y, 202, 20).build());
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int left = (width - WIDTH) / 2;
        int top = (height - HEIGHT) / 2;
        context.fill(left, top, left + WIDTH, top + HEIGHT, 0xE0101018);
        context.fill(left, top, left + WIDTH, top + 22, 0xFF1C1C28);
        context.fill(left, top + 22, left + WIDTH, top + 24, Config.accent());
        context.fill(left + 83, top + 24, left + 84, top + HEIGHT, 0xFF2A2A38);
        context.drawTextWithShadow(textRenderer, "Crystal Client", left + 8, top + 7, Config.accent());
        super.render(context, mouseX, mouseY, delta);
    }

    private static Text label(Config.Toggle toggle) {
        return Text.literal(toggle.label + ": ")
                .append(Text.literal(toggle.on ? "AN" : "AUS")
                        .formatted(toggle.on ? Formatting.GREEN : Formatting.RED));
    }

    private static Text colorLabel() {
        return Text.literal("Farbe: " + Config.COLOR_NAMES[Config.color]);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
