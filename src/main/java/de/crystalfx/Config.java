package de.crystalfx;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("crystalfx.json");
    public static Config get = load();

    // Crystal
    public float crystalSize = 1f, crystalSpin = 1f, crystalBob = 1f;
    public boolean crystalColor = false, crystalGlow = false, crystalBase = true;
    public int crystalR = 80, crystalG = 200, crystalB = 255;
    // Feuer
    public float fireLower = 0.3f;
    public boolean fireHidden = false;
    // Himmel
    public boolean skyColor = false, fogColor = false, timeLock = false, noRain = false;
    public int skyR = 20, skyG = 0, skyB = 60;
    public int fogR = 120, fogG = 40, fogB = 160;
    public int time = 18000;
    // Sicht
    public boolean noHurtCam = false, noExplosions = false;
    public float shieldLower = 0f, offhandLower = 0f;
    // Extras
    public boolean crystalRainbow = false, crossRainbow = false;
    public float totemSize = 1f, mainhandLower = 0f, zoom = 4f;
    public int accent = 0xA855F7;
    // Performance
    public int particles = 100, itemDistance = 64, standDistance = 64, frameDistance = 64;
    public boolean noBlockParticles = false, hideXpOrbs = false;
    // HUD
    public boolean hudRight = false, hudBackground = true, keystrokes = false, potions = false, clock = false, direction = false, speed = false;
    public boolean fps = true, cps = true, ping = true, totems = true, crystals = true, armor = true, coords = false;
    // Fadenkreuz
    public boolean crosshair = false, crossDot = false;
    public int crossSize = 4, crossGap = 2, crossR = 0, crossG = 255, crossB = 0;

    public static int rgb(int r, int g, int b) {
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    public static int rainbow() {
        return 0xFF000000 | java.awt.Color.HSBtoRGB((System.currentTimeMillis() % 4000) / 4000f, 0.75f, 1f);
    }

    /** Alles auf Standard zurücksetzen. */
    public static void reset() {
        get = new Config();
        save();
    }

    private static Config load() {
        try {
            if (Files.exists(FILE)) {
                Config c = GSON.fromJson(Files.readString(FILE), Config.class);
                if (c != null) return c;
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[CrystalFX] Config konnte nicht geladen werden: " + e);
        }
        return new Config();
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(get));
        } catch (IOException e) {
            System.err.println("[CrystalFX] Config konnte nicht gespeichert werden: " + e);
        }
    }
}
