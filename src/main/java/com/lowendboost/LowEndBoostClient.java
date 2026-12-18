package com.lowendboost;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LowEndBoostClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("LowEndBoost");

    @Override
    public void onInitializeClient() {
        Config.load();
        LOGGER.info("LowEndBoost {} loaded. autoBenchmark={}", "0.1.0", Config.autoBenchmark);

        // When you join a world, start the benchmark countdown (if enabled in the config).
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> Benchmark.onJoin());
    }
}
