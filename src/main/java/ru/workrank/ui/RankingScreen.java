package ru.workrank.ui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import ru.workrank.WorkRankClient;
import ru.workrank.ranking.TournamentEngine;
import ru.workrank.model.WorkEntry;


public final class RankingScreen extends Screen {
    private TournamentEngine engine;
    private TournamentEngine.Comparison comparison;
    private ScreenshotPreview firstPreview;
    private ScreenshotPreview secondPreview;
    private int previewWidth;
    private int previewHeight;
    private int previewTop;

    public RankingScreen() {
        super(Component.literal("Оценивание"));
    }

    @Override
    protected void init() {
        WorkRankClient.PROJECT.lastScreen = "ranking";
        WorkRankClient.saveProject();
        engine = new TournamentEngine(WorkRankClient.PROJECT);
        if (!WorkRankClient.PROJECT.active) {
            engine.start();
            WorkRankClient.saveProject();
        }

        comparison = engine.currentComparison();
        int center = this.width / 2;
        previewWidth = Math.min(300, (this.width - 32) / 2);
        previewHeight = Math.max(1, previewWidth * 9 / 16);
        previewTop = 42;

        if (comparison != null) {
            firstPreview = ScreenshotPreview.load(comparison.first);
            secondPreview = ScreenshotPreview.load(comparison.second);
            int buttonY = previewTop + previewHeight + 38;

            this.addRenderableWidget(Button.builder(
                    Component.literal("Лучше: " + comparison.first.nickname),
                    button -> choose(comparison.first.id))
                    .bounds(center - previewWidth - 8, buttonY, previewWidth, 24).build());
            this.addRenderableWidget(Button.builder(
                    Component.literal("Лучше: " + comparison.second.nickname),
                    button -> choose(comparison.second.id))
                    .bounds(center + 8, buttonY, previewWidth, 24).build());

            this.addRenderableWidget(Button.builder(Component.literal("Копировать TP"),
                    button -> copyTeleportCommand(comparison.first))
                    .bounds(center - previewWidth - 8, buttonY + 28, previewWidth, 20)
                    .build());
            this.addRenderableWidget(Button.builder(Component.literal("Копировать TP"),
                    button -> copyTeleportCommand(comparison.second))
                    .bounds(center + 8, buttonY + 28, previewWidth, 20)
                    .build());
        } else if (WorkRankClient.PROJECT.awaitingNextIteration) {
            this.addRenderableWidget(Button.builder(Component.literal("Следующая итерация"), button -> {
                engine.nextIteration();
                WorkRankClient.saveProject();
                if (WorkRankClient.PROJECT.active) this.minecraft.gui.setScreen(new RankingScreen());
                else this.minecraft.gui.setScreen(new RankingResultScreen());
            }).bounds(center - 100, this.height / 2 + 34, 200, 24).build());
        }

        this.addRenderableWidget(Button.builder(Component.literal("Завершить оценивание"), button -> {
            engine.finish();
            WorkRankClient.saveProject();
            this.minecraft.gui.setScreen(new RankingResultScreen());
        }).bounds(center - 100, this.height - 30, 200, 20).build());
    }


    private void copyTeleportCommand(WorkEntry entry) {
        if (entry == null || !entry.hasLocation || entry.dimension == null || entry.dimension.isBlank()) return;
        String nickname = entry.nickname == null ? "" : entry.nickname.trim();
        if (!nickname.isEmpty()) {
            this.minecraft.keyboardHandler.setClipboard("/p v " + nickname);
        }
    }

    private void choose(String winnerId) {
        engine.chooseWinner(winnerId);
        WorkRankClient.saveProject();
        this.minecraft.gui.setScreen(new RankingScreen());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(this.font, "Оценивание — место " + WorkRankClient.PROJECT.currentPlace,
                this.width / 2, 18, 0xFFFFFFFF);

        if (comparison != null) {
            int left = this.width / 2 - previewWidth - 8;
            int right = this.width / 2 + 8;
            int top = previewTop;

            drawPreview(graphics, firstPreview, left, top, previewWidth, previewHeight);
            drawPreview(graphics, secondPreview, right, top, previewWidth, previewHeight);
            graphics.centeredText(this.font, comparison.first.nickname, left + previewWidth / 2,
                    top + previewHeight + 8, 0xFFE0E0E0);
            graphics.centeredText(this.font, comparison.second.nickname, right + previewWidth / 2,
                    top + previewHeight + 8, 0xFFE0E0E0);
            graphics.centeredText(this.font, "Какая работа лучше?", this.width / 2, 32, 0xFFFFFFFF);
        } else if (WorkRankClient.PROJECT.awaitingNextIteration) {
            graphics.centeredText(this.font, "Место " + WorkRankClient.PROJECT.currentPlace + " определено.",
                    this.width / 2, this.height / 2 - 10, 0xFFFFFFFF);
        }
    }

    private void drawPreview(GuiGraphicsExtractor graphics, ScreenshotPreview preview,
                             int x, int y, int width, int height) {
        graphics.fill(x, y, x + width, y + height, 0xFF252525);
        graphics.outline(x, y, width, height, 0xFF777777);
        if (preview == null) {
            graphics.centeredText(this.font, "Фото отсутствует", x + width / 2, y + height / 2 - 4,
                    0xFFAAAAAA);
        } else {
            preview.draw(graphics, x + 1, y + 1, width - 2, height - 2);
        }
    }

    @Override
    public void onClose() {
        WorkRankClient.PROJECT.lastScreen = "ranking";
        WorkRankClient.saveProject();
        super.onClose();
    }

    @Override
    public void removed() {
        if (firstPreview != null) firstPreview.close();
        if (secondPreview != null) secondPreview.close();
        super.removed();
    }

    @Override public boolean isPauseScreen() { return false; }
}
