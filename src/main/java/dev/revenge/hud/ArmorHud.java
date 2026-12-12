package dev.revenge.hud;

import dev.revenge.gui.Ui;
import dev.revenge.module.Setting;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

public class ArmorHud extends HudWidget {
    public final Setting.Bool horizontal = add(new Setting.Bool("Horizontal", false));
    public final Setting.Bool showPercent = add(new Setting.Bool("Durability %", true));
    public final Setting.Bool showHeld = add(new Setting.Bool("Held item", false));

    private static final EquipmentSlot[] SLOTS = {
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND };

    public ArmorHud(int x, int y, boolean enabled) { super("Armor", x, y, enabled); }

    private int count() { return showHeld.get() ? 5 : 4; }

    @Override protected int contentW() {
        if (horizontal.get()) return count() * 18 - 2;
        return 16 + (showPercent.get() ? 4 + tr().getWidth("100%") : 0);
    }
    @Override protected int contentH() { return horizontal.get() ? 16 : count() * 18 - 2; }

    @Override protected void drawContent(DrawContext c, TextRenderer tr) {
        var p = mc().player;
        for (int i = 0; i < count(); i++) {
            int px = horizontal.get() ? i * 18 : 0;
            int py = horizontal.get() ? 0 : i * 18;
            ItemStack s = p == null ? ItemStack.EMPTY : p.getEquippedStack(SLOTS[i]);
            if (s.isEmpty()) {
                if (editing) Ui.roundRect(c, px, py, 16, 16, 3, 0x22FFFFFF);
                continue;
            }
            c.drawItem(s, px, py);
            c.drawStackOverlay(tr, s, px, py);
            if (showPercent.get() && !horizontal.get() && s.isDamageable()) {
                int pct = 100 - s.getDamage() * 100 / Math.max(1, s.getMaxDamage());
                styledText(c, tr, pct + "%", 20, py + 4);
            }
        }
    }
}
