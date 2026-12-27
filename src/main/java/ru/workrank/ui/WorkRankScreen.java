package ru.workrank.ui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class WorkRankScreen extends Screen {
    public WorkRankScreen() { super(Component.literal("WorkRank")); }

    @Override
    protected void init() {
        int center = this.width / 2;
        this.addRenderableWidget(Button.builder(Component.literal("Открыть список работ"), button ->
                this.minecraft.gui.setScreen(new ProjectScreen()))
                .bounds(center - 100, this.height / 2 - 12, 200, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Закрыть"), button ->
                this.minecraft.gui.setScreen(null))
                .bounds(center - 100, this.height / 2 + 16, 200, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(this.font, "WorkRank", this.width / 2, this.height / 2 - 62, 0xFFFFFFFF);
        graphics.centeredText(this.font, "Ручное ранжирование конкурсных работ", this.width / 2,
                this.height / 2 - 44, 0xFFB8B8B8);
    }

    @Override public boolean isPauseScreen() { return false; }
}
