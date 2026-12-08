package com.supercheat.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Persisted configuration for SuperCheat.
 *
 * <p>Everything the "cheat" exposes is driven from here: the global {@code intensity}
 * (1-10) that scales how often each module sabotages the player, per-module enable
 * flags, the menu/panic key bindings and the HUD toggle. The file lives at
 * {@code <config>/supercheat.json} and is created with defaults on first launch.</p>
 */
public class SuperCheatConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = "supercheat.json";

    /** Global 1-10 dial. 1 = barely ever misbehaves, 10 = constant chaos. */
    public int intensity = 3;

    /** GLFW key code that opens the click GUI (default Right Shift). */
    public int menuKey = GLFW.GLFW_KEY_RIGHT_SHIFT;

    /** GLFW key code that instantly disables everything and hides the HUD (default P). */
    public int panicKey = GLFW.GLFW_KEY_P;

    /** Whether the always-on corner HUD is drawn. */
    public boolean hudEnabled = true;

    /** Per-module enable flags, keyed by module display name. */
    public Map<String, Boolean> modules = defaultModules();

    private static Map<String, Boolean> defaultModules() {
        Map<String, Boolean> m = new LinkedHashMap<>();
        m.put("Aimbot", true);
        m.put("KillAura", true);
        m.put("Speed", true);
        m.put("Flight", true);
        m.put("X-Ray", true);
        m.put("AutoClicker", true);
        m.put("AutoTotem", true);
        m.put("ESP", true);
        return m;
    }

    public boolean isEnabled(String name) {
        Boolean b = modules.get(name);
        return b == null || b;
    }

    public void setEnabled(String name, boolean value) {
        modules.put(name, value);
    }

    public void toggle(String name) {
        setEnabled(name, !isEnabled(name));
    }

    public int clampIntensity(int value) {
        return Math.max(1, Math.min(10, value));
    }

    // ---- persistence ------------------------------------------------------

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
    }

    public static SuperCheatConfig load() {
        Path path = path();
        SuperCheatConfig config;
        if (Files.exists(path)) {
            try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                config = GSON.fromJson(reader, SuperCheatConfig.class);
                if (config == null) {
                    config = new SuperCheatConfig();
                }
            } catch (IOException | RuntimeException e) {
                config = new SuperCheatConfig();
            }
        } else {
            config = new SuperCheatConfig();
        }
        config.normalize();
        config.save();
        return config;
    }

    private void normalize() {
        intensity = clampIntensity(intensity);
        if (modules == null || modules.isEmpty()) {
            modules = defaultModules();
        } else {
            // Ensure any newly-added modules appear with a default of enabled.
            for (Map.Entry<String, Boolean> entry : defaultModules().entrySet()) {
                modules.putIfAbsent(entry.getKey(), entry.getValue());
            }
        }
    }

    public void save() {
        Path path = path();
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                GSON.toJson(this, writer);
            }
        } catch (IOException e) {
            // A prank mod that crashes on a config write helps nobody.
            System.err.println("[SuperCheat] Failed to save config: " + e.getMessage());
        }
    }
}
