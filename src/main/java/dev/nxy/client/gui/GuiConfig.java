package dev.nxy.client.gui;

import dev.nxy.client.setting.*;
import dev.nxy.client.util.Render;

import java.util.ArrayList;
import java.util.List;

import static org.lwjgl.glfw.GLFW.*;

/** Globale GUI-/Client-Einstellungen (werden pro Profil gespeichert). */
public final class GuiConfig {
    public static final NumberSetting opacity = new NumberSetting("GUI Transparenz", 0.88, 0.25, 1.0, 0.01);
    public static final NumberSetting scale = new NumberSetting("GUI Groesse", 1.0, 0.7, 1.4, 0.05);
    public static final BoolSetting animations = new BoolSetting("Animationen", true);
    public static final NumberSetting animSpeed = new NumberSetting("Animationsgeschwindigkeit", 1.0, 0.3, 3.0, 0.1);
    public static final ColorSetting accent1 = new ColorSetting("Akzentfarbe 1 (Violett)", 0x8B5CF6);
    public static final ColorSetting accent2 = new ColorSetting("Akzentfarbe 2 (Blau)", 0x3B82F6);
    public static final BoolSetting notifications = new BoolSetting("Benachrichtigungen", true);

    public static final List<Setting<?>> ALL = List.of(opacity, scale, animations, animSpeed, accent1, accent2, notifications);

    public static int guiKey = GLFW_KEY_RIGHT_SHIFT;
    public static int panicKey = GLFW_KEY_END;
    public static final List<String> categories = new ArrayList<>();

    private GuiConfig() {}

    public static int a1() { return accent1.argb(); }
    public static int a2() { return accent2.argb(); }
    public static int accentMix(float t) { return Render.mix(a1(), a2(), t); }

    /** Weicher Annaeherungsschritt (pro Frame) fuer Animationen. */
    public static float step(float cur, float target) {
        if (!animations.get()) return target;
        float n = cur + (target - cur) * Math.min(1f, 0.16f * animSpeed.f());
        return Math.abs(target - n) < 0.004f ? target : n;
    }

    public static void resetAll() {
        for (Setting<?> s : ALL) s.reset();
    }
}
