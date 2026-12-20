package dev.nxy.client.module.visuals;

import dev.nxy.client.module.Category;
import dev.nxy.client.module.HudModule;
import dev.nxy.client.setting.*;
import dev.nxy.client.util.Render;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public class ArmorStatus extends HudModule {
    private final BoolSetting durability = add(new BoolSetting("Haltbarkeit in %", true));
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    public ArmorStatus() { super("Armor Status", "Ruestung und Haltbarkeit", Category.VISUALS, 6, 280); }

    @Override protected void draw(GuiGraphics g, float pt, int x, int y) {
        w = durability.get() ? 58 : 26;
        h = 4 * 18 + 6;
        if (background.get()) Render.round(g, x, y, w, h, 4, Render.rgba(0x000000, bgAlpha.f()));
        for (int i = 0; i < 4; i++) {
            ItemStack st = mc.player.getItemBySlot(SLOTS[i]);
            if (st.isEmpty()) continue;
            int iy = y + 3 + i * 18;
            g.renderItem(st, x + 4, iy);
            if (durability.get() && st.isDamageableItem()) {
                int max = st.getMaxDamage(), left = max - st.getDamageValue();
                int pct = max <= 0 ? 100 : left * 100 / max;
                int col = pct > 50 ? 0xFF4ADE80 : pct > 20 ? 0xFFFBBF24 : 0xFFF87171;
                Render.text(g, pct + "%", x + 24, iy + 4, col);
            }
        }
    }
}
