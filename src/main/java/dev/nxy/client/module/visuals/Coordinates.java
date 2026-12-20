package dev.nxy.client.module.visuals;

import dev.nxy.client.module.Category;
import dev.nxy.client.module.HudModule;
import dev.nxy.client.setting.*;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Coordinates extends HudModule {
    private final NumberSetting decimals = add(new NumberSetting("Nachkommastellen", 0, 0, 3, 1));
    private final BoolSetting direction = add(new BoolSetting("Blickrichtung", true));

    public Coordinates() { super("Koordinaten", "Koordinatenanzeige", Category.VISUALS, 6, 70); }

    @Override protected void draw(GuiGraphics g, float pt, int x, int y) {
        var p = mc.player;
        String f = "%." + decimals.i() + "f";
        List<String> l = new ArrayList<>();
        l.add("XYZ: " + String.format(Locale.ROOT, f + " " + f + " " + f, p.getX(), p.getY(), p.getZ()));
        if (direction.get()) l.add("Richtung: " + p.getDirection().getSerializedName());
        panel(g, x, y, l);
    }
}
