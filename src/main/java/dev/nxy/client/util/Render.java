package dev.nxy.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/** 2D-Zeichenhelfer auf Basis von GuiGraphics.fill / drawString (nur stabile API). */
public final class Render {
    private Render() {}

    public static int rgba(int rgb, float a) {
        int al = (int) (Math.max(0f, Math.min(1f, a)) * 255f);
        return (al << 24) | (rgb & 0xFFFFFF);
    }

    /** Mischt zwei Farben (RGB, Ergebnis voll deckend). */
    public static int mix(int c1, int c2, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int r = (int) (((c1 >> 16) & 255) * (1 - t) + ((c2 >> 16) & 255) * t);
        int g = (int) (((c1 >> 8) & 255) * (1 - t) + ((c2 >> 8) & 255) * t);
        int b = (int) ((c1 & 255) * (1 - t) + (c2 & 255) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    public static void rect(GuiGraphics g, int x, int y, int w, int h, int c) {
        g.fill(x, y, x + w, y + h, c);
    }

    public static void outline(GuiGraphics g, int x, int y, int w, int h, int c) {
        g.fill(x, y, x + w, y + 1, c);
        g.fill(x, y + h - 1, x + w, y + h, c);
        g.fill(x, y, x + 1, y + h, c);
        g.fill(x + w - 1, y, x + w, y + h, c);
    }

    /** Abgerundetes Rechteck (Scanline-Methode). */
    public static void round(GuiGraphics g, int x, int y, int w, int h, int r, int c) {
        r = Math.min(r, Math.min(w, h) / 2);
        if (r <= 0) { rect(g, x, y, w, h, c); return; }
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            int dx = r - (int) Math.round(Math.sqrt(r * r - dy * dy));
            g.fill(x + dx, y + i, x + w - dx, y + i + 1, c);
            g.fill(x + dx, y + h - i - 1, x + w - dx, y + h - i, c);
        }
        g.fill(x, y + r, x + w, y + h - r, c);
    }

    /** Horizontaler Farbverlauf. */
    public static void hgrad(GuiGraphics g, int x, int y, int w, int h, int c1, int c2) {
        int seg = 3;
        for (int i = 0; i < w; i += seg) {
            int sw = Math.min(seg, w - i);
            g.fill(x + i, y, x + i + sw, y + h, mix(c1, c2, w <= 1 ? 0 : (float) i / (w - 1)));
        }
    }

    public static void line(GuiGraphics g, double x1, double y1, double x2, double y2, int c) {
        double dx = x2 - x1, dy = y2 - y1;
        int steps = (int) Math.min(3000, Math.max(Math.abs(dx), Math.abs(dy)));
        if (steps <= 0) return;
        for (int i = 0; i <= steps; i++) {
            int px = (int) Math.round(x1 + dx * i / steps), py = (int) Math.round(y1 + dy * i / steps);
            g.fill(px, py, px + 1, py + 1, c);
        }
    }

    public static void text(GuiGraphics g, String s, int x, int y, int c) {
        g.drawString(Minecraft.getInstance().font, s, x, y, c);
    }

    public static void textC(GuiGraphics g, String s, int cx, int y, int c) {
        text(g, s, cx - Minecraft.getInstance().font.width(s) / 2, y, c);
    }

    public static int width(String s) { return Minecraft.getInstance().font.width(s); }

    /** Text mit Farbverlauf (pro Buchstabe). */
    public static void gradText(GuiGraphics g, String s, int x, int y, int c1, int c2) {
        int cx = x;
        for (int i = 0; i < s.length(); i++) {
            String ch = String.valueOf(s.charAt(i));
            text(g, ch, cx, y, mix(c1, c2, s.length() <= 1 ? 0 : (float) i / (s.length() - 1)));
            cx += width(ch);
        }
    }
}
