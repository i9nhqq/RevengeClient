package dev.revenge.module;

public enum Category {
    HUD("HUD"), VISUAL("Visual"), UTILITY("Utility"), CLIENT("Client");

    public final String label;
    Category(String label) { this.label = label; }
}
