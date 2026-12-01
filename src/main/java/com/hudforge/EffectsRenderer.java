package com.hudforge;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;

import java.util.Collection;
import java.util.HashMap;

/** HUD de efectos que reemplaza al vanilla, con tiempo restante. */
public final class EffectsRenderer {
    private EffectsRenderer() {}

    public static final String[] STYLES = {"Compacto", "Detallado", "Barra", "Horizontal", "Texto"};
    private static final String[] ROMAN = {"", "", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
    private static final String[] TIMES = new String[7200];
    private static final Identifier MISSING = Identifier.ofVanilla("mob_effect/speed");

    private static final class Info {
        int max, last, amp = -1, labelW;
        String label;
        Identifier icon;
        boolean harmful;
    }

    private static final HashMap<RegistryEntry<StatusEffect>, Info> INFO = new HashMap<>();

    public static int width(Cfg.Element e, int n) {
        n = Math.max(1, n);
        switch (e.style) {
            case 0: return 44;
            case 2: return 104;
            case 3: return 24 * n;
            case 4: return 90;
            default: return 112;
        }
    }

    public static int height(Cfg.Element e, int n) {
        n = Math.max(1, n);
        switch (e.style) {
            case 0: return 20 * n;
            case 2: return 24 * n;
            case 3: return 32;
            case 4: return 11 * n;
            default: return 22 * n;
        }
    }

    private static String time(int s) {
        if (s < TIMES.length) {
            String v = TIMES[s];
            if (v == null) { v = fmt(s); TIMES[s] = v; }
            return v;
        }
        return fmt(s);
    }

    private static String fmt(int s) {
        int h = s / 3600, m = (s / 60) % 60, sec = s % 60;
        if (h > 0) return h + ":" + (m < 10 ? "0" : "") + m + ":" + (sec < 10 ? "0" : "") + sec;
        return m + ":" + (sec < 10 ? "0" : "") + sec;
    }

    private static Info info(StatusEffectInstance inst, TextRenderer tr) {
        RegistryEntry<StatusEffect> key = inst.getEffectType();
        Info in = INFO.get(key);
        if (in == null) {
            in = new Info();
            in.icon = key.getKey().map(k -> k.getValue().withPrefixedPath("mob_effect/")).orElse(MISSING);
            in.harmful = key.value().getCategory() == StatusEffectCategory.HARMFUL;
            INFO.put(key, in);
        }
        int amp = inst.getAmplifier();
        if (amp != in.amp) {
            in.amp = amp;
            String name = key.value().getName().getString();
            in.label = amp > 0 ? name + " " + (amp + 1 < ROMAN.length ? ROMAN[amp + 1] : String.valueOf(amp + 1)) : name;
            in.labelW = tr.getWidth(in.label);
        }
        in.last = inst.getDuration();
        if (in.last > in.max) in.max = in.last;
        return in;
    }

    private static void icon(DrawContext c, Info in, int x, int y) {
        c.drawGuiTexture(RenderLayer::getGuiTextured, in.icon, x, y, 18, 18);
    }

    public static boolean render(DrawContext c) {
        Cfg.Element e = Cfg.get().effects;
        if (!e.enabled) return false;
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity p = mc.player;
        if (p == null) return false;

        Collection<StatusEffectInstance> col = p.getStatusEffects();
        if (col.isEmpty()) {
            if (!INFO.isEmpty()) INFO.clear();
            return true;
        }

        TextRenderer tr = mc.textRenderer;
        float o = e.opacity;
        int bg = Gfx.a(e.color, 0.6f * o);
        boolean blinkOn = ((System.currentTimeMillis() / 250L) & 1L) == 0L;
        int white = Gfx.a(0xFFFFFF, o);

        HudElement.EFFECTS.begin(c, mc);
        int i = 0;
        for (StatusEffectInstance inst : col) {
            Info in = info(inst, tr);
            boolean inf = inst.isInfinite();
            int secs = (in.last + 19) / 20;
            String t = inf ? "**:**" : time(secs);

            int tc = Gfx.a(e.accent, o);
            if (e.flagB && in.harmful) tc = Gfx.a(0xFF5555, o);
            if (e.flagA && !inf && secs <= 10 && blinkOn) tc = Gfx.a(0xFFAA00, o);

            switch (e.style) {
                case 0: {
                    int y = i * 20;
                    Gfx.round(c, 0, y, 44, 20, bg);
                    icon(c, in, 2, y + 1);
                    c.drawText(tr, t, 23, y + 6, tc, true);
                    break;
                }
                case 2: {
                    int y = i * 24;
                    Gfx.round(c, 0, y, 104, 24, bg);
                    icon(c, in, 2, y + 3);
                    c.drawText(tr, t, 24, y + 3, tc, true);
                    c.fill(24, y + 15, 100, y + 19, Gfx.a(0x000000, 0.5f * o));
                    float r = inf ? 1f : Math.min(1f, in.last / (float) Math.max(1, in.max));
                    c.fill(24, y + 15, 24 + (int) (76 * r), y + 19, Gfx.a(e.accent, o));
                    break;
                }
                case 3: {
                    int x = i * 24;
                    Gfx.round(c, x, 0, 24, 32, bg);
                    icon(c, in, x + 3, 2);
                    c.drawCenteredTextWithShadow(tr, t, x + 12, 22, tc);
                    break;
                }
                case 4: {
                    int y = i * 11;
                    c.drawText(tr, in.label, 0, y + 1, white, true);
                    c.drawText(tr, t, in.labelW + 4, y + 1, tc, true);
                    break;
                }
                default: { // 1 Detallado
                    int y = i * 22;
                    Gfx.round(c, 0, y, 112, 22, bg);
                    icon(c, in, 2, y + 2);
                    c.drawText(tr, in.label, 24, y + 2, white, true);
                    c.drawText(tr, t, 24, y + 12, tc, true);
                    break;
                }
            }
            i++;
        }
        HudElement.EFFECTS.end(c);
        return true;
    }
}
