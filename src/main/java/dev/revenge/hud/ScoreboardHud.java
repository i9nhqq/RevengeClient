package dev.revenge.hud;

import dev.revenge.module.Setting;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.scoreboard.*;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Custom sidebar scoreboard. While enabled, the vanilla one is hidden. */
public class ScoreboardHud extends HudWidget {
    public final Setting.Bool showScores = add(new Setting.Bool("Show scores", true));

    private record Line(Text name, String score) {}
    private Text title = Text.literal("Scoreboard");
    private final List<Line> lines = new ArrayList<>();

    public ScoreboardHud(boolean enabled) {
        super("Scoreboard", 0, 0, enabled);
        anchor = Anchor.MID_RIGHT;
        bgOpacity.set(0.4);
    }

    private void refresh() {
        lines.clear();
        var w = mc().world;
        if (w != null) {
            Scoreboard sb = w.getScoreboard();
            ScoreboardObjective obj = sb.getObjectiveForSlot(ScoreboardDisplaySlot.SIDEBAR);
            if (obj != null) {
                title = obj.getDisplayName();
                List<ScoreboardEntry> entries = new ArrayList<>();
                for (ScoreboardEntry e : sb.getScoreboardEntries(obj)) if (!e.hidden()) entries.add(e);
                entries.sort(Comparator.comparingInt(ScoreboardEntry::value).reversed());
                int n = 0;
                for (ScoreboardEntry e : entries) {
                    if (n++ >= 15) break;
                    Team team = sb.getScoreHolderTeam(e.owner());
                    lines.add(new Line(Team.decorateName(team, e.name()), Integer.toString(e.value())));
                }
            }
        }
        if (lines.isEmpty() && editing) {
            title = Text.literal("Scoreboard");
            lines.add(new Line(Text.literal("Example line 1"), "3"));
            lines.add(new Line(Text.literal("Example line 2"), "2"));
            lines.add(new Line(Text.literal("Example line 3"), "1"));
        }
    }

    @Override protected boolean isVisible() { refresh(); return !lines.isEmpty(); }

    @Override protected int contentW() {
        refresh();
        TextRenderer tr = tr();
        int w = tr.getWidth(title);
        for (Line l : lines) w = Math.max(w, tr.getWidth(l.name) + (showScores.get() ? 12 + tr.getWidth(l.score) : 0));
        return w;
    }
    @Override protected int contentH() { refresh(); return (lines.size() + 1) * (tr().fontHeight + 1) - 1; }

    @Override protected void drawContent(DrawContext c, TextRenderer tr) {
        refresh();
        int w = contentW();
        c.drawText(tr, title, (w - tr.getWidth(title)) / 2, 0, textColor.get(), shadow.get());
        int yy = tr.fontHeight + 1;
        for (Line l : lines) {
            c.drawText(tr, l.name, 0, yy, textColor.get(), shadow.get());
            if (showScores.get()) c.drawText(tr, l.score, w - tr.getWidth(l.score), yy, 0xFFFF5555, shadow.get());
            yy += tr.fontHeight + 1;
        }
    }
}
