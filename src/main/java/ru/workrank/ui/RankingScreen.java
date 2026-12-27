package ru.workrank.ui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import ru.workrank.WorkRankClient;
import ru.workrank.ranking.TournamentEngine;

public final class RankingScreen extends Screen {
    private TournamentEngine engine;
    private TournamentEngine.Comparison comparison;

    public RankingScreen() {
        super(Component.literal("Оценивание"));
    }

    @Override
    protected void init() {
        engine = new TournamentEngine(WorkRankClient.PROJECT);
        if (!WorkRankClient.PROJECT.active && WorkRankClient.PROJECT.ranking.isEmpty()) {
            engine.start();
            WorkRankClient.saveProject();
        }

        comparison = engine.currentComparison();
        int center = this.width / 2;

        if (comparison != null) {
            this.addRenderableWidget(Button.builder(
                    Component.literal("Лучше: " + comparison.first.nickname),
                    button -> choose(comparison.first.id))
                    .bounds(center - 205, this.height / 2 + 34, 200, 24).build());
            this.addRenderableWidget(Button.builder(
                    Component.literal("Лучше: " + comparison.second.nickname),
                    button -> choose(comparison.second.id))
                    .bounds(center + 5, this.height / 2 + 34, 200, 24).build());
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
        }).bounds(center - 100, this.height - 54, 200, 20).build());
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
                this.width / 2, 24, 0xFFFFFFFF);

        if (comparison != null) {
            graphics.centeredText(this.font, "Какая работа лучше?", this.width / 2,
                    this.height / 2 - 34, 0xFFFFFFFF);
            graphics.centeredText(this.font, comparison.first.nickname, this.width / 2 - 105,
                    this.height / 2 + 12, 0xFFE0E0E0);
            graphics.centeredText(this.font, comparison.second.nickname, this.width / 2 + 105,
                    this.height / 2 + 12, 0xFFE0E0E0);
        } else if (WorkRankClient.PROJECT.awaitingNextIteration) {
            graphics.centeredText(this.font, "Место " + WorkRankClient.PROJECT.currentPlace + " определено.",
                    this.width / 2, this.height / 2 - 10, 0xFFFFFFFF);
        }
    }

    @Override public boolean isPauseScreen() { return false; }
}
