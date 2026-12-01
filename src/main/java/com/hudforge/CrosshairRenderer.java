package com.hudforge;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class CrosshairRenderer {
    private CrosshairRenderer() {}

    public static final String[] STYLES = {"Cruz", "Punto", "Círculo", "Cuadrado", "T", "Diamante", "Cruz+Punto", "Esquinas"};

    // Caché de formas (círculo/diamante) para no recalcular por frame
    private static int cKind = -1, cR = -1, cN = 0;
    private static int[] cx = new int[1], cy = new int[1];

    private static void shape(int kind, int r) {
        if (kind == cKind && r == cR) return;
        cKind = kind; cR = r;
        int side = 2 * r + 1;
        if (cx.length < side * side) { cx = new int[side * side]; cy = new int[side * side]; }
        int n = 0;
        for (int dx = -r; dx <= r; dx++) {
            for (int dy = -r; dy <= r; dy++) {
                boolean on;
                if (kind == 0) on = Math.abs(Math.sqrt(dx * dx + dy * dy) - r) < 0.5;
                else on = Math.abs(dx) + Math.abs(dy) == r;
                if (on) { cx[n] = dx; cy[n] = dy; n++; }
            }
        }
        cN = n;
    }

    private static void r(DrawContext c, int pass, int x, int y, int w, int h, int col) {
        if (pass == 0) c.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xAA000000);
        else c.fill(x, y, x + w, y + h, col);
    }

    public static boolean render(DrawContext c) {
        Cfg.Element e = Cfg.get().crosshair;
        if (!e.enabled) return false;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return false;
        if (!mc.options.getPerspective().isFirstPerson()) return true;

        float prog = e.flagB ? mc.player.getAttackCooldownProgress(0f) : 1f;
        boolean cd = prog < 1f;
        int col = Gfx.a(cd ? e.accent : e.color, e.opacity);
        int s = e.size, t = e.thickness;
        int g = e.gap + (cd ? Math.round((1f - prog) * 3f) : 0);
        int hx = t / 2;

        HudElement.CROSSHAIR.begin(c, mc);
        int m = (HudElement.CROSSHAIR.w(mc)) / 2; // centro local
        for (int pass = e.flagA ? 0 : 1; pass < 2; pass++) {
            switch (e.style) {
                case 1: { int d = t + 1; r(c, pass, m - d / 2, m - d / 2, d, d, col); break; }
                case 2: {
                    int rad = Math.max(2, s / 2 + g);
                    shape(0, rad);
                    for (int i = 0; i < cN; i++) r(c, pass, m + cx[i], m + cy[i], 1, 1, col);
                    break;
                }
                case 3: {
                    int half = s / 2 + g + 1;
                    r(c, pass, m - half, m - half, 2 * half + 1, t, col);
                    r(c, pass, m - half, m + half - t + 1, 2 * half + 1, t, col);
                    r(c, pass, m - half, m - half + t, t, 2 * half + 1 - 2 * t, col);
                    r(c, pass, m + half - t + 1, m - half + t, t, 2 * half + 1 - 2 * t, col);
                    break;
                }
                case 4:
                    r(c, pass, m - hx - g - s, m - hx, s, t, col);
                    r(c, pass, m - hx + t + g, m - hx, s, t, col);
                    r(c, pass, m - hx, m - hx + t + g, t, s, col);
                    break;
                case 5: {
                    int rad = Math.max(2, s / 2 + g + 1);
                    shape(1, rad);
                    for (int i = 0; i < cN; i++) r(c, pass, m + cx[i], m + cy[i], 1, 1, col);
                    break;
                }
                case 7: {
                    int half = s / 2 + g + 2, a = Math.max(2, s / 2 + 1);
                    r(c, pass, m - half, m - half, a, t, col); r(c, pass, m - half, m - half, t, a, col);
                    r(c, pass, m + half - a + 1, m - half, a, t, col); r(c, pass, m + half - t + 1, m - half, t, a, col);
                    r(c, pass, m - half, m + half - t + 1, a, t, col); r(c, pass, m - half, m + half - a + 1, t, a, col);
                    r(c, pass, m + half - a + 1, m + half - t + 1, a, t, col); r(c, pass, m + half - t + 1, m + half - a + 1, t, a, col);
                    break;
                }
                default: // 0 Cruz y 6 Cruz+Punto
                    r(c, pass, m - hx - g - s, m - hx, s, t, col);
                    r(c, pass, m - hx + t + g, m - hx, s, t, col);
                    r(c, pass, m - hx, m - hx - g - s, t, s, col);
                    r(c, pass, m - hx, m - hx + t + g, t, s, col);
                    if (e.style == 6) r(c, pass, m - hx, m - hx, t, t, col);
                    break;
            }
        }
        HudElement.CROSSHAIR.end(c);
        return true;
    }
}
