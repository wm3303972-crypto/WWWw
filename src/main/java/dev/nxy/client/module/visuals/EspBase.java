package dev.nxy.client.module.visuals;

import dev.nxy.client.module.Category;
import dev.nxy.client.module.Mod;
import dev.nxy.client.setting.*;
import dev.nxy.client.util.Cam;
import dev.nxy.client.util.Render;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.Entity;

/** Gemeinsame Basis fuer Entity-ESP (2D-Boxen via eigene Projektion). */
public abstract class EspBase extends Mod {
    protected final ColorSetting color;
    protected final BoolSetting fill = add(new BoolSetting("Fuellung", true));
    protected final NumberSetting range = add(new NumberSetting("Reichweite", 64, 8, 256, 1));

    protected EspBase(String name, String desc, int rgb) {
        super(name, desc, Category.VISUALS);
        color = add(new ColorSetting("Farbe", rgb));
    }

    protected abstract boolean accepts(Entity e);

    protected void label(GuiGraphics g, Entity e, double[] r) {}

    @Override public void onHud(GuiGraphics g, float pt) {
        if (mc.player == null || mc.level == null) return;
        Cam.begin(mc, pt);
        for (Entity e : mc.level.entitiesForRendering()) {
            if (e == mc.player || !accepts(e) || mc.player.distanceTo(e) > range.d()) continue;
            double[] r = Cam.projectBox(Cam.box(e, pt));
            if (r == null) continue;
            int x = (int) r[0], y = (int) r[1], w = Math.max(2, (int) (r[2] - r[0])), h = Math.max(2, (int) (r[3] - r[1]));
            if (fill.get()) Render.rect(g, x, y, w, h, Render.rgba(color.rgb(), 0.18f));
            Render.outline(g, x, y, w, h, color.argb());
            label(g, e, r);
        }
    }
}
