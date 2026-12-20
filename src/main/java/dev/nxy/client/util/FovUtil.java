package dev.nxy.client.util;

import net.minecraft.client.Minecraft;

/** Gemeinsamer FOV-Speicher fuer Custom FOV und Zoom (Referenzzaehler). */
public final class FovUtil {
    private static int users;
    private static int saved = 70;

    private FovUtil() {}

    public static void push() {
        var mc = Minecraft.getInstance();
        if (users++ == 0 && mc.options != null) saved = mc.options.fov().get();
    }

    public static void pop() {
        var mc = Minecraft.getInstance();
        if (users > 0 && --users == 0 && mc.options != null) mc.options.fov().set(saved);
    }

    public static void set(int fov) {
        var o = Minecraft.getInstance().options;
        if (o.fov().get() != fov) o.fov().set(fov);
    }
}
