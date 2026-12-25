package de.example.crystal;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/** Selbst gezeichneter Knopf: Kategorie-Tab, Schalter oder einfache Kachel. */
public class Card extends ClickableWidget {
    private final Supplier<String> label;
    private final BooleanSupplier state;
    private final boolean tab;
    private final Runnable action;

    /** state == null: Kachel ohne Schalter. */
    public Card(int x, int y, int width, int height, Supplier<String> label,
                BooleanSupplier state, boolean tab, Runnable action) {
        super(x, y, width, height, Text.literal(label.get()));
        this.label = label;
        this.state = state;
        this.tab = tab;
        this.action = action;
    }

    static void rounded(DrawContext context, int x, int y, int w, int h, int color) {
        context.fill(x + 2, y, x + w - 2, y + 1, color);
        context.fill(x + 1, y + 1, x + w - 1, y + 2, color);
        context.fill(x, y + 2, x + w, y + h - 2, color);
        context.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, color);
        context.fill(x + 2, y + h - 1, x + w - 2, y + h, color);
    }

    @Override
    protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
        boolean on = state != null && state.getAsBoolean();
        int x = getX(), y = getY(), w = getWidth(), h = getHeight();
        int background = isHovered() ? 0xFF2C2C3E : tab && !on ? 0x00000000 : 0xFF1F1F2C;
        if (background != 0) rounded(context, x, y, w, h, background);
        if (on) context.fill(x, y + 4, x + 2, y + h - 4, Config.accent());

        var font = MinecraftClient.getInstance().textRenderer;
        context.drawTextWithShadow(font, label.get(), x + 8, y + (h - 8) / 2, on ? 0xFFFFFFFF : 0xFFA0A0B4);

        if (state != null && !tab) {
            int sx = x + w - 24, sy = y + (h - 10) / 2;
            rounded(context, sx, sy, 18, 10, on ? Config.accent() : 0xFF3A3A4C);
            int knob = on ? sx + 9 : sx + 1;
            rounded(context, knob, sy + 1, 8, 8, 0xFFFFFFFF);
        }
    }

    @Override
    public void onClick(Click click, boolean doubled) {
        action.run();
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        appendDefaultNarrations(builder);
    }
}
