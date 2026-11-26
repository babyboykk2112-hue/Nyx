package com.nyx;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/** Saved settings (config/nyx.json). */
public class NyxConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static NyxConfig instance = new NyxConfig();

    public boolean hudEnabled = true;
    public boolean showFps = true;
    public boolean showCoords = true;
    public boolean showDirection = true;
    public boolean showBars = true;
    public boolean animated = true;

    public int fov = 70;      // 30..110
    public int opacity = 70;  // 10..100 (%)
    public int theme = 0;

    // FPS Boost preset (remembers the player's own values so they can be restored)
    public boolean fpsBoost = false;
    public int prevRender = 0;
    public int prevSim = 0;
    public double prevEntity = 1.0;
    public int prevBlend = 2;

    // Sky preset index (see SkyTint.NAMES), 0 = off
    public int sky = 0;

    public static NyxConfig get() {
        return instance;
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("nyx.json");
    }

    public static void load() {
        Path f = file();
        if (!Files.exists(f)) {
            return;
        }
        try (Reader r = Files.newBufferedReader(f)) {
            NyxConfig c = GSON.fromJson(r, NyxConfig.class);
            if (c != null) {
                c.fov = Math.max(30, Math.min(110, c.fov));
                c.opacity = Math.max(10, Math.min(100, c.opacity));
                instance = c;
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[NYX] Could not read config, using defaults: " + e);
        }
    }

    public static void save() {
        try (Writer w = Files.newBufferedWriter(file())) {
            GSON.toJson(instance, w);
        } catch (IOException e) {
            System.err.println("[NYX] Could not save config: " + e);
        }
    }
}
