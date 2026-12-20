package dev.nxy.client.module.visuals;

import dev.nxy.client.module.Category;
import dev.nxy.client.module.HudModule;
import dev.nxy.client.setting.*;
import net.minecraft.client.gui.GuiGraphics;

import java.util.List;
import java.util.Locale;

/** Freier Text mit Platzhaltern: {fps} {x} {y} {z} {ping} {health} {speed}. */
public class CustomHud extends HudModule {
    private final TextSetting text = add(new TextSetting("Text", "NXY | {fps} FPS | {x} {y} {z}"));

    public CustomHud() { super("Custom HUD", "Eigener Text mit Platzhaltern", Category.VISUALS, 6, 6); }

    @Override protected void draw(GuiGraphics g, float pt, int x, int y) {
        var p = mc.player;
        int ping = -1;
        if (mc.getConnection() != null) {
            var info = mc.getConnection().getPlayerInfo(p.getUUID());
            if (info != null) ping = info.getLatency();
        }
        var dm = p.getDeltaMovement();
        String s = text.get()
                .replace("{fps}", String.valueOf(mc.getFps()))
                .replace("{x}", String.valueOf((int) Math.floor(p.getX())))
                .replace("{y}", String.valueOf((int) Math.floor(p.getY())))
                .replace("{z}", String.valueOf((int) Math.floor(p.getZ())))
                .replace("{ping}", ping < 0 ? "-" : String.valueOf(ping))
                .replace("{health}", String.format(Locale.ROOT, "%.1f", p.getHealth()))
                .replace("{speed}", String.format(Locale.ROOT, "%.2f", Math.hypot(dm.x, dm.z) * 20));
        panel(g, x, y, List.of(s));
    }
}
