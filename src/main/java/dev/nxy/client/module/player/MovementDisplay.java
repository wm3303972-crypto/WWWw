package dev.nxy.client.module.player;

import dev.nxy.client.module.Category;
import dev.nxy.client.module.HudModule;
import dev.nxy.client.setting.*;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MovementDisplay extends HudModule {
    private final BoolSetting hSpeed = add(new BoolSetting("Horizontal (Bloecke/s)", true));
    private final BoolSetting vSpeed = add(new BoolSetting("Vertikal (Bloecke/s)", false));
    private final BoolSetting state = add(new BoolSetting("Status (Boden/Sprint/Schleichen)", true));

    public MovementDisplay() { super("Movement Display", "Bewegungsanzeige", Category.PLAYER, 6, 90); }

    @Override protected void draw(GuiGraphics g, float pt, int x, int y) {
        var p = mc.player;
        var dm = p.getDeltaMovement();
        List<String> l = new ArrayList<>();
        if (hSpeed.get()) l.add(String.format(Locale.ROOT, "Speed: %.2f b/s", Math.hypot(dm.x, dm.z) * 20));
        if (vSpeed.get()) l.add(String.format(Locale.ROOT, "Y-Speed: %.2f b/s", dm.y * 20));
        if (state.get()) l.add((p.onGround() ? "Boden" : "Luft") + (p.isSprinting() ? " | Sprint" : "") + (p.isShiftKeyDown() ? " | Schleichen" : ""));
        if (l.isEmpty()) l.add("-");
        panel(g, x, y, l);
    }
}
