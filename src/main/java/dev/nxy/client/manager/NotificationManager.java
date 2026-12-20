package dev.nxy.client.manager;

import dev.nxy.client.gui.GuiConfig;
import dev.nxy.client.util.Render;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

/** Animierte Benachrichtigungen (rechts oben). */
public final class NotificationManager {
    private record Note(String text, int rgb, long time) {}

    private static final List<Note> NOTES = new ArrayList<>();
    private static final float LIFE = 3.0f;

    private NotificationManager() {}

    public static void push(String text, int rgb) {
        if (!GuiConfig.notifications.get()) return;
        NOTES.add(new Note(text, rgb, System.currentTimeMillis()));
        if (NOTES.size() > 6) NOTES.remove(0);
    }

    public static void render(GuiGraphics g) {
        var mc = Minecraft.getInstance();
        int sw = mc.getWindow().getGuiScaledWidth();
        long now = System.currentTimeMillis();
        NOTES.removeIf(n -> (now - n.time) / 1000f > LIFE);
        int idx = 0;
        for (Note n : NOTES) {
            float age = (now - n.time) / 1000f;
            float in = Math.min(1f, age * 4f), out = Math.min(1f, (LIFE - age) * 4f);
            float a = GuiConfig.animations.get() ? Math.min(in, out) : 1f;
            float ease = 1f - (1f - a) * (1f - a);
            int w = Render.width(n.text) + 18;
            int x = sw - w - 8 + (int) ((1f - ease) * (w + 12));
            int y = 8 + idx * 24;
            Render.round(g, x, y, w, 20, 5, Render.rgba(0x08080C, 0.85f * a));
            Render.round(g, x, y + 3, 3, 14, 1, Render.rgba(n.rgb, a));
            Render.text(g, n.text, x + 10, y + 6, Render.rgba(0xFFFFFF, Math.max(0.05f, a)));
            idx++;
        }
    }
}
