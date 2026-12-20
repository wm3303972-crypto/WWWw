package dev.nxy.client.module.movement;

import dev.nxy.client.module.Category;
import dev.nxy.client.module.Mod;
import dev.nxy.client.setting.*;
import dev.nxy.client.util.MoveUtil;

public class Sprint extends Mod {
    private final BoolSetting omni = add(new BoolSetting("In alle Richtungen", false));
    private final BoolSetting hunger = add(new BoolSetting("Hunger beachten", true));

    public Sprint() { super("Sprint", "Automatisch sprinten", Category.MOVEMENT); }

    @Override protected void onTick() {
        var p = mc.player;
        if (p.isShiftKeyDown() || (hunger.get() && p.getFoodData().getFoodLevel() <= 6)) return;
        if (omni.get() ? MoveUtil.moving() : MoveUtil.forward()) p.setSprinting(true);
    }
}
