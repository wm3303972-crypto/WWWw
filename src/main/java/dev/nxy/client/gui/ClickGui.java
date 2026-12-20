package dev.nxy.client.gui;

import dev.nxy.client.manager.*;
import dev.nxy.client.module.Category;
import dev.nxy.client.module.Mod;
import dev.nxy.client.module.world.AutoFarmBot;
import dev.nxy.client.setting.*;
import dev.nxy.client.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static org.lwjgl.glfw.GLFW.*;

/** NXY CLIENT ClickGUI (Immediate-Mode: Zeichnen und Klicks in einem Durchlauf). */
public class ClickGui extends Screen {
    private static String tab = "Movement";
    private static Mod selected;

    private final Input in = new Input();
    private float open, scrollMods, scrollSet, scrollProf;
    private String search = "", profName = "", catName = "", selProfile = ConfigManager.active;
    private int focus; // 0 keiner, 1 Suche, 2 Profilname, 3 Kategoriename, 4 Text-Setting
    private TextSetting textSet;
    private Object bindTarget;
    private Setting<?> drag;
    private int dragComp;
    private boolean click, rclick, down;
    private int mx, my, vy1, vy2;
    private float modsH, setH, profH;
    private int midRight;

    public ClickGui() { super(Component.literal("NXY CLIENT")); }

    @Override public boolean isPauseScreen() { return false; }
    @Override public boolean shouldCloseOnEsc() { return bindTarget == null; }

    @Override
    public boolean mouseScrolled(double x, double y, double sx, double sy) {
        float d = (float) (-sy * 22);
        if (tab.equals("Configs") && search.isEmpty()) scrollProf += d;
        else if (x < midRight && !isSettingsTab()) scrollMods += d;
        else scrollSet += d;
        return true;
    }

    private boolean isSettingsTab() { return tab.equals("Einstellungen") && search.isEmpty(); }

    private boolean hit(int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h && my >= vy1 && my < vy2;
    }

    private static void msg(String s) { NotificationManager.push(s, 0x8B5CF6); }

    // ======================= Eingabe =======================

    private String ed(String s, String typed, boolean bs, int max) {
        if (bs && !s.isEmpty()) s = s.substring(0, s.length() - 1);
        if (!typed.isEmpty() && s.length() < max) s += typed;
        return s;
    }

    private void edit() {
        String t = in.typed();
        boolean bs = in.pressed(GLFW_KEY_BACKSPACE);
        switch (focus) {
            case 1 -> search = ed(search, t, bs, 24);
            case 2 -> profName = ed(profName, t, bs, 24);
            case 3 -> catName = ed(catName, t, bs, 16);
            case 4 -> { if (textSet != null) textSet.set(ed(textSet.get(), t, bs, 120)); }
            default -> {}
        }
        if (in.pressed(GLFW_KEY_ENTER) || in.pressed(GLFW_KEY_KP_ENTER)) { focus = 0; textSet = null; }
    }

    private void captureKey() {
        int k = in.firstPressed();
        if (k == -1) return;
        if (k == GLFW_KEY_ESCAPE) { bindTarget = null; return; }
        int key = (k == GLFW_KEY_BACKSPACE || k == GLFW_KEY_DELETE) ? -1 : k;
        String err = KeybindManager.tryBind(bindTarget, key);
        if (err != null) NotificationManager.push("Keybind abgelehnt: " + err, 0xF87171);
        bindTarget = null;
    }

    // ======================= Rendering =======================

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float pt) {
        in.poll();
        mx = mouseX; my = mouseY;
        click = in.mousePressed(0);
        rclick = in.mousePressed(1);
        down = in.mouseDown(0);
        if (!down) drag = null;
        open = GuiConfig.step(open, 1f);
        vy1 = 0; vy2 = height;

        if (bindTarget != null) captureKey();
        else if (focus != 0) edit();
        else if (in.pressed(GuiConfig.guiKey)) { onClose(); return; }
        if (click) { focus = 0; textSet = null; }

        if (!tabs().contains(tab)) { tab = tabs().get(0); selected = null; }
        if (selected != null && !ModuleManager.visible(selected)) selected = null;
        float sc = GuiConfig.scale.f();
        int W = Math.min((int) (560 * sc), width - 8), H = Math.min((int) (340 * sc), height - 8);
        int x0 = (width - W) / 2, y0 = (height - H) / 2 + (int) ((1 - open) * 16);
        float fa = open * GuiConfig.opacity.f();

        Render.round(g, x0, y0, W, H, 8, Render.rgba(0x000000, fa));
        Render.hgrad(g, x0 + 6, y0, W - 12, 2, GuiConfig.a1(), GuiConfig.a2());
        Render.gradText(g, "NXY CLIENT", x0 + 12, y0 + 11, GuiConfig.a1(), GuiConfig.a2());

        // --- Header: Suche + CHEATS WEG ---
        int sx = x0 + W - 12 - 130;
        boolean sh = hit(sx, y0 + 6, 130, 18);
        Render.round(g, sx, y0 + 6, 130, 18, 5, Render.rgba(0x1A1A24, 0.95f * open));
        if (focus == 1) Render.outline(g, sx, y0 + 6, 130, 18, GuiConfig.a1());
        String shown = search.isEmpty() && focus != 1 ? "Suche..." : search + (focus == 1 && blink() ? "_" : "");
        Render.text(g, shown, sx + 6, y0 + 11, search.isEmpty() && focus != 1 ? 0xFF6B7280 : 0xFFFFFFFF);
        if (click && sh) focus = 1;

        if (ModuleManager.anyEnabled()) {
            int pw = 92, px = sx - pw - 8;
            boolean ph = hit(px, y0 + 6, pw, 18);
            float pulse = GuiConfig.animations.get() ? 0.5f + 0.5f * (float) Math.sin(System.currentTimeMillis() / 300.0) : 1f;
            Render.round(g, px, y0 + 6, pw, 18, 5, Render.mix(ph ? 0xFF5555 : 0xC93636, 0xFF6B6B, pulse * 0.4f));
            Render.textC(g, "CHEATS WEG", px + pw / 2, y0 + 11, 0xFFFFFFFF);
            if (click && ph) ModuleManager.panic();
        }

        // --- Layout ---
        int by = y0 + 32, bh = H - 32 - 8;
        int catX = x0 + 8, catW = 104;
        int midX = catX + catW + 8, midW = 176;
        int rightX = midX + midW + 8, rightW = x0 + W - 8 - rightX;
        midRight = midX + midW;

        drawTabs(g, catX, by, catW, bh);

        boolean searching = !search.isEmpty();
        if (!searching && tab.equals("Configs")) drawProfiles(g, midX, by, midW, bh, rightX, rightW);
        else if (!searching && tab.equals("Einstellungen")) drawGlobal(g, midX, by, x0 + W - 8 - midX, bh);
        else {
            drawModuleList(g, midX, by, midW, bh);
            drawModulePanel(g, rightX, by, rightW, bh);
        }

        applyDrag();
    }

    private boolean blink() { return (System.currentTimeMillis() / 500) % 2 == 0; }

    private void applyDrag() {
        if (drag == null || !down) return;
        if (drag instanceof NumberSetting n && n.rw > 0) {
            double t = Math.max(0, Math.min(1, (mx - n.rx) / (double) n.rw));
            double v = n.min + t * (n.max - n.min);
            v = Math.round(v / n.step) * n.step;
            n.set(Math.round(v * 1000) / 1000.0);
        } else if (drag instanceof ColorSetting c && c.rw > 0) {
            float t = (float) Math.max(0, Math.min(1, (mx - c.rx) / (double) c.rw));
            if (dragComp == 0) c.setHsb(t, c.s, c.b);
            else if (dragComp == 1) c.setHsb(c.h, t, c.b);
            else c.setHsb(c.h, c.s, t);
        }
    }

    // ======================= Tabs =======================

    private List<String> tabs() {
        List<String> t = new ArrayList<>();
        for (Category c : Category.values()) {
            boolean any = false;
            for (Mod m : ModuleManager.MODS) if (m.category == c && ModuleManager.visible(m)) any = true;
            if (any) t.add(c.label);
        }
        t.add("Favoriten");
        t.addAll(GuiConfig.categories);
        t.add("Configs");
        t.add("Einstellungen");
        return t;
    }

    private void drawTabs(GuiGraphics g, int x, int y, int w, int h) {
        Render.round(g, x, y, w, h, 6, Render.rgba(0x0E0E14, 0.9f * open));
        int cy = y + 6;
        for (String t : tabs()) {
            boolean sel = t.equals(tab) && search.isEmpty();
            boolean hv = hit(x + 4, cy, w - 8, 20);
            if (sel) {
                Render.round(g, x + 4, cy, w - 8, 20, 5, Render.rgba(GuiConfig.accentMix(0.3f), 0.35f));
                Render.round(g, x + 4, cy + 4, 3, 12, 1, GuiConfig.a1());
            } else if (hv) Render.round(g, x + 4, cy, w - 8, 20, 5, Render.rgba(0xFFFFFF, 0.06f));
            String label = t.length() > 12 ? t.substring(0, 12) : t;
            Render.text(g, label, x + 14, cy + 6, sel ? 0xFFFFFFFF : 0xFFA0A0B4);
            if (click && hv) { tab = t; search = ""; scrollMods = 0; scrollSet = 0; selected = null; }
            cy += 22;
        }
    }

    // ======================= Modulliste =======================

    private List<Mod> visibleMods() {
        List<Mod> l = new ArrayList<>();
        String q = search.toLowerCase(Locale.ROOT);
        for (Mod m : ModuleManager.MODS) {
            if (!ModuleManager.visible(m)) continue;
            boolean ok;
            if (!q.isEmpty()) ok = m.name.toLowerCase(Locale.ROOT).contains(q);
            else if (tab.equals("Favoriten")) ok = m.favorite;
            else if (GuiConfig.categories.contains(tab)) ok = tab.equals(m.custom);
            else ok = m.category.label.equals(tab);
            if (ok) l.add(m);
        }
        return l;
    }

    private void drawModuleList(GuiGraphics g, int x, int y, int w, int h) {
        Render.round(g, x, y, w, h, 6, Render.rgba(0x0E0E14, 0.9f * open));
        List<Mod> list = visibleMods();
        modsH = list.size() * 26 + 8;
        scrollMods = Math.max(0, Math.min(scrollMods, Math.max(0, modsH - h)));
        if (list.isEmpty()) Render.text(g, tab.equals("Favoriten") ? "Keine Favoriten (*)" : "Keine Module", x + 10, y + 12, 0xFF6B7280);

        g.enableScissor(x, y, x + w, y + h);
        int saveV1 = vy1, saveV2 = vy2;
        vy1 = y; vy2 = y + h;
        int ry = y + 4 - (int) scrollMods;
        for (Mod m : list) {
            m.anim = GuiConfig.step(m.anim, m.enabled() ? 1f : 0f);
            boolean hv = hit(x + 2, ry, w - 4, 22);
            Render.round(g, x + 2, ry, w - 4, 22, 5, Render.rgba(hv ? 0x23232F : 0x181822, 0.92f));
            if (m.anim > 0.01f) Render.round(g, x + 2, ry, w - 4, 22, 5, Render.rgba(GuiConfig.accentMix(0.5f), 0.32f * m.anim));
            if (m == selected) Render.outline(g, x + 2, ry, w - 4, 22, GuiConfig.a1());

            // Aktivierungsschalter
            int tx = x + 8, ty = ry + 6;
            Render.round(g, tx, ty, 22, 10, 5, Render.mix(0x3A3A48, GuiConfig.accentMix(0.5f), m.anim));
            Render.round(g, tx + 1 + (int) (12 * m.anim), ty + 1, 8, 8, 4, 0xFFFFFFFF);
            Render.text(g, m.name, x + 36, ry + 7, m.enabled() ? 0xFFFFFFFF : 0xFFB0B0C0);

            // Favorit
            int fx = x + w - 20;
            boolean fh = hit(fx, ry, 18, 22);
            Render.text(g, "*", fx + 6, ry + 7, m.favorite ? 0xFFFBBF24 : (fh ? 0xFF9CA3AF : 0xFF4B5563));
            if (m.key >= 0) Render.text(g, "[" + Keys.name(m.key) + "]", fx - 6 - Render.width("[" + Keys.name(m.key) + "]"), ry + 7, 0xFF7C7C90);

            if (click && hit(tx - 2, ry + 2, 26, 18)) { m.toggle(); selected = m; }
            else if (click && fh) { m.favorite = !m.favorite; ConfigManager.dirty(); }
            else if ((click || rclick) && hv) selected = m;
            ry += 26;
        }
        g.disableScissor();
        vy1 = saveV1; vy2 = saveV2;
    }

    // ======================= Modul-Panel =======================

    private boolean button(GuiGraphics g, int x, int y, int w, int h, String label, int rgb) {
        boolean hv = hit(x, y, w, h);
        Render.round(g, x, y, w, h, 5, Render.mix(rgb, 0xFFFFFF, hv ? 0.15f : 0f));
        Render.textC(g, label, x + w / 2, y + (h - 8) / 2, 0xFFFFFFFF);
        return click && hv;
    }

    private static int selectedBlockCount(AutoFarmBot bot) {
        String value = bot.selectedBlocks.get();
        if (value == null || value.isBlank()) return 0;
        return (int) java.util.Arrays.stream(value.split(",")).filter(v -> !v.isBlank()).count();
    }

    private void drawModulePanel(GuiGraphics g, int x, int y, int w, int h) {
        Render.round(g, x, y, w, h, 6, Render.rgba(0x0E0E14, 0.9f * open));
        if (selected == null) {
            Render.text(g, "Modul auswaehlen", x + 10, y + 12, 0xFF6B7280);
            Render.text(g, "Schalter = an/aus, * = Favorit", x + 10, y + 26, 0xFF4B5563);
            return;
        }
        Mod m = selected;
        Render.text(g, m.name, x + 10, y + 8, 0xFFFFFFFF);
        Render.text(g, m.description, x + 10, y + 20, 0xFF8A8AA0);
        Render.text(g, m.enabled() ? "AKTIV" : "AUS", x + w - 10 - Render.width(m.enabled() ? "AKTIV" : "AUS"), y + 8,
                m.enabled() ? 0xFF4ADE80 : 0xFF6B7280);

        // Keybind / Reset / Kategorie
        int by = y + 34;
        String kl = bindTarget == m ? "Taste druecken..." : "Key: " + Keys.name(m.key);
        if (button(g, x + 8, by, 96, 18, kl, bindTarget == m ? 0xD97706 : 0x2A2A3A)) bindTarget = m;
        if (button(g, x + 108, by, 42, 18, "Reset", 0x2A2A3A)) { m.resetSettings(); msg(m.name + " zurueckgesetzt"); }
        String cl = "Kat: " + (m.custom == null ? "-" : (m.custom.length() > 6 ? m.custom.substring(0, 6) : m.custom));
        if (button(g, x + 154, by, Math.max(40, w - 162), 18, cl, 0x2A2A3A)) {
            List<String> opts = new ArrayList<>();
            opts.add(null);
            opts.addAll(GuiConfig.categories);
            int i = opts.indexOf(m.custom);
            m.custom = opts.get((i + 1) % opts.size());
            ConfigManager.dirty();
        }

        int ly = y + 58;
        if (m instanceof AutoFarmBot bot) {
            if (button(g, x + 8, ly, w - 16, 18, "BLOCK SELECTOR  (" + selectedBlockCount(bot) + ")", 0x49346D)) {
                Minecraft.getInstance().setScreen(new BlockSelectorScreen(this, bot));
            }
            ly += 23;
        }
        int lh = h - (ly - y) - 4;
        g.enableScissor(x, ly, x + w, ly + lh);
        int s1 = vy1, s2 = vy2;
        vy1 = ly; vy2 = ly + lh;
        scrollSet = Math.max(0, Math.min(scrollSet, Math.max(0, setH - lh)));
        int used = drawSettings(g, m.settings, x + 6, ly + 2 - (int) scrollSet, w - 12);
        setH = used + 8;
        g.disableScissor();
        vy1 = s1; vy2 = s2;
    }

    // ======================= Settings =======================

    private static String fmt(NumberSetting n) {
        return n.step >= 1 ? String.valueOf(n.i()) : String.format(Locale.ROOT, "%.2f", n.d());
    }

    private int drawSettings(GuiGraphics g, List<Setting<?>> list, int x, int y, int w) {
        int cy = y;
        int accent = GuiConfig.accentMix(0.5f);
        for (Setting<?> s : list) {
            if (s.hidden) continue;
            if (s instanceof BoolSetting b) {
                boolean hv = hit(x, cy, w, 20);
                Render.text(g, b.name, x + 4, cy + 6, 0xFFD0D0DC);
                int bx = x + w - 26;
                Render.round(g, bx, cy + 4, 22, 12, 6, b.get() ? accent : 0xFF3A3A48);
                Render.round(g, bx + (b.get() ? 12 : 2), cy + 6, 8, 8, 4, 0xFFFFFFFF);
                if (click && hv) b.set(!b.get());
                cy += 20;
            } else if (s instanceof NumberSetting n) {
                Render.text(g, n.name, x + 4, cy + 3, 0xFFD0D0DC);
                String v = fmt(n);
                Render.text(g, v, x + w - 4 - Render.width(v), cy + 3, 0xFF9CA3AF);
                int sx = x + 4, sw = w - 8, sy = cy + 17;
                n.rx = sx; n.rw = sw;
                Render.round(g, sx, sy, sw, 5, 2, 0xFF2A2A36);
                float t = (float) ((n.d() - n.min) / (n.max - n.min));
                int fw = (int) (sw * Math.max(0, Math.min(1, t)));
                if (fw > 0) Render.hgrad(g, sx, sy, fw, 5, GuiConfig.a1(), GuiConfig.a2());
                Render.round(g, sx + fw - 3, sy - 2, 6, 9, 3, 0xFFFFFFFF);
                if (click && hit(sx - 2, sy - 6, sw + 4, 16)) { drag = n; dragComp = 0; }
                cy += 28;
            } else if (s instanceof ModeSetting m) {
                Render.text(g, m.name, x + 4, cy + 6, 0xFFD0D0DC);
                int bx = x + w - 108;
                boolean hv = hit(bx, cy + 2, 104, 16);
                Render.round(g, bx, cy + 2, 104, 16, 4, hv ? 0xFF2C2C3A : 0xFF222230);
                Render.text(g, m.get(), bx + 6, cy + 6, 0xFFFFFFFF);
                Render.text(g, m.open ? "^" : "v", bx + 94, cy + 6, 0xFF9CA3AF);
                if (click && hv) m.open = !m.open;
                int hh = 22;
                if (m.open) {
                    for (int i = 0; i < m.modes.size(); i++) {
                        int oy = cy + 20 + i * 16;
                        boolean oh = hit(bx, oy, 104, 16);
                        Render.round(g, bx, oy, 104, 16, 3, oh ? 0xFF33334A : 0xFF1B1B26);
                        String o = m.modes.get(i);
                        Render.text(g, o, bx + 6, oy + 4, o.equals(m.get()) ? 0xFFFFFFFF : 0xFFA0A0B4);
                        if (click && oh) { m.set(o); m.open = false; }
                    }
                    hh += m.modes.size() * 16;
                }
                cy += hh;
            } else if (s instanceof ColorSetting c) {
                Render.text(g, c.name, x + 4, cy + 3, 0xFFD0D0DC);
                Render.round(g, x + w - 28, cy + 2, 24, 11, 3, c.argb());
                int sx = x + 4, sw = w - 8;
                c.rx = sx; c.rw = sw;
                for (int comp = 0; comp < 3; comp++) {
                    int sy = cy + 17 + comp * 14;
                    int seg = 24;
                    for (int i = 0; i < seg; i++) {
                        float f = i / (float) (seg - 1);
                        int col = comp == 0 ? ColorSetting.hsbToRgb(f, 1, 1)
                                : comp == 1 ? ColorSetting.hsbToRgb(c.h, f, c.b)
                                : ColorSetting.hsbToRgb(c.h, c.s, f);
                        int x1 = sx + sw * i / seg, x2 = sx + sw * (i + 1) / seg;
                        g.fill(x1, sy, x2, sy + 6, 0xFF000000 | col);
                    }
                    float val = comp == 0 ? c.h : comp == 1 ? c.s : c.b;
                    Render.round(g, sx + (int) (sw * val) - 2, sy - 2, 4, 10, 2, 0xFFFFFFFF);
                    if (click && hit(sx - 2, sy - 4, sw + 4, 14)) { drag = c; dragComp = comp; }
                }
                cy += 62;
            } else if (s instanceof TextSetting t) {
                Render.text(g, t.name, x + 4, cy + 3, 0xFFD0D0DC);
                boolean foc = focus == 4 && textSet == t;
                boolean hv = hit(x + 4, cy + 14, w - 8, 16);
                Render.round(g, x + 4, cy + 14, w - 8, 16, 4, 0xFF222230);
                if (foc) Render.outline(g, x + 4, cy + 14, w - 8, 16, GuiConfig.a1());
                String txt = t.get() + (foc && blink() ? "_" : "");
                while (txt.length() > 1 && Render.width(txt) > w - 20) txt = txt.substring(1);
                Render.text(g, txt, x + 9, cy + 18, 0xFFFFFFFF);
                if (click && hv) { focus = 4; textSet = t; }
                cy += 34;
            }
        }
        return cy - y;
    }

    // ======================= Profile =======================

    private void drawProfiles(GuiGraphics g, int x, int y, int w, int h, int rx, int rw) {
        Render.round(g, x, y, w, h, 6, Render.rgba(0x0E0E14, 0.9f * open));
        Render.round(g, rx, y, rw, h, 6, Render.rgba(0x0E0E14, 0.9f * open));
        List<String> ps = ConfigManager.list();
        profH = ps.size() * 24 + 8;
        scrollProf = Math.max(0, Math.min(scrollProf, Math.max(0, profH - h)));
        g.enableScissor(x, y, x + w, y + h);
        int s1 = vy1, s2 = vy2;
        vy1 = y; vy2 = y + h;
        int ry = y + 4 - (int) scrollProf;
        for (String p : ps) {
            boolean sel = p.equals(selProfile), hv = hit(x + 2, ry, w - 4, 20);
            Render.round(g, x + 2, ry, w - 4, 20, 5, sel ? Render.rgba(GuiConfig.accentMix(0.4f), 0.4f) : Render.rgba(hv ? 0x23232F : 0x181822, 0.92f));
            Render.text(g, p + (p.equals(ConfigManager.active) ? " (aktiv)" : ""), x + 8, ry + 6, 0xFFFFFFFF);
            if (click && hv) selProfile = p;
            ry += 24;
        }
        g.disableScissor();
        vy1 = s1; vy2 = s2;

        int cx = rx + 8, cw = rw - 16, cy = y + 8;
        Render.text(g, "Ausgewaehlt: " + selProfile, cx, cy, 0xFFFFFFFF);
        cy += 14;
        Render.text(g, "Name (fuer Neu / Umbenennen / Import):", cx, cy, 0xFF8A8AA0);
        cy += 12;
        boolean fh = hit(cx, cy, cw, 18);
        Render.round(g, cx, cy, cw, 18, 4, 0xFF222230);
        if (focus == 2) Render.outline(g, cx, cy, cw, 18, GuiConfig.a1());
        Render.text(g, profName + (focus == 2 && blink() ? "_" : ""), cx + 6, cy + 5, 0xFFFFFFFF);
        if (click && fh) focus = 2;
        cy += 26;

        int bw = (cw - 4) / 2;
        if (button(g, cx, cy, bw, 18, "Laden", 0x3B5BDB)) msg(ConfigManager.load(selProfile));
        if (button(g, cx + bw + 4, cy, bw, 18, "Speichern", 0x3B5BDB)) { msg(ConfigManager.saveAs(selProfile)); }
        cy += 22;
        if (button(g, cx, cy, bw, 18, "Neu", 0x2F9E6B)) { msg(ConfigManager.create(profName)); selProfile = ConfigManager.active; }
        if (button(g, cx + bw + 4, cy, bw, 18, "Umbenennen", 0x2A2A3A)) {
            String r = ConfigManager.rename(selProfile, profName);
            if (r.startsWith("Umbenannt")) selProfile = ConfigManager.sanitize(profName);
            msg(r);
        }
        cy += 22;
        if (button(g, cx, cy, bw, 18, "Import (Clipboard)", 0x2A2A3A)) { msg(ConfigManager.importClipboard(profName)); selProfile = ConfigManager.active; }
        if (button(g, cx + bw + 4, cy, bw, 18, "Export", 0x2A2A3A)) msg(ConfigManager.exportProfile(selProfile));
        cy += 22;
        if (button(g, cx, cy, cw, 18, "Loeschen", 0xC93636)) { msg(ConfigManager.delete(selProfile)); selProfile = ConfigManager.active; }
        cy += 26;
        Render.text(g, "Aenderungen werden automatisch", cx, cy, 0xFF6B7280);
        Render.text(g, "im aktiven Profil gespeichert.", cx, cy + 10, 0xFF6B7280);
    }

    // ======================= Globale Einstellungen =======================

    private void drawGlobal(GuiGraphics g, int x, int y, int w, int h) {
        Render.round(g, x, y, w, h, 6, Render.rgba(0x0E0E14, 0.9f * open));
        int s1 = vy1, s2 = vy2;
        g.enableScissor(x, y, x + w, y + h);
        vy1 = y; vy2 = y + h;
        scrollSet = Math.max(0, Math.min(scrollSet, Math.max(0, setH - h)));
        int cx = x + 8, cw = w - 16;
        int cy = y + 6 - (int) scrollSet;
        cy += drawSettings(g, GuiConfig.ALL, cx, cy, cw) + 6;

        String gl = bindTarget != null && "gui".equals(bindTarget) ? "Taste druecken..." : "GUI-Taste: " + Keys.name(GuiConfig.guiKey);
        if (button(g, cx, cy, cw / 2 - 2, 18, gl, 0x2A2A3A)) bindTarget = "gui";
        String pl = bindTarget != null && "panic".equals(bindTarget) ? "Taste druecken..." : "CHEATS-WEG-Taste: " + Keys.name(GuiConfig.panicKey);
        if (button(g, cx + cw / 2 + 2, cy, cw / 2 - 2, 18, pl, 0x2A2A3A)) bindTarget = "panic";
        cy += 26;

        if (ModuleManager.ghost) {
            if (button(g, cx, cy, cw, 18, "Ghost-Modus beenden (Cheats wieder anzeigen)", 0x2A2A3A)) {
                ModuleManager.setGhost(false);
                msg("Ghost-Modus beendet");
            }
            cy += 26;
        }
        if (button(g, cx, cy, cw / 2 - 2, 18, "HUD-Editor", 0x3B5BDB)) { Minecraft.getInstance().setScreen(new HudEditor()); }
        if (button(g, cx + cw / 2 + 2, cy, cw / 2 - 2, 18, "Alles zuruecksetzen", 0xC93636)) {
            GuiConfig.resetAll();
            for (Mod m : ModuleManager.MODS) m.resetSettings();
            msg("Alle Einstellungen zurueckgesetzt");
        }
        cy += 28;

        Render.text(g, "Eigene Modul-Kategorie erstellen:", cx, cy, 0xFFD0D0DC);
        cy += 12;
        boolean fh = hit(cx, cy, cw - 68, 18);
        Render.round(g, cx, cy, cw - 68, 18, 4, 0xFF222230);
        if (focus == 3) Render.outline(g, cx, cy, cw - 68, 18, GuiConfig.a1());
        Render.text(g, catName + (focus == 3 && blink() ? "_" : ""), cx + 6, cy + 5, 0xFFFFFFFF);
        if (click && fh) focus = 3;
        if (button(g, cx + cw - 64, cy, 64, 18, "Erstellen", 0x2F9E6B)) {
            String n = ConfigManager.sanitize(catName);
            if (n.isEmpty() || GuiConfig.categories.contains(n)) msg("Name leer oder schon vorhanden");
            else { GuiConfig.categories.add(n); catName = ""; ConfigManager.dirty(); msg("Kategorie '" + n + "' erstellt"); }
        }
        cy += 24;
        String del = null;
        for (String c : GuiConfig.categories) {
            Render.text(g, c, cx + 4, cy + 5, 0xFFB0B0C0);
            if (button(g, cx + cw - 64, cy, 64, 16, "Loeschen", 0x7F2A2A)) del = c;
            cy += 20;
        }
        if (del != null) {
            for (Mod m : ModuleManager.MODS) if (del.equals(m.custom)) m.custom = null;
            GuiConfig.categories.remove(del);
            ConfigManager.dirty();
        }
        Render.text(g, "Zuweisung: Modul waehlen -> Button 'Kat'.", cx, cy + 4, 0xFF6B7280);
        cy += 20;
        setH = cy + (int) scrollSet - y + 8;
        g.disableScissor();
        vy1 = s1; vy2 = s2;
    }
}
