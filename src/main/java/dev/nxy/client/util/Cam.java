package dev.nxy.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Eigene Projektion Welt -> GUI-Bildschirm. Dadurch brauchen ESP/Tracers/Nametags
 * keine Render-Pipeline-Internas, sondern nur 2D-Zeichnen auf dem HUD.
 */
public final class Cam {
    private static double ex, ey, ez, fx, fy, fz, rx, ry, rz, ux, uy, uz, tanH, aspect;
    private static int sw, sh;

    private Cam() {}

    public static void begin(Minecraft mc, float pt) {
        var p = mc.player;
        Vec3 e = p.getEyePosition(pt);
        ex = e.x; ey = e.y; ez = e.z;
        double yaw = Math.toRadians(p.getViewYRot(pt)), pitch = Math.toRadians(p.getViewXRot(pt));
        fx = -Math.sin(yaw) * Math.cos(pitch);
        fy = -Math.sin(pitch);
        fz = Math.cos(yaw) * Math.cos(pitch);
        rx = -Math.cos(yaw); ry = 0; rz = -Math.sin(yaw);
        ux = ry * fz - rz * fy;
        uy = rz * fx - rx * fz;
        uz = rx * fy - ry * fx;
        tanH = Math.tan(Math.toRadians(mc.options.fov().get()) / 2.0);
        sw = mc.getWindow().getGuiScaledWidth();
        sh = mc.getWindow().getGuiScaledHeight();
        aspect = (double) sw / Math.max(1, sh);
    }

    public static int sw() { return sw; }
    public static int sh() { return sh; }

    /** out[0]=x, out[1]=y in GUI-Koordinaten. false = hinter der Kamera. */
    public static boolean project(double x, double y, double z, double[] out) {
        double dx = x - ex, dy = y - ey, dz = z - ez;
        double cz = dx * fx + dy * fy + dz * fz;
        if (cz < 0.05) return false;
        double cx = dx * rx + dy * ry + dz * rz;
        double cy = dx * ux + dy * uy + dz * uz;
        out[0] = sw / 2.0 * (1.0 + (cx / cz) / (tanH * aspect));
        out[1] = sh / 2.0 * (1.0 - (cy / cz) / tanH);
        return true;
    }

    /** Bildschirm-Rechteck {minX,minY,maxX,maxY} einer Box oder null, wenn eine Ecke hinter der Kamera liegt. */
    public static double[] projectBox(AABB b) {
        double[] r = {1e9, 1e9, -1e9, -1e9};
        double[] o = new double[2];
        for (int i = 0; i < 8; i++) {
            double x = (i & 1) == 0 ? b.minX : b.maxX;
            double y = (i & 2) == 0 ? b.minY : b.maxY;
            double z = (i & 4) == 0 ? b.minZ : b.maxZ;
            if (!project(x, y, z, o)) return null;
            r[0] = Math.min(r[0], o[0]); r[1] = Math.min(r[1], o[1]);
            r[2] = Math.max(r[2], o[0]); r[3] = Math.max(r[3], o[1]);
        }
        return r;
    }

    /** Bounding-Box der Entity, an die interpolierte Position verschoben. */
    public static AABB box(Entity e, float pt) {
        double dx = Mth.lerp((double) pt, e.xOld, e.getX()) - e.getX();
        double dy = Mth.lerp((double) pt, e.yOld, e.getY()) - e.getY();
        double dz = Mth.lerp((double) pt, e.zOld, e.getZ()) - e.getZ();
        return e.getBoundingBox().move(dx, dy, dz);
    }
}
