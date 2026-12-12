package dev.revenge.module;

import dev.revenge.features.*;
import dev.revenge.hud.*;
import dev.revenge.theme.ThemeManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;

import java.util.ArrayList;
import java.util.List;

public final class ModuleManager {
    private static final List<Module> ALL = new ArrayList<>();

    public static ClientSettings CLIENT;
    public static Fullbright FULLBRIGHT;
    public static OwnNametag OWN_NAMETAG;
    public static HitColor HIT_COLOR;
    public static BlockOutline BLOCK_OUTLINE;
    public static TimeChanger TIME;
    public static WeatherChanger WEATHER;
    public static AutoMessage AUTO_MESSAGE;
    public static ScoreboardHud SCOREBOARD;
    public static BossbarHud BOSSBAR;

    public static void init() {
        MinecraftClient mc = MinecraftClient.getInstance();
        ThemeManager.init();

        // ---------------- HUD ----------------
        register(new TextHud("FPS", 6, 6, true, () -> mc.getCurrentFps() + " FPS"));
        register(new TextHud("Ping", 6, 26, true, () -> {
            if (mc.getNetworkHandler() == null || mc.player == null) return "0 ms";
            PlayerListEntry e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            return (e == null ? 0 : e.getLatency()) + " ms";
        }));
        register(new TextHud("Coordinates", 6, 46, true, () -> {
            if (mc.player == null) return "XYZ: -";
            return "XYZ: " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ();
        }));
        register(new TextHud("Reach", 6, 66, true, ReachTracker::text));
        register(new ArmorHud(6, 90, true));
        register(new KeystrokesHud(6, 176, true));
        register(new PotionHud(110, 6, false));
        register(new InventoryHud(110, 60, false));
        SCOREBOARD = new ScoreboardHud(true);
        register(SCOREBOARD);
        BOSSBAR = new BossbarHud(true);
        register(BOSSBAR);

        // ---------------- Visual ----------------
        FULLBRIGHT = new Fullbright();      register(FULLBRIGHT);
        BLOCK_OUTLINE = new BlockOutline(); register(BLOCK_OUTLINE);
        HIT_COLOR = new HitColor();         register(HIT_COLOR);
        OWN_NAMETAG = new OwnNametag();     register(OWN_NAMETAG);
        TIME = new TimeChanger();           register(TIME);
        WEATHER = new WeatherChanger();     register(WEATHER);

        // ---------------- Utility ----------------
        AUTO_MESSAGE = new AutoMessage();   register(AUTO_MESSAGE);

        // ---------------- Client ----------------
        CLIENT = new ClientSettings(ThemeManager.names());
        register(CLIENT);
    }

    public static void register(Module m) { ALL.add(m); }
    public static List<Module> all() { return ALL; }

    public static List<Module> in(Category c) {
        List<Module> out = new ArrayList<>();
        for (Module m : ALL) if (m.category == c) out.add(m);
        return out;
    }

    public static List<HudWidget> hudWidgets() {
        List<HudWidget> out = new ArrayList<>();
        for (Module m : ALL) if (m instanceof HudWidget h) out.add(h);
        return out;
    }

    public static void tick() {
        for (Module m : ALL) if (m.enabled) {
            try { m.onTick(); } catch (Throwable t) { t.printStackTrace(); }
        }
    }
}
