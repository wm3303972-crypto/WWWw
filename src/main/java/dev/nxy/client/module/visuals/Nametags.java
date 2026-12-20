package dev.nxy.client.module.visuals;

import dev.nxy.client.module.Category;
import dev.nxy.client.module.Mod;
import dev.nxy.client.setting.*;
import dev.nxy.client.util.Cam;
import dev.nxy.client.util.Render;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

import java.util.Locale;

public class Nametags extends Mod {
    private final BoolSetting players = add(new BoolSetting("Spieler", true));
    private final BoolSetting mobs = add(new BoolSetting("Mobs", false));
    private final BoolSetting health = add(new BoolSetting("Leben anzeigen", true));
    private final BoolSetting dist = add(new BoolSetting("Distanz anzeigen", false));
    private final ColorSetting color = add(new ColorSetting("Textfarbe", 0xFFFFFF));
    private final NumberSetting range = add(new NumberSetting("Reichweite", 64, 8, 256, 1));

    public Nametags() { super("Nametags", "Eigene Namensschilder", Category.VISUALS); }

    @Override public void onHud(GuiGraphics g, float pt) {
        if (mc.player == null || mc.level == null) return;
        Cam.begin(mc, pt);
        double[] o = new double[2];
        for (Entity e : mc.level.entitiesForRendering()) {
            if (e == mc.player || !(e instanceof LivingEntity le)) continue;
            if (!((players.get() && e instanceof Player) || (mobs.get() && e instanceof Mob))) continue;
            float d = mc.player.distanceTo(e);
            if (d > range.d()) continue;
            var b = Cam.box(e, pt);
            if (!Cam.project((b.minX + b.maxX) / 2, b.maxY + 0.35, (b.minZ + b.maxZ) / 2, o)) continue;
            String s = e.getName().getString();
            if (health.get()) s += String.format(Locale.ROOT, " %.1f HP", le.getHealth());
            if (dist.get()) s += String.format(Locale.ROOT, " [%.0fm]", d);
            int w = Render.width(s) + 8, x = (int) o[0] - w / 2, y = (int) o[1] - 12;
            Render.round(g, x, y, w, 12, 3, Render.rgba(0x000000, 0.6f));
            Render.text(g, s, x + 4, y + 2, color.argb());
        }
    }
}
