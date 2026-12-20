package dev.nxy.client.module.visuals;

import dev.nxy.client.module.Category;
import dev.nxy.client.module.Mod;
import dev.nxy.client.setting.*;
import dev.nxy.client.util.Cam;
import dev.nxy.client.util.Render;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;

public class ChestEsp extends Mod {
    private final ColorSetting color = add(new ColorSetting("Farbe", 0xFBBF24));
    private final BoolSetting fill = add(new BoolSetting("Fuellung", true));
    private final BoolSetting barrels = add(new BoolSetting("Faesser", true));
    private final BoolSetting ender = add(new BoolSetting("Endertruhen", true));
    private final NumberSetting range = add(new NumberSetting("Reichweite", 32, 8, 48, 1));
    private volatile List<AABB> found = new ArrayList<>();
    private int ticks;

    public ChestEsp() { super("Chest ESP", "Truhen und Faesser markieren", Category.VISUALS); }

    @Override protected void onEnable() { ticks = 20; }
    @Override protected void onDisable() { found = new ArrayList<>(); }

    /** Scan nur einmal pro Sekunde, nicht pro Frame. */
    @Override protected void onTick() {
        if (++ticks < 20) return;
        ticks = 0;
        List<AABB> out = new ArrayList<>();
        BlockPos c = mc.player.blockPosition();
        int r = range.i(), ry = Math.min(r, 24);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = -r; x <= r; x++)
            for (int y = -ry; y <= ry; y++)
                for (int z = -r; z <= r; z++) {
                    pos.set(c.getX() + x, c.getY() + y, c.getZ() + z);
                    Block b = mc.level.getBlockState(pos).getBlock();
                    if (b instanceof ChestBlock || (ender.get() && b instanceof EnderChestBlock) || (barrels.get() && b instanceof BarrelBlock))
                        out.add(new AABB(pos));
                }
        found = out;
    }

    @Override public void onHud(GuiGraphics g, float pt) {
        if (mc.player == null) return;
        Cam.begin(mc, pt);
        for (AABB b : found) {
            double[] r = Cam.projectBox(b);
            if (r == null) continue;
            int x = (int) r[0], y = (int) r[1], w = Math.max(2, (int) (r[2] - r[0])), h = Math.max(2, (int) (r[3] - r[1]));
            if (fill.get()) Render.rect(g, x, y, w, h, Render.rgba(color.rgb(), 0.2f));
            Render.outline(g, x, y, w, h, color.argb());
        }
    }
}
