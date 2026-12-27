package ru.workrank.ui;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import ru.workrank.WorkRankClient;
import ru.workrank.model.WorkEntry;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

/** Loads a local work PNG into a client texture for the lifetime of a screen. */
public final class ScreenshotPreview implements AutoCloseable {
    private final Identifier textureId;
    private final int textureWidth;
    private final int textureHeight;

    private ScreenshotPreview(Identifier textureId, int textureWidth, int textureHeight) {
        this.textureId = textureId;
        this.textureWidth = textureWidth;
        this.textureHeight = textureHeight;
    }

    public static ScreenshotPreview load(WorkEntry entry) {
        if (entry == null || entry.screenshot == null || entry.screenshot.isBlank()) return null;

        Path file = WorkRankClient.STORE.screenshotsDirectory()
                .resolve(Path.of(entry.screenshot).getFileName());
        if (!Files.isRegularFile(file)) return null;

        try (InputStream input = Files.newInputStream(file)) {
            NativeImage image = NativeImage.read(input);
            int width = image.getWidth();
            int height = image.getHeight();
            Identifier id = Identifier.fromNamespaceAndPath(
                    WorkRankClient.MOD_ID, "preview/" + UUID.randomUUID().toString().replace("-", ""));
            DynamicTexture texture = new DynamicTexture(() -> "WorkRank preview", image);
            Minecraft.getInstance().getTextureManager().register(id, texture);
            return new ScreenshotPreview(id, width, height);
        } catch (Exception exception) {
            WorkRankClient.LOGGER.warn("Could not load screenshot for {}", entry.nickname, exception);
            return null;
        }
    }

    public void draw(net.minecraft.client.gui.GuiGraphicsExtractor graphics,
                     int x, int y, int width, int height) {
        float scale = Math.min((float) width / textureWidth, (float) height / textureHeight);
        int drawWidth = Math.max(1, Math.round(textureWidth * scale));
        int drawHeight = Math.max(1, Math.round(textureHeight * scale));
        int drawX = x + (width - drawWidth) / 2;
        int drawY = y + (height - drawHeight) / 2;
        // The 12-argument overload separates destination size from source size.
        // Passing drawWidth/drawHeight as source dimensions cropped large screenshots.
        graphics.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,
                textureId, drawX, drawY, 0.0F, 0.0F,
                drawWidth, drawHeight, textureWidth, textureHeight, textureWidth, textureHeight);
    }

    @Override
    public void close() {
        Minecraft.getInstance().getTextureManager().release(textureId);
    }
}