package dev.nxy.client.module.movement;

import dev.nxy.client.module.Category;
import dev.nxy.client.module.Mod;
import dev.nxy.client.setting.*;
import dev.nxy.client.util.MoveUtil;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class CustomSpeed extends Mod {
    private final NumberSetting mult = add(new NumberSetting("Bewegungsfaktor", 1.5, 0.2, 6.0, 0.1));

    public CustomSpeed() { super("Custom Speed", "Eigene Bewegungsgeschwindigkeit", Category.MOVEMENT); }

    @Override protected void onTick() { MoveUtil.setAttr(Attributes.MOVEMENT_SPEED, 0.1 * mult.d()); }
    @Override protected void onDisable() { MoveUtil.setAttr(Attributes.MOVEMENT_SPEED, 0.1); }
}
