package dev.nxy.client.module.world;

import dev.nxy.client.manager.NotificationManager;
import dev.nxy.client.module.Category;
import dev.nxy.client.module.Mod;
import dev.nxy.client.setting.BoolSetting;
import dev.nxy.client.setting.NumberSetting;
import dev.nxy.client.setting.TextSetting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.Locale;

/**
 * AutoFarm is deliberately restricted to the player's own singleplayer test world.
 * It uses simple direct steering (not a general-purpose pathfinder).
 */
public final class AutoFarmBot extends Mod {
    public final TextSetting selectedBlocks = add(new TextSetting(
            "Ausgewaehlte Block-IDs", "minecraft:stone,minecraft:coal_ore"));
    private final BoolSetting autoTool = add(new BoolSetting("AutoTool", true));
    private final BoolSetting autoWalk = add(new BoolSetting("Auto Walk", true));
    private final BoolSetting autoMine = add(new BoolSetting("Auto Mine", true));
    private final NumberSetting searchRange = add(new NumberSetting("Suchreichweite", 12, 3, 24, 1));
    private final NumberSetting walkSpeed = add(new NumberSetting("Laufgeschwindigkeit", 0.12, 0.04, 0.24, 0.01));

    private BlockPos target;
    private int scanCooldown;
    private int mineTicks;

    public AutoFarmBot() {
        super("AutoFarm Bot", "Farmt ausgewaehlte Bloecke in einer eigenen Einzelspieler-Testwelt", Category.WORLD);
        this.cheat = true;
    }

    @Override protected void onEnable() {
        target = null;
        scanCooldown = 0;
        mineTicks = 0;
        if (mc.player != null && !mc.hasSingleplayerServer()) {
            setEnabled(false, false);
            NotificationManager.push("AutoFarm funktioniert nur in deiner Einzelspielerwelt", 0xF87171);
        }
    }

    @Override protected void onDisable() {
        target = null;
        mineTicks = 0;
        if (mc.player != null) mc.player.setSprinting(false);
    }

    @Override protected void onTick() {
        if (mc.player == null || mc.level == null || mc.gameMode == null) return;
        // Never automate movement or mining on multiplayer servers.
        if (!mc.hasSingleplayerServer()) {
            setEnabled(false, false);
            NotificationManager.push("AutoFarm gestoppt: keine Einzelspielerwelt", 0xF87171);
            return;
        }

        if (target == null || ++scanCooldown >= 10 || mc.level.getBlockState(target).isAir()) {
            scanCooldown = 0;
            target = findNearestTarget();
            mineTicks = 0;
        }
        if (target == null) {
            mc.player.setSprinting(false);
            return;
        }

        Vec3 center = Vec3.atCenterOf(target);
        Vec3 delta = center.subtract(mc.player.position());
        double distance = delta.length();

        if (distance > 4.2 && autoWalk.get()) {
            Vec3 horizontal = new Vec3(delta.x, 0, delta.z);
            if (horizontal.lengthSqr() > 0.001) {
                Vec3 velocity = horizontal.normalize().scale(walkSpeed.d());
                mc.player.setDeltaMovement(velocity.x, mc.player.getDeltaMovement().y, velocity.z);
                mc.player.setSprinting(true);
            }
            return;
        }

        mc.player.setSprinting(false);
        if (!autoMine.get()) return;

        if (autoTool.get()) selectBestTool(target);
        Direction face = Direction.getNearest(
                (int) Math.round(delta.x),
                (int) Math.round(delta.y),
                (int) Math.round(delta.z),
                Direction.UP
        );
        if (mineTicks == 0) mc.gameMode.startDestroyBlock(target, face);
        mc.gameMode.continueDestroyBlock(target, face);
        mineTicks++;

        if (mc.level.getBlockState(target).isAir()) {
            target = null;
            mineTicks = 0;
        }
    }

    private BlockPos findNearestTarget() {
        String ids = selectedBlocks.get().toLowerCase(Locale.ROOT).replace(" ", "");
        if (ids.isBlank()) return null;
        BlockPos origin = mc.player.blockPosition();
        int r = searchRange.i();
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = -r; x <= r; x++) {
            for (int y = -r; y <= r; y++) {
                for (int z = -r; z <= r; z++) {
                    pos.set(origin.getX() + x, origin.getY() + y, origin.getZ() + z);
                    BlockState state = mc.level.getBlockState(pos);
                    if (state.isAir()) continue;
                    String id = BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
                    if (!("," + ids + ",").contains("," + id + ",")) continue;
                    double d = mc.player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
                    if (d < bestDist) {
                        bestDist = d;
                        best = pos.immutable();
                    }
                }
            }
        }
        return best;
    }

    private void selectBestTool(BlockPos pos) {
        BlockState state = mc.level.getBlockState(pos);
        int bestSlot = mc.player.getInventory().getSelectedSlot();
        float bestSpeed = -1;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getItem(i);
            float speed = stack.getDestroySpeed(state);
            if (stack.isCorrectToolForDrops(state)) speed += 1000;
            if (speed > bestSpeed) {
                bestSpeed = speed;
                bestSlot = i;
            }
        }
        mc.player.getInventory().setSelectedSlot(bestSlot);
    }
}
