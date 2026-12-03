package com.winter.blizzard;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Tiny config: a single "enabled" flag stored in config/winterblizzard.properties. */
public final class BlizzardConfig {
    private static final String KEY_ENABLED = "enabled";

    private static volatile boolean enabled = true;
    private static boolean loaded = false;

    private BlizzardConfig() {
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("winterblizzard.properties");
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static synchronized void setEnabled(boolean value) {
        enabled = value;
        save();
    }

    /** Safe to call several times (common and client initializers both call it). */
    public static synchronized void load() {
        if (loaded) {
            return;
        }
        loaded = true;

        Path file = file();
        if (!Files.exists(file)) {
            save();
            return;
        }

        Properties props = new Properties();
        try (Reader reader = Files.newBufferedReader(file)) {
            props.load(reader);
            enabled = !"false".equalsIgnoreCase(props.getProperty(KEY_ENABLED, "true").trim());
        } catch (IOException e) {
            WinterBlizzard.LOGGER.warn("Could not read {}", file, e);
        }
    }

    private static void save() {
        Path file = file();
        Properties props = new Properties();
        props.setProperty(KEY_ENABLED, Boolean.toString(enabled));
        try {
            Files.createDirectories(file.getParent());
            try (Writer writer = Files.newBufferedWriter(file)) {
                props.store(writer, "Winter Blizzard (enabled=true/false: blizzard, snow drifts and footprints)");
            }
        } catch (IOException e) {
            WinterBlizzard.LOGGER.warn("Could not write {}", file, e);
        }
    }
}
