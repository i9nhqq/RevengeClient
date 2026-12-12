package dev.revenge.hud;

import dev.revenge.module.ModuleManager;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffectInstance;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class PotionHud extends HudWidget {
    public PotionHud(int x, int y, boolean enabled) { super("Potion Effects", x, y, enabled); }

    private static String roman(int n) {
        String[] r = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
        return n > 0 && n < r.length ? r[n] : String.valueOf(n);
    }

    private List<String> lines() {
        List<String> out = new ArrayList<>();
        var p = mc().player;
        if (p != null) {
            List<StatusEffectInstance> list = new ArrayList<>(p.getStatusEffects());
            list.sort(Comparator.comparingInt(StatusEffectInstance::getDuration).reversed());
            for (StatusEffectInstance e : list) {
                // hide the fake night vision used by Fullbright
                if (ModuleManager.FULLBRIGHT != null && ModuleManager.FULLBRIGHT.enabled && e.getDuration() > 100_000) continue;
                String name = e.getEffectType().value().getName().getString();
                String lvl = e.getAmplifier() > 0 ? " " + roman(e.getAmplifier() + 1) : "";
                String time;
                if (e.isInfinite()) time = "inf";
                else { int s = e.getDuration() / 20; time = (s / 60) + ":" + String.format("%02d", s % 60); }
                out.add(name + lvl + "  " + time);
            }
        }
        if (out.isEmpty() && editing) { out.add("Speed II  1:30"); out.add("Strength  0:45"); }
        return out;
    }

    @Override protected boolean isVisible() { return !lines().isEmpty(); }

    @Override protected int contentW() {
        int w = 40;
        for (String s : lines()) w = Math.max(w, tr().getWidth(s));
        return w;
    }
    @Override protected int contentH() { return Math.max(1, lines().size()) * (tr().fontHeight + 2) - 2; }

    @Override protected void drawContent(DrawContext c, TextRenderer tr) {
        int yy = 0;
        for (String s : lines()) { styledText(c, tr, s, 0, yy); yy += tr.fontHeight + 2; }
    }
}
