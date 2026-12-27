package ru.workrank.ui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import ru.workrank.WorkRankClient;

public final class ClearConfirmScreen extends Screen {
    public ClearConfirmScreen() {
        super(Component.literal("Подтверждение очистки"));
    }

    @Override
    protected void init() {
        int center = this.width / 2;
        this.addRenderableWidget(Button.builder(Component.literal("Да, очистить"), button -> {
            WorkRankClient.PROJECT.clear();
            WorkRankClient.PROJECT.name = "Новый список";
            WorkRankClient.saveProject();
            this.minecraft.gui.setScreen(new ProjectScreen());
        }).bounds(center - 105, this.height / 2 + 8, 100, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Отмена"), button ->
                this.minecraft.gui.setScreen(new ProjectScreen()))
                .bounds(center + 5, this.height / 2 + 8, 100, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(this.font, "Очистить список работ?", this.width / 2,
                this.height / 2 - 28, 0xFFFFFFFF);
        graphics.centeredText(this.font, "Все работы и результаты оценивания будут удалены.",
                this.width / 2, this.height / 2 - 10, 0xFFFFAAAA);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
