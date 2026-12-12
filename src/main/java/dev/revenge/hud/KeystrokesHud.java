package dev.revenge.hud;

import dev.revenge.gui.Ui;
import dev.revenge.module.Setting;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;

import java.util.ArrayDeque;

public class KeystrokesHud extends HudWidget {
    public final Setting.Color pressedColor = add(new Setting.Color("Pressed color", 0xAAFFFFFF));
    public final Setting.Bool showMouse = add(new Setting.Bool("Mouse + CPS", true));

    private final ArrayDeque<Long> leftClicks = new ArrayDeque<>(), rightClicks = new ArrayDeque<>();
    private boolean prevL, prevR;

    public KeystrokesHud(int x, int y, boolean enabled) {
        super("Keystrokes", x, y, enabled);
        bgOpacity.set(0.35);
    }

    @Override protected boolean drawBackground() { return false; }
    @Override protected int contentW() { return 64; }
    @Override protected int contentH() { return spaceY() + 10; }
    private int spaceY() { return showMouse.get() ? 70 : 44; }

    private int cps(ArrayDeque<Long> q) {
        long now = System.currentTimeMillis();
        while (!q.isEmpty() && now - q.peekFirst() > 1000) q.pollFirst();
        return q.size();
    }

    private boolean down(KeyBinding k) { return mc().currentScreen == null && k.isPressed(); }

    private void key(DrawContext c, TextRenderer tr, String label, int x, int y, int w, int h, boolean pressed, String sub) {
        int a = (int) (bgOpacity.get() * 255) & 0xFF;
        Ui.roundRect(c, x, y, w, h, radius.i(), (a << 24) | (bgColor.get() & 0xFFFFFF));
        if (pressed) Ui.roundRect(c, x, y, w, h, radius.i(), pressedColor.get());
        if (outline.get()) Ui.roundRing(c, x, y, w, h, radius.i(), outlineColor.get());
        int lx = x + (w - tr.getWidth(label)) / 2;
        int ly = sub == null ? y + (h - tr.fontHeight) / 2 : y + 3;
        styledText(c, tr, label, lx, ly);
        if (sub != null) styledText(c, tr, sub, x + (w - tr.getWidth(sub)) / 2, y + 3 + tr.fontHeight + 1);
    }

    @Override protected void drawContent(DrawContext c, TextRenderer tr) {
        GameOptions o = mc().options;
        boolean l = down(o.attackKey), r = down(o.useKey);
        long now = System.currentTimeMillis();
        if (l && !prevL) leftClicks.addLast(now);
        if (r && !prevR) rightClicks.addLast(now);
        prevL = l; prevR = r;

        key(c, tr, "W", 22, 0, 20, 20, down(o.forwardKey), null);
        key(c, tr, "A", 0, 22, 20, 20, down(o.leftKey), null);
        key(c, tr, "S", 22, 22, 20, 20, down(o.backKey), null);
        key(c, tr, "D", 44, 22, 20, 20, down(o.rightKey), null);
        if (showMouse.get()) {
            key(c, tr, "LMB", 0, 44, 31, 24, l, cps(leftClicks) + " CPS");
            key(c, tr, "RMB", 33, 44, 31, 24, r, cps(rightClicks) + " CPS");
        }
        key(c, tr, "", 0, spaceY(), 64, 10, down(o.jumpKey), null);
        int a = textColor.get();
        c.fill(22, spaceY() + 4, 42, spaceY() + 6, a);
    }
}
