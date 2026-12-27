package ru.workrank.ui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import ru.workrank.WorkRankClient;
import ru.workrank.model.WorkEntry;

import java.nio.file.Path;

public final class AddEntryScreen extends Screen {
    private EditBox nickname;
    private final String statusMessage;

    public AddEntryScreen() {
        this("");
    }

    private AddEntryScreen(String statusMessage) {
        super(Component.literal("Добавить работу"));
        this.statusMessage = statusMessage;
    }

    @Override
    protected void init() {
        int center = this.width / 2;
        nickname = new EditBox(this.font, center - 120, this.height / 2 - 30, 240, 20,
                Component.literal("Ник игрока"));
        nickname.setMaxLength(32);
        this.addRenderableWidget(nickname);

        this.addRenderableWidget(Button.builder(Component.literal("Сделать фото и добавить"), button -> {
            String name = nickname.getValue().trim();
            if (name.isEmpty()) return;
            if (this.minecraft.player == null || this.minecraft.level == null) return;

            WorkEntry entry = new WorkEntry(name, "");
            entry.x = this.minecraft.player.position().x;
            entry.y = this.minecraft.player.position().y;
            entry.z = this.minecraft.player.position().z;
            entry.yaw = this.minecraft.player.getYRot();
            entry.pitch = this.minecraft.player.getXRot();
            entry.dimension = this.minecraft.level.dimension().identifier().toString();
            entry.hasLocation = true;

            Path imagePath = WorkRankClient.STORE.screenshotsDirectory().resolve(entry.id + ".png");
            boolean accepted = ScreenshotCapture.request(imagePath, failure -> {
                if (failure != null) {
                    WorkRankClient.LOGGER.error("Could not save work screenshot", failure);
                    this.minecraft.gui.setScreen(new AddEntryScreen(
                            "Не удалось сохранить снимок экрана. Проверьте журнал игры."));
                    return;
                }

                entry.screenshot = "screenshots/" + entry.id + ".png";
                WorkRankClient.PROJECT.entries.add(entry);
                WorkRankClient.saveProject();
                this.minecraft.gui.setScreen(new ProjectScreen());
            });

            if (accepted) {
                this.minecraft.gui.setScreen(null);
            } else {
                this.minecraft.gui.setScreen(new AddEntryScreen("Съёмка уже выполняется. Подождите."));
            }
        }).bounds(center - 110, this.height / 2 + 4, 220, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Отмена"), button ->
                this.minecraft.gui.setScreen(new ProjectScreen()))
                .bounds(center - 100, this.height / 2 + 32, 200, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(this.font, "Новая работа", this.width / 2, this.height / 2 - 70, 0xFFFFFFFF);
        graphics.centeredText(this.font, "После нажатия окно WorkRank скроется на время снимка.",
                this.width / 2, this.height / 2 + 64, 0xFFAAAAAA);
        if (!statusMessage.isEmpty()) {
            graphics.centeredText(this.font, statusMessage, this.width / 2, this.height / 2 + 82, 0xFFFF7777);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
