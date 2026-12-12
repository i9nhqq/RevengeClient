package dev.revenge.gui;

import dev.revenge.config.Config;
import dev.revenge.module.Category;
import dev.revenge.module.Module;
import dev.revenge.module.ModuleManager;
import dev.revenge.sound.Sounds;
import dev.revenge.theme.Theme;
import dev.revenge.theme.ThemeManager;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.List;

/** Main menu (Right Shift): categories, modules, settings. */
public class ClickGuiScreen extends Screen implements RevengeScreen {
    private final Input in = new Input();
    private Category cat = Category.HUD;
    private Module selected;
    private double listScroll, setScroll, pendingScroll;
    private int listContent, setContent;

    public ClickGuiScreen() { super(Text.literal("RevengeClient")); }

    @Override protected void init() {
        Ui.pushBlur();
        Sounds.startAmbient();
        in.reset();
        if (selected == null) selectFirst();
    }

    @Override public void removed() { Ui.popBlur(); Config.save(); }
    @Override public boolean shouldPause() { return false; }

    @Override public boolean mouseScrolled(double mx, double my, double h, double v) {
        pendingScroll += v;
        return true;
    }

    @Override public void renderBackground(DrawContext c, int mx, int my, float d) {
        applyBlur(c);
        c.fill(0, 0, width, height, 0x22000000);
    }

    private void selectFirst() {
        List<Module> l = ModuleManager.in(cat);
        selected = l.isEmpty() ? null : l.get(0);
        setScroll = 0;
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        Theme t = ThemeManager.current();
        TextRenderer tr = textRenderer;
        in.update(client.getWindow().getHandle(), mx, my);
        renderBackground(c, mx, my, delta);

        int W = Math.min(440, width - 20), H = Math.min(280, height - 20);
        int x0 = (width - W) / 2, y0 = (height - H) / 2;
        Ui.panel(c, t, x0, y0, W, H);

        Ui.text(c, tr, "Revenge", x0 + 14, y0 + 11, t.accent);
        Ui.text(c, tr, "Client", x0 + 14 + tr.getWidth("Revenge "), y0 + 11, t.text);
        String hint = "Right Shift / Esc to close";
        Ui.text(c, tr, hint, x0 + W - 14 - tr.getWidth(hint), y0 + 11, t.textDim);

        // ------------------------------------------------ sidebar
        int sx = x0 + 10, sy = y0 + 32, sw = 84;
        for (Category k : Category.values()) {
            boolean hov = in.in(sx, sy, sw, 20);
            boolean sel = k == cat;
            Ui.roundRect(c, sx, sy, sw, 20, Math.min(6, t.radius / 2), sel ? Ui.withAlpha(t.accent, 0.55f) : hov ? t.rowHover : t.row);
            Ui.text(c, tr, k.label, sx + 8, sy + 6, t.text);
            if (hov && in.pressed && !sel) { cat = k; selectFirst(); listScroll = 0; Sounds.click(); }
            sy += 23;
        }
        // Edit HUD button
        int by = y0 + H - 30;
        boolean hovBtn = in.in(sx, by, sw, 20);
        Ui.roundRect(c, sx, by, sw, 20, Math.min(6, t.radius / 2), hovBtn ? t.accent : Ui.withAlpha(t.accent, 0.6f));
        Ui.centered(c, tr, "Edit HUD", sx + sw / 2, by + 6, 0xFFFFFFFF);
        if (hovBtn && in.pressed) { Sounds.click(); client.setScreen(new HudEditorScreen(this)); return; }

        // ------------------------------------------------ module list
        int lx = x0 + 102, ly = y0 + 32, lw = 128, lh = H - 42;
        List<Module> mods = ModuleManager.in(cat);
        boolean overList = in.in(lx, ly, lw, lh);
        boolean overSet = in.in(x0 + 238, ly, W - 248, lh);
        if (overList) listScroll -= pendingScroll * 14;
        if (overSet) setScroll -= pendingScroll * 14;
        pendingScroll = 0;
        listScroll = Math.max(0, Math.min(listScroll, Math.max(0, listContent - lh)));
        setScroll = Math.max(0, Math.min(setScroll, Math.max(0, setContent - lh)));

        c.enableScissor(lx, ly, lx + lw, ly + lh);
        int yy = ly - (int) listScroll;
        for (Module m : mods) {
            boolean vis = yy + 20 > ly && yy < ly + lh;
            if (vis) {
                boolean hov = in.in(lx, yy, lw, 20) && in.my >= ly && in.my < ly + lh;
                boolean sel = m == selected;
                Ui.roundRect(c, lx, yy, lw, 20, Math.min(6, t.radius / 2), sel ? t.rowHover : hov ? t.rowHover : t.row);
                if (sel) Ui.roundRect(c, lx, yy + 3, 2, 14, 1, t.accent);
                Ui.text(c, tr, m.name, lx + 8, yy + 6, m.enabled || !m.togglable ? t.text : t.textDim);
                int px = lx + lw - 30;
                if (m.togglable) {
                    Ui.roundRect(c, px, yy + 5, 24, 11, 5, m.enabled ? t.accent : Ui.withAlpha(t.text, 0.3f));
                    Ui.roundRect(c, m.enabled ? px + 14 : px + 2, yy + 6, 9, 9, 4, 0xFFFFFFFF);
                }
                if (hov && in.pressed) {
                    if (m.togglable && in.mx >= px - 2) m.toggle(); else { selected = m; setScroll = 0; }
                    Sounds.click();
                }
            }
            yy += 23;
        }
        listContent = yy - (ly - (int) listScroll);
        c.disableScissor();

        // ------------------------------------------------ settings
        int px = x0 + 238, pw = W - 248;
        if (selected != null) {
            Ui.text(c, tr, selected.name, px, ly - 1, t.accent);
            int cy = ly + 12;
            c.fill(px, cy - 2, px + pw, cy - 1, Ui.withAlpha(t.text, 0.2f));
            c.enableScissor(px, cy, px + pw, ly + lh);
            setContent = SettingsPanel.draw(c, tr, t, selected, this, px, cy - (int) setScroll, pw, cy, ly + lh, in);
            c.disableScissor();
        }

        Ui.glow(c, mx, my);
    }
}
