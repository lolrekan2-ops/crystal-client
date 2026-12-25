package de.example.crystal;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MenuScreen extends Screen {
    private static final int WIDTH = 400;
    private static final int HEIGHT = 232;
    private static final int SIDE = 90;
    private static Config.Category selected = Config.Category.MOVEMENT;

    private final List<Card> cards = new ArrayList<>();
    private TextFieldWidget search;
    /** Modul, dessen Einstellungen offen sind. */
    private Config.Toggle editing;
    /** Modul, das auf eine Taste wartet. */
    private Config.Toggle binding;

    public MenuScreen() {
        super(Text.literal("Crystal Client"));
    }

    private int left() {
        return (width - WIDTH) / 2;
    }

    private int top() {
        return (height - HEIGHT) / 2;
    }

    @Override
    protected void init() {
        cards.clear();
        int y = top() + 34;
        for (Config.Category category : Config.Category.values()) {
            addDrawableChild(new Card(left() + 6, y, SIDE - 12, 22, () -> category.label, null,
                    () -> category == selected && search.getText().isEmpty(), true, button -> {
                selected = category;
                editing = null;
                binding = null;
                search.setText("");
                rebuild();
            }));
            y += 26;
        }

        search = new TextFieldWidget(textRenderer, left() + WIDTH - 128, top() + 6, 120, 16, Text.literal("Suche"));
        search.setPlaceholder(Text.literal("Module suchen..."));
        search.setChangedListener(text -> {
            editing = null;
            binding = null;
            rebuild();
        });
        addDrawableChild(search);
        rebuild();
    }

    private void add(Card card) {
        cards.add(card);
        addDrawableChild(card);
    }

    private void rebuild() {
        cards.forEach(this::remove);
        cards.clear();

        int x = left() + SIDE + 6;
        int y = top() + 34;
        int full = WIDTH - SIDE - 12;

        if (editing != null) {
            for (Config.Value v : Config.Value.values()) {
                if (v.owner != editing) continue;
                add(new Card(x, y, full - 56, 26, () -> v.label + ": " + v.value, null, null, false, b -> {}));
                add(new Card(x + full - 52, y, 24, 26, () -> "-", null, null, false, b -> change(v, -1)));
                add(new Card(x + full - 24, y, 24, 26, () -> "+", null, null, false, b -> change(v, 1)));
                y += 30;
            }
            add(new Card(x, y, 70, 22, () -> "Zurück", null, null, false, b -> {
                editing = null;
                rebuild();
            }));
            return;
        }

        String query = search.getText().toLowerCase(Locale.ROOT).trim();
        int cardWidth = (full - 6) / 2;
        int index = 0;
        for (Config.Toggle t : Config.Toggle.values()) {
            boolean match = query.isEmpty() ? t.category == selected
                    : t.label.toLowerCase(Locale.ROOT).contains(query);
            // Mehr als 12 Treffer passen nicht ins Fenster
            if (!match || index >= 12) continue;
            add(new Card(x + (index % 2) * (cardWidth + 6), y + (index / 2) * 30, cardWidth, 26,
                    () -> t.label, () -> hint(t), () -> t.on, false, button -> click(t, button)));
            index++;
        }

        if (query.isEmpty() && selected == Config.Category.SETTINGS) {
            add(new Card(x, y, cardWidth, 26, () -> "Farbe: " + Config.COLOR_NAMES[Config.color], null, null, false, b -> {
                Config.color = (Config.color + 1) % Config.COLORS.length;
                Config.save();
            }));
            add(new Card(x + cardWidth + 6, y, cardWidth, 26, () -> "Thema: " + Config.THEME_NAMES[Config.theme], null, null, false, b -> {
                Config.theme = (Config.theme + 1) % Config.THEMES.length;
                Config.save();
            }));
        }
    }

    private String hint(Config.Toggle t) {
        if (binding == t) return "Taste?";
        if (t.key >= 0) return "[" + Binds.name(t.key) + "]";
        return t.hasValues() ? "..." : "";
    }

    private void click(Config.Toggle t, int button) {
        if (button == 0) {
            t.on = !t.on;
            Config.save();
        } else if (button == 1 && t.hasValues()) {
            editing = t;
            rebuild();
        } else if (button == 2) {
            binding = t;
        }
    }

    private void change(Config.Value v, int amount) {
        v.add(amount);
        Config.save();
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (binding != null) {
            int key = input.key();
            // Esc oder Entf löscht die Taste, rechte Shift-Taste bleibt fürs Menü
            boolean clear = key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_DELETE;
            binding.key = clear || key == GLFW.GLFW_KEY_RIGHT_SHIFT ? -1 : key;
            binding = null;
            Config.save();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int left = left(), top = top();
        Card.rounded(context, left - 1, top - 1, WIDTH + 2, HEIGHT + 2, Config.accent());
        Card.rounded(context, left, top, WIDTH, HEIGHT, Config.theme()[0]);
        context.fill(left, top + 27, left + WIDTH, top + 28, 0xFF2A2A3A);
        context.fill(left + SIDE, top + 28, left + SIDE + 1, top + HEIGHT - 2, 0xFF2A2A3A);
        context.drawTextWithShadow(textRenderer, "CRYSTAL", left + 10, top + 10, Config.accent());
        String title = editing != null ? editing.label + " Einstellungen" : "v3.0";
        context.drawTextWithShadow(textRenderer, title, left + SIDE + 8, top + 10, 0xFF9090A8);

        boolean allowed = client != null && Cheats.allowed(client);
        context.drawTextWithShadow(textRenderer, allowed ? "Singleplayer: Cheats aktiv" : "Server/LAN: Cheats gesperrt",
                left + SIDE + 8, top + HEIGHT - 22, allowed ? 0xFF55FF88 : 0xFFFF6666);
        context.drawTextWithShadow(textRenderer, "Rechtsklick: Einstellen  Mausrad-Klick: Taste",
                left + SIDE + 8, top + HEIGHT - 11, 0xFF70708A);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
