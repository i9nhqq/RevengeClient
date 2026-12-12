package dev.revenge.gui;

import dev.revenge.module.Module;
import dev.revenge.module.Setting;
import dev.revenge.sound.Sounds;
import dev.revenge.theme.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

import java.util.HashSet;
import java.util.Set;

/** Draws + handles the settings of one module (shared by the Click GUI and the HUD editor). */
public final class SettingsPanel {
    public static final int ROW = 18;

    private static Object dragOwner;
    private static int dragCh;
    private static final Set<Setting<?>> expanded = new HashSet<>();

    private SettingsPanel() {}

    /** @return the content height used (for scrolling). */
    public static int draw(DrawContext c, TextRenderer tr, Theme t, Module m, Screen screen,
                           int x, int y0, int w, int clipTop, int clipBottom, Input in) {
        if (!in.down) dragOwner = null;
        int y = y0;
        if (m.togglable) {
            y = boolRow(c, tr, t, "Enabled", m.enabled, x, y, w, clipTop, clipBottom, in, m::toggle);
        }
        for (Setting<?> s : m.settings) {
            if (s instanceof Setting.Bool b) {
                y = boolRow(c, tr, t, b.name, b.get(), x, y, w, clipTop, clipBottom, in, () -> b.set(!b.get()));
            } else if (s instanceof Setting.Num n) {
                y = numRow(c, tr, t, n, x, y, w, clipTop, clipBottom, in);
            } else if (s instanceof Setting.Color col) {
                y = colorRow(c, tr, t, col, x, y, w, clipTop, clipBottom, in);
            } else if (s instanceof Setting.Text tx) {
                y = textRow(c, tr, t, tx, screen, x, y, w, clipTop, clipBottom, in);
            } else if (s instanceof Setting.Choice ch) {
                y = choiceRow(c, tr, t, ch, x, y, w, clipTop, clipBottom, in);
            }
        }
        return y - y0;
    }

    // ---------------------------------------------------------------- helpers
    private static boolean vis(int y, int top, int bottom) { return y + ROW > top && y < bottom; }

    private static boolean hit(Input in, int x, int y, int w, int h, int top, int bottom) {
        return in.in(x, y, w, h) && in.my >= top && in.my < bottom;
    }

    private static void rowBg(DrawContext c, Theme t, int x, int y, int w, boolean hover) {
        Ui.roundRect(c, x, y, w, ROW - 2, Math.min(5, t.radius / 2), hover ? t.rowHover : t.row);
    }

    private static String trim(TextRenderer tr, String s, int maxW) {
        if (tr.getWidth(s) <= maxW) return s;
        while (s.length() > 1 && tr.getWidth(s + "...") > maxW) s = s.substring(0, s.length() - 1);
        return s + "...";
    }

    /** Slider: returns new 0..1 fraction while dragging, else null. */
    private static Double slider(DrawContext c, Theme t, Input in, Object owner, int ch,
                                 int sx, int ty, int sw, double frac, boolean allowed) {
        boolean hov = allowed && in.in(sx - 3, ty - 5, sw + 6, 14);
        if (hov && in.pressed) { dragOwner = owner; dragCh = ch; }
        Double result = null;
        if (dragOwner == owner && dragCh == ch && in.down) {
            frac = Math.max(0, Math.min(1, (in.mx - sx) / (double) sw));
            result = frac;
        }
        Ui.roundRect(c, sx, ty, sw, 4, 2, Ui.withAlpha(t.text, 0.3f));
        Ui.roundRect(c, sx, ty, (int) (sw * frac), 4, 2, t.accent);
        Ui.roundRect(c, sx + (int) (sw * frac) - 4, ty - 2, 8, 8, 4, 0xFFFFFFFF);
        return result;
    }

    // ---------------------------------------------------------------- rows
    private static int boolRow(DrawContext c, TextRenderer tr, Theme t, String label, boolean value,
                               int x, int y, int w, int top, int bottom, Input in, Runnable toggle) {
        if (vis(y, top, bottom)) {
            boolean hov = hit(in, x, y, w, ROW - 2, top, bottom);
            rowBg(c, t, x, y, w, hov);
            Ui.text(c, tr, label, x + 6, y + 4, t.text);
            int px = x + w - 30;
            Ui.roundRect(c, px, y + 3, 24, 11, 5, value ? t.accent : Ui.withAlpha(t.text, 0.3f));
            Ui.roundRect(c, value ? px + 14 : px + 2, y + 4, 9, 9, 4, 0xFFFFFFFF);
            if (hov && in.pressed) { toggle.run(); Sounds.click(); }
        }
        return y + ROW;
    }

    private static int numRow(DrawContext c, TextRenderer tr, Theme t, Setting.Num n,
                              int x, int y, int w, int top, int bottom, Input in) {
        if (vis(y, top, bottom)) {
            boolean hov = hit(in, x, y, w, ROW - 2, top, bottom);
            rowBg(c, t, x, y, w, hov);
            Ui.text(c, tr, n.name, x + 6, y + 4, t.text);
            int sx = x + w - 100, sw = 62;
            double frac = (n.get() - n.min) / (n.max - n.min);
            Double nf = slider(c, t, in, n, 0, sx, y + 7, sw, frac, hov || dragOwner == n);
            if (nf != null) n.set(n.min + nf * (n.max - n.min));
            String v = (n.max - n.min) >= 20 ? String.valueOf(Math.round(n.get())) : String.format("%.2f", n.get());
            Ui.text(c, tr, v, x + w - 32, y + 4, t.textDim);
        }
        return y + ROW;
    }

    private static int colorRow(DrawContext c, TextRenderer tr, Theme t, Setting.Color col,
                                int x, int y, int w, int top, int bottom, Input in) {
        boolean open = expanded.contains(col);
        if (vis(y, top, bottom)) {
            boolean hov = hit(in, x, y, w, ROW - 2, top, bottom);
            rowBg(c, t, x, y, w, hov);
            Ui.text(c, tr, col.name, x + 6, y + 4, t.text);
            Ui.roundRect(c, x + w - 30, y + 3, 24, 11, 3, 0xFF202020);
            Ui.roundRect(c, x + w - 29, y + 4, 22, 9, 2, col.get());
            if (hov && in.pressed) {
                if (open) expanded.remove(col); else expanded.add(col);
                Sounds.click();
            }
        }
        y += ROW;
        if (open) {
            String[] names = {"R", "G", "B", "A"};
            int[] shifts = {16, 8, 0, 24};
            for (int i = 0; i < 4; i++) {
                if (y + 14 > top && y < bottom) {
                    int cur = (col.get() >> shifts[i]) & 255;
                    Ui.roundRect(c, x + 4, y, w - 8, 13, 4, t.row);
                    Ui.text(c, tr, names[i], x + 9, y + 3, t.textDim);
                    boolean inClip = in.my >= top && in.my < bottom;
                    Double nf = slider(c, t, in, col, i + 1, x + 24, y + 5, w - 66, cur / 255.0, inClip);
                    if (nf != null) {
                        int v = (int) Math.round(nf * 255);
                        col.set((col.get() & ~(255 << shifts[i])) | (v << shifts[i]));
                    }
                    Ui.text(c, tr, String.valueOf(cur), x + w - 34, y + 3, t.textDim);
                }
                y += 14;
            }
            y += 2;
        }
        return y;
    }

    private static int textRow(DrawContext c, TextRenderer tr, Theme t, Setting.Text tx, Screen screen,
                               int x, int y, int w, int top, int bottom, Input in) {
        if (vis(y, top, bottom)) {
            boolean hov = hit(in, x, y, w, ROW - 2, top, bottom);
            rowBg(c, t, x, y, w, hov);
            Ui.text(c, tr, tx.name, x + 6, y + 4, t.text);
            String v = trim(tr, tx.get().isEmpty() ? "(empty)" : tx.get(), 70);
            Ui.text(c, tr, v, x + w - 6 - tr.getWidth(v), y + 4, t.accent);
            if (hov && in.pressed) {
                Sounds.click();
                MinecraftClient.getInstance().setScreen(new TextEditScreen(screen, tx));
            }
        }
        return y + ROW;
    }

    private static int choiceRow(DrawContext c, TextRenderer tr, Theme t, Setting.Choice ch,
                                 int x, int y, int w, int top, int bottom, Input in) {
        if (vis(y, top, bottom)) {
            boolean hov = hit(in, x, y, w, ROW - 2, top, bottom);
            rowBg(c, t, x, y, w, hov);
            Ui.text(c, tr, ch.name, x + 6, y + 4, t.text);
            String v = "< " + trim(tr, ch.get(), 80) + " >";
            Ui.text(c, tr, v, x + w - 6 - tr.getWidth(v), y + 4, t.accent);
            if (hov && in.pressed) {
                // click the left half of the value = previous, anywhere else = next
                int vx = x + w - 6 - tr.getWidth(v);
                ch.cycle(in.mx >= vx && in.mx < vx + tr.getWidth(v) / 2 ? -1 : 1);
                Sounds.click();
            }
        }
        return y + ROW;
    }
}
