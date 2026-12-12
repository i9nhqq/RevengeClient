package dev.revenge.gui;

import dev.revenge.features.ClientSettings;
import dev.revenge.module.ModuleManager;
import dev.revenge.theme.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.SimpleOption;

/** Small drawing toolkit: rounded rectangles, rings, glow, color helpers, blur control. */
public final class Ui {
    private static Integer savedBlur;

    private Ui() {}

    // ------------------------------------------------------------ shapes
    private static int inset(int i, int r) {
        if (r <= 0 || i >= r) return 0;
        double dy = r - i - 0.5;
        return r - (int) Math.round(Math.sqrt(r * r - dy * dy));
    }

    public static void roundRect(DrawContext c, int x, int y, int w, int h, int r, int color) {
        if (w <= 0 || h <= 0 || (color >>> 24) == 0) return;
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        if (r == 0) { c.fill(x, y, x + w, y + h, color); return; }
        c.fill(x, y + r, x + w, y + h - r, color);
        for (int i = 0; i < r; i++) {
            int in = inset(i, r);
            c.fill(x + in, y + i, x + w - in, y + i + 1, color);
            c.fill(x + in, y + h - 1 - i, x + w - in, y + h - i, color);
        }
    }

    /** 1px outline following the rounded shape (so translucent panels don't double-blend). */
    public static void roundRing(DrawContext c, int x, int y, int w, int h, int r, int color) {
        if (w <= 1 || h <= 1 || (color >>> 24) == 0) return;
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        for (int j = 0; j < h; j++) {
            int edge = Math.min(j, h - 1 - j);
            int oi = inset(edge, r);
            if (j == 0 || j == h - 1) { c.fill(x + oi, y + j, x + w - oi, y + j + 1, color); continue; }
            int ii = 1 + inset(edge - 1, Math.max(0, r - 1));
            int l2 = Math.max(oi + 1, ii);
            c.fill(x + oi, y + j, x + l2, y + j + 1, color);
            c.fill(x + w - l2, y + j, x + w - oi, y + j + 1, color);
        }
    }

    public static void panel(DrawContext c, Theme t, int x, int y, int w, int h) {
        roundRect(c, x, y, w, h, t.radius, t.panel);
        roundRing(c, x, y, w, h, t.radius, t.edge);
    }

    // ------------------------------------------------------------ text
    public static void text(DrawContext c, TextRenderer tr, String s, int x, int y, int color) {
        c.drawText(tr, s, x, y, color, true);
    }

    public static void centered(DrawContext c, TextRenderer tr, String s, int cx, int y, int color) {
        c.drawText(tr, s, cx - tr.getWidth(s) / 2, y, color, true);
    }

    // ------------------------------------------------------------ colors
    public static int lerp(int a, int b, float t) {
        int aa = (int) (((a >>> 24) & 255) * (1 - t) + ((b >>> 24) & 255) * t);
        int r = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        int g = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        int bl = (int) ((a & 255) * (1 - t) + (b & 255) * t);
        return (aa << 24) | (r << 16) | (g << 8) | bl;
    }

    public static int withAlpha(int color, float mul) {
        int a = (int) (((color >>> 24) & 255) * mul);
        return (Math.max(0, Math.min(255, a)) << 24) | (color & 0xFFFFFF);
    }

    public static int hsv(float h, float s, float v) {
        h = h - (float) Math.floor(h);
        float r = 0, g = 0, b = 0;
        int i = (int) (h * 6);
        float f = h * 6 - i, p = v * (1 - s), q = v * (1 - f * s), t = v * (1 - (1 - f) * s);
        switch (i % 6) {
            case 0 -> { r = v; g = t; b = p; }
            case 1 -> { r = q; g = v; b = p; }
            case 2 -> { r = p; g = v; b = t; }
            case 3 -> { r = p; g = q; b = v; }
            case 4 -> { r = t; g = p; b = v; }
            default -> { r = v; g = p; b = q; }
        }
        return 0xFF000000 | ((int) (r * 255) << 16) | ((int) (g * 255) << 8) | (int) (b * 255);
    }

    // ------------------------------------------------------------ cursor glow
    public static void glow(DrawContext c, int mx, int my) {
        ClientSettings s = ModuleManager.CLIENT;
        if (s == null || !s.glow.get()) return;
        int col = s.glowColor.get();
        int R = s.glowSize.i();
        int layers = 9;
        int a = Math.max(1, (int) (((col >>> 24) & 255) * 0.05));
        int argb = (a << 24) | (col & 0xFFFFFF);
        for (int k = 0; k < layers; k++) {
            int rad = R * (layers - k) / layers;
            for (int dy = -rad; dy < rad; dy += 2) {
                int hw = (int) Math.sqrt((double) rad * rad - (double) dy * dy);
                c.fill(mx - hw, my + dy, mx + hw, my + dy + 2, argb);
            }
        }
    }

    // ------------------------------------------------------------ blur (menu background blur option)
    public static void pushBlur() {
        try {
            SimpleOption<Integer> opt = MinecraftClient.getInstance().options.getMenuBackgroundBlurriness();
            if (savedBlur == null) savedBlur = opt.getValue();
            opt.setValue(ModuleManager.CLIENT.blurValue());
        } catch (Throwable t) { t.printStackTrace(); }
    }

    public static void popBlur() {
        try {
            if (savedBlur != null) {
                MinecraftClient.getInstance().options.getMenuBackgroundBlurriness().setValue(savedBlur);
                savedBlur = null;
            }
        } catch (Throwable t) { t.printStackTrace(); }
    }
}
