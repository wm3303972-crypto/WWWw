package dev.nxy.client.module.movement;

import dev.nxy.client.module.Category;
import dev.nxy.client.module.Mod;
import dev.nxy.client.setting.*;
import dev.nxy.client.util.MoveUtil;

public class NoClip extends Mod {
    private final NumberSetting speed = add(new NumberSetting("Geschwindigkeit", 0.6, 0.1, 4.0, 0.1));
    private final NumberSetting vSpeed = add(new NumberSetting("Vertikal", 0.5, 0.1, 3.0, 0.1));

    public NoClip() { super("NoClip", "Durch Bloecke bewegen", Category.MOVEMENT); }

    @Override protected void onTick() {
        var p = mc.player;
        p.noPhysics = true;
        double[] h = MoveUtil.horizontal(speed.d());
        double y = 0;
        if (mc.options.keyJump.isDown()) y += vSpeed.d();
        if (mc.options.keyShift.isDown()) y -= vSpeed.d();
        p.setDeltaMovement(h[0], y, h[1]);
        p.fallDistance = 0;
    }

    @Override protected void onDisable() {
        if (mc.player != null) mc.player.noPhysics = false;
    }
}
