package de.example.crystal;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.input.MouseInput;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;
import java.util.function.Supplier;

/** Selbst gezeichneter Knopf: Tab, Modulkarte oder einfache Kachel. */
public class Card extends ClickableWidget {
    private final Supplier<String> label;
    private final Supplier<String> hint;
    private final BooleanSupplier state;
    private final boolean tab;
    private final IntConsumer action;

    /** state == null: ohne Schalter. action bekommt die Maustaste (0 links, 1 rechts, 2 Mitte). */
    public Card(int x, int y, int width, int height, Supplier<String> label, Supplier<String> hint,
                BooleanSupplier state, boolean tab, IntConsumer action) {
        super(x, y, width, height, Text.literal(label.get()));
        this.label = label;
        this.hint = hint;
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
        if (isHovered()) rounded(context, x, y, w, h, Config.theme()[2]);
        else if (!tab || on) rounded(context, x, y, w, h, Config.theme()[1]);
        if (on) context.fill(x, y + 4, x + 2, y + h - 4, Config.accent());

        var font = MinecraftClient.getInstance().textRenderer;
        context.drawTextWithShadow(font, label.get(), x + 8, y + (h - 8) / 2, on ? 0xFFFFFFFF : 0xFFB0B0C4);

        int right = x + w - 6;
        if (state != null && !tab) {
            int sx = x + w - 24, sy = y + (h - 10) / 2;
            rounded(context, sx, sy, 18, 10, on ? Config.accent() : 0xFF3A3A4C);
            rounded(context, on ? sx + 9 : sx + 1, sy + 1, 8, 8, 0xFFFFFFFF);
            right = sx - 4;
        }
        String text = hint == null ? "" : hint.get();
        if (!text.isEmpty()) {
            context.drawTextWithShadow(font, text, right - font.getWidth(text), y + (h - 8) / 2, 0xFF70708A);
        }
    }

    @Override
    protected boolean isValidClickButton(MouseInput input) {
        return input.button() <= 2;
    }

    @Override
    public void onClick(Click click, boolean doubled) {
        action.accept(click.button());
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        appendDefaultNarrations(builder);
    }
}
