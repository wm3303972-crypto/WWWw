package dev.nxy.client.manager;

import com.google.gson.*;
import dev.nxy.client.NxyMod;
import dev.nxy.client.gui.GuiConfig;
import dev.nxy.client.module.Mod;
import dev.nxy.client.setting.Setting;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

/** Profile als JSON unter .minecraft/config/nxy-client/profiles. */
public final class ConfigManager {
    private static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("nxy-client");
    private static final Path PROFILES = DIR.resolve("profiles");
    private static final Path EXPORT = DIR.resolve("export");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static String active = "default";
    private static boolean dirty, loading;
    private static long lastSave;
    private static List<Mod> pending;

    private ConfigManager() {}

    public static void init() {
        try {
            Files.createDirectories(PROFILES);
            Files.createDirectories(EXPORT);
            Path a = DIR.resolve("active.txt");
            if (Files.exists(a)) active = Files.readString(a, StandardCharsets.UTF_8).trim();
        } catch (IOException e) {
            NxyMod.LOG.error("Config-Ordner konnte nicht erstellt werden", e);
        }
        if (active.isEmpty()) active = "default";
        if (Files.exists(file(active))) readFile(active, false);
        else save();
    }

    public static void dirty() { if (!loading) dirty = true; }

    public static void tick() {
        if (dirty && System.currentTimeMillis() - lastSave > 3000) save();
    }

    /** Aktiviert nach dem Start gespeicherte Module, sobald eine Welt geladen ist. */
    public static void applyPending() {
        var mc = Minecraft.getInstance();
        if (pending == null || mc.player == null || mc.level == null) return;
        loading = true;
        for (Mod m : pending) m.setEnabled(true, false);
        loading = false;
        pending = null;
    }

    private static Path file(String name) { return PROFILES.resolve(name + ".json"); }

    public static String sanitize(String n) { return n == null ? "" : n.replaceAll("[^A-Za-z0-9_\\- ]", "").trim(); }

    public static List<String> list() {
        List<String> l = new ArrayList<>();
        try (Stream<Path> s = Files.list(PROFILES)) {
            s.forEach(p -> {
                String f = p.getFileName().toString();
                if (f.endsWith(".json")) l.add(f.substring(0, f.length() - 5));
            });
        } catch (IOException ignored) {}
        Collections.sort(l, String.CASE_INSENSITIVE_ORDER);
        return l;
    }

    // ---------- Snapshot ----------
    public static JsonObject snapshot() {
        JsonObject o = new JsonObject();
        JsonObject gui = new JsonObject();
        for (Setting<?> s : GuiConfig.ALL) gui.add(s.name, s.save());
        o.add("gui", gui);
        o.addProperty("guiKey", GuiConfig.guiKey);
        o.addProperty("panicKey", GuiConfig.panicKey);
        o.addProperty("ghost", ModuleManager.ghost);
        JsonArray cats = new JsonArray();
        GuiConfig.categories.forEach(cats::add);
        o.add("categories", cats);
        JsonObject mods = new JsonObject();
        for (Mod m : ModuleManager.MODS) {
            JsonObject mo = new JsonObject();
            mo.addProperty("enabled", m.enabled());
            mo.addProperty("key", m.key);
            mo.addProperty("favorite", m.favorite);
            if (m.custom != null) mo.addProperty("category", m.custom);
            JsonObject so = new JsonObject();
            for (Setting<?> s : m.settings) so.add(s.name, s.save());
            mo.add("settings", so);
            mods.add(m.name, mo);
        }
        o.add("modules", mods);
        return o;
    }

    private static void apply(JsonObject o, boolean immediate) {
        loading = true;
        try {
            for (Mod m : ModuleManager.MODS) m.setEnabled(false, false);
            if (o.has("gui")) {
                JsonObject gui = o.getAsJsonObject("gui");
                for (Setting<?> s : GuiConfig.ALL) loadSetting(s, gui);
            }
            if (o.has("guiKey")) GuiConfig.guiKey = o.get("guiKey").getAsInt();
            if (o.has("panicKey")) GuiConfig.panicKey = o.get("panicKey").getAsInt();
            ModuleManager.ghost = o.has("ghost") && o.get("ghost").getAsBoolean();
            GuiConfig.categories.clear();
            if (o.has("categories")) o.getAsJsonArray("categories").forEach(e -> GuiConfig.categories.add(e.getAsString()));
            List<Mod> toEnable = new ArrayList<>();
            JsonObject mods = o.has("modules") ? o.getAsJsonObject("modules") : new JsonObject();
            for (Mod m : ModuleManager.MODS) {
                m.key = -1; m.favorite = false; m.custom = null;
                if (!mods.has(m.name)) continue;
                JsonObject mo = mods.getAsJsonObject(m.name);
                try {
                    if (mo.has("key")) m.key = mo.get("key").getAsInt();
                    if (mo.has("favorite")) m.favorite = mo.get("favorite").getAsBoolean();
                    if (mo.has("category")) m.custom = mo.get("category").getAsString();
                    if (mo.has("settings")) {
                        JsonObject so = mo.getAsJsonObject("settings");
                        for (Setting<?> s : m.settings) loadSetting(s, so);
                    }
                    if (mo.has("enabled") && mo.get("enabled").getAsBoolean() && ModuleManager.visible(m)) toEnable.add(m);
                } catch (Exception ex) {
                    NxyMod.LOG.warn("Modul {} konnte nicht vollstaendig geladen werden", m.name, ex);
                }
            }
            if (immediate) for (Mod m : toEnable) m.setEnabled(true, false);
            else pending = toEnable;
        } finally {
            loading = false;
        }
    }

    private static void loadSetting(Setting<?> s, JsonObject src) {
        if (!src.has(s.name)) return;
        try { s.load(src.get(s.name)); } catch (Exception ex) { NxyMod.LOG.warn("Setting {} ungueltig", s.name); }
    }

    // ---------- Datei-Operationen ----------
    public static synchronized void save() {
        try {
            Files.createDirectories(PROFILES);
            Files.writeString(file(active), GSON.toJson(snapshot()), StandardCharsets.UTF_8);
            Files.writeString(DIR.resolve("active.txt"), active, StandardCharsets.UTF_8);
            dirty = false;
            lastSave = System.currentTimeMillis();
        } catch (IOException e) {
            NxyMod.LOG.error("Speichern fehlgeschlagen", e);
        }
    }

    private static boolean readFile(String name, boolean immediate) {
        try {
            JsonObject o = JsonParser.parseString(Files.readString(file(name), StandardCharsets.UTF_8)).getAsJsonObject();
            apply(o, immediate);
            return true;
        } catch (Exception e) {
            NxyMod.LOG.error("Profil {} konnte nicht geladen werden", name, e);
            return false;
        }
    }

    public static String load(String name) {
        if (!Files.exists(file(name))) return "Profil nicht gefunden";
        save();
        if (!readFile(name, true)) return "Profil ist beschaedigt";
        active = name;
        save();
        return "Profil '" + name + "' geladen";
    }

    public static String saveAs(String name) {
        name = sanitize(name);
        if (name.isEmpty()) return "Ungueltiger Name";
        active = name;
        save();
        return "Profil '" + name + "' gespeichert";
    }

    public static String create(String name) {
        name = sanitize(name);
        if (name.isEmpty()) return "Bitte einen Namen eingeben";
        if (Files.exists(file(name))) return "Profil existiert bereits";
        save();
        active = name;
        save();
        return "Profil '" + name + "' erstellt";
    }

    public static String rename(String from, String to) {
        to = sanitize(to);
        if (to.isEmpty()) return "Bitte neuen Namen eingeben";
        if (!Files.exists(file(from))) return "Profil nicht gefunden";
        if (Files.exists(file(to))) return "Zielname existiert bereits";
        try {
            if (from.equals(active)) save();
            Files.move(file(from), file(to));
            if (from.equals(active)) { active = to; save(); }
            return "Umbenannt in '" + to + "'";
        } catch (IOException e) {
            return "Umbenennen fehlgeschlagen";
        }
    }

    public static String delete(String name) {
        if (!Files.exists(file(name))) return "Profil nicht gefunden";
        try {
            Files.delete(file(name));
            if (name.equals(active)) {
                List<String> rest = list();
                if (rest.isEmpty()) { active = "default"; save(); }
                else load(rest.get(0));
            }
            return "Profil '" + name + "' geloescht";
        } catch (IOException e) {
            return "Loeschen fehlgeschlagen";
        }
    }

    public static String exportProfile(String name) {
        try {
            if (name.equals(active)) save();
            if (!Files.exists(file(name))) return "Profil nicht gefunden";
            String json = Files.readString(file(name), StandardCharsets.UTF_8);
            Files.createDirectories(EXPORT);
            Files.writeString(EXPORT.resolve(name + ".json"), json, StandardCharsets.UTF_8);
            Minecraft.getInstance().keyboardHandler.setClipboard(json);
            return "Exportiert (Zwischenablage + config/nxy-client/export)";
        } catch (IOException e) {
            return "Export fehlgeschlagen";
        }
    }

    /** Importiert JSON aus der Zwischenablage als neues Profil und laedt es. */
    public static String importClipboard(String name) {
        name = sanitize(name);
        if (name.isEmpty()) name = "import";
        try {
            String json = Minecraft.getInstance().keyboardHandler.getClipboard();
            JsonObject o = JsonParser.parseString(json).getAsJsonObject();
            if (!o.has("modules")) return "Zwischenablage enthaelt keine NXY-Config";
            String base = name; int i = 2;
            while (Files.exists(file(name))) name = base + "-" + i++;
            Files.writeString(file(name), GSON.toJson(o), StandardCharsets.UTF_8);
            return load(name);
        } catch (Exception e) {
            return "Import fehlgeschlagen (ungueltiges JSON)";
        }
    }
}
