package dev.nxy.client.module;

import dev.nxy.client.NxyMod;
import dev.nxy.client.manager.ConfigManager;
import dev.nxy.client.manager.NotificationManager;
import dev.nxy.client.setting.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

public abstract class Mod {
    public final String name, description;
    public final Category category;
    public final List<Setting<?>> settings = new ArrayList<>();
    protected final Minecraft mc = Minecraft.getInstance();

    private boolean enabled;
    public int key = -1;
    public boolean favorite;
    /** Cheat-Modul: wird im Ghost-Modus komplett ausgeblendet. */
    public boolean cheat;
    /** Eigene Kategorie (null = keine). */
    public String custom;
    /** Animationswert 0..1 fuer die GUI. */
    public float anim;

    protected Mod(String name, String description, Category category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    protected <S extends Setting<?>> S add(S s) { settings.add(s); return s; }

    public boolean enabled() { return enabled; }
    public void toggle() { setEnabled(!enabled, true); }

    public void setEnabled(boolean v, boolean notify) {
        if (v == enabled) return;
        enabled = v;
        try {
            if (v) onEnable(); else onDisable();
        } catch (Throwable t) {
            NxyMod.LOG.error("Fehler in {} beim (De-)Aktivieren", name, t);
        }
        if (notify) NotificationManager.push(name + (v ? " aktiviert" : " deaktiviert"), v ? 0x4ADE80 : 0x9CA3AF);
        ConfigManager.dirty();
    }

    public final void tick() {
        try {
            onTick();
        } catch (Throwable t) {
            NxyMod.LOG.error("Fehler in Modul {}", name, t);
            setEnabled(false, false);
            NotificationManager.push(name + ": Fehler, Modul deaktiviert", 0xF87171);
        }
    }

    protected void onEnable() {}
    protected void onDisable() {}
    protected void onTick() {}
    public void onHud(GuiGraphics g, float pt) {}

    public void resetSettings() { for (Setting<?> s : settings) s.reset(); }
}
