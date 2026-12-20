package dev.nxy.client.module.visuals;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public class PlayerEsp extends EspBase {
    public PlayerEsp() { super("Player ESP", "Spieler durch Waende markieren", 0x8B5CF6); }
    @Override protected boolean accepts(Entity e) { return e instanceof Player; }
}
