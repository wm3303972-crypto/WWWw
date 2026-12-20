package dev.nxy.client.module.player;

import dev.nxy.client.module.Category;
import dev.nxy.client.module.HudModule;
import dev.nxy.client.setting.*;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PlayerInfo extends HudModule {
    private final BoolSetting health = add(new BoolSetting("Leben", true));
    private final BoolSetting food = add(new BoolSetting("Hunger", true));
    private final BoolSetting ping = add(new BoolSetting("Ping", true));
    private final BoolSetting dir = add(new BoolSetting("Blickrichtung", true));

    public PlayerInfo() { super("Player Info", "Einstellbare Spielerinformationen", Category.PLAYER, 6, 150); }

    @Override protected void draw(GuiGraphics g, float pt, int x, int y) {
        var p = mc.player;
        List<String> l = new ArrayList<>();
        if (health.get()) l.add(String.format(Locale.ROOT, "Leben: %.1f / %.1f", p.getHealth(), p.getMaxHealth()));
        if (food.get()) l.add("Hunger: " + p.getFoodData().getFoodLevel() + " / 20");
        if (ping.get()) {
            int ms = -1;
            if (mc.getConnection() != null) {
                var info = mc.getConnection().getPlayerInfo(p.getUUID());
                if (info != null) ms = info.getLatency();
            }
            l.add("Ping: " + (ms < 0 ? "-" : ms + " ms"));
        }
        if (dir.get()) l.add("Richtung: " + p.getDirection().getSerializedName());
        if (l.isEmpty()) l.add("-");
        panel(g, x, y, l);
    }
}
