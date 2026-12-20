package dev.nxy.client.gui;

import dev.nxy.client.module.world.AutoFarmBot;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.resources.Identifier;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class BlockSelectorScreen extends Screen {
    private final Screen parent;
    private final AutoFarmBot bot;
    private final List<Block> blocks = new ArrayList<>();
    private final Set<String> selected = new HashSet<>();
    private String search = "";
    private int scroll;

    public BlockSelectorScreen(Screen parent, AutoFarmBot bot) {
        super(Component.literal("NXY CLIENT - Block Selector"));
        this.parent = parent;
        this.bot = bot;
        for (Block block : BuiltInRegistries.BLOCK) {
            if (block.asItem() != net.minecraft.world.item.Items.AIR) blocks.add(block);
        }
        blocks.sort(Comparator.comparing(b -> BuiltInRegistries.BLOCK.getKey(b).toString()));
        for (String id : bot.selectedBlocks.get().split(",")) {
            if (!id.isBlank()) selected.add(id.trim());
        }
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        renderBackground(g, mouseX, mouseY, delta);
        int left = width / 2 - 150, top = 24, rowH = 22;
        g.fill(left - 8, top - 8, left + 308, height - 20, 0xEE101018);
        g.drawString(font, "NXY CLIENT  /  BLOCK SELECTOR", left, top, 0xFFB99AFF);
        g.fill(left, top + 18, left + 300, top + 38, 0xFF242430);
        g.drawString(font, "Suche: " + search + "_", left + 6, top + 24, 0xFFE5E5EF);
        g.drawString(font, "Ausgewaehlt: " + selected.size(), left + 190, top + 24, 0xFFB99AFF);

        int y0 = top + 46;
        int bottom = height - 48;
        g.enableScissor(left, y0, left + 300, bottom);
        int row = 0;
        String q = search.toLowerCase(Locale.ROOT);
        for (Block block : blocks) {
            Identifier key = BuiltInRegistries.BLOCK.getKey(block);
            String id = key.toString();
            String label = id.substring(id.indexOf(':') + 1).replace('_', ' ');
            if (!q.isEmpty() && !id.toLowerCase(Locale.ROOT).contains(q) && !label.toLowerCase(Locale.ROOT).contains(q)) continue;
            int y = y0 + row * rowH - scroll;
            if (y + rowH >= y0 && y <= bottom) {
                boolean on = selected.contains(id);
                if (mouseX >= left && mouseX < left + 300 && mouseY >= y && mouseY < y + rowH)
                    g.fill(left, y, left + 300, y + rowH, 0xFF292938);
                if (on) g.fill(left, y, left + 3, y + rowH, 0xFFB58CFF);
                ItemStack icon = new ItemStack(block.asItem());
                g.renderItem(icon, left + 6, y + 3);
                g.drawString(font, label, left + 30, y + 7, on ? 0xFFFFFFFF : 0xFFB7B7C7);
                g.drawString(font, on ? "✓" : "+", left + 282, y + 7, on ? 0xFF8FE3A0 : 0xFF85859A);
            }
            row++;
        }
        g.disableScissor();
        g.drawString(font, "Klick = auswaehlen  |  ESC = zurueck  |  Enter = speichern",
                left, height - 34, 0xFF9A9AAC);
        super.render(g, mouseX, mouseY, delta);
    }

    @Override public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        double mouseX = event.x();
        double mouseY = event.y();
        if (event.button() == 0) {
            int left = width / 2 - 150, top = 24, y0 = top + 46, bottom = height - 48;
            if (mouseX >= left && mouseX < left + 300 && mouseY >= y0 && mouseY < bottom) {
                int visibleRow = ((int) mouseY - y0 + scroll) / 22;
                String q = search.toLowerCase(Locale.ROOT);
                int row = 0;
                for (Block block : blocks) {
                    Identifier key = BuiltInRegistries.BLOCK.getKey(block);
                    String id = key.toString();
                    String label = id.substring(id.indexOf(':') + 1).replace('_', ' ');
                    if (!q.isEmpty() && !id.toLowerCase(Locale.ROOT).contains(q) && !label.toLowerCase(Locale.ROOT).contains(q)) continue;
                    if (row++ == visibleRow) {
                        if (!selected.add(id)) selected.remove(id);
                        return true;
                    }
                }
            }
        }
        return super.mouseClicked(event, doubled);
    }

    @Override public boolean mouseScrolled(double x, double y, double sx, double sy) {
        scroll = Math.max(0, scroll - (int) (sy * 44));
        return true;
    }

    @Override public boolean charTyped(CharacterEvent event) {
        int codepoint = event.codepoint();
        if (Character.isLetterOrDigit(codepoint) || codepoint == '_' || codepoint == ':') {
            search += new String(Character.toChars(codepoint));
            scroll = 0;
            return true;
        }
        return super.charTyped(event);
    }

    @Override public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (key == 256) { saveAndClose(); return true; }
        if (key == 259 && !search.isEmpty()) { search = search.substring(0, search.length() - 1); scroll = 0; return true; }
        if (key == 257 || key == 335) { saveAndClose(); return true; }
        return super.keyPressed(event);
    }

    private void saveAndClose() {
        bot.selectedBlocks.set(String.join(",", selected));
        net.minecraft.client.Minecraft.getInstance().setScreen(parent);
    }
}
