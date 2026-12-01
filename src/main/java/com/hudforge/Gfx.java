package com.hudforge;

import net.minecraft.client.gui.DrawContext;

/** Primitivas de dibujo baratas (solo rectángulos, sin texturas ni asignaciones). */
public final class Gfx {
    private Gfx() {}

    public static int a(int rgb, float alpha) {
        int al = (int) (Math.max(0f, Math.min(1f, alpha)) * 255f);
        return (al << 24) | (rgb & 0xFFFFFF);
    }

    public static void rect(DrawContext c, int x, int y, int w, int h, int col) {
        c.fill(x, y, x + w, y + h, col);
    }

    public static void frame(DrawContext c, int x, int y, int w, int h, int col) {
        c.fill(x, y, x + w, y + 1, col);
        c.fill(x, y + h - 1, x + w, y + h, col);
        c.fill(x, y + 1, x + 1, y + h - 1, col);
        c.fill(x + w - 1, y + 1, x + w, y + h - 1, col);
    }

    /** Rectángulo con esquinas recortadas (aspecto redondeado). */
    public static void round(DrawContext c, int x, int y, int w, int h, int col) {
        c.fill(x + 1, y, x + w - 1, y + h, col);
        c.fill(x, y + 1, x + 1, y + h - 1, col);
        c.fill(x + w - 1, y + 1, x + w, y + h - 1, col);
    }

    public static void roundFrame(DrawContext c, int x, int y, int w, int h, int col) {
        c.fill(x + 1, y, x + w - 1, y + 1, col);
        c.fill(x + 1, y + h - 1, x + w - 1, y + h, col);
        c.fill(x, y + 1, x + 1, y + h - 1, col);
        c.fill(x + w - 1, y + 1, x + w, y + h - 1, col);
    }

    public static void glow(DrawContext c, int x, int y, int w, int h, int rgb, float alpha) {
        for (int k = 3; k >= 1; k--) {
            frame(c, x - k, y - k, w + 2 * k, h + 2 * k, a(rgb, alpha * 0.12f * (4 - k)));
        }
        frame(c, x, y, w, h, a(rgb, alpha));
    }
}
