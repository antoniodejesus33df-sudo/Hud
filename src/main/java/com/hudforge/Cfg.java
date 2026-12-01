package com.hudforge;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

/** Configuración guardada en config/hudforge.json */
public final class Cfg {
    public static final class Element {
        public boolean enabled = true;
        public int style = 0;
        public float dx = 0f, dy = 0f;      // desplazamiento respecto a la posición vanilla (px de GUI)
        public float scale = 1f;
        public float opacity = 1f;
        public int color = 0x202020;        // RGB principal / fondo
        public int accent = 0xFFFFFF;       // RGB de acento
        public int size = 5, thickness = 1, gap = 2; // mira
        public boolean flagA = true, flagB = false;  // opciones extra según el elemento

        void set(Element o) {
            enabled = o.enabled; style = o.style; dx = o.dx; dy = o.dy; scale = o.scale;
            opacity = o.opacity; color = o.color; accent = o.accent; size = o.size;
            thickness = o.thickness; gap = o.gap; flagA = o.flagA; flagB = o.flagB;
        }
    }

    private static Element el(int style, int color, int accent, boolean a, boolean b) {
        Element e = new Element();
        e.style = style; e.color = color; e.accent = accent; e.flagA = a; e.flagB = b;
        return e;
    }

    public Element hotbar = el(0, 0x202020, 0xFFFFFF, true, false);     // A: mano secundaria, B: números
    public Element inventory = el(0, 0x1B1B1B, 0x55AAFF, true, false);
    public Element quickbar = el(0, 0x262626, 0xFFAA00, true, false);
    public Element crosshair = crosshairDefault();                      // A: contorno, B: dinámica
    public Element effects = el(1, 0x101010, 0xFFFFFF, true, true);     // A: parpadeo, B: tinte dañinos
    public Element bars = el(0, 0, 0, true, false);

    private static Element crosshairDefault() {
        Element e = el(0, 0xFFFFFF, 0xFF5555, true, true);
        return e;
    }

    private static Cfg inst = new Cfg();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static Cfg get() { return inst; }

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("hudforge.json"); }

    public static void load() {
        try {
            Path p = file();
            if (Files.exists(p)) {
                Cfg c = GSON.fromJson(Files.readString(p), Cfg.class);
                if (c != null) { c.fix(); inst = c; }
            }
        } catch (Exception ex) {
            System.err.println("[HudForge] No se pudo leer la config, usando valores por defecto: " + ex);
        }
    }

    public static void save() {
        try {
            Files.writeString(file(), GSON.toJson(inst));
        } catch (Exception ex) {
            System.err.println("[HudForge] No se pudo guardar la config: " + ex);
        }
    }

    private void fix() {
        Cfg d = new Cfg();
        if (hotbar == null) hotbar = d.hotbar;
        if (inventory == null) inventory = d.inventory;
        if (quickbar == null) quickbar = d.quickbar;
        if (crosshair == null) crosshair = d.crosshair;
        if (effects == null) effects = d.effects;
        if (bars == null) bars = d.bars;
        for (Element e : new Element[]{hotbar, inventory, quickbar, crosshair, effects, bars}) {
            e.scale = Math.max(0.3f, Math.min(4f, e.scale));
            e.opacity = Math.max(0.05f, Math.min(1f, e.opacity));
            e.style = Math.max(0, e.style);
            e.size = Math.max(1, Math.min(20, e.size));
            e.thickness = Math.max(1, Math.min(6, e.thickness));
            e.gap = Math.max(0, Math.min(12, e.gap));
        }
    }

    public static Element element(String key) {
        Cfg c = inst;
        switch (key) {
            case "hotbar": return c.hotbar;
            case "inventory": return c.inventory;
            case "quickbar": return c.quickbar;
            case "crosshair": return c.crosshair;
            case "effects": return c.effects;
            default: return c.bars;
        }
    }

    public static void reset(String key) {
        element(key).set(new Cfg().elementOf(key));
    }

    private Element elementOf(String key) {
        switch (key) {
            case "hotbar": return hotbar;
            case "inventory": return inventory;
            case "quickbar": return quickbar;
            case "crosshair": return crosshair;
            case "effects": return effects;
            default: return bars;
        }
    }

    public static void resetAll() {
        inst = new Cfg();
        save();
    }
}
