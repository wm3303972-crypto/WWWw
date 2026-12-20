package dev.nxy.client.module.player;

import dev.nxy.client.module.Category;
import dev.nxy.client.module.HudModule;
import dev.nxy.client.util.Render;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

public class InventoryHud extends HudModule {
    public InventoryHud() { super("Inventory HUD", "Inventar dauerhaft anzeigen", Category.PLAYER, 6, 120); }

    @Override protected void draw(GuiGraphics g, float pt, int x, int y) {
        w = 9 * 18 + 8;
        h = 3 * 18 + 8;
        if (background.get()) Render.round(g, x, y, w, h, 4, Render.rgba(0x000000, bgAlpha.f()));
        var inv = mc.player.getInventory();
        for (int i = 0; i < 27; i++) {
            ItemStack st = inv.getItem(9 + i);
            if (st.isEmpty()) continue;
            int ix = x + 4 + (i % 9) * 18, iy = y + 4 + (i / 9) * 18;
            g.renderItem(st, ix, iy);
            g.renderItemDecorations(mc.font, st, ix, iy);
        }
    }
}
