package com.winter.blizzard.client;

import com.winter.blizzard.BlizzardConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;

/** Settings screen opened from Mod Menu: one toggle button + Done. */
public class BlizzardConfigScreen extends Screen {
    private final Screen parent;

    public BlizzardConfigScreen(Screen parent) {
        super(Text.translatable("screen.winterblizzard.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int centerY = this.height / 2;

        this.addDrawableChild(ButtonWidget.builder(toggleLabel(), button -> {
            BlizzardConfig.setEnabled(!BlizzardConfig.isEnabled());
            button.setMessage(toggleLabel());
        }).dimensions(centerX - 100, centerY - 10, 200, 20).build());

        this.addDrawableChild(ButtonWidget.builder(ScreenTexts.DONE, button -> this.close())
                .dimensions(centerX - 100, this.height - 40, 200, 20).build());
    }

    private static Text toggleLabel() {
        return Text.translatable(BlizzardConfig.isEnabled()
                ? "screen.winterblizzard.toggle.on"
                : "screen.winterblizzard.toggle.off");
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 20, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.translatable("screen.winterblizzard.hint"),
                this.width / 2, this.height / 2 - 30, 0xFFAAAAAA);
    }

    @Override
    public void close() {
        if (this.client != null) {
            this.client.setScreen(this.parent);
        }
    }
}
