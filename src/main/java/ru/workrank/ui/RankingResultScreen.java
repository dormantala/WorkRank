package ru.workrank.ui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import ru.workrank.WorkRankClient;
import ru.workrank.model.RankPlace;
import ru.workrank.model.WorkEntry;

public final class RankingResultScreen extends Screen {
    public RankingResultScreen() {
        super(Component.literal("Результаты WorkRank"));
    }

    @Override
    protected void init() {
        int center = this.width / 2;
        this.addRenderableWidget(Button.builder(Component.literal("Вернуться к списку"), button ->
                this.minecraft.gui.setScreen(new ProjectScreen()))
                .bounds(center - 100, this.height - 34, 200, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(this.font, "Рейтинг работ", this.width / 2, 18, 0xFFFFFFFF);

        int y = 42;
        for (RankPlace place : WorkRankClient.PROJECT.ranking) {
            WorkEntry entry = WorkRankClient.PROJECT.entries.stream()
                    .filter(candidate -> candidate.id.equals(place.entryId))
                    .findFirst().orElse(null);
            if (entry == null) continue;
            int color = place.determined ? 0xFFFFFFFF : 0xFF888888;
            String suffix = place.determined ? "" : " (не определено)";
            graphics.text(this.font, place.place + ". " + entry.nickname + suffix,
                    this.width / 2 - 130, y, color);
            y += 16;
        }
    }

    @Override public boolean isPauseScreen() { return false; }
}
