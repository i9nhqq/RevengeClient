package dev.revenge.hud;

import dev.revenge.gui.Ui;
import dev.revenge.mixin.BossBarHudAccessor;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.ClientBossBar;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/** Custom boss bar. While enabled, the vanilla one is hidden. */
public class BossbarHud extends HudWidget {
    private static final int BAR_W = 182;

    public BossbarHud(boolean enabled) {
        super("Bossbar", 0, 0, enabled);
        anchor = Anchor.TOP_CENTER;
        bgOpacity.set(0.0);
    }

    private record Bar(Text name, float pct, int color) {}

    private static int colorOf(ClientBossBar b) {
        return switch (b.getColor()) {
            case PINK -> 0xFFF5619A;
            case BLUE -> 0xFF4C8BFF;
            case RED -> 0xFFFF5555;
            case GREEN -> 0xFF55FF55;
            case YELLOW -> 0xFFFFE04D;
            case PURPLE -> 0xFFAA55FF;
            default -> 0xFFFFFFFF;
        };
    }

    private List<Bar> bars() {
        List<Bar> out = new ArrayList<>();
        try {
            var hud = mc().inGameHud.getBossBarHud();
            for (ClientBossBar b : ((BossBarHudAccessor) hud).revGetBossBars().values()) {
                out.add(new Bar(b.getName(), b.getPercent(), colorOf(b)));
                if (out.size() >= 4) break;
            }
        } catch (Throwable t) { /* ignore */ }
        if (out.isEmpty() && editing) out.add(new Bar(Text.literal("Boss Bar"), 0.6f, 0xFFAA55FF));
        return out;
    }

    @Override protected boolean isVisible() { return !bars().isEmpty(); }
    @Override protected int contentW() { return BAR_W; }
    @Override protected int contentH() { return Math.max(1, bars().size()) * (tr().fontHeight + 9) - 3; }

    @Override protected void drawContent(DrawContext c, TextRenderer tr) {
        int yy = 0;
        for (Bar b : bars()) {
            c.drawText(tr, b.name, (BAR_W - tr.getWidth(b.name)) / 2, yy, textColor.get(), shadow.get());
            int by = yy + tr.fontHeight + 1;
            Ui.roundRect(c, 0, by, BAR_W, 5, 2, 0x88000000);
            int fw = (int) (BAR_W * Math.max(0, Math.min(1, b.pct)));
            Ui.roundRect(c, 0, by, fw,
                5, 2, gradient.get() ? Ui.lerp(b.color, gradientEnd.get(), 0.5f) : b.color);
            yy += tr.fontHeight + 9;
        }
    }
}
