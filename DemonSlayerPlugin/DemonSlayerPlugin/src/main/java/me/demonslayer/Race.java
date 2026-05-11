package me.demonslayer;

public enum Race {
    SLAYER("Охотник", "§e"),
    DEMON("Демон", "§c"),
    HASHIRA("Хашира", "§6");

    private final String displayName;
    private final String color;

    Race(String displayName, String color) {
        this.displayName = displayName;
        this.color = color;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getColor() {
        return color;
    }

    public String getColoredName() {
        return color + displayName;
    }
}
