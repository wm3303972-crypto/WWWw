package dev.nxy.client.module.visuals;

import dev.nxy.client.module.Category;
import dev.nxy.client.module.Mod;
import dev.nxy.client.setting.*;
import dev.nxy.client.util.Cam;
import dev.nxy.client.util.Render;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;

public class Tracers extends Mod {
    private final BoolSetting players = add(new BoolSetting("Spieler", true));
    private final BoolSetting mobs = add(new BoolSetting("Mobs", false));
    private final BoolSetting items = add(new BoolSetting("Items", false));
    private final ModeSetting origin = add(new ModeSetting("Startpunkt", "Unten", "Unten", "Mitte"));
    private final ColorSetting color = add(new ColorSetting("Farbe", 0x3B82F6));
    private final NumberSetting range = add(new NumberSetting("Reichweite", 64, 8, 256, 1));

    public Tracers() { super("Tracers", "Linien zu Entities", Category.VISUALS); }

    @Override public void onHud(GuiGraphics g, float pt) {
        if (mc.player == null || mc.level == null) return;
        Cam.begin(mc, pt);
        double[] o = new double[2];
        double sx = Cam.sw() / 2.0, sy = origin.is("Unten") ? Cam.sh() : Cam.sh() / 2.0;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (e == mc.player) continue;
            boolean ok = (players.get() && e instanceof Player) || (mobs.get() && e instanceof Mob) || (items.get() && e instanceof ItemEntity);
            if (!ok || mc.player.distanceTo(e) > range.d()) continue;
            var b = Cam.box(e, pt);
            if (!Cam.project((b.minX + b.maxX) / 2, (b.minY + b.maxY) / 2, (b.minZ + b.maxZ) / 2, o)) continue;
            Render.line(g, sx, sy, o[0], o[1], color.argb());
        }
    }
}
