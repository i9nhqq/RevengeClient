package dev.revenge.hud;

import dev.revenge.module.Setting;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;

public class InventoryHud extends HudWidget {
    public final Setting.Bool slotBackgrounds = add(new Setting.Bool("Slot backgrounds", true));

    public InventoryHud(int x, int y, boolean enabled) { super("Inventory", x, y, enabled); }

    @Override protected int contentW() { return 9 * 18 - 2; }
    @Override protected int contentH() { return 3 * 18 - 2; }

    @Override protected void drawContent(DrawContext c, TextRenderer tr) {
        var p = mc().player;
        for (int i = 0; i < 27; i++) {
            int px = (i % 9) * 18, py = (i / 9) * 18;
            if (slotBackgrounds.get()) c.fill(px, py, px + 16, py + 16, 0x22FFFFFF);
            if (p == null) continue;
            ItemStack s = p.getInventory().getStack(9 + i);
            if (s.isEmpty()) continue;
            c.drawItem(s, px, py);
            c.drawStackOverlay(tr, s, px, py);
        }
    }
}
