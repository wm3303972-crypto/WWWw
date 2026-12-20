package dev.nxy.client.manager;

import dev.nxy.client.module.HudModule;
import dev.nxy.client.module.Mod;
import dev.nxy.client.module.movement.*;
import dev.nxy.client.module.player.*;
import dev.nxy.client.module.visuals.*;
import dev.nxy.client.module.world.AutoFarmBot;
import dev.nxy.client.util.MoveUtil;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.List;

public final class ModuleManager {
    public static final List<Mod> MODS = new ArrayList<>();
    private static final java.util.Set<String> CHEAT_NAMES = java.util.Set.of(
            "Player ESP", "Mob ESP", "Item ESP", "Chest ESP", "Tracers", "Distance Display", "Fullbright", "AutoFarm Bot");
    /** Ghost-Modus: nach CHEATS WEG sind alle Cheat-Module unsichtbar und ohne Funktion. */
    public static boolean ghost;

    private ModuleManager() {}

    public static void init() {
        // Movement
        MODS.add(new Fly());
        MODS.add(new Speed());
        MODS.add(new HighJump());
        MODS.add(new AirJump());
        MODS.add(new NoClip());
        MODS.add(new Sprint());
        MODS.add(new Step());
        MODS.add(new CustomSpeed());
        // Visuals
        MODS.add(new PlayerEsp());
        MODS.add(new MobEsp());
        MODS.add(new ItemEsp());
        MODS.add(new ChestEsp());
        MODS.add(new Nametags());
        MODS.add(new Tracers());
        MODS.add(new DistanceDisplay());
        MODS.add(new Fullbright());
        MODS.add(new CustomHud());
        MODS.add(new FpsCounter());
        MODS.add(new CpsCounter());
        MODS.add(new Coordinates());
        MODS.add(new Keystrokes());
        MODS.add(new ArmorStatus());
        MODS.add(new PotionHud());
        // Player
        MODS.add(new CustomFov());
        MODS.add(new Zoom());
        MODS.add(new ToggleSprint());
        MODS.add(new InventoryHud());
        MODS.add(new MovementDisplay());
        MODS.add(new PlayerInfo());
        // World automation (singleplayer test worlds only)
        MODS.add(new AutoFarmBot());
        for (Mod m : MODS)
            m.cheat = m.category == dev.nxy.client.module.Category.MOVEMENT || CHEAT_NAMES.contains(m.name);
    }

    /** Ist das Modul aktuell sichtbar/benutzbar? */
    public static boolean visible(Mod m) { return !ghost || !m.cheat; }

    public static void setGhost(boolean v) {
        if (ghost == v) return;
        ghost = v;
        ConfigManager.dirty();
    }

    public static void tick() {
        var mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        for (Mod m : MODS) if (m.enabled()) m.tick();
    }

    public static boolean anyEnabled() {
        for (Mod m : MODS) if (m.enabled()) return true;
        return false;
    }

    public static List<HudModule> hudModules() {
        List<HudModule> l = new ArrayList<>();
        for (Mod m : MODS) if (m instanceof HudModule h) l.add(h);
        return l;
    }

    public static Mod byName(String n) {
        for (Mod m : MODS) if (m.name.equalsIgnoreCase(n)) return m;
        return null;
    }

    /** CHEATS WEG: alles aus, alle temporaeren Aenderungen zurueck. Configs bleiben erhalten. */
    public static void panic() {
        int n = 0;
        for (Mod m : MODS) if (m.enabled()) { m.setEnabled(false, false); n++; }
        MoveUtil.restoreVanilla();
        ghost = true;
        NotificationManager.push("CHEATS WEG: " + n + " Module deaktiviert", 0xF87171);
        ConfigManager.dirty();
    }
}
