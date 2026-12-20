package dev.nxy.client.module.movement;

import dev.nxy.client.module.Category;
import dev.nxy.client.module.Mod;
import dev.nxy.client.setting.*;
import dev.nxy.client.util.MoveUtil;

public class Speed extends Mod {
    private final NumberSetting mult = add(new NumberSetting("Multiplikator", 1.6, 1.0, 6.0, 0.1));
    private final BoolSetting groundOnly = add(new BoolSetting("Nur am Boden", false));

    public Speed() { super("Speed", "Schneller laufen", Category.MOVEMENT); }

    @Override protected void onTick() {
        var p = mc.player;
        if (!MoveUtil.moving() || p.isShiftKeyDown()) return;
        if (groundOnly.get() && !p.onGround()) return;
        double[] h = MoveUtil.horizontal(0.2158 * mult.d());
        p.setDeltaMovement(h[0], p.getDeltaMovement().y, h[1]);
    }
}
