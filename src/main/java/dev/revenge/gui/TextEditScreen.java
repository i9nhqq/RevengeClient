package dev.revenge.gui;

import dev.revenge.config.Config;
import dev.revenge.module.Setting;
import dev.revenge.theme.Theme;
import dev.revenge.theme.ThemeManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/** Small screen to type a text setting (uses the vanilla text field). */
public class TextEditScreen extends Screen implements RevengeScreen {
    private final Screen parent;
    private final Setting.Text setting;
    private TextFieldWidget field;

    public TextEditScreen(Screen parent, Setting.Text setting) {
        super(Text.literal("Edit " + setting.name));
        this.parent = parent;
        this.setting = setting;
    }

    @Override protected void init() {
        Ui.pushBlur();
        field = new TextFieldWidget(textRenderer, width / 2 - 120, height / 2 - 10, 240, 20, Text.literal(setting.name));
        field.setMaxLength(256);
        field.setText(setting.get());
        field.setChangedListener(setting::set);
        addDrawableChild(field);
        setInitialFocus(field);
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
            .dimensions(width / 2 - 50, height / 2 + 20, 100, 20).build());
    }

    @Override public void removed() { Ui.popBlur(); Config.save(); }
    @Override public boolean shouldPause() { return false; }
    @Override public void close() { client.setScreen(parent); }

    @Override public void renderBackground(DrawContext c, int mx, int my, float d) {
        applyBlur(c);
        c.fill(0, 0, width, height, 0x33000000);
    }

    @Override public void render(DrawContext c, int mx, int my, float delta) {
        Theme t = ThemeManager.current();
        renderBackground(c, mx, my, delta);
        Ui.panel(c, t, width / 2 - 140, height / 2 - 50, 280, 105);
        Ui.centered(c, textRenderer, setting.name, width / 2, height / 2 - 40, t.accent);
        super.render(c, mx, my, delta);
        Ui.glow(c, mx, my);
    }
}
