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

    public ProjectScreen() {
        super(Component.literal("Список работ"));
    }

    @Override
    protected void init() {
        for (int i = 0; i < WorkRankClient.PROJECT.entries.size() && i < 10; i++) {
            WorkEntry entry = WorkRankClient.PROJECT.entries.get(i);
            previews.put(entry.id, ScreenshotPreview.load(entry));
        }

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

        this.addRenderableWidget(Button.builder(Component.literal("Очистить список"), button ->
                this.minecraft.gui.setScreen(new ClearConfirmScreen()))
                .bounds(center - 100, this.height - 72, 200, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Назад"), button ->
                this.minecraft.gui.setScreen(new WorkRankScreen()))
                .bounds(center - 100, this.height - 46, 200, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(this.font, "Создание списка", this.width / 2, 18, 0xFFFFFFFF);
        graphics.text(this.font, "Добавлено работ: " + WorkRankClient.PROJECT.entries.size(),
                this.width / 2 - 100, 116, 0xFFFFFFFF);

        int y = 134;
        for (int i = 0; i < WorkRankClient.PROJECT.entries.size() && i < 10; i++) {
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
        if (WorkRankClient.PROJECT.entries.isEmpty()) {
            graphics.text(this.font, "Список пока пуст.", this.width / 2 - 100, 136, 0xFFAAAAAA);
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
