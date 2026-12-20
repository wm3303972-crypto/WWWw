package dev.nxy.client.module.visuals;

import dev.nxy.client.module.Category;
import dev.nxy.client.module.HudModule;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.ArrayList;
import java.util.List;

public class PotionHud extends HudModule {
    public PotionHud() { super("Potion Effects", "Aktive Effekte mit Restzeit", Category.VISUALS, 6, 360); }

    @Override protected void draw(GuiGraphics g, float pt, int x, int y) {
        List<String> l = new ArrayList<>();
        for (MobEffectInstance e : mc.player.getActiveEffects()) {
            String n = e.getEffect().value().getDisplayName().getString() + " " + (e.getAmplifier() + 1);
            if (e.isInfiniteDuration()) n += " (inf)";
            else {
                int s = e.getDuration() / 20;
                n += String.format(" %d:%02d", s / 60, s % 60);
            }
            l.add(n);
        }
        if (l.isEmpty()) { w = 0; h = 0; return; }
        panel(g, x, y, l);
    }
}
