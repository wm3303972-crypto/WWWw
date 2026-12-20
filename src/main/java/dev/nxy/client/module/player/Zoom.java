package dev.nxy.client.module.player;

import dev.nxy.client.module.Category;
import dev.nxy.client.module.Mod;
import dev.nxy.client.setting.*;
import dev.nxy.client.util.FovUtil;

public class Zoom extends Mod {
    private final NumberSetting zoomFov = add(new NumberSetting("Zoom-FOV", 20, 5, 60, 1));

    public Zoom() { super("Zoom", "Heranzoomen", Category.PLAYER); }

    @Override protected void onEnable() { if (mc.options != null) FovUtil.push(); }
    @Override protected void onDisable() { FovUtil.pop(); }
    @Override protected void onTick() { FovUtil.set(zoomFov.i()); }
}
