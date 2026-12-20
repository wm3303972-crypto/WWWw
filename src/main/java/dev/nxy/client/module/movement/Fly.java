package dev.nxy.client.module.movement;

import dev.nxy.client.module.Category;
import dev.nxy.client.module.Mod;
import dev.nxy.client.setting.*;
import dev.nxy.client.util.MoveUtil;

public class Fly extends Mod {
    private final NumberSetting speed = add(new NumberSetting("Geschwindigkeit", 1.2, 0.1, 8.0, 0.1));
    private final NumberSetting vSpeed = add(new NumberSetting("Vertikal", 0.8, 0.1, 5.0, 0.1));
    private final BoolSetting noFall = add(new BoolSetting("Fallschaden verhindern", true));

    public Fly() { super("Fly", "Frei in der Luft fliegen", Category.MOVEMENT); }

    @Override protected void onTick() {
        var p = mc.player;
        double[] h = MoveUtil.horizontal(speed.d());
        double y = 0;
        if (mc.options.keyJump.isDown()) y += vSpeed.d();
        if (mc.options.keyShift.isDown()) y -= vSpeed.d();
        p.setDeltaMovement(h[0], y, h[1]);
        if (noFall.get()) p.fallDistance = 0;
    }
}
