package dev.nxy.client.module.visuals;

import dev.nxy.client.gui.GuiConfig;
import dev.nxy.client.module.Category;
import dev.nxy.client.module.HudModule;
import dev.nxy.client.setting.*;
import dev.nxy.client.util.Cps;
import dev.nxy.client.util.Render;
import net.minecraft.client.gui.GuiGraphics;

public class Keystrokes extends HudModule {
    private final BoolSetting mouse = add(new BoolSetting("Maustasten + CPS", true));
    private final BoolSetting space = add(new BoolSetting("Leertaste", true));

    public Keystrokes() { super("Keystrokes", "Tastenanzeige", Category.VISUALS, 6, 200); }

    private void key(GuiGraphics g, int x, int y, int kw, int kh, String label, boolean on) {
        Render.round(g, x, y, kw, kh, 3, on ? Render.rgba(GuiConfig.accentMix(0.3f), 0.85f) : Render.rgba(0x000000, bgAlpha.f()));
        Render.textC(g, label, x + kw / 2, y + (kh - 8) / 2, on ? 0xFFFFFFFF : textColor.argb());
    }

    @Override protected void draw(GuiGraphics g, float pt, int x, int y) {
        var o = mc.options;
        int s = 20, gap = 2;
        key(g, x + s + gap, y, s, s, "W", o.keyUp.isDown());
        key(g, x, y + s + gap, s, s, "A", o.keyLeft.isDown());
        key(g, x + s + gap, y + s + gap, s, s, "S", o.keyDown.isDown());
        key(g, x + 2 * (s + gap), y + s + gap, s, s, "D", o.keyRight.isDown());
        int cy = y + 2 * (s + gap);
        w = 3 * s + 2 * gap;
        h = 2 * s + gap;
        if (mouse.get()) {
            int mw = (w - gap) / 2;
            key(g, x, cy, mw, s, "LMB " + Cps.left(), o.keyAttack.isDown());
            key(g, x + mw + gap, cy, mw, s, "RMB " + Cps.right(), o.keyUse.isDown());
            cy += s + gap;
            h = cy - y - gap;
        }
        if (space.get()) {
            key(g, x, cy, w, 10, "-", o.keyJump.isDown());
            h = cy + 10 - y;
        }
    }
}
