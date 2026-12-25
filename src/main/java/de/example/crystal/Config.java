package de.example.crystal;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Module, Einstellungen und Farben, gespeichert in config/crystalclient.properties. */
public final class Config {
    public enum Category {
        MOVEMENT("Movement", true), PLAYER("Player", true), HUD("HUD", false),
        VISUALS("Visuals", false), SETTINGS("Settings", false);

        public final String label;
        public final boolean cheat;

        Category(String label, boolean cheat) {
            this.label = label;
            this.cheat = cheat;
        }
    }

    public enum Toggle {
        FLY(Category.MOVEMENT, "Fliegen", false),
        SPEED(Category.MOVEMENT, "Speed", false),
        JUMP(Category.MOVEMENT, "Hochsprung", false),
        AUTO_SPRINT(Category.MOVEMENT, "AutoSprint", false),
        NO_FALL(Category.MOVEMENT, "NoFall", false),
        AUTO_TOTEM(Category.PLAYER, "AutoTotem", false),
        AUTO_FARM(Category.PLAYER, "AutoFarm", false),
        NIGHT_VISION(Category.PLAYER, "Nachtsicht", false),
        HASTE(Category.PLAYER, "Haste", false),
        STRENGTH(Category.PLAYER, "Stärke", false),
        REGEN(Category.PLAYER, "Regeneration", false),
        RESISTANCE(Category.PLAYER, "Resistenz", false),
        FIRE(Category.PLAYER, "Feuerschutz", false),
        WATER(Category.PLAYER, "Wasseratmung", false),
        ITEMS(Category.HUD, "Item-Zähler", true),
        ARMOR(Category.HUD, "Rüstung", true),
        INFO(Category.HUD, "FPS und Ping", true),
        COORDS(Category.HUD, "Koordinaten", true),
        KEYS(Category.VISUALS, "Tastenanzeige", true),
        CROSSHAIR(Category.VISUALS, "Fadenkreuz", false),
        BACKGROUND(Category.VISUALS, "HUD-Hintergrund", true);

        public final Category category;
        public final String label;
        public boolean on;
        /** GLFW-Tastencode, -1 = keine Taste. */
        public int key = -1;

        Toggle(Category category, String label, boolean on) {
            this.category = category;
            this.label = label;
            this.on = on;
        }

        public boolean hasValues() {
            for (Value v : Value.values()) if (v.owner == this) return true;
            return false;
        }
    }

    public enum Value {
        TOTEM_DELAY(Toggle.AUTO_TOTEM, "Delay (Ticks)", 0, 40, 0),
        FARM_DELAY(Toggle.AUTO_FARM, "Delay (Ticks)", 1, 20, 4),
        FARM_RANGE(Toggle.AUTO_FARM, "Reichweite", 1, 4, 4),
        FLY_SPEED(Toggle.FLY, "Fluggeschwindigkeit", 1, 6, 1),
        SPEED_LEVEL(Toggle.SPEED, "Stufe", 1, 10, 3),
        JUMP_LEVEL(Toggle.JUMP, "Stufe", 1, 6, 3),
        HASTE_LEVEL(Toggle.HASTE, "Stufe", 1, 5, 2),
        STRENGTH_LEVEL(Toggle.STRENGTH, "Stufe", 1, 5, 2);

        public final Toggle owner;
        public final String label;
        public final int min, max;
        public int value;

        Value(Toggle owner, String label, int min, int max, int value) {
            this.owner = owner;
            this.label = label;
            this.min = min;
            this.max = max;
            this.value = value;
        }

        public void add(int amount) {
            value = Math.max(min, Math.min(max, value + amount));
        }
    }

    public static final int[] COLORS = {0xFFB04CFF, 0xFF3FA9FF, 0xFF3DDC84, 0xFFFF4D5E, 0xFFFFC83D};
    public static final String[] COLOR_NAMES = {"Lila", "Blau", "Grün", "Rot", "Gold"};
    /** Pro Thema: Fläche, Karte, Karte unter der Maus. */
    public static final int[][] THEMES = {
            {0xF5121219, 0xFF1F1F2C, 0xFF2C2C3E},
            {0xFA08080A, 0xFF161618, 0xFF242428},
            {0xF51A1024, 0xFF2A1B3A, 0xFF3A2850}};
    public static final String[] THEME_NAMES = {"Nacht", "Schwarz", "Violett"};
    public static int color = 0;
    public static int theme = 0;

    public static int accent() {
        return COLORS[color];
    }

    public static int[] theme() {
        return THEMES[theme];
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("crystalclient.properties");
    }

    private static int number(Properties p, String name, int fallback) {
        try {
            return Integer.parseInt(p.getProperty(name, String.valueOf(fallback)));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    public static void load() {
        if (!Files.exists(file())) return;
        Properties p = new Properties();
        try (Reader reader = Files.newBufferedReader(file())) {
            p.load(reader);
        } catch (IOException e) {
            System.err.println("Crystal Client: Config nicht lesbar: " + e.getMessage());
            return;
        }
        for (Toggle t : Toggle.values()) {
            t.on = Boolean.parseBoolean(p.getProperty(t.name(), String.valueOf(t.on)));
            t.key = number(p, "key." + t.name(), -1);
        }
        for (Value v : Value.values()) {
            v.value = number(p, "value." + v.name(), v.value);
            v.add(0);
        }
        color = Math.floorMod(number(p, "color", 0), COLORS.length);
        theme = Math.floorMod(number(p, "theme", 0), THEMES.length);
    }

    public static void save() {
        Properties p = new Properties();
        for (Toggle t : Toggle.values()) {
            p.setProperty(t.name(), String.valueOf(t.on));
            p.setProperty("key." + t.name(), String.valueOf(t.key));
        }
        for (Value v : Value.values()) p.setProperty("value." + v.name(), String.valueOf(v.value));
        p.setProperty("color", String.valueOf(color));
        p.setProperty("theme", String.valueOf(theme));
        try (Writer writer = Files.newBufferedWriter(file())) {
            p.store(writer, "Crystal Client");
        } catch (IOException e) {
            System.err.println("Crystal Client: Config nicht speicherbar: " + e.getMessage());
        }
    }
}
