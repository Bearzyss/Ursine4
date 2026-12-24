package com.ursine;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.text.Text;

public class UrsineButton extends PressableWidget {
    private final Runnable action;

    public UrsineButton(int x, int y, int w, String label, Runnable action) {
        super(x, y, w, 20, Text.literal(label));
        this.action = action;
    }

    @Override
    public void onPress() { action.run(); }

    @Override
    protected void renderWidget(DrawContext c, int mouseX, int mouseY, float delta) {
        boolean on = isSelected();
        int x = getX(), y = getY(), color = on ? 0xE8332430 : 0xB8141420;
        c.fill(x + 2, y, x + width - 2, y + height, color);
        c.fill(x, y + 2, x + 2, y + height - 2, color);
        c.fill(x + width - 2, y + 2, x + width, y + height - 2, color);
        int pill = on ? 7 : 3;
        c.fill(x + 4, y + 10 - pill, x + 6, y + 10 + pill, 0xFFE8552D);
        c.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer,
                getMessage(), getX() + width / 2, getY() + 6, 0xFFFFFFFF);
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        appendDefaultNarrations(builder);
    }
}
