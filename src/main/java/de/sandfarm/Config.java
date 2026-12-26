package de.sandfarm;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** config/sandfarm.properties - wird bei jedem Start der Farm neu gelesen. */
public class Config {
    String rtpCommand = "rtp";
    String sellCommand = "sell all";
    int rtpTimeoutSeconds = 30;
    int searchRadius = 24;
    float minHealth = 12f;

    static Config load() {
        Config c = new Config();
        Path file = FabricLoader.getInstance().getConfigDir().resolve("sandfarm.properties");
        Properties p = new Properties();
        try {
            if (Files.exists(file)) {
                try (Reader in = Files.newBufferedReader(file)) {
                    p.load(in);
                }
                c.rtpCommand = command(p, "rtpCommand", c.rtpCommand);
                c.sellCommand = command(p, "sellCommand", c.sellCommand);
                c.rtpTimeoutSeconds = number(p, "rtpTimeoutSeconds", c.rtpTimeoutSeconds, 5, 600);
                c.searchRadius = number(p, "searchRadius", c.searchRadius, 4, 48);
                c.minHealth = number(p, "minHealth", (int) c.minHealth, 1, 19);
            } else {
                p.setProperty("rtpCommand", c.rtpCommand);
                p.setProperty("sellCommand", c.sellCommand);
                p.setProperty("rtpTimeoutSeconds", String.valueOf(c.rtpTimeoutSeconds));
                p.setProperty("searchRadius", String.valueOf(c.searchRadius));
                p.setProperty("minHealth", String.valueOf((int) c.minHealth));
                try (Writer out = Files.newBufferedWriter(file)) {
                    p.store(out, "SandFarm - Befehle ohne Schraegstrich");
                }
            }
        } catch (IOException e) {
            System.err.println("[SandFarm] Config-Fehler: " + e.getMessage());
        }
        return c;
    }

    private static String command(Properties p, String key, String fallback) {
        String value = p.getProperty(key, fallback).trim();
        if (value.startsWith("/")) value = value.substring(1);
        return value.isEmpty() ? fallback : value;
    }

    private static int number(Properties p, String key, int fallback, int min, int max) {
        try {
            return Math.max(min, Math.min(max, Integer.parseInt(p.getProperty(key, "").trim())));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
