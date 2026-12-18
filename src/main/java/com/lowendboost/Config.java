package com.lowendboost;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Tiny properties-file config: .minecraft/config/lowendboost.properties */
public final class Config {
    /** Run the benchmark automatically after joining a world. Turned off again after one run. */
    public static boolean autoBenchmark = true;
    /** Seconds to wait after joining so chunks can load before measuring. */
    public static int warmupSeconds = 15;
    /** Length of the measured run. */
    public static int benchmarkSeconds = 60;
    /** Seconds for one full 360 degree camera spin. */
    public static int spinSeconds = 20;
    /** Tag written to the CSV so you can compare setups, e.g. "vanilla", "sodium", "mine". */
    public static String label = "baseline";

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("lowendboost.properties");
    }

    public static void load() {
        Path path = file();
        if (!Files.exists(path)) {
            save();
            return;
        }
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(path)) {
            p.load(in);
            autoBenchmark = Boolean.parseBoolean(p.getProperty("autoBenchmark", String.valueOf(autoBenchmark)));
            warmupSeconds = parseInt(p.getProperty("warmupSeconds"), warmupSeconds);
            benchmarkSeconds = parseInt(p.getProperty("benchmarkSeconds"), benchmarkSeconds);
            spinSeconds = Math.max(1, parseInt(p.getProperty("spinSeconds"), spinSeconds));
            label = p.getProperty("label", label).trim();
        } catch (IOException e) {
            LowEndBoostClient.LOGGER.warn("Could not read config, using defaults", e);
        }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("autoBenchmark", String.valueOf(autoBenchmark));
        p.setProperty("warmupSeconds", String.valueOf(warmupSeconds));
        p.setProperty("benchmarkSeconds", String.valueOf(benchmarkSeconds));
        p.setProperty("spinSeconds", String.valueOf(spinSeconds));
        p.setProperty("label", label);
        try (OutputStream out = Files.newOutputStream(file())) {
            p.store(out, "LowEndBoost. Set autoBenchmark=true to run the benchmark on the next world join.");
        } catch (IOException e) {
            LowEndBoostClient.LOGGER.warn("Could not save config", e);
        }
    }

    private static int parseInt(String s, int fallback) {
        if (s == null) return fallback;
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private Config() {}
}
