package ru.workrank;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.workrank.model.WorkRankProject;
import ru.workrank.storage.ProjectStore;
import ru.workrank.ui.ProjectScreen;
import ru.workrank.ui.ScreenshotCapture;

import java.io.IOException;

public final class WorkRankClient implements ClientModInitializer {
    public static final String MOD_ID = "workrank";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static WorkRankProject PROJECT;
    public static ProjectStore STORE;

    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));
    private static final KeyMapping OPEN_MENU =
            new KeyMapping("key.workrank.open_menu", InputConstants.Type.KEYBOARD, InputConstants.KEY_R, CATEGORY);

    @Override
    public void onInitializeClient() {
        STORE = new ProjectStore(FabricLoader.getInstance().getGameDir());
        try {
            PROJECT = STORE.load();
        } catch (IOException exception) {
            LOGGER.error("Could not load WorkRank project data", exception);
            PROJECT = new WorkRankProject();
        }

        KeyMappingHelper.registerKeyMapping(OPEN_MENU);
        ScreenshotCapture.register();
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_MENU.consumeClick()) {
                if (client.player != null) {
                    String screen = PROJECT == null ? "project" : PROJECT.lastScreen;
                    if ("ranking".equals(screen) && PROJECT.active) {
                        client.gui.setScreen(new ru.workrank.ui.RankingScreen());
                    } else if ("results".equals(screen) && !PROJECT.ranking.isEmpty()) {
                        client.gui.setScreen(new ru.workrank.ui.RankingResultScreen());
                    } else {
                        client.gui.setScreen(new ProjectScreen());
                    }
                }
            }
        });
        LOGGER.info("WorkRank client initialized.");
    }

    public static void saveProject() {
        if (PROJECT == null || STORE == null) return;
        try {
            STORE.save(PROJECT);
        } catch (IOException exception) {
            LOGGER.error("Could not save WorkRank project data", exception);
        }
    }
}
