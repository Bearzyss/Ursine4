package com.ursine;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.Util;
import net.minecraft.util.Identifier;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import com.ursine.mixin.OverlayAccessor;
import org.lwjgl.glfw.GLFW;

public final class Extras {
    public static final int[] COLORS = {0xFFFFFFFF, 0xFFE8552D, 0xFF40FF70, 0xFF40D0FF};
    private static LivingEntity target;
    private static long lastHit;
    private static int combo, totems;
    private static boolean sprinting;

    public static int combo() { return Util.getMeasuringTimeMs() - lastHit < 3000 ? combo : 0; }
    public static int totems() { return totems; }
    public static void totem() { totems++; }

    public static LivingEntity target() {
        return target != null && target.isAlive() && Util.getMeasuringTimeMs() - lastHit < 5000 ? target : null;
    }

    public static void attack(Entity entity) {
        if (!(entity instanceof LivingEntity living)) return;
        combo = combo() + 1;
        lastHit = Util.getMeasuringTimeMs();
        target = living;
        if (Features.on("Hit Particles")) {
            MinecraftClient.getInstance().particleManager.addEmitter(entity, ParticleTypes.FLAME);
        }
    }

    public static boolean zooming() {
        MinecraftClient mc = MinecraftClient.getInstance();
        return Features.on("Zoom") && mc.currentScreen == null
                && InputUtil.isKeyPressed(mc.getWindow().getHandle(), GLFW.GLFW_KEY_C);
    }

    public static void tick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) {
            totems = 0;
            return;
        }
        if (Features.on("Toggle Sprint")) {
            mc.options.sprintKey.setPressed(true);
            sprinting = true;
        } else if (sprinting) {
            mc.options.sprintKey.setPressed(false);
            sprinting = false;
        }
        if (mc.player.hurtTime > 0) combo = 0;
        tint(mc);
        trackDamage();
        if (Features.on("No Rain")) mc.world.setRainGradient(0);
        if (Features.on("Time")) mc.world.setTimeOfDay(new int[]{6000, 12500, 18000}[Features.get("time", 0)]);
        if (Features.on("Trails") && !mc.isPaused()) {
            for (Entity e : mc.world.getEntities()) {
                if (e instanceof PersistentProjectileEntity && e.getVelocity().lengthSquared() > 0.05) {
                    mc.world.addParticle(ParticleTypes.FLAME, e.getX(), e.getY(), e.getZ(), 0, 0, 0);
                }
            }
        }
    }

    private static int applied = 0xB20000FF; // vanilla red, stored as ABGR
    private static float lastHealth;
    private static LivingEntity tracked;
    private static float damage;
    private static long damageAt;

    private static void tint(MinecraftClient mc) {
        int wanted = Features.on("Hit Color")
                ? new int[]{0xB2FFFFFF, 0xB22D55E8, 0xB270FF40, 0xB2FFD040}[Features.get("tint", 1)]
                : 0xB20000FF;
        if (wanted == applied) return;
        var texture = ((OverlayAccessor) mc.gameRenderer.getOverlayTexture()).ursine$texture();
        for (int y = 0; y < 8; y++) {
            for (int x = 0; x < 16; x++) texture.getImage().setColor(x, y, wanted);
        }
        texture.upload();
        applied = wanted;
    }

    private static void trackDamage() {
        LivingEntity t = target();
        if (t == null) {
            tracked = null;
            return;
        }
        if (t == tracked && t.getHealth() < lastHealth) {
            damage = lastHealth - t.getHealth();
            damageAt = Util.getMeasuringTimeMs();
        }
        tracked = t;
        lastHealth = t.getHealth();
    }

    public static void combatHud(DrawContext c) {
        MinecraftClient mc = MinecraftClient.getInstance();
        int x = c.getScaledWindowWidth() / 2, y = c.getScaledWindowHeight() / 2;
        float charge = mc.player.getAttackCooldownProgress(0);
        if (Features.on("Attack Indicator") && charge < 1) {
            c.fill(x - 16, y + 11, x + 16, y + 14, 0xA0101018);
            c.fill(x - 16, y + 11, x - 16 + (int) (32 * charge), y + 14, 0xFFE8552D);
        }
        long age = Util.getMeasuringTimeMs() - damageAt;
        if (Features.on("Damage Numbers") && age < 900) {
            c.drawTextWithShadow(mc.textRenderer, String.format("-%.1f", damage),
                    x + 14, y - 10 - (int) (age / 60), 0xFFFF8A2A);
        }
    }

    private static Identifier cape;

    /** A cape painted in code: orange with a dark bear head. */
    public static Identifier cape() {
        if (cape != null) return cape;
        NativeImage image = new NativeImage(64, 32, true);
        image.fillRect(0, 0, 22, 17, 0xFF2D55E8);  // ABGR orange-red
        image.fillRect(3, 6, 6, 5, 0xFF0A0C14);    // head
        image.fillRect(2, 4, 2, 2, 0xFF0A0C14);    // ears
        image.fillRect(8, 4, 2, 2, 0xFF0A0C14);
        image.fillRect(5, 9, 2, 2, 0xFF36507A);    // muzzle
        cape = Identifier.of("ursineclient", "cape");
        MinecraftClient.getInstance().getTextureManager().registerTexture(cape, new NativeImageBackedTexture(image));
        return cape;
    }

    public static void crosshair(DrawContext c) {
        int x = c.getScaledWindowWidth() / 2, y = c.getScaledWindowHeight() / 2;
        int shape = Features.get("shape", 0), s = 3 + Features.get("size", 1) * 2;
        int color = COLORS[Features.get("color", 1)];
        if (Features.get("outline", 0) == 1) {
            if (shape == 0) {
                c.fill(x - s - 1, y - 1, x + s + 2, y + 2, 0xFF000000);
                c.fill(x - 1, y - s - 1, x + 2, y + s + 2, 0xFF000000);
            } else if (shape == 1) {
                c.fill(x - 2, y - 2, x + 3, y + 3, 0xFF000000);
            } else {
                c.drawBorder(x - s - 1, y - s - 1, s * 2 + 3, s * 2 + 3, 0xFF000000);
            }
        }
        if (shape == 0) {
            c.fill(x - s, y, x + s + 1, y + 1, color);
            c.fill(x, y - s, x + 1, y + s + 1, color);
        } else if (shape == 1) {
            c.fill(x - 1, y - 1, x + 2, y + 2, color);
        } else {
            c.drawBorder(x - s, y - s, s * 2 + 1, s * 2 + 1, color);
        }
    }
}
