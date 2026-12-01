package com.hudforge.screen;

import com.hudforge.Cfg;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class HudMenuScreen extends Screen {
    private final Screen parent;

    public HudMenuScreen(Screen parent) {
        super(Text.literal("HudForge"));
        this.parent = parent;
    }

    private void add(String label, int x, int y, int w, Runnable r) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> r.run()).dimensions(x, y, w, 20).build());
    }

    @Override
    protected void init() {
        int cx = width / 2;
        int y = Math.max(28, (height - 150) / 2 + 8);
        String[][] items = {
                {"Hotbar", "hotbar"}, {"Inventario", "inventory"},
                {"Barra rápida", "quickbar"}, {"Mira", "crosshair"},
                {"Efectos", "effects"}, {"Vida / hambre", "bars"}};
        for (int i = 0; i < items.length; i++) {
            final String key = items[i][1];
            add(items[i][0], cx - 154 + (i % 2) * 156, y + (i / 2) * 24, 152,
                    () -> client.setScreen(new ElementOptionsScreen(this, key)));
        }
        y += 3 * 24 + 4;
        add("Mover elementos", cx - 154, y, 308, () -> client.setScreen(new EditHudScreen(this)));
        y += 24;
        add("Restablecer todo", cx - 154, y, 152, () -> { Cfg.resetAll(); clearAndInit(); });
        add("Listo", cx + 2, y, 152, this::close);
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        super.render(c, mx, my, delta);
        c.drawCenteredTextWithShadow(textRenderer, title, width / 2, Math.max(10, (height - 150) / 2 - 8), 0xFFFFFF);
    }

    @Override
    public void removed() { Cfg.save(); }

    @Override
    public void close() { client.setScreen(parent); }
}
