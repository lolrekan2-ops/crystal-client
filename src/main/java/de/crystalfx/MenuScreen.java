package de.crystalfx;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class MenuScreen extends Screen {
    private static final String[] TABS = {"Crystal", "Feuer/Sicht", "Himmel", "HUD", "Kreuz"};
    private static int tab = 0;
    private int row;

    public MenuScreen() {
        super(Component.literal("CrystalFX"));
    }

    @Override
    protected void init() {
        Config c = Config.get;
        row = 0;
        for (int i = 0; i < TABS.length; i++) {
            int index = i;
            Button b = Button.builder(Component.literal(TABS[i]), x -> { tab = index; rebuildWidgets(); })
                    .bounds(width / 2 - 200 + i * 80, 20, 78, 20).build();
            b.active = i != tab;
            addRenderableWidget(b);
        }
        switch (tab) {
            case 0 -> {
                slider("Größe", 0.2f, 2f, c.crystalSize, v -> c.crystalSize = v);
                slider("Drehung", 0f, 5f, c.crystalSpin, v -> c.crystalSpin = v);
                slider("Schweben", 0f, 2f, c.crystalBob, v -> c.crystalBob = v);
                toggle("Eigene Farbe", () -> c.crystalColor, v -> c.crystalColor = v);
                slider("Rot", c.crystalR, v -> c.crystalR = v);
                slider("Grün", c.crystalG, v -> c.crystalG = v);
                slider("Blau", c.crystalB, v -> c.crystalB = v);
                toggle("Leuchten", () -> c.crystalGlow, v -> c.crystalGlow = v);
                toggle("Sockel", () -> c.crystalBase, v -> c.crystalBase = v);
            }
            case 1 -> {
                slider("Feuer tiefer", 0f, 0.6f, c.fireLower, v -> c.fireLower = v);
                toggle("Feuer ausblenden", () -> c.fireHidden, v -> c.fireHidden = v);
                slider("Schild tiefer", 0f, 0.6f, c.shieldLower, v -> c.shieldLower = v);
                slider("Zweithand tiefer", 0f, 0.6f, c.offhandLower, v -> c.offhandLower = v);
                toggle("Kein Schadenswackeln", () -> c.noHurtCam, v -> c.noHurtCam = v);
                toggle("Keine Explosionspartikel", () -> c.noExplosions, v -> c.noExplosions = v);
            }
            case 2 -> {
                toggle("Himmelsfarbe", () -> c.skyColor, v -> c.skyColor = v);
                slider("Himmel Rot", c.skyR, v -> c.skyR = v);
                slider("Himmel Grün", c.skyG, v -> c.skyG = v);
                slider("Himmel Blau", c.skyB, v -> c.skyB = v);
                toggle("Nebelfarbe", () -> c.fogColor, v -> c.fogColor = v);
                slider("Nebel Rot", c.fogR, v -> c.fogR = v);
                slider("Nebel Grün", c.fogG, v -> c.fogG = v);
                slider("Nebel Blau", c.fogB, v -> c.fogB = v);
                toggle("Eigene Tageszeit", () -> c.timeLock, v -> c.timeLock = v);
                slider("Uhrzeit", 0f, 24000f, c.time, v -> c.time = Math.round(v));
                toggle("Kein Regen", () -> c.noRain, v -> c.noRain = v);
            }
            case 3 -> {
                toggle("FPS", () -> c.fps, v -> c.fps = v);
                toggle("CPS", () -> c.cps, v -> c.cps = v);
                toggle("Ping", () -> c.ping, v -> c.ping = v);
                toggle("Totem-Zähler", () -> c.totems, v -> c.totems = v);
                toggle("Crystal-Zähler", () -> c.crystals, v -> c.crystals = v);
                toggle("Rüstung", () -> c.armor, v -> c.armor = v);
                toggle("Koordinaten", () -> c.coords, v -> c.coords = v);
            }
            default -> {
                toggle("Eigenes Fadenkreuz", () -> c.crosshair, v -> c.crosshair = v);
                toggle("Punkt", () -> c.crossDot, v -> c.crossDot = v);
                slider("Länge", 0f, 15f, c.crossSize, v -> c.crossSize = Math.round(v));
                slider("Abstand", 0f, 10f, c.crossGap, v -> c.crossGap = Math.round(v));
                slider("Rot", c.crossR, v -> c.crossR = v);
                slider("Grün", c.crossG, v -> c.crossG = v);
                slider("Blau", c.crossB, v -> c.crossB = v);
            }
        }
    }

    // zwei Spalten, damit alles auch bei großer GUI-Skalierung passt
    private int nextX() { return width / 2 - 155 + (row % 2) * 160; }
    private int nextY() { return 50 + (row++ / 2) * 22; }

    private void toggle(String name, BooleanSupplier get, Consumer<Boolean> set) {
        int x = nextX(), y = nextY();
        addRenderableWidget(Button.builder(label(name, get.getAsBoolean()), b -> {
            set.accept(!get.getAsBoolean());
            b.setMessage(label(name, get.getAsBoolean()));
        }).bounds(x, y, 150, 20).build());
    }

    private static Component label(String name, boolean on) {
        return Component.literal(name + ": " + (on ? "§aAN" : "§cAUS"));
    }

    private void slider(String name, int start, Consumer<Integer> set) {
        slider(name, 0f, 255f, start, v -> set.accept(Math.round(v)));
    }

    private void slider(String name, float min, float max, float start, Consumer<Float> set) {
        int x = nextX(), y = nextY();
        double pos = Math.max(0, Math.min(1, (start - min) / (max - min)));
        addRenderableWidget(new AbstractSliderButton(x, y, 150, 20, Component.empty(), pos) {
            { updateMessage(); }

            private float current() { return (float) (min + value * (max - min)); }

            @Override
            protected void updateMessage() {
                String text = max > 5 ? String.valueOf(Math.round(current())) : String.format("%.2f", current());
                setMessage(Component.literal(name + ": " + text));
            }

            @Override
            protected void applyValue() { set.accept(current()); }
        });
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        g.drawCenteredString(font, title, width / 2, 7, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        Config.save();
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
