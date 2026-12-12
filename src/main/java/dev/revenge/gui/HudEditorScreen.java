package dev.revenge.gui;

import dev.revenge.config.Config;
import dev.revenge.hud.HudWidget;
import dev.revenge.module.ModuleManager;
import dev.revenge.theme.Theme;
import dev.revenge.theme.ThemeManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.List;

/** Drag HUD elements around; click one to edit its color / gradient / opacity / scale... */
public class HudEditorScreen extends Screen implements RevengeScreen {
    private static final int PANEL_W = 190;

    private final Screen parent;
    private final Input in = new Input();
    private HudWidget selected, dragging;
    private int dragDX, dragDY, panelH = 40;
    private double scroll, pendingScroll;

    public HudEditorScreen(Screen parent) {
        super(Text.literal("HUD Editor"));
        this.parent = parent;
    }

    @Override protected void init() {
        Ui.pushBlur();
        HudWidget.editing = true;
        in.reset();
    }

    @Override public void removed() { HudWidget.editing = false; Ui.popBlur(); Config.save(); }
    @Override public boolean shouldPause() { return false; }
    @Override public void close() { client.setScreen(parent); }

    @Override public boolean mouseScrolled(double mx, double my, double h, double v) {
        pendingScroll += v;
        return true;
    }

    @Override public void renderBackground(DrawContext c, int mx, int my, float d) {
        applyBlur(c);
        c.fill(0, 0, width, height, 0x44000000);
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        Theme t = ThemeManager.current();
        in.update(client.getWindow().getHandle(), mx, my);
        renderBackground(c, mx, my, delta);

        int px = width - PANEL_W - 8, py = 8;
        int maxH = height - 16;
        boolean overPanel = selected != null && in.in(px, py, PANEL_W, Math.min(panelH, maxH));
        List<HudWidget> widgets = ModuleManager.hudWidgets();

        // pick + drag
        if (in.pressed && !overPanel) {
            HudWidget hit = null;
            for (HudWidget w : widgets) if (w.contains(mx, my)) hit = w;
            if (hit != null) {
                selected = hit; dragging = hit; dragDX = mx - hit.x; dragDY = my - hit.y; scroll = 0;
            }
        }
        if (!in.down) dragging = null;
        if (dragging != null) {
            dragging.placed = true;
            dragging.x = Math.max(0, Math.min(width - dragging.getWidth(), mx - dragDX));
            dragging.y = Math.max(0, Math.min(height - dragging.getHeight(), my - dragDY));
        }

        // widgets + outlines
        for (HudWidget w : widgets) {
            w.render(c);
            int col = w == selected ? t.accent : w.enabled ? 0x88FFFFFF : 0x88FF5555;
            int x1 = w.x, y1 = w.y, x2 = w.x + w.getWidth(), y2 = w.y + w.getHeight();
            c.fill(x1 - 1, y1 - 1, x2 + 1, y1, col);
            c.fill(x1 - 1, y2, x2 + 1, y2 + 1, col);
            c.fill(x1 - 1, y1, x1, y2, col);
            c.fill(x2, y1, x2 + 1, y2, col);
        }

        Ui.centered(c, textRenderer, "Drag elements. Click one to edit it. Esc = back.", width / 2, 8, t.text);
        Ui.centered(c, textRenderer, "Red outline = turned off (select it and enable it in the panel).", width / 2, 20, t.textDim);

        if (selected != null) {
            int h = Math.min(panelH, maxH);
            Ui.panel(c, t, px, py, PANEL_W, h);
            Ui.text(c, textRenderer, selected.name, px + 8, py + 7, t.accent);
            if (in.in(px, py, PANEL_W, h)) scroll -= pendingScroll * 14;
            pendingScroll = 0;
            scroll = Math.max(0, Math.min(scroll, Math.max(0, panelH - h)));
            int top = py + 20;
            c.enableScissor(px, top, px + PANEL_W, py + h - 4);
            int used = SettingsPanel.draw(c, textRenderer, t, selected, this,
                px + 6, top - (int) scroll, PANEL_W - 12, top, py + h - 4, in);
            c.disableScissor();
            panelH = used + 28;
        } else {
            pendingScroll = 0;
        }

        Ui.glow(c, mx, my);
    }
}
