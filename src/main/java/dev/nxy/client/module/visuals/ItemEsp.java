package dev.nxy.client.module.visuals;

import dev.nxy.client.setting.BoolSetting;
import dev.nxy.client.util.Render;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;

public class ItemEsp extends EspBase {
    private final BoolSetting names = add(new BoolSetting("Namen anzeigen", true));

    public ItemEsp() { super("Item ESP", "Gedroppte Items markieren", 0xFBBF24); }

    @Override protected boolean accepts(Entity e) { return e instanceof ItemEntity; }

    @Override protected void label(GuiGraphics g, Entity e, double[] r) {
        if (!names.get() || !(e instanceof ItemEntity ie)) return;
        String s = ie.getItem().getHoverName().getString() + " x" + ie.getItem().getCount();
        Render.textC(g, s, (int) ((r[0] + r[2]) / 2), (int) r[1] - 11, 0xFFFFFFFF);
    }
}
