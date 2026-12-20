package dev.nxy.client.module;

import dev.nxy.client.setting.*;
import dev.nxy.client.util.Render;
import net.minecraft.client.gui.GuiGraphics;

import java.util.List;

/** Basis fuer verschiebbare HUD-Elemente (Position wird im HUD-Editor gesetzt). */
public abstract class HudModule extends Mod {
    protected final NumberSetting posX, posY;
    protected final BoolSetting background = add(new BoolSetting("Hintergrund", true));
    protected final NumberSetting bgAlpha = add(new NumberSetting("Hintergrund-Deckkraft", 0.55, 0.0, 1.0, 0.05));
    protected final ColorSetting textColor = add(new ColorSetting("Textfarbe", 0xFFFFFF));
    /** Zuletzt gezeichnete Groesse (fuer den HUD-Editor). */
    public int w, h;

    protected HudModule(String name, String desc, Category cat, int x, int y) {
        super(name, desc, cat);
        posX = add(new NumberSetting("X", x, 0, 4000, 1));
        posY = add(new NumberSetting("Y", y, 0, 4000, 1));
        posX.hide();
        posY.hide();
    }

    public int x() { return posX.i(); }
    public int y() { return posY.i(); }
    public void setPos(int x, int y) { posX.set((double) x); posY.set((double) y); }

    protected abstract void draw(GuiGraphics g, float pt, int x, int y);

    @Override
    public final void onHud(GuiGraphics g, float pt) {
        draw(g, pt, x(), y());
    }

    /** Zeichnet ein Textpanel und merkt sich die Groesse. */
    protected void panel(GuiGraphics g, int x, int y, List<String> lines) {
        int pad = 4, tw = 0;
        for (String l : lines) tw = Math.max(tw, Render.width(l));
        w = tw + pad * 2;
        h = lines.size() * 10 + pad * 2 - 1;
        if (background.get()) Render.round(g, x, y, w, h, 4, Render.rgba(0x000000, bgAlpha.f()));
        for (int i = 0; i < lines.size(); i++)
            Render.text(g, lines.get(i), x + pad, y + pad + i * 10, textColor.argb());
    }
}
