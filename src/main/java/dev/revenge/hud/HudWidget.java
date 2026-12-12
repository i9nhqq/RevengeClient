package dev.revenge.hud;

import dev.revenge.gui.Ui;
import dev.revenge.module.Category;
import dev.revenge.module.Module;
import dev.revenge.module.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

/** Base class for every draggable, customizable on-screen element. */
public abstract class HudWidget extends Module {
    /** true while the HUD editor is open (widgets show placeholders so they can be moved). */
    public static boolean editing = false;

    protected static final int PAD = 4;

    protected enum Anchor { NONE, TOP_CENTER, MID_RIGHT }

    public int x, y;
    public boolean placed;
    protected Anchor anchor = Anchor.NONE;

    public final Setting.Num scale = add(new Setting.Num("Scale", 1.0, 0.5, 3.0));
    public final Setting.Color textColor = add(new Setting.Color("Text color", 0xFFFFFFFF));
    public final Setting.Bool gradient = add(new Setting.Bool("Gradient", false));
    public final Setting.Color gradientEnd = add(new Setting.Color("Gradient end", 0xFF55AAFF));
    public final Setting.Color bgColor = add(new Setting.Color("Background", 0xFF000000));
    public final Setting.Num bgOpacity = add(new Setting.Num("BG opacity", 0.35, 0.0, 1.0));
    public final Setting.Num radius = add(new Setting.Num("Corner radius", 3, 0, 10));
    public final Setting.Bool shadow = add(new Setting.Bool("Text shadow", true));
    public final Setting.Bool outline = add(new Setting.Bool("Outline", false));
    public final Setting.Color outlineColor = add(new Setting.Color("Outline color", 0xFFFFFFFF));

    protected HudWidget(String name, int x, int y, boolean enabled) {
        super(name, Category.HUD, enabled);
        this.x = x;
        this.y = y;
    }

    protected abstract int contentW();
    protected abstract int contentH();
    protected abstract void drawContent(DrawContext ctx, TextRenderer tr);

    protected boolean isVisible() { return true; }
    protected boolean drawBackground() { return true; }

    protected static MinecraftClient mc() { return MinecraftClient.getInstance(); }
    protected static TextRenderer tr() { return MinecraftClient.getInstance().textRenderer; }

    public int getWidth()  { return (int) ((contentW() + PAD * 2) * scale.f()); }
    public int getHeight() { return (int) ((contentH() + PAD * 2) * scale.f()); }

    public boolean contains(double mx, double my) {
        return mx >= x && mx <= x + getWidth() && my >= y && my <= y + getHeight();
    }

    private void ensurePlaced() {
        if (placed) return;
        placed = true;
        int sw = mc().getWindow().getScaledWidth(), sh = mc().getWindow().getScaledHeight();
        switch (anchor) {
            case TOP_CENTER -> { x = (sw - getWidth()) / 2; y = 6; }
            case MID_RIGHT -> { x = sw - getWidth() - 6; y = sh / 2 - getHeight() / 2; }
            default -> {}
        }
    }

    public void render(DrawContext ctx) {
        if (!editing && !isVisible()) return;
        ensurePlaced();
        TextRenderer tr = tr();
        int w = contentW() + PAD * 2, h = contentH() + PAD * 2;

        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate((float) x, (float) y);
        ctx.getMatrices().scale(scale.f(), scale.f());

        if (drawBackground()) {
            int a = (int) (bgOpacity.get() * 255) & 0xFF;
            if (a > 0) Ui.roundRect(ctx, 0, 0, w, h, radius.i(), (a << 24) | (bgColor.get() & 0xFFFFFF));
            if (outline.get()) Ui.roundRing(ctx, 0, 0, w, h, radius.i(), outlineColor.get());
        }
        ctx.getMatrices().translate((float) PAD, (float) PAD);
        drawContent(ctx, tr);
        ctx.getMatrices().popMatrix();
    }

    /** Draws a string honoring the gradient setting (left-to-right across the string). */
    protected void styledText(DrawContext c, TextRenderer tr, String text, int tx, int ty) {
        int a = textColor.get();
        if (gradient.get()) {
            int b = gradientEnd.get();
            int cx = tx, n = Math.max(1, text.length() - 1);
            for (int i = 0; i < text.length(); i++) {
                String ch = String.valueOf(text.charAt(i));
                c.drawText(tr, ch, cx, ty, Ui.lerp(a, b, i / (float) n), shadow.get());
                cx += tr.getWidth(ch);
            }
        } else {
            c.drawText(tr, text, tx, ty, a, shadow.get());
        }
    }
}
