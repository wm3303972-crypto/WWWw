package dev.nxy.client.module.visuals;

import dev.nxy.client.setting.BoolSetting;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;

public class MobEsp extends EspBase {
    private final BoolSetting hostileOnly = add(new BoolSetting("Nur feindliche Mobs", false));

    public MobEsp() { super("Mob ESP", "Mobs durch Waende markieren", 0xF87171); }

    @Override protected boolean accepts(Entity e) {
        return e instanceof Mob && (!hostileOnly.get() || e instanceof Enemy);
    }
}
