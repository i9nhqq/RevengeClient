package dev.revenge.theme;

import com.google.gson.JsonObject;

public final class Theme {
    public final String name;
    public final int panel, edge, accent, text, textDim, row, rowHover, radius, blur;

    public Theme(String name, int panel, int edge, int accent, int text, int textDim,
                 int row, int rowHover, int radius, int blur) {
        this.name = name; this.panel = panel; this.edge = edge; this.accent = accent;
        this.text = text; this.textDim = textDim; this.row = row; this.rowHover = rowHover;
        this.radius = radius; this.blur = blur;
    }

    public static Theme fromJson(JsonObject o, Theme base) {
        return new Theme(
            o.has("name") ? o.get("name").getAsString() : base.name,
            col(o, "panel", base.panel), col(o, "edge", base.edge), col(o, "accent", base.accent),
            col(o, "text", base.text), col(o, "textDim", base.textDim),
            col(o, "row", base.row), col(o, "rowHover", base.rowHover),
            o.has("radius") ? o.get("radius").getAsInt() : base.radius,
            o.has("blur") ? o.get("blur").getAsInt() : base.blur);
    }

    /** Accepts "#AARRGGBB" or "#RRGGBB". */
    private static int col(JsonObject o, String key, int def) {
        if (!o.has(key)) return def;
        String s = o.get(key).getAsString().replace("#", "").trim();
        if (s.length() == 6) s = "FF" + s;
        try { return (int) Long.parseLong(s, 16); } catch (Exception e) { return def; }
    }
}
