package com.ursine;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class FeaturesScreen extends Screen {
    public FeaturesScreen() { super(Text.literal("Ursine Features")); }

    private static final int W = 304, H = 209;
    private int px, py, grabX, grabY;
    private int dragging = -2; // -2 nothing, -1 the menu, otherwise a feature

    @Override
    protected void init() {
        px = Math.max(0, Math.min(Features.get("menu.x", width / 2 - W / 2), width - W));
        py = Math.max(0, Math.min(Features.get("menu.y", height / 2 - H / 2), height - H));
    }

    @Override
    public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {
        c.fill(0, 0, width, height, 0x60080705);
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        Features.drawAll(c, true);
        c.getMatrices().push();
        c.getMatrices().translate(0, 0, 300); // keep the menu above HUD items
        c.fill(px, py, px + W, py + H, 0xF0101018);
        c.fill(px, py, px + W, py + 16, 0xFFE8552D);
        c.drawCenteredTextWithShadow(textRenderer, "URSINE  (drag me)", px + W / 2, py + 4, 0xFFFFFFFF);
        for (int i = 0; i < Features.NAMES.length; i++) {
            int x = px + 4 + i % 3 * 100, y = py + 20 + i / 3 * 17;
            boolean on = Features.on(Features.NAMES[i]);
            c.fill(x, y, x + 96, y + 15, on ? 0xFFB8401F : 0xFF24222C);
            c.drawCenteredTextWithShadow(textRenderer, Features.NAMES[i], x + 48, y + 4, 0xFFFFFFFF);
        }
        int n = Features.NAMES.length;
        int sx = px + 4 + n % 3 * 100, sy = py + 20 + n / 3 * 17;
        c.fill(sx, sy, sx + 96, sy + 15, 0xFF3A3040);
        c.drawCenteredTextWithShadow(textRenderer, "Settings...", sx + 48, sy + 4, 0xFFFF8A2A);
        c.getMatrices().pop();
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return false;
        if (mx >= px && mx < px + W && my >= py && my < py + H) {
            if (my < py + 16) {
                grab(-1, mx - px, my - py);
            } else {
                int n = Features.NAMES.length;
                int sx = px + 4 + n % 3 * 100, sy = py + 20 + n / 3 * 17;
                if (mx >= sx && mx < sx + 96 && my >= sy && my < sy + 15) client.setScreen(new SettingsScreen(this));
                for (int i = 0; i < Features.NAMES.length; i++) {
                    int x = px + 4 + i % 3 * 100, y = py + 20 + i / 3 * 17;
                    if (mx >= x && mx < x + 96 && my >= y && my < y + 15) Features.toggle(Features.NAMES[i]);
                }
            }
            return true;
        }
        for (int i = 0; i < Features.NAMES.length; i++) {
            int x = Features.x(i, width), y = Features.y(i, height);
            if (Features.on(Features.NAMES[i]) && mx >= x && mx < x + Features.SIZE[i][0]
                    && my >= y && my < y + Features.SIZE[i][1]) {
                grab(i, mx - x, my - y);
                return true;
            }
        }
        return false;
    }

    private void grab(int what, double dx, double dy) {
        dragging = what;
        grabX = (int) dx;
        grabY = (int) dy;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        int x = (int) mx - grabX, y = (int) my - grabY;
        if (dragging == -1) {
            px = Math.max(0, Math.min(x, width - W));
            py = Math.max(0, Math.min(y, height - H));
            Features.put("menu.x", px);
            Features.put("menu.y", py);
        } else if (dragging >= 0) {
            Features.put(Features.NAMES[dragging] + ".x", x);
            Features.put(Features.NAMES[dragging] + ".y", y);
        }
        return dragging != -2;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = -2;
        Features.save();
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (key == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            close();
            return true;
        }
        return super.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() { return false; }
}
