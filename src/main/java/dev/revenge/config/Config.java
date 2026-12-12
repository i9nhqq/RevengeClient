package dev.revenge.config;

import com.google.gson.*;
import dev.revenge.hud.HudWidget;
import dev.revenge.module.Module;
import dev.revenge.module.ModuleManager;
import dev.revenge.module.Setting;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("revengeclient.json");
    }

    public static void save() {
        try {
            JsonObject root = new JsonObject();
            for (Module m : ModuleManager.all()) {
                JsonObject o = new JsonObject();
                o.addProperty("enabled", m.enabled);
                if (m instanceof HudWidget h && h.placed) { o.addProperty("x", h.x); o.addProperty("y", h.y); }
                JsonObject s = new JsonObject();
                for (Setting<?> st : m.settings) s.add(st.name, st.save());
                o.add("settings", s);
                root.add(m.name, o);
            }
            Files.writeString(path(), GSON.toJson(root));
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static void load() {
        try {
            if (!Files.exists(path())) return;
            JsonObject root = JsonParser.parseString(Files.readString(path())).getAsJsonObject();
            for (Module m : ModuleManager.all()) {
                if (!root.has(m.name)) continue;
                JsonObject o = root.getAsJsonObject(m.name);
                try {
                    if (o.has("enabled") && m.togglable) m.enabled = o.get("enabled").getAsBoolean();
                    if (m instanceof HudWidget h && o.has("x") && o.has("y")) {
                        h.x = o.get("x").getAsInt();
                        h.y = o.get("y").getAsInt();
                        h.placed = true;
                    }
                    if (o.has("settings")) {
                        JsonObject s = o.getAsJsonObject("settings");
                        for (Setting<?> st : m.settings) {
                            try { if (s.has(st.name)) st.load(s.get(st.name)); } catch (Exception ignored) {}
                        }
                    }
                } catch (Exception e) { e.printStackTrace(); }
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
}
