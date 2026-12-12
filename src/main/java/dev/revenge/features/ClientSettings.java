package dev.revenge.features;

import dev.revenge.module.Category;
import dev.revenge.module.Module;
import dev.revenge.module.Setting;
import dev.revenge.theme.ThemeManager;

import java.util.List;

/** Menu look & feel: theme, blur, sounds, cursor glow. */
public class ClientSettings extends Module {
    public final Setting.Choice theme;
    public final Setting.Bool useThemeBlur = add(new Setting.Bool("Theme blur", true));
    public final Setting.Num blur = add(new Setting.Num("Blur strength", 6, 0, 10));
    public final Setting.Bool uiSounds = add(new Setting.Bool("Click sounds", true));
    public final Setting.Num clickVolume = add(new Setting.Num("Click volume", 0.7, 0, 1));
    public final Setting.Bool music = add(new Setting.Bool("Menu music", true));
    public final Setting.Num musicVolume = add(new Setting.Num("Music volume", 0.35, 0, 1));
    public final Setting.Bool glow = add(new Setting.Bool("Cursor glow", true));
    public final Setting.Num glowSize = add(new Setting.Num("Glow size", 55, 20, 120));
    public final Setting.Color glowColor = add(new Setting.Color("Glow color", 0xFFBFE3FF));

    public ClientSettings(List<String> themeNames) {
        super("Client Settings", Category.CLIENT, true);
        togglable = false;
        theme = new Setting.Choice("Theme", "Clear Glass", themeNames);
        settings.add(0, theme);
    }

    public int blurValue() {
        return useThemeBlur.get() ? ThemeManager.current().blur : blur.i();
    }
}
