package ru.workrank.ui;

import com.mojang.blaze3d.platform.NativeImage;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Consumer;

/**
 * Captures the game framebuffer on the tick after the WorkRank screen closes.
 * This gives Minecraft one rendered frame with the mod UI hidden.
 */
public final class ScreenshotCapture {
    private static Pending pending;

    private ScreenshotCapture() {}

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            Pending request = pending;
            if (request == null) return;
            pending = null;

            Screenshot.takeScreenshot(client.gameRenderer.mainRenderTarget(), image -> {
                Throwable failure = null;
                try {
                    Path parent = request.destination.getParent();
                    if (parent != null) Files.createDirectories(parent);
                    image.writeToFile(request.destination);
                } catch (IOException exception) {
                    failure = exception;
                } finally {
                    image.close();
                }
                Throwable result = failure;
                client.execute(() -> request.callback.accept(result));
            });
        });
    }

    public static boolean request(Path destination, Consumer<Throwable> callback) {
        if (pending != null) return false;
        pending = new Pending(destination, callback);
        return true;
    }

    private record Pending(Path destination, Consumer<Throwable> callback) {}
}
