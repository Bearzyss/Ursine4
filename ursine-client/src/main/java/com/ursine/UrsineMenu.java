package com.ursine;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

import java.util.Random;

public class UrsineMenu extends Screen {
    private static final int FUR = 0xFF4A2E22, FUR_LIGHT = 0xFF7A5036, DARK = 0xFF140C0A;

    public UrsineMenu() { super(Text.literal("Ursine Client")); }

    protected String heading() { return "URSINE"; }

    @Override
    protected void init() {
        int w = 150, x = width / 2 - w / 2, y = height / 4 + 24;
        // vertical spacing leaves room for the subtitle
        addDrawableChild(new UrsineButton(x, y, w, "Singleplayer",
                () -> client.setScreen(new SelectWorldScreen(this))));
        addDrawableChild(new UrsineButton(x, y + 24, w, "Multiplayer",
                () -> client.setScreen(new UrsineServers())));
        addDrawableChild(new UrsineButton(x, y + 48, w, "Options",
                () -> client.setScreen(new OptionsScreen(this, client.options))));
        addDrawableChild(new UrsineButton(x, y + 72, w, "Quit", client::scheduleStop));
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }

    @Override
    public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {
        float t = Util.getMeasuringTimeMs() / 1000f;
        int ground = height - height / 5;
        c.fillGradient(0, 0, width, ground, 0xFF070A18, 0xFF2A1A2E);

        Random r = new Random(7); // fixed seed keeps stars in place
        for (int i = 0; i < 140; i++) {
            int x = r.nextInt(width), y = r.nextInt(ground);
            int a = 120 + (int) (100 * Math.sin(t * (0.5 + r.nextFloat()) + i));
            c.fill(x, y, x + 1, y + 1, a << 24 | 0xFFF4E0);
        }
        c.fillGradient(0, ground, width, height, 0xFF17140F, 0xFF080705);

        // Moon with a soft halo
        int mx = width * 4 / 5, my = height / 6;
        disc(c, mx, my, 24, 0x10FFE8C8);
        disc(c, mx, my, 13, 0xFFF2E6CF);
        disc(c, mx + 5, my - 3, 11, 0xFF100F20);

        // Pine silhouettes along the horizon
        for (int tx = -8, n = 0; tx < width + 16; tx += 17, n++) {
            int tall = 18 + n * 37 % 23;
            for (int k = 0; k < tall; k++) {
                int half = k % 8 + k / 5;
                c.fill(tx - half / 2, ground - tall + k, tx + half / 2 + 1, ground - tall + k + 1, 0xFF100D14);
            }
        }

        // Scene is anchored low and to the sides so buttons stay clear
        int fx = width / 2 + Math.max(105, width / 4), base = ground + height / 12;
        int glow = (int) (3 * Math.sin(t * 3));
        for (int i = 4; i > 0; i--) disc(c, fx, base - 8, i * 11 + glow, 0x12FF6A2A);

        // Logs and flames
        c.fill(fx - 16, base - 4, fx + 16, base, 0xFF3B2416);
        c.fill(fx - 10, base - 7, fx + 10, base - 4, 0xFF52311C);
        flame(c, fx, base - 6, 9, 26, t, 0xFFE8552D);
        flame(c, fx, base - 6, 6, 18, t + 1.3f, 0xFFFF8A2A);
        flame(c, fx, base - 6, 3, 10, t + 2.1f, 0xFFFFD36A);

        // Sitting bear, left of the fire, facing it
        int bx = fx - 52;
        disc(c, bx, base - 16, 16, FUR);            // body
        disc(c, bx + 4, base - 38, 11, FUR);        // head
        disc(c, bx - 4, base - 48, 4, FUR);         // ears
        disc(c, bx + 11, base - 48, 4, FUR);
        disc(c, bx + 11, base - 35, 5, FUR_LIGHT);  // muzzle
        disc(c, bx + 14, base - 37, 2, DARK);       // nose
        disc(c, bx + 8, base - 41, 1, DARK);        // eye
        disc(c, bx + 14, base - 5, 6, FUR_LIGHT);   // foot
        disc(c, bx + 11, base - 20, 5, FUR_LIGHT);  // paw
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        c.getMatrices().push();
        c.getMatrices().translate(width / 2f, height / 4f - 14, 0);
        c.getMatrices().scale(2.5f, 2.5f, 1);
        c.drawCenteredTextWithShadow(textRenderer, heading(), 0, -4, 0xFFE8552D);
        c.getMatrices().pop();
        int y = height / 4;
        c.fill(width / 2 - 24, y + 3, width / 2 + 24, y + 4, 0xFFE8552D);
        c.drawCenteredTextWithShadow(textRenderer, "C L I E N T", width / 2, y + 8, 0xFFB8AEB8);
        c.drawTextWithShadow(textRenderer, "Ursine Client  |  1.21.1", 6, height - 12, 0xFF8A8290);
    }

    private static void disc(DrawContext c, int cx, int cy, int r, int color) {
        for (int dy = -r; dy <= r; dy++) {
            int dx = (int) Math.sqrt(r * r - dy * dy);
            c.fill(cx - dx, cy + dy, cx + dx + 1, cy + dy + 1, color);
        }
    }

    private static void flame(DrawContext c, int x, int base, int w, int h, float t, int color) {
        int tall = h + (int) (3 * Math.sin(t * 9));
        for (int i = 0; i < tall; i++) {
            float p = i / (float) tall;
            int half = Math.round(w * (1 - p));
            int sway = (int) (Math.sin(t * 6 + i * 0.3) * p * 3);
            c.fill(x - half + sway, base - i - 1, x + half + sway + 1, base - i, color);
        }
    }
}
