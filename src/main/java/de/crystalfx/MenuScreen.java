package de.crystalfx;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.Supplier;

public class MenuScreen extends Screen {
    private static final String[] TABS = {"Crystal", "Sicht", "Himmel", "HUD", "Fadenkreuz", "Performance", "Design"};
    private static final int[] PRESETS = {0xFF3355, 0xFF9A1F, 0xFFE23A, 0x3DF07A, 0x33D6FF, 0x4D6BFF, 0xA855F7, 0xFF5FD2, 0xFFFFFF, 0x14001E};
    private static final int SIDE = 92, ROW = 20;

    private static int tab = 0;
    private final List<Row> rows = new ArrayList<>();
    private Row dragging;
    private int px, py, pw, ph;
    private int scroll;
    private String notice = "";

    public MenuScreen() {
        super(Text.literal("CrystalFX"));
    }

    // ---------------------------------------------------------------- Zeilen

    private abstract static class Row {
        final String name;
        Row(String name) { this.name = name; }
        abstract void draw(MenuScreen s, DrawContext g, int x, int y, int w);
        void click(MenuScreen s, double mx, int x, int w) {}
        void drag(double mx, int x, int w) {}
    }

    private void header(String name) {
        rows.add(new Row(name) {
            @Override
            void draw(MenuScreen s, DrawContext g, int x, int y, int w) {
                g.drawTextWithShadow(s.textRenderer, name.toUpperCase(), x + 2, y + 8, 0xFF000000 | Config.get.accent);
                g.fill(x + 2, y + 18, x + w - 2, y + 19, 0x30FFFFFF);
            }
        });
    }

    private void toggle(String name, BooleanSupplier get, Consumer<Boolean> set) {
        rows.add(new Row(name) {
            private float knob = get.getAsBoolean() ? 1f : 0f;

            @Override
            void draw(MenuScreen s, DrawContext g, int x, int y, int w) {
                knob += ((get.getAsBoolean() ? 1f : 0f) - knob) * 0.35f;
                g.drawTextWithShadow(s.textRenderer, name, x + 8, y + 6, 0xFFEDEDF5);
                int sx = x + w - 32;
                pill(g, sx, y + 4, 24, 11, get.getAsBoolean() ? 0xFF000000 | Config.get.accent : 0xFF3A3A48);
                pill(g, sx + 2 + Math.round(knob * 13), y + 6, 7, 7, 0xFFFFFFFF);
            }

            @Override
            void click(MenuScreen s, double mx, int x, int w) { set.accept(!get.getAsBoolean()); }
        });
    }

    private void slider(String name, float min, float max, Supplier<Float> get, Consumer<Float> set, String format) {
        rows.add(new Row(name) {
            @Override
            void draw(MenuScreen s, DrawContext g, int x, int y, int w) {
                float value = get.get();
                float pos = Math.max(0f, Math.min(1f, (value - min) / (max - min)));
                g.drawTextWithShadow(s.textRenderer, name, x + 8, y + 6, 0xFFEDEDF5);
                int bx = x + w - 108, bw = 70;
                pill(g, bx, y + 8, bw, 3, 0xFF3A3A48);
                pill(g, bx, y + 8, Math.max(3, Math.round(pos * bw)), 3, 0xFF000000 | Config.get.accent);
                pill(g, bx + Math.round(pos * bw) - 3, y + 5, 7, 9, 0xFFFFFFFF);
                String text = String.format(format, value);
                g.drawTextWithShadow(s.textRenderer, text, x + w - 6 - s.textRenderer.getWidth(text), y + 6, 0xFFB8B8C8);
            }

            @Override
            void click(MenuScreen s, double mx, int x, int w) {
                s.dragging = this;
                drag(mx, x, w);
            }

            @Override
            void drag(double mx, int x, int w) {
                double pos = Math.max(0, Math.min(1, (mx - (x + w - 108)) / 70.0));
                set.accept((float) (min + pos * (max - min)));
            }
        });
    }

    private void number(String name, int min, int max, Supplier<Integer> get, IntConsumer set) {
        slider(name, min, max, () -> (float) get.get(), v -> set.accept(Math.round(v)), "%.0f");
    }

    /** Farbfelder zum Anklicken. */
    private void palette(String name, Supplier<Integer> get, IntConsumer set) {
        rows.add(new Row(name) {
            @Override
            void draw(MenuScreen s, DrawContext g, int x, int y, int w) {
                g.drawTextWithShadow(s.textRenderer, name, x + 8, y + 6, 0xFFEDEDF5);
                int start = x + w - 6 - PRESETS.length * 13;
                for (int i = 0; i < PRESETS.length; i++) {
                    int cx = start + i * 13;
                    if (get.get() == PRESETS[i]) pill(g, cx - 1, y + 3, 13, 13, 0xFFFFFFFF);
                    pill(g, cx, y + 4, 11, 11, 0xFF000000 | PRESETS[i]);
                }
            }

            @Override
            void click(MenuScreen s, double mx, int x, int w) {
                int i = (int) Math.floor((mx - (x + w - 6 - PRESETS.length * 13)) / 13);
                if (i >= 0 && i < PRESETS.length) set.accept(PRESETS[i]);
            }
        });
    }

    private void action(String name, Runnable run) {
        rows.add(new Row(name) {
            @Override
            void draw(MenuScreen s, DrawContext g, int x, int y, int w) {
                pill(g, x + 6, y + 2, w - 12, 15, 0xFF000000 | Config.get.accent);
                g.drawCenteredTextWithShadow(s.textRenderer, name, x + w / 2, y + 6, 0xFFFFFFFF);
            }

            @Override
            void click(MenuScreen s, double mx, int x, int w) { run.run(); }
        });
    }

    private void build() {
        Config c = Config.get;
        rows.clear();
        switch (tab) {
            case 0 -> {
                header("Form");
                slider("Größe", 0.2f, 2f, () -> c.crystalSize, v -> c.crystalSize = v, "%.2f");
                slider("Drehung", 0f, 5f, () -> c.crystalSpin, v -> c.crystalSpin = v, "%.2f");
                slider("Schweben", 0f, 2f, () -> c.crystalBob, v -> c.crystalBob = v, "%.2f");
                toggle("Sockel", () -> c.crystalBase, v -> c.crystalBase = v);
                toggle("Leuchten", () -> c.crystalGlow, v -> c.crystalGlow = v);
                header("Farbe");
                toggle("Eigene Farbe", () -> c.crystalColor, v -> c.crystalColor = v);
                toggle("Regenbogen", () -> c.crystalRainbow, v -> c.crystalRainbow = v);
                palette("Vorlage", () -> (c.crystalR << 16) | (c.crystalG << 8) | c.crystalB, v -> {
                    c.crystalR = v >> 16 & 255; c.crystalG = v >> 8 & 255; c.crystalB = v & 255; c.crystalColor = true;
                });
                number("Rot", 0, 255, () -> c.crystalR, v -> c.crystalR = v);
                number("Grün", 0, 255, () -> c.crystalG, v -> c.crystalG = v);
                number("Blau", 0, 255, () -> c.crystalB, v -> c.crystalB = v);
            }
            case 1 -> {
                header("Feuer und Hände");
                slider("Feuer tiefer", 0f, 0.6f, () -> c.fireLower, v -> c.fireLower = v, "%.2f");
                toggle("Feuer ausblenden", () -> c.fireHidden, v -> c.fireHidden = v);
                slider("Haupthand tiefer", 0f, 0.6f, () -> c.mainhandLower, v -> c.mainhandLower = v, "%.2f");
                slider("Zweithand tiefer", 0f, 0.6f, () -> c.offhandLower, v -> c.offhandLower = v, "%.2f");
                slider("Schild tiefer", 0f, 0.6f, () -> c.shieldLower, v -> c.shieldLower = v, "%.2f");
                slider("Totem-Animation", 0.1f, 1.5f, () -> c.totemSize, v -> c.totemSize = v, "%.2f");
                header("Bildschirm");
                toggle("Kein Schadenswackeln", () -> c.noHurtCam, v -> c.noHurtCam = v);
                toggle("Keine Explosionen", () -> c.noExplosions, v -> c.noExplosions = v);
                slider("Zoom (Taste C)", 2f, 10f, () -> c.zoom, v -> c.zoom = v, "%.1fx");
            }
            case 2 -> {
                header("Himmel");
                toggle("Eigene Farbe", () -> c.skyColor, v -> c.skyColor = v);
                palette("Vorlage", () -> (c.skyR << 16) | (c.skyG << 8) | c.skyB, v -> {
                    c.skyR = v >> 16 & 255; c.skyG = v >> 8 & 255; c.skyB = v & 255; c.skyColor = true;
                });
                number("Rot", 0, 255, () -> c.skyR, v -> c.skyR = v);
                number("Grün", 0, 255, () -> c.skyG, v -> c.skyG = v);
                number("Blau", 0, 255, () -> c.skyB, v -> c.skyB = v);
                header("Nebel");
                toggle("Eigene Farbe", () -> c.fogColor, v -> c.fogColor = v);
                palette("Vorlage", () -> (c.fogR << 16) | (c.fogG << 8) | c.fogB, v -> {
                    c.fogR = v >> 16 & 255; c.fogG = v >> 8 & 255; c.fogB = v & 255; c.fogColor = true;
                });
                number("Rot", 0, 255, () -> c.fogR, v -> c.fogR = v);
                number("Grün", 0, 255, () -> c.fogG, v -> c.fogG = v);
                number("Blau", 0, 255, () -> c.fogB, v -> c.fogB = v);
                header("Zeit und Wetter");
                toggle("Eigene Tageszeit", () -> c.timeLock, v -> c.timeLock = v);
                number("Uhrzeit", 0, 24000, () -> c.time, v -> c.time = v);
                toggle("Kein Regen", () -> c.noRain, v -> c.noRain = v);
            }
            case 3 -> {
                header("Aussehen");
                toggle("Rechts statt links", () -> c.hudRight, v -> c.hudRight = v);
                toggle("Hintergrund", () -> c.hudBackground, v -> c.hudBackground = v);
                header("Anzeigen");
                toggle("FPS", () -> c.fps, v -> c.fps = v);
                toggle("CPS", () -> c.cps, v -> c.cps = v);
                toggle("Ping", () -> c.ping, v -> c.ping = v);
                toggle("Totems", () -> c.totems, v -> c.totems = v);
                toggle("Crystals", () -> c.crystals, v -> c.crystals = v);
                toggle("Rüstung", () -> c.armor, v -> c.armor = v);
                toggle("Tasten (WASD)", () -> c.keystrokes, v -> c.keystrokes = v);
                toggle("Tränke", () -> c.potions, v -> c.potions = v);
                toggle("Koordinaten", () -> c.coords, v -> c.coords = v);
                toggle("Blickrichtung", () -> c.direction, v -> c.direction = v);
                toggle("Tempo", () -> c.speed, v -> c.speed = v);
                toggle("Uhrzeit", () -> c.clock, v -> c.clock = v);
            }
            case 4 -> {
                header("Fadenkreuz");
                toggle("Eigenes Fadenkreuz", () -> c.crosshair, v -> c.crosshair = v);
                toggle("Punkt", () -> c.crossDot, v -> c.crossDot = v);
                number("Länge", 0, 15, () -> c.crossSize, v -> c.crossSize = v);
                number("Abstand", 0, 10, () -> c.crossGap, v -> c.crossGap = v);
                toggle("Regenbogen", () -> c.crossRainbow, v -> c.crossRainbow = v);
                palette("Farbe", () -> (c.crossR << 16) | (c.crossG << 8) | c.crossB, v -> {
                    c.crossR = v >> 16 & 255; c.crossG = v >> 8 & 255; c.crossB = v & 255;
                });
            }
            case 5 -> {
                header("Ein Klick");
                action("FPS-Boost anwenden", () -> {
                    Performance.boost();
                    notice = "FPS-Boost angewendet";
                    build();
                });
                header("Partikel");
                number("Partikel %", 0, 100, () -> c.particles, v -> c.particles = v);
                toggle("Keine Block-Splitter", () -> c.noBlockParticles, v -> c.noBlockParticles = v);
                header("Sichtweite (64 = normal)");
                number("Liegende Items", 0, 64, () -> c.itemDistance, v -> c.itemDistance = v);
                number("Rüstungsständer", 0, 64, () -> c.standDistance, v -> c.standDistance = v);
                number("Item-Rahmen", 0, 64, () -> c.frameDistance, v -> c.frameDistance = v);
                toggle("XP-Kugeln ausblenden", () -> c.hideXpOrbs, v -> c.hideXpOrbs = v);
            }
            default -> {
                header("Menü und HUD");
                palette("Akzentfarbe", () -> c.accent, v -> c.accent = v);
                header("Zurücksetzen");
                action("Alles auf Standard", () -> {
                    Config.reset();
                    notice = "Zurückgesetzt";
                    build();
                });
            }
        }
    }

    // ---------------------------------------------------------------- Zeichnen

    /** Rechteck mit abgerundeten Ecken. */
    private static void pill(DrawContext g, int x, int y, int w, int h, int color) {
        if (w < 3 || h < 3) {
            g.fill(x, y, x + w, y + h, color);
            return;
        }
        g.fill(x + 1, y, x + w - 1, y + 1, color);
        g.fill(x, y + 1, x + w, y + h - 1, color);
        g.fill(x + 1, y + h - 1, x + w - 1, y + h, color);
    }

    private int listX() { return px + SIDE + 6; }
    private int listY() { return py + 26; }
    private int listW() { return pw - SIDE - 14; }
    private int listH() { return ph - 32; }

    private int maxScroll() { return Math.max(0, rows.size() * ROW - listH()); }

    @Override
    protected void init() {
        pw = Math.min(400, width - 8);
        ph = Math.min(232, height - 8);
        px = (width - pw) / 2;
        py = (height - ph) / 2;
        build();
        scroll = Math.min(scroll, maxScroll());
    }

    @Override
    public void render(DrawContext g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        int accent = 0xFF000000 | Config.get.accent;
        pill(g, px - 1, py - 1, pw + 2, ph + 2, 0x60000000 | Config.get.accent);
        pill(g, px, py, pw, ph, 0xF0121218);
        g.fill(px, py + 1, px + SIDE, py + ph - 1, 0xFF191922);
        g.drawTextWithShadow(textRenderer, "Crystal", px + 10, py + 9, 0xFFFFFFFF);
        g.drawTextWithShadow(textRenderer, "FX", px + 10 + textRenderer.getWidth("Crystal"), py + 9, accent);

        for (int i = 0; i < TABS.length; i++) {
            int y = py + 28 + i * 22;
            boolean hover = mouseX >= px && mouseX < px + SIDE && mouseY >= y && mouseY < y + 20;
            if (i == tab) {
                pill(g, px + 5, y, SIDE - 10, 20, 0x50000000 | Config.get.accent);
                g.fill(px + 5, y + 4, px + 7, y + 16, accent);
            } else if (hover) {
                pill(g, px + 5, y, SIDE - 10, 20, 0x20FFFFFF);
            }
            g.drawTextWithShadow(textRenderer, TABS[i], px + 13, y + 6, i == tab ? 0xFFFFFFFF : 0xFF9C9CB0);
        }

        g.drawTextWithShadow(textRenderer, notice.isEmpty() ? TABS[tab] : notice, listX() + 2, py + 9, 0xFFFFFFFF);

        int x = listX(), w = listW();
        g.enableScissor(x, listY(), x + w, listY() + listH());
        for (int i = 0; i < rows.size(); i++) {
            int y = listY() + i * ROW - scroll;
            if (y + ROW < listY() || y > listY() + listH()) continue;
            Row row = rows.get(i);
            boolean hover = mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + ROW
                    && mouseY >= listY() && mouseY < listY() + listH();
            if (hover) pill(g, x, y, w, ROW - 1, 0x14FFFFFF);
            row.draw(this, g, x, y, w);
        }
        g.disableScissor();

        if (maxScroll() > 0) {
            int total = rows.size() * ROW;
            int bar = Math.max(12, listH() * listH() / total);
            int by = listY() + (listH() - bar) * scroll / maxScroll();
            g.fill(px + pw - 5, by, px + pw - 3, by + bar, accent);
        }
    }

    // ---------------------------------------------------------------- Eingabe

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        if (click.button() != 0) return super.mouseClicked(click, doubled);
        if (mx >= px && mx < px + SIDE) {
            for (int i = 0; i < TABS.length; i++) {
                int y = py + 28 + i * 22;
                if (my >= y && my < y + 20) {
                    tab = i;
                    scroll = 0;
                    notice = "";
                    build();
                    return true;
                }
            }
        }
        if (mx >= listX() && mx < listX() + listW() && my >= listY() && my < listY() + listH()) {
            int i = (int) ((my - listY() + scroll) / ROW);
            if (i < rows.size()) {
                rows.get(i).click(this, mx, listX(), listW());
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (dragging != null) {
            dragging.drag(click.x(), listX(), listW());
            return true;
        }
        return super.mouseDragged(click, offsetX, offsetY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragging = null;
        return super.mouseReleased(click);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll = (int) Math.max(0, Math.min(maxScroll(), scroll - vertical * ROW));
        return true;
    }

    @Override
    public void close() {
        Config.save();
        super.close();
    }

    @Override
    public boolean shouldPause() { return false; }
}
