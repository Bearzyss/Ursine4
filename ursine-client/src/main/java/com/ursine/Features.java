package com.ursine;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.Util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.Properties;

public final class Features {
    public static final String[] NAMES = {"CPS", "FPS", "Ping", "Coordinates", "Direction",
            "Speed", "Clock", "Armor", "Potions", "Keystrokes",
            "Reach", "Combo", "Target HUD", "Totem Pops",
            "Toggle Sprint", "Zoom", "Fullbright", "Crosshair", "Hit Particles", "Trails",
            "No Rain", "Time", "No Hurt Tilt",
            "Hit Color", "Block Overlay", "Attack Indicator", "Damage Numbers",
            "Slow Swing", "Clear Water", "Cape", "Item Physics"};
    public static final int[][] SIZE = new int[NAMES.length][2];
    private static final Properties SETTINGS = new Properties();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("ursine.properties");
    private static final ArrayDeque<Long> LEFT = new ArrayDeque<>(), RIGHT = new ArrayDeque<>();

    static {
        if (Files.exists(FILE)) {
            try (var in = Files.newInputStream(FILE)) { SETTINGS.load(in); }
            catch (IOException ignored) { }
        }
    }

    public static boolean on(String name) { return Boolean.parseBoolean(SETTINGS.getProperty(name)); }

    public static void toggle(String name) {
        SETTINGS.setProperty(name, String.valueOf(!on(name)));
        save();
    }

    public static void save() {
        try (var out = Files.newOutputStream(FILE)) { SETTINGS.store(out, "Ursine Client"); }
        catch (IOException ignored) { }
    }

    public static int get(String key, int fallback) {
        try { return Integer.parseInt(SETTINGS.getProperty(key)); }
        catch (NumberFormatException e) { return fallback; }
    }

    public static void put(String key, int value) { SETTINGS.setProperty(key, String.valueOf(value)); }

    public static void click(int button) {
        if (button == 0) LEFT.add(Util.getMeasuringTimeMs());
        if (button == 1) RIGHT.add(Util.getMeasuringTimeMs());
    }

    private static int cps(ArrayDeque<Long> clicks) {
        long cutoff = Util.getMeasuringTimeMs() - 1000;
        while (!clicks.isEmpty() && clicks.peek() < cutoff) clicks.poll();
        return clicks.size();
    }

    public static int x(int i, int screenWidth) {
        int def = i >= 7 && i < 10 ? screenWidth - 80 : 4;
        return Math.max(0, Math.min(get(NAMES[i] + ".x", def), screenWidth - SIZE[i][0]));
    }

    public static int y(int i, int screenHeight) {
        int def = i < 7 ? 4 + i * 16 : i < 10 ? new int[]{4, 100, 170}[i - 7] : 4 + (i - 3) * 16;
        return Math.max(0, Math.min(get(NAMES[i] + ".y", def), screenHeight - SIZE[i][1]));
    }

    public static void renderHud(DrawContext c) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.currentScreen instanceof FeaturesScreen) return;
        if (mc.player == null || mc.options.hudHidden || mc.getDebugHud().shouldShowDebugHud()) return;
        drawAll(c, false);
        Extras.combatHud(c);
    }

    public static void drawAll(DrawContext c, boolean editing) {
        for (int i = 0; i < NAMES.length; i++) {
            if (on(NAMES[i])) draw(c, i, x(i, c.getScaledWindowWidth()), y(i, c.getScaledWindowHeight()), editing);
        }
    }

    private static void draw(DrawContext c, int i, int x, int y, boolean editing) {
        MinecraftClient mc = MinecraftClient.getInstance();
        var p = mc.player;
        switch (NAMES[i]) {
            case "CPS" -> text(c, i, x, y, "CPS: " + cps(LEFT) + " | " + cps(RIGHT));
            case "FPS" -> text(c, i, x, y, "FPS: " + mc.getCurrentFps());
            case "Ping" -> {
                var entry = mc.getNetworkHandler().getPlayerListEntry(p.getUuid());
                text(c, i, x, y, "Ping: " + (entry == null ? 0 : entry.getLatency()) + " ms");
            }
            case "Coordinates" -> text(c, i, x, y, "XYZ: " + p.getBlockPos().toShortString());
            case "Direction" -> text(c, i, x, y, "Facing: " + p.getHorizontalFacing().asString());
            case "Speed" -> text(c, i, x, y, String.format("Speed: %.1f b/s",
                    Math.hypot(p.getX() - p.prevX, p.getZ() - p.prevZ) * 20));
            case "Clock" -> text(c, i, x, y, LocalTime.now().format(DateTimeFormatter.ofPattern("h:mm a")));
            case "Armor" -> {
                int row = 0;
                ItemStack[] worn = {p.getInventory().armor.get(3), p.getInventory().armor.get(2),
                        p.getInventory().armor.get(1), p.getInventory().armor.get(0), p.getMainHandStack()};
                for (ItemStack s : worn) {
                    if (s.isEmpty()) continue;
                    int top = y + row++ * 18;
                    box(c, x, top, 76, 17);
                    c.drawItem(s, x + 2, top);
                    if (s.isDamageable()) {
                        int left = s.getMaxDamage() - s.getDamage();
                        int color = left * 4 < s.getMaxDamage() ? 0xFFFF4040 : 0xFFFFFFFF;
                        c.drawTextWithShadow(mc.textRenderer, left + "/" + s.getMaxDamage(), x + 22, top + 5, color);
                    }
                }
                if (row == 0 && editing) text(c, i, x, y, "Armor");
                else size(i, 76, row * 18);
            }
            case "Potions" -> {
                int row = 0, w = 60;
                for (var e : p.getStatusEffects()) {
                    int sec = e.getDuration() / 20;
                    String s = e.getEffectType().value().getName().getString() + " " + (e.getAmplifier() + 1)
                            + (e.isInfinite() ? "" : String.format("  %d:%02d", sec / 60, sec % 60));
                    text(c, i, x, y + row++ * 15, s);
                    w = Math.max(w, SIZE[i][0]);
                }
                if (row == 0 && editing) text(c, i, x, y, "Potions");
                else size(i, w, row * 15);
            }
            case "Keystrokes" -> {
                var o = mc.options;
                key(c, "W", o.forwardKey, x + 22, y, 20);
                key(c, "A", o.leftKey, x, y + 22, 20);
                key(c, "S", o.backKey, x + 22, y + 22, 20);
                key(c, "D", o.rightKey, x + 44, y + 22, 20);
                key(c, "LMB", o.attackKey, x, y + 44, 31);
                key(c, "RMB", o.useKey, x + 33, y + 44, 31);
                key(c, "___", o.jumpKey, x, y + 66, 64);
                size(i, 64, 86);
            }
            case "Reach" -> text(c, i, x, y, "Reach: " + (mc.crosshairTarget instanceof EntityHitResult hit
                    ? String.format("%.2f", p.getEyePos().distanceTo(hit.getPos())) : "-"));
            case "Combo" -> text(c, i, x, y, "Combo: " + Extras.combo());
            case "Target HUD" -> {
                LivingEntity t = Extras.target();
                if (t != null) text(c, i, x, y, String.format("%s  HP %.1f/%.0f  Armor %d",
                        t.getName().getString(), t.getHealth(), t.getMaxHealth(), t.getArmor()));
                else if (editing) text(c, i, x, y, "Target HUD");
                else size(i, 0, 0);
            }
            case "Totem Pops" -> text(c, i, x, y, "Totem pops: " + Extras.totems());
            default -> { }
        }
    }

    private static void key(DrawContext c, String label, KeyBinding bind, int x, int y, int w) {
        c.fill(x, y, x + w, y + 20, bind.isPressed() ? 0xE0E8552D : 0xA0101018);
        c.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, label, x + w / 2, y + 6, 0xFFFFFFFF);
    }

    private static void size(int i, int w, int h) { SIZE[i][0] = w; SIZE[i][1] = h; }

    public static void box(DrawContext c, int x, int y, int w, int h) {
        c.fill(x, y, x + w, y + h, 0xA0101018);
        c.fill(x, y, x + 1, y + h, 0xFFE8552D);
    }

    private static void text(DrawContext c, int i, int x, int y, String text) {
        var font = MinecraftClient.getInstance().textRenderer;
        int w = font.getWidth(text) + 8;
        box(c, x, y, w, 13);
        c.drawTextWithShadow(font, text, x + 5, y + 3, 0xFFFFFFFF);
        size(i, w, 13);
    }
}
