package dev.nxy.client.module.visuals;

import dev.nxy.client.module.Category;
import dev.nxy.client.module.HudModule;
import dev.nxy.client.setting.*;
import dev.nxy.client.util.Cps;
import net.minecraft.client.gui.GuiGraphics;

import java.util.List;

public class CpsCounter extends HudModule {
    private final BoolSetting right = add(new BoolSetting("Rechtsklick anzeigen", true));

    public CpsCounter() { super("CPS Counter", "Klicks pro Sekunde", Category.VISUALS, 6, 50); }

    @Override protected void draw(GuiGraphics g, float pt, int x, int y) {
        panel(g, x, y, List.of("CPS: " + Cps.left() + (right.get() ? " | " + Cps.right() : "")));
    }
}
