package dev.nxy.client.module.movement;

import dev.nxy.client.module.Category;
import dev.nxy.client.module.Mod;
import dev.nxy.client.setting.*;
import dev.nxy.client.util.MoveUtil;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class Step extends Mod {
    private final NumberSetting height = add(new NumberSetting("Stufenhoehe", 1.0, 0.6, 5.0, 0.1));

    public Step() { super("Step", "Hoehere Stufen hochlaufen", Category.MOVEMENT); }

    @Override protected void onTick() { MoveUtil.setAttr(Attributes.STEP_HEIGHT, height.d()); }
    @Override protected void onDisable() { MoveUtil.setAttr(Attributes.STEP_HEIGHT, 0.6); }
}
