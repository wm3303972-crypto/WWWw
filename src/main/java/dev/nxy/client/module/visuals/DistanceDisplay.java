package dev.nxy.client.module.visuals;

import dev.nxy.client.module.Category;
import dev.nxy.client.module.Mod;
import dev.nxy.client.setting.*;
import dev.nxy.client.util.Cam;
import dev.nxy.client.util.Render;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

import java.util.Locale;

public class DistanceDisplay extends Mod {
    private final BoolSetting players = add(new BoolSetting("Spieler", true));
    private final BoolSetting mobs = add(new BoolSetting("Mobs", true));
    private final ColorSetting color = add(new ColorSetting("Textfarbe", 0xE5E7EB));
    private final NumberSetting range = add(new NumberSetting("Reichweite", 96, 8, 256, 1));

    public DistanceDisplay() { super("Distance Display", "Entfernung zu Entities", Category.VISUALS); }

    @Override public void onHud(GuiGraphics g, float pt) {
        if (mc.player == null || mc.level == null) return;
        Cam.begin(mc, pt);
        double[] o = new double[2];
        for (Entity e : mc.level.entitiesForRendering()) {
            if (e == mc.player || !((players.get() && e instanceof Player) || (mobs.get() && e instanceof Mob))) continue;
            float d = mc.player.distanceTo(e);
            if (d > range.d()) continue;
            var b = Cam.box(e, pt);
            if (!Cam.project((b.minX + b.maxX) / 2, b.minY, (b.minZ + b.maxZ) / 2, o)) continue;
            Render.textC(g, String.format(Locale.ROOT, "%.1fm", d), (int) o[0], (int) o[1] + 2, color.argb());
        }
    }
}
