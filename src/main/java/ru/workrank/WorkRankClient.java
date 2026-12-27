package ru.workrank;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class WorkRankClient implements ClientModInitializer {
    public static final String MOD_ID = "workrank";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    @Override
    public void onInitializeClient() {
        LOGGER.info("WorkRank client initialized.");
    }
}
