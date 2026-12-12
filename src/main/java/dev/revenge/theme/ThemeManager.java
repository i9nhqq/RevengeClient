package dev.revenge.theme;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.revenge.module.ModuleManager;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class ThemeManager {
    private static final List<Theme> THEMES = new ArrayList<>();
    private static final Theme FALLBACK = new Theme("Classic Dark", 0xE6141414, 0x33FFFFFF, 0xFFE5484D,
        0xFFFFFFFF, 0xFFB0B0B0, 0x22FFFFFF, 0x40FFFFFF, 4, 0);

    public static void init() {
        THEMES.clear();
        //                        name              panel       edge        accent      text        textDim     row         rowHover    radius blur
        THEMES.add(new Theme("Clear Glass",   0x33FFFFFF, 0x88FFFFFF, 0xFF8BD3FF, 0xFFFFFFFF, 0xC8FFFFFF, 0x1CFFFFFF, 0x38FFFFFF, 10, 9));
        THEMES.add(new Theme("iOS Glass",     0x40E8F1FF, 0xA6FFFFFF, 0xFF0A84FF, 0xFFFFFFFF, 0xBBFFFFFF, 0x26FFFFFF, 0x40FFFFFF, 16, 10));
        THEMES.add(new Theme("iOS Dark",      0xB31C1C1E, 0x44FFFFFF, 0xFF0A84FF, 0xFFFFFFFF, 0xB0FFFFFF, 0x26FFFFFF, 0x40FFFFFF, 14, 6));
        THEMES.add(new Theme("Midnight",      0xCC0B1020, 0x6638BDF8, 0xFF38BDF8, 0xFFFFFFFF, 0xB0C8D8F0, 0x22FFFFFF, 0x3838BDF8, 8, 4));
        THEMES.add(FALLBACK);
        loadUserThemes();
    }

    private static void loadUserThemes() {
        try {
            Path dir = FabricLoader.getInstance().getConfigDir().resolve("revengeclient").resolve("themes");
            if (!Files.exists(dir)) {
                Files.createDirectories(dir);
                Files.writeString(dir.resolve("example.json"),
                    "{\n  \"name\": \"My Theme (edit me)\",\n  \"panel\": \"#66202040\",\n  \"edge\": \"#99FFFFFF\",\n"
                  + "  \"accent\": \"#FFFF6EC7\",\n  \"text\": \"#FFFFFFFF\",\n  \"textDim\": \"#C0FFFFFF\",\n"
                  + "  \"row\": \"#22FFFFFF\",\n  \"rowHover\": \"#44FFFFFF\",\n  \"radius\": 12,\n  \"blur\": 8\n}\n");
            }
            File[] files = dir.toFile().listFiles((d, n) -> n.endsWith(".json"));
            if (files == null) return;
            for (File f : files) {
                try {
                    JsonObject o = JsonParser.parseString(Files.readString(f.toPath())).getAsJsonObject();
                    Theme t = Theme.fromJson(o, THEMES.get(0));
                    THEMES.removeIf(x -> x.name.equals(t.name));
                    THEMES.add(t);
                } catch (Exception e) { System.err.println("[RevengeClient] Bad theme file " + f.getName() + ": " + e); }
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static List<String> names() {
        List<String> n = new ArrayList<>();
        for (Theme t : THEMES) n.add(t.name);
        return n;
    }

    public static Theme current() {
        if (ModuleManager.CLIENT == null) return THEMES.get(0);
        String want = ModuleManager.CLIENT.theme.get();
        for (Theme t : THEMES) if (t.name.equals(want)) return t;
        return THEMES.get(0);
    }
}
