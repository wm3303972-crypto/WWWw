package dev.nxy.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class MoveUtil {
    private MoveUtil() {}

    public static boolean moving() {
        var o = Minecraft.getInstance().options;
        return o.keyUp.isDown() || o.keyDown.isDown() || o.keyLeft.isDown() || o.keyRight.isDown();
    }

    public static boolean forward() { return Minecraft.getInstance().options.keyUp.isDown(); }

    /** Horizontale Bewegungsrichtung aus den Eingabetasten, Laenge = speed. {0,0} wenn keine Eingabe. */
    public static double[] horizontal(double speed) {
        var mc = Minecraft.getInstance();
        var o = mc.options;
        double f = (o.keyUp.isDown() ? 1 : 0) - (o.keyDown.isDown() ? 1 : 0);
        double s = (o.keyLeft.isDown() ? 1 : 0) - (o.keyRight.isDown() ? 1 : 0);
        if (f == 0 && s == 0) return new double[]{0, 0};
        double yaw = Math.toRadians(mc.player.getYRot());
        double x = -Math.sin(yaw) * f + Math.cos(yaw) * s;
        double z = Math.cos(yaw) * f + Math.sin(yaw) * s;
        double len = Math.sqrt(x * x + z * z);
        return new double[]{x / len * speed, z / len * speed};
    }

    public static void setAttr(net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> a, double v) {
        var p = Minecraft.getInstance().player;
        if (p == null) return;
        AttributeInstance inst = p.getAttribute(a);
        if (inst != null && inst.getBaseValue() != v) inst.setBaseValue(v);
    }

    /** Setzt alle vom Client veraenderten Werte auf Vanilla zurueck. */
    public static void restoreVanilla() {
        var p = Minecraft.getInstance().player;
        if (p == null) return;
        setAttr(Attributes.STEP_HEIGHT, 0.6);
        setAttr(Attributes.MOVEMENT_SPEED, 0.1);
        p.noPhysics = false;
    }
}
