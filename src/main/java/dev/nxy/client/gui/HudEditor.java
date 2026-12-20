package dev.nxy.client.gui;

import dev.nxy.client.manager.ModuleManager;
import dev.nxy.client.module.HudModule;
import dev.nxy.client.util.Input;
import dev.nxy.client.util.Render;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** HUD-Editor: aktive HUD-Elemente per Maus verschieben. */
public class HudEditor extends Screen {
    private final Input in = new Input();
    private HudModule dragM;
    private int ox, oy;

    public HudEditor() { super(Component.literal("NXY HUD-Editor")); }

    @Override public boolean isPauseScreen() { return false; }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        in.poll();
        for (int x = 0; x < width; x += 20) g.fill(x, 0, x + 1, height, 0x14FFFFFF);
        for (int y = 0; y < height; y += 20) g.fill(0, y, width, y + 1, 0x14FFFFFF);

        boolean any = false;
        HudModule hit = null;
        for (HudModule m : ModuleManager.hudModules()) {
            if (!m.enabled()) continue;
            any = true;
            int bw = Math.max(m.w, 50), bh = Math.max(m.h, 14);
            boolean over = mx >= m.x() && mx < m.x() + bw && my >= m.y() && my < m.y() + bh;
            if (over) hit = m;
            Render.outline(g, m.x() - 1, m.y() - 1, bw + 2, bh + 2, over || m == dragM ? GuiConfig.a1() : GuiConfig.a2());
            Render.text(g, m.name, m.x(), m.y() - 11, 0xFFB0B0C0);
        }

        if (in.mousePressed(0)) {
            if (mx >= width / 2 - 40 && mx < width / 2 + 40 && my >= 6 && my < 26) {
                Minecraft.getInstance().setScreen(new ClickGui());
                return;
            }
            if (hit != null) { dragM = hit; ox = mx - hit.x(); oy = my - hit.y(); }
        }
        if (!in.mouseDown(0)) dragM = null;
        if (dragM != null) {
            int nx = Math.max(0, Math.min(width - Math.max(dragM.w, 10), mx - ox));
            int ny = Math.max(0, Math.min(height - Math.max(dragM.h, 10), my - oy));
            if (in.down(org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT_CONTROL)) { nx = nx / 5 * 5; ny = ny / 5 * 5; }
            dragM.setPos(nx, ny);
        }

        Render.round(g, width / 2 - 40, 6, 80, 20, 5, Render.rgba(GuiConfig.accentMix(0.4f), 0.9f));
        Render.textC(g, "Fertig", width / 2, 12, 0xFFFFFFFF);
        Render.textC(g, any ? "Elemente ziehen (Strg = Raster). ESC schliesst." : "Kein HUD-Modul aktiv - aktiviere erst eins in der ClickGUI.",
                width / 2, 32, 0xFFB0B0C0);
    }
}
