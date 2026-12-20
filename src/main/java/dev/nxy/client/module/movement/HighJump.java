package dev.nxy.client.module.movement;

import dev.nxy.client.module.Category;
import dev.nxy.client.module.Mod;
import dev.nxy.client.setting.*;

public class HighJump extends Mod {
    private final NumberSetting power = add(new NumberSetting("Sprungkraft", 0.9, 0.42, 3.0, 0.05));
    private boolean wasGround;

    public HighJump() { super("High Jump", "Hoeher springen", Category.MOVEMENT); }

    @Override protected void onEnable() { wasGround = true; }

    @Override protected void onTick() {
        var p = mc.player;
        var dm = p.getDeltaMovement();
        if (wasGround && !p.onGround() && dm.y > 0.3) p.setDeltaMovement(dm.x, power.d(), dm.z);
        wasGround = p.onGround();
    }
}
