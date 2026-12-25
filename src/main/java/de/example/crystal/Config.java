package de.example.crystal;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Alle Schalter, gespeichert in config/crystalclient.properties. */
public final class Config {
    public enum Category { CHEATS, HUD, VISUALS }

    public enum Toggle {
        AUTO_TOTEM(Category.CHEATS, "AutoTotem", false),
        AUTO_FARM(Category.CHEATS, "AutoFarm", false),
        FLY(Category.CHEATS, "Fliegen", false),
        SPEED(Category.CHEATS, "Speed", false),
        JUMP(Category.CHEATS, "Hochsprung", false),
        NO_FALL(Category.CHEATS, "NoFall", false),
        NIGHT_VISION(Category.CHEATS, "Nachtsicht", false),
        FIRE(Category.CHEATS, "Feuerschutz", false),
        WATER(Category.CHEATS, "Wasseratmung", false),
        AUTO_SPRINT(Category.CHEATS, "AutoSprint", false),
        ITEMS(Category.HUD, "Item-Zähler", true),
        ARMOR(Category.HUD, "Rüstung", true),
        INFO(Category.HUD, "FPS und Ping", true),
        COORDS(Category.HUD, "Koordinaten", true),
        KEYS(Category.VISUALS, "Tastenanzeige", true),
        CROSSHAIR(Category.VISUALS, "Farbiges Fadenkreuz", false),
        BACKGROUND(Category.VISUALS, "HUD-Hintergrund", true);

        public final Category category;
        public final String label;
        public boolean on;

        Toggle(Category category, String label, boolean on) {
            this.category = category;
            this.label = label;
            this.on = on;
        }
    }

    public static final int[] COLORS = {0xFFB04CFF, 0xFF3FA9FF, 0xFF3DDC84, 0xFFFF5555, 0xFFFFC83D, 0xFFFFFFFF};
    public static final String[] COLOR_NAMES = {"Lila", "Blau", "Grün", "Rot", "Gold", "Weiß"};
    public static int color = 0;

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("crystalclient.properties");
    }

    public static int accent() {
        return COLORS[color];
    }

    public static void load() {
        if (!Files.exists(file())) return;
        Properties p = new Properties();
        try (Reader reader = Files.newBufferedReader(file())) {
            p.load(reader);
            for (Toggle t : Toggle.values()) {
                t.on = Boolean.parseBoolean(p.getProperty(t.name(), String.valueOf(t.on)));
            }
            color = Math.floorMod(Integer.parseInt(p.getProperty("color", "0")), COLORS.length);
        } catch (IOException | NumberFormatException e) {
            System.err.println("Crystal Client: Config nicht lesbar: " + e.getMessage());
        }
    }

    public static void save() {
        Properties p = new Properties();
        for (Toggle t : Toggle.values()) p.setProperty(t.name(), String.valueOf(t.on));
        p.setProperty("color", String.valueOf(color));
        try (Writer writer = Files.newBufferedWriter(file())) {
            p.store(writer, "Crystal Client");
        } catch (IOException e) {
            System.err.println("Crystal Client: Config nicht speicherbar: " + e.getMessage());
        }
    }
}
