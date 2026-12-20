package dev.nxy.client.module.movement;

import dev.nxy.client.module.Category;
import dev.nxy.client.module.Mod;
import dev.nxy.client.setting.*;

public class AirJump extends Mod {
    private final NumberSetting maxJumps = add(new NumberSetting("Luftspruenge", 3, 1, 20, 1));
    private final NumberSetting power = add(new NumberSetting("Sprungkraft", 0.42, 0.2, 1.5, 0.02));
    private int used;
    private boolean prevJump;

    public AirJump() { super("Air Jump", "Mehrfach in der Luft springen", Category.MOVEMENT); }

    @Override protected void onTick() {
        var p = mc.player;
        boolean jump = mc.options.keyJump.isDown();
        if (p.onGround()) used = 0;
        else if (jump && !prevJump && used < maxJumps.i()) {
            var dm = p.getDeltaMovement();
            p.setDeltaMovement(dm.x, power.d(), dm.z);
            p.fallDistance = 0;
            used++;
        }
        prevJump = jump;
    }
}
