package ru.workrank.ui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import ru.workrank.WorkRankClient;
import ru.workrank.model.RankPlace;
import ru.workrank.model.WorkEntry;

import java.util.HashMap;
import java.util.Map;
import java.util.Locale;

public final class RankingResultScreen extends Screen {
    private final Map<String, ScreenshotPreview> previews = new HashMap<>();
    private int scrollOffset;

    public RankingResultScreen() {
        super(Component.literal("Результаты WorkRank"));
    }

    @Override
    protected void init() {
        for (RankPlace place : WorkRankClient.PROJECT.ranking) {
            WorkEntry entry = findEntry(place.entryId);
            if (entry != null) previews.put(entry.id, ScreenshotPreview.load(entry));
        }
        scrollOffset = WorkRankClient.PROJECT.rankingScrollOffset;
        clampScroll();
        WorkRankClient.PROJECT.lastScreen = "results";
        WorkRankClient.saveProject();

        int center = this.width / 2;
        this.addRenderableWidget(Button.builder(Component.literal("Вернуться к списку"), button ->
                this.minecraft.gui.setScreen(new ProjectScreen()))
                .bounds(center - 100, this.height - 30, 200, 20).build());
    }

    private int listBottom() {
        return this.height - 38;
    }

    private void clampScroll() {
        int visibleHeight = Math.max(0, listBottom() - 34);
        int contentHeight = WorkRankClient.PROJECT.ranking.size() * 38;
        scrollOffset = Math.max(0, Math.min(scrollOffset, Math.max(0, contentHeight - visibleHeight)));
        WorkRankClient.PROJECT.rankingScrollOffset = scrollOffset;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (mouseY < 34 || mouseY > listBottom()) return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
        int previous = scrollOffset;
        scrollOffset -= (int) Math.round(verticalAmount * 38);
        clampScroll();
        if (previous != scrollOffset) WorkRankClient.saveProject();
        return previous != scrollOffset || super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(this.font, "Рейтинг работ", this.width / 2, 12, 0xFFFFFFFF);

        graphics.enableScissor(0, 34, this.width, listBottom());
        int y = 34 - scrollOffset;
        for (RankPlace place : WorkRankClient.PROJECT.ranking) {
            WorkEntry entry = findEntry(place.entryId);
            if (entry == null) continue;

            int color = place.determined ? 0xFFFFFFFF : 0xFF888888;
            String suffix = place.determined ? "" : " (не определено)";
            ScreenshotPreview preview = previews.get(entry.id);

            graphics.fill(this.width / 2 - 150, y - 2, this.width / 2 + 150, y + 34,
                    place.determined ? 0x40202020 : 0x40303030);
            if (preview != null) {
                preview.draw(graphics, this.width / 2 - 145, y, 56, 32);
            } else {
                graphics.fill(this.width / 2 - 145, y, this.width / 2 - 89, y + 32, 0xFF252525);
            }
            graphics.text(this.font, place.place + ". " + entry.nickname + suffix,
                    this.width / 2 - 78, y + 5, color);
            if (entry.hasLocation) {
                graphics.text(this.font, String.format(Locale.ROOT, "%.1f %.1f %.1f · %s",
                                entry.x, entry.y, entry.z, entry.dimension),
                        this.width / 2 - 78, y + 19, 0xFFAAAAAA);
            }
            y += 38;
        }
        graphics.disableScissor();

        if (WorkRankClient.PROJECT.ranking.size() * 38 > listBottom() - 34) {
            graphics.text(this.font, "Колёсико — прокрутка; нажми на работу — /p v ник", this.width / 2 - 150,
                    this.height - 38, 0xFFAAAAAA);
        }
    }


    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        if (event.button() == 0 && mouseY >= 34 && mouseY < listBottom()
                && mouseX >= this.width / 2 - 150 && mouseX <= this.width / 2 + 150) {
            int row = (int) ((mouseY - 34 + scrollOffset) / 38);
            if (row >= 0 && row < WorkRankClient.PROJECT.ranking.size()) {
                RankPlace place = WorkRankClient.PROJECT.ranking.get(row);
                WorkEntry entry = findEntry(place.entryId);
                if (entry != null && entry.nickname != null && !entry.nickname.isBlank()) {
                    this.minecraft.keyboardHandler.setClipboard("/p v " + entry.nickname.trim());
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    private WorkEntry findEntry(String id) {
        return WorkRankClient.PROJECT.entries.stream()
                .filter(candidate -> candidate.id.equals(id))
                .findFirst().orElse(null);
    }

    @Override
    public void onClose() {
        WorkRankClient.PROJECT.lastScreen = "results";
        WorkRankClient.PROJECT.rankingScrollOffset = scrollOffset;
        WorkRankClient.saveProject();
        super.onClose();
    }

    @Override
    public void removed() {
        previews.values().forEach(preview -> {
            if (preview != null) preview.close();
        });
        previews.clear();
        super.removed();
    }

    @Override public boolean isPauseScreen() { return false; }
}