package dev.revenge.module;

import java.util.ArrayList;
import java.util.List;

public abstract class Module {
    public final String name;
    public final Category category;
    public boolean enabled;
    /** false = no on/off switch is shown (e.g. the Client settings page). */
    public boolean togglable = true;
    public final List<Setting<?>> settings = new ArrayList<>();

    protected Module(String name, Category category, boolean enabled) {
        this.name = name;
        this.category = category;
        this.enabled = enabled;
    }

    protected <S extends Setting<?>> S add(S s) { settings.add(s); return s; }

    public void toggle() { setEnabled(!enabled); }

    public void setEnabled(boolean e) {
        if (e == enabled) return;
        enabled = e;
        try { if (e) onEnable(); else onDisable(); } catch (Throwable t) { t.printStackTrace(); }
    }

    public void onEnable() {}
    public void onDisable() {}
    public void onTick() {}
}
