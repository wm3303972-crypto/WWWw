package dev.nxy.client.manager;

import dev.nxy.client.NxyMod;
import dev.nxy.client.module.Mod;
import dev.nxy.client.util.Cps;
import dev.nxy.client.util.Input;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/** Zeichnet alle aktiven Modul-Overlays, HUD-Elemente und Benachrichtigungen. */
public final class HUDManager {
    private HUDManager() {}

    public static void render(GuiGraphics g, float pt) {
        var mc = Minecraft.getInstance();
        if (mc.options.hideGui) return;
        Input.HUD.poll();
        Cps.update(Input.HUD, mc.screen == null);
        if (mc.player != null && mc.level != null) {
            for (Mod m : ModuleManager.MODS) {
                if (!m.enabled()) continue;
                try {
                    m.onHud(g, pt);
                } catch (Throwable t) {
                    NxyMod.LOG.error("HUD-Fehler in {}", m.name, t);
                    m.setEnabled(false, false);
                    NotificationManager.push(m.name + ": Render-Fehler, deaktiviert", 0xF87171);
                }
            }
        }
        NotificationManager.render(g);
    }
}
