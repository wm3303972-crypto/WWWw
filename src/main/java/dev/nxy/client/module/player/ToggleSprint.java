package dev.nxy.client.module.player;

import dev.nxy.client.module.Category;
import dev.nxy.client.module.Mod;
import dev.nxy.client.setting.*;
import dev.nxy.client.util.MoveUtil;

/** Die Sprint-Taste schaltet Dauersprint um (statt gedrueckt halten). */
public class ToggleSprint extends Mod {
    private final BoolSetting hunger = add(new BoolSetting("Hunger beachten", true));
    private boolean toggled, prev;

    public ToggleSprint() { super("Toggle Sprint", "Sprint-Taste als Schalter", Category.PLAYER); }

    @Override protected void onEnable() { toggled = false; prev = false; }

    @Override protected void onTick() {
        var p = mc.player;
        boolean d = mc.options.keySprint.isDown();
        if (d && !prev) toggled = !toggled;
        prev = d;
        if (toggled && MoveUtil.forward() && !p.isShiftKeyDown() && !(hunger.get() && p.getFoodData().getFoodLevel() <= 6))
            p.setSprinting(true);
    }
}
