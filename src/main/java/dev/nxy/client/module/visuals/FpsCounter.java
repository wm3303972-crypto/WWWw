package dev.nxy.client.module.visuals;

import dev.nxy.client.module.Category;
import dev.nxy.client.module.HudModule;
import dev.nxy.client.setting.*;
import dev.nxy.client.util.Render;
import net.minecraft.client.gui.GuiGraphics;

import java.util.List;

public class FpsCounter extends HudModule {
    private final BoolSetting colored = add(new BoolSetting("Farbe nach FPS", false));

    public FpsCounter() { super("FPS Counter", "FPS-Anzeige", Category.VISUALS, 6, 30); }

    @Override protected void draw(GuiGraphics g, float pt, int x, int y) {
        int fps = mc.getFps();
        int old = textColor.rgb();
        if (colored.get()) textColor.set(fps >= 120 ? 0x4ADE80 : fps >= 60 ? 0xFBBF24 : 0xF87171);
        panel(g, x, y, List.of("FPS: " + fps));
        if (colored.get()) textColor.set(old);
    }
}
