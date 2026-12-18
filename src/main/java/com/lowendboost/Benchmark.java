package com.lowendboost;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Locale;

/**
 * Repeatable benchmark: after you join a world, waits for chunks to load, then spins the camera
 * in a circle for a fixed time and records every frame time. Results go to chat, the log and
 * .minecraft/lowendboost/benchmarks.csv.
 *
 * For fair comparisons: same world, same spot, same settings, change one thing at a time.
 * Stand still (do not touch the mouse or keyboard) while it runs.
 */
public final class Benchmark {
    private enum State { IDLE, WARMUP, RUNNING }

    private static final int MAX_FRAMES = 400_000;

    private static State state = State.IDLE;
    private static long stateStartNs;
    private static long lastFrameNs;
    private static float startYaw;
    private static final double[] frameMs = new double[MAX_FRAMES];
    private static int count;

    /** Called when the player joins a world. */
    public static void onJoin() {
        if (!Config.autoBenchmark) return;
        state = State.WARMUP;
        stateStartNs = System.nanoTime();
        LowEndBoostClient.LOGGER.info("Benchmark starts in {} s. Stand still.", Config.warmupSeconds);
    }

    /** Called at the start of every rendered frame (from MinecraftMixin). */
    public static void onFrame(Minecraft mc) {
        if (state == State.IDLE) return;

        long now = System.nanoTime();
        LocalPlayer player = mc.player;
        if (player == null) {
            // left the world, abort
            state = State.IDLE;
            return;
        }

        if (state == State.WARMUP) {
            double waited = (now - stateStartNs) / 1.0e9;
            if (waited >= Config.warmupSeconds) {
                state = State.RUNNING;
                stateStartNs = now;
                lastFrameNs = now;
                count = 0;
                startYaw = player.getYRot();
                say(mc, "[LowEndBoost] Benchmark running for " + Config.benchmarkSeconds + " s. Do not touch anything.");
            }
            return;
        }

        // RUNNING
        double elapsed = (now - stateStartNs) / 1.0e9;
        if (elapsed >= Config.benchmarkSeconds || count >= MAX_FRAMES) {
            finish(mc);
            return;
        }

        frameMs[count++] = (now - lastFrameNs) / 1.0e6;
        lastFrameNs = now;

        double progress = (elapsed % Config.spinSeconds) / Config.spinSeconds;
        player.setYRot(startYaw + (float) (progress * 360.0));
        player.setXRot(0.0f);
    }

    private static void finish(Minecraft mc) {
        state = State.IDLE;
        if (count < 10) {
            say(mc, "[LowEndBoost] Not enough frames recorded.");
            return;
        }

        double[] sorted = Arrays.copyOf(frameMs, count);
        Arrays.sort(sorted); // ascending: slowest frames are at the end

        double total = 0;
        for (double v : sorted) total += v;
        double avgFps = 1000.0 * count / total;
        double low1 = lowFps(sorted, 0.01);
        double low01 = lowFps(sorted, 0.001);
        double worstMs = sorted[count - 1];

        int renderDistance = mc.options.renderDistance().get();
        int width = mc.getWindow().getWidth();
        int height = mc.getWindow().getHeight();

        String line1 = String.format(Locale.ROOT, "[LowEndBoost] [%s] avg %.1f FPS | 1%% low %.1f | 0.1%% low %.1f",
                Config.label, avgFps, low1, low01);
        String line2 = String.format(Locale.ROOT, "[LowEndBoost] %d frames, worst frame %.1f ms, render distance %d, window %dx%d",
                count, worstMs, renderDistance, width, height);
        say(mc, line1);
        say(mc, line2);
        LowEndBoostClient.LOGGER.info(line1);
        LowEndBoostClient.LOGGER.info(line2);

        writeCsv(avgFps, low1, low01, worstMs, renderDistance, width, height);

        // Run once per request: turn it off so normal play is not interrupted.
        Config.autoBenchmark = false;
        Config.save();
        say(mc, "[LowEndBoost] Saved to lowendboost/benchmarks.csv. Set autoBenchmark=true in config to run again.");
    }

    /** Average FPS of the slowest `fraction` of frames (e.g. 0.01 = the worst 1%). */
    private static double lowFps(double[] sortedAscending, double fraction) {
        int n = sortedAscending.length;
        int worstCount = Math.max(1, (int) Math.round(n * fraction));
        double sum = 0;
        for (int i = n - worstCount; i < n; i++) sum += sortedAscending[i];
        double meanMs = sum / worstCount;
        return 1000.0 / meanMs;
    }

    private static void writeCsv(double avgFps, double low1, double low01, double worstMs,
                                 int renderDistance, int width, int height) {
        try {
            Path dir = FabricLoader.getInstance().getGameDir().resolve("lowendboost");
            Files.createDirectories(dir);
            Path csv = dir.resolve("benchmarks.csv");
            boolean isNew = !Files.exists(csv);

            StringBuilder sb = new StringBuilder();
            if (isNew) {
                sb.append("timestamp,label,renderDistance,width,height,frames,avgFps,low1pctFps,low01pctFps,worstFrameMs\n");
            }
            sb.append(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)).append(',')
                    .append(Config.label.replace(',', ' ')).append(',')
                    .append(renderDistance).append(',')
                    .append(width).append(',')
                    .append(height).append(',')
                    .append(count).append(',')
                    .append(String.format(Locale.ROOT, "%.2f,%.2f,%.2f,%.2f", avgFps, low1, low01, worstMs))
                    .append('\n');

            Files.writeString(csv, sb.toString(), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            LowEndBoostClient.LOGGER.warn("Could not write benchmarks.csv", e);
        }
    }

    private static void say(Minecraft mc, String message) {
        if (mc.player != null) {
            mc.player.displayClientMessage(Component.literal(message), false);
        }
    }

    private Benchmark() {}
}
