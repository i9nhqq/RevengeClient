package dev.revenge.module;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.List;

public abstract class Setting<T> {
    public final String name;
    protected T value;

    protected Setting(String name, T value) { this.name = name; this.value = value; }

    public T get() { return value; }
    public void set(T v) { this.value = v; }
    public abstract JsonElement save();
    public abstract void load(JsonElement e);

    public static class Bool extends Setting<Boolean> {
        public Bool(String n, boolean v) { super(n, v); }
        public JsonElement save() { return new JsonPrimitive(value); }
        public void load(JsonElement e) { value = e.getAsBoolean(); }
    }

    public static class Num extends Setting<Double> {
        public final double min, max;
        public Num(String n, double v, double min, double max) { super(n, v); this.min = min; this.max = max; }
        @Override public void set(Double v) { value = Math.max(min, Math.min(max, v)); }
        public float f() { return value.floatValue(); }
        public int i() { return (int) Math.round(value); }
        public JsonElement save() { return new JsonPrimitive(value); }
        public void load(JsonElement e) { set(e.getAsDouble()); }
    }

    /** ARGB color stored as int (alpha included). */
    public static class Color extends Setting<Integer> {
        public Color(String n, int argb) { super(n, argb); }
        public JsonElement save() { return new JsonPrimitive(value); }
        public void load(JsonElement e) { value = e.getAsInt(); }
    }

    public static class Text extends Setting<String> {
        public Text(String n, String v) { super(n, v); }
        public JsonElement save() { return new JsonPrimitive(value); }
        public void load(JsonElement e) { value = e.getAsString(); }
    }

    public static class Choice extends Setting<String> {
        public final List<String> options;
        public Choice(String n, String def, List<String> options) { super(n, def); this.options = options; }
        public void cycle(int dir) {
            int i = Math.max(0, options.indexOf(value));
            value = options.get(Math.floorMod(i + dir, options.size()));
        }
        public JsonElement save() { return new JsonPrimitive(value); }
        public void load(JsonElement e) { String s = e.getAsString(); if (options.contains(s)) value = s; }
    }
}
