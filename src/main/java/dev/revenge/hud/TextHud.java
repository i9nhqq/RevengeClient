package dev.revenge.hud;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.util.function.Supplier;

/** A HUD element that shows text (use \n for several lines): FPS, ping, coordinates, reach... */
public class TextHud extends HudWidget {
    private final Supplier<String> text;

    public TextHud(String name, int x, int y, boolean enabled, Supplier<String> text) {
        super(name, x, y, enabled);
        this.text = text;
    }

    private String[] lines() { return text.get().split("\n"); }

    @Override protected int contentW() {
        int w = 10;
        for (String s : lines()) w = Math.max(w, tr().getWidth(s));
        return w;
    }
    @Override protected int contentH() { return lines().length * (tr().fontHeight + 1) - 1; }

    @Override protected void drawContent(DrawContext c, TextRenderer tr) {
        int yy = 0;
        for (String s : lines()) { styledText(c, tr, s, 0, yy); yy += tr.fontHeight + 1; }
    }
}
