package dev.nxy.client.module.player;

import dev.nxy.client.manager.ModuleManager;
import dev.nxy.client.module.Category;
import dev.nxy.client.module.Mod;
import dev.nxy.client.setting.*;
import dev.nxy.client.util.FovUtil;

public class CustomFov extends Mod {
    private final NumberSetting fov = add(new NumberSetting("FOV", 90, 30, 110, 1));

    public CustomFov() { super("Custom FOV", "Eigenes Sichtfeld", Category.PLAYER); }

    @Override protected void onEnable() { if (mc.options != null) FovUtil.push(); }
    @Override protected void onDisable() { FovUtil.pop(); }

    @Override protected void onTick() {
        Mod zoom = ModuleManager.byName("Zoom");
        if (zoom != null && zoom.enabled()) return;
        FovUtil.set(fov.i());
    }
}
