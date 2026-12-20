package dev.nxy.client.util;

import static org.lwjgl.glfw.GLFW.*;

public final class Keys {
    private Keys() {}

    public static String name(int k) {
        if (k < 0) return "-";
        switch (k) {
            case GLFW_KEY_RIGHT_SHIFT: return "R-Shift";
            case GLFW_KEY_LEFT_SHIFT: return "L-Shift";
            case GLFW_KEY_RIGHT_CONTROL: return "R-Strg";
            case GLFW_KEY_LEFT_CONTROL: return "L-Strg";
            case GLFW_KEY_RIGHT_ALT: return "R-Alt";
            case GLFW_KEY_LEFT_ALT: return "L-Alt";
            case GLFW_KEY_SPACE: return "Space";
            case GLFW_KEY_ENTER: return "Enter";
            case GLFW_KEY_TAB: return "Tab";
            case GLFW_KEY_INSERT: return "Einfg";
            case GLFW_KEY_DELETE: return "Entf";
            case GLFW_KEY_HOME: return "Pos1";
            case GLFW_KEY_END: return "Ende";
            case GLFW_KEY_PAGE_UP: return "Bild hoch";
            case GLFW_KEY_PAGE_DOWN: return "Bild runter";
            case GLFW_KEY_UP: return "Hoch";
            case GLFW_KEY_DOWN: return "Runter";
            case GLFW_KEY_LEFT: return "Links";
            case GLFW_KEY_RIGHT: return "Rechts";
            case GLFW_KEY_CAPS_LOCK: return "Caps";
            default: break;
        }
        if (k >= GLFW_KEY_F1 && k <= GLFW_KEY_F25) return "F" + (k - GLFW_KEY_F1 + 1);
        if (k >= GLFW_KEY_KP_0 && k <= GLFW_KEY_KP_9) return "Num " + (k - GLFW_KEY_KP_0);
        String n = glfwGetKeyName(k, 0);
        if (n != null && !n.isEmpty()) return n.toUpperCase();
        return "Key " + k;
    }
}
