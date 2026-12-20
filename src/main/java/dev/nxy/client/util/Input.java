package dev.nxy.client.util;

import net.minecraft.client.Minecraft;
import static org.lwjgl.glfw.GLFW.*;

/**
 * Pollt Tasten/Maus direkt ueber GLFW und liefert Flanken (gerade gedrueckt).
 * Alle versionsabhaengigen Fenster-Zugriffe liegen nur in {@link #win()}.
 */
public final class Input {
    public static final Input TICK = new Input();
    public static final Input HUD = new Input();

    private final boolean[] k = new boolean[GLFW_KEY_LAST + 1], pk = new boolean[GLFW_KEY_LAST + 1];
    private final boolean[] m = new boolean[3], pm = new boolean[3];
    private boolean init;

    /** Fenster-Handle. Falls es bei dir nicht kompiliert: window.handle() <-> window.getWindow(). */
    private static long win() {
        var w = Minecraft.getInstance().getWindow();
        return w == null ? 0L : w.handle();
    }

    public void poll() {
        long w = win();
        if (w == 0L) return;
        System.arraycopy(k, 0, pk, 0, k.length);
        System.arraycopy(m, 0, pm, 0, m.length);
        for (int i = GLFW_KEY_SPACE; i <= GLFW_KEY_LAST; i++) k[i] = glfwGetKey(w, i) == GLFW_PRESS;
        for (int b = 0; b < 3; b++) m[b] = glfwGetMouseButton(w, b) == GLFW_PRESS;
        if (!init) {
            System.arraycopy(k, 0, pk, 0, k.length);
            System.arraycopy(m, 0, pm, 0, m.length);
            init = true;
        }
    }

    public boolean down(int key) { return key >= 0 && key < k.length && k[key]; }
    public boolean pressed(int key) { return key >= 0 && key < k.length && k[key] && !pk[key]; }
    public boolean mouseDown(int b) { return b >= 0 && b < 3 && m[b]; }
    public boolean mousePressed(int b) { return b >= 0 && b < 3 && m[b] && !pm[b]; }

    public int firstPressed() {
        for (int i = GLFW_KEY_SPACE; i <= GLFW_KEY_LAST; i++) if (pressed(i)) return i;
        return -1;
    }

    /** Zeichen, die in diesem Poll neu getippt wurden (layoutabhaengig). */
    public String typed() {
        StringBuilder sb = new StringBuilder();
        boolean sh = k[GLFW_KEY_LEFT_SHIFT] || k[GLFW_KEY_RIGHT_SHIFT];
        for (int i = GLFW_KEY_SPACE; i <= GLFW_KEY_WORLD_2; i++) {
            if (!pressed(i)) continue;
            if (i == GLFW_KEY_SPACE) { sb.append(' '); continue; }
            String n = glfwGetKeyName(i, 0);
            if (n != null && n.length() == 1) sb.append(sh ? n.toUpperCase() : n);
        }
        for (int i = GLFW_KEY_KP_0; i <= GLFW_KEY_KP_9; i++) if (pressed(i)) sb.append((char) ('0' + i - GLFW_KEY_KP_0));
        return sb.toString();
    }
}
