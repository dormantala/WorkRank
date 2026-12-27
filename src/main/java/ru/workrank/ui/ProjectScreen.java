package ru.workrank.ui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import ru.workrank.WorkRankClient;
import ru.workrank.model.WorkEntry;

import java.util.HashMap;
import java.util.Map;

public final class ProjectScreen extends Screen {
    private EditBox projectName;
    private final Map<String, ScreenshotPreview> previews = new HashMap<>();
    private int scrollOffset;

    public ProjectScreen() {
        super(Component.literal("Список работ"));
    }

    @Override
    protected void init() {
        WorkRankClient.PROJECT.lastScreen = "project";
        WorkRankClient.saveProject();
        for (WorkEntry entry : WorkRankClient.PROJECT.entries) {
            previews.put(entry.id, ScreenshotPreview.load(entry));
        }
        clampScroll();

        int center = this.width / 2;
        projectName = new EditBox(this.font, center - 120, 42, 240, 20,
                Component.literal("Название списка"));
        projectName.setMaxLength(48);
        projectName.setValue(WorkRankClient.PROJECT.name == null ? "Новый список" : WorkRankClient.PROJECT.name);
        this.addRenderableWidget(projectName);

        this.addRenderableWidget(Button.builder(Component.literal("Добавить работу"), button -> {
            WorkRankClient.PROJECT.name = projectName.getValue().trim();
            WorkRankClient.saveProject();
            this.minecraft.gui.setScreen(new AddEntryScreen());
        }).bounds(center - 100, 78, 200, 20).build());

        if (WorkRankClient.PROJECT.entries.size() >= 2) {
            this.addRenderableWidget(Button.builder(Component.literal("Приступить к оцениванию"), button -> {
                WorkRankClient.PROJECT.name = projectName.getValue().trim();
                WorkRankClient.saveProject();
                this.minecraft.gui.setScreen(new RankingScreen());
            }).bounds(center - 100, 106, 200, 20).build());
        }

        this.addRenderableableClearAndBack(center);
    }

    private void addRenderableableClearAndBack(int center) {
        this.addRenderableWidget(Button.builder(Component.literal("Очистить список"), button ->
                this.minecraft.gui.setScreen(new ClearConfirmScreen()))
                .bounds(center - 100, this.height - 72, 200, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Назад"), button ->
                this.minecraft.gui.setScreen(new WorkRankScreen()))
                .bounds(center - 100, this.height - 46, 200, 20).build());
    }

    private int listBottom() {
        return this.height - 84;
    }

    private void clampScroll() {
        int visibleHeight = Math.max(0, listBottom() - 134);
        int contentHeight = WorkRankClient.PROJECT.entries.size() * 14;
        scrollOffset = Math.max(0, Math.min(scrollOffset, Math.max(0, contentHeight - visibleHeight)));
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (mouseY < 134 || mouseY > listBottom()) return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
        int previous = scrollOffset;
        scrollOffset -= (int) Math.round(verticalAmount * 28);
        clampScroll();
        return previous != scrollOffset || super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(this.font, "Создание списка", this.width / 2, 18, 0xFFFFFFFF);
        graphics.text(this.font, "Добавлено работ: " + WorkRankClient.PROJECT.entries.size(),
                this.width / 2 - 100, 116, 0xFFFFFFFF);

        int top = 134;
        int bottom = listBottom();
        graphics.enableScissor(0, top, this.width, bottom);
        int y = top - scrollOffset;
        for (int i = 0; i < WorkRankClient.PROJECT.entries.size(); i++) {
            WorkEntry entry = WorkRankClient.PROJECT.entries.get(i);
            ScreenshotPreview preview = previews.get(entry.id);
            if (preview != null) {
                preview.draw(graphics, this.width / 2 - 100, y - 2, 24, 14);
            } else {
                graphics.fill(this.width / 2 - 100, y - 2, this.width / 2 - 76, y + 12, 0xFF252525);
            }
            graphics.text(this.font, (i + 1) + ". " + entry.nickname,
                    this.width / 2 - 68, y, 0xFFE0E0E0);
            y += 14;
        }
        graphics.disableScissor();

        if (WorkRankClient.PROJECT.entries.isEmpty()) {
            graphics.text(this.font, "Список пока пуст.", this.width / 2 - 100, 136, 0xFFAAAAAA);
        } else if (WorkRankClient.PROJECT.entries.size() * 14 > bottom - top) {
            graphics.text(this.font, "Прокрутка: колёсико мыши", this.width / 2 - 100,
                    this.height - 84, 0xFFAAAAAA);
        }
    }

    @Override
    public void removed() {
        previews.values().forEach(preview -> {
            if (preview != null) preview.close();
        });
        previews.clear();
        super.removed();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}