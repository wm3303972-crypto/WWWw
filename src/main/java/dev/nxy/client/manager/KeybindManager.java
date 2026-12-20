package dev.nxy.client.manager;

import dev.nxy.client.gui.ClickGui;
import dev.nxy.client.gui.GuiConfig;
import dev.nxy.client.module.Mod;
import dev.nxy.client.util.Input;
import net.minecraft.client.Minecraft;

import static org.lwjgl.glfw.GLFW.*;

/** Verwaltet Modul-Keybinds, GUI-Taste und Panic-Taste. */
public final class KeybindManager {
    private KeybindManager() {}

    public static void tick() {
        var mc = Minecraft.getInstance();
        Input.TICK.poll();
        if (mc.player == null || mc.screen != null) return;
        if (Input.TICK.pressed(GuiConfig.guiKey)) { mc.setScreen(new ClickGui()); return; }
        if (Input.TICK.pressed(GuiConfig.panicKey)) {
            if (ModuleManager.ghost) {
                ModuleManager.setGhost(false);
                NotificationManager.push("Ghost-Modus beendet", 0x8B5CF6);
            } else ModuleManager.panic();
            return;
        }
        for (Mod m : ModuleManager.MODS)
            if (m.key >= 0 && ModuleManager.visible(m) && Input.TICK.pressed(m.key)) m.toggle();
    }

    /**
     * Versucht eine Taste zuzuweisen. Ziel ist ein Mod oder "gui"/"panic".
     * @return null bei Erfolg, sonst Fehlertext (z.B. Name des Konflikts).
     */
    public static String tryBind(Object target, int key) {
        if (key == GLFW_KEY_ESCAPE) return "ESC ist reserviert";
        if (key >= 0) {
            if (!"gui".equals(target) && key == GuiConfig.guiKey) return "Taste ist die GUI-Taste";
            if (!"panic".equals(target) && key == GuiConfig.panicKey) return "Taste ist die CHEATS-WEG-Taste";
            for (Mod m : ModuleManager.MODS)
                if (m != target && m.key == key) return "Taste ist schon bei " + m.name + " belegt";
        }
        if (target instanceof Mod m) m.key = key;
        else if ("gui".equals(target)) GuiConfig.guiKey = key < 0 ? GLFW_KEY_RIGHT_SHIFT : key;
        else if ("panic".equals(target)) GuiConfig.panicKey = key < 0 ? GLFW_KEY_END : key;
        ConfigManager.dirty();
        return null;
    }
}
