package dev.nxy.client.module.visuals;

import dev.nxy.client.module.Category;
import dev.nxy.client.module.Mod;
import dev.nxy.client.setting.*;

public class Fullbright extends Mod {
    private final NumberSetting gamma = add(new NumberSetting("Helligkeit", 15, 2, 15, 1));
    private double saved = 1.0;

    public Fullbright() { super("Fullbright", "Immer volle Helligkeit", Category.VISUALS); }

    @Override protected void onEnable() {
        if (mc.options != null) saved = mc.options.gamma().get();
    }

    @Override protected void onDisable() {
        if (mc.options != null) mc.options.gamma().set(saved);
    }

    @Override protected void onTick() {
        if (mc.options.gamma().get() != gamma.d()) mc.options.gamma().set(gamma.d());
    }
}
