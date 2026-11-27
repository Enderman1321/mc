package com.myvisuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/** Rysowanie efektow na HUD. Wszystkie kolory to ARGB. */
public final class Effects {
    private static final long HIT_MS = 250;
    private static long lastHit = 0;

    private Effects() {}

    public static void onHit() {
        lastHit = System.currentTimeMillis();
    }

    public static void render(DrawContext ctx, MinecraftClient mc) {
        Config cfg = Config.get();
        int w = ctx.getScaledWindowWidth();
        int h = ctx.getScaledWindowHeight();

        if (cfg.vignette) {
            drawVignette(ctx, w, h, 0x000000, 0.45f * cfg.intensity);
        }
        if (cfg.hurtFlash && mc.player.hurtTime > 0) {
            float t = mc.player.hurtTime / (float) Math.max(1, mc.player.maxHurtTime);
            drawVignette(ctx, w, h, 0xCC1111, Math.min(1f, 0.9f * t * cfg.intensity + 0.1f * t));
        }
        if (cfg.hitMarker) {
            long age = System.currentTimeMillis() - lastHit;
            if (age >= 0 && age < HIT_MS) {
                float t = 1f - age / (float) HIT_MS;
                drawHitMarker(ctx, w / 2, h / 2, t);
            }
        }
    }

    /** Cztery gradienty od krawedzi ekranu do srodka. */
    private static void drawVignette(DrawContext ctx, int w, int h, int rgb, float alpha) {
        int edge = argb(rgb, alpha);
        int clear = argb(rgb, 0f);
        int bw = Math.max(24, w / 6);
        int bh = Math.max(24, h / 6);
        ctx.fillGradient(0, 0, w, bh, edge, clear);              // gora
        ctx.fillGradient(0, h - bh, w, h, clear, edge);          // dol
        // lewa i prawa: gradient poziomy zrobiony ze skokow, bo fillGradient jest pionowy
        int steps = 10;
        for (int i = 0; i < steps; i++) {
            float k = 1f - i / (float) steps;
            int c = argb(rgb, alpha * k * k);
            int x0 = i * bw / steps;
            int x1 = (i + 1) * bw / steps;
            ctx.fill(x0, bh, x1, h - bh, c);                     // lewa
            ctx.fill(w - x1, bh, w - x0, h - bh, c);             // prawa
        }
    }

    /** Krzyzyk z czterech ukosnych ramion zlozonych z malych kwadratow. */
    private static void drawHitMarker(DrawContext ctx, int cx, int cy, float t) {
        int color = argb(0xFFFFFF, Math.max(0.15f, t));
        int gap = 3;
        int len = 5;
        for (int i = 0; i < len; i++) {
            int o = gap + i;
            ctx.fill(cx - o - 1, cy - o - 1, cx - o, cy - o, color);
            ctx.fill(cx + o, cy - o - 1, cx + o + 1, cy - o, color);
            ctx.fill(cx - o - 1, cy + o, cx - o, cy + o + 1, color);
            ctx.fill(cx + o, cy + o, cx + o + 1, cy + o + 1, color);
        }
    }

    private static int argb(int rgb, float alpha) {
        int a = Math.max(0, Math.min(255, Math.round(alpha * 255f)));
        return (a << 24) | (rgb & 0xFFFFFF);
    }
}
