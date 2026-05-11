package me.demonslayer;

public enum BreathStyle {

    // 🆓 Бесплатные стили
    WATER("Вода", "§b", false, new String[]{
            "§7► Даш вперёд + замедление врага",
            "§7► Урон: средний | Скорость: высокая"
    }),
    FLAME("Огонь", "§c", false, new String[]{
            "§7► Взрыв огня вокруг тебя",
            "§7► Урон: высокий | Поджигает врагов"
    }),
    THUNDER("Гром", "§e", false, new String[]{
            "§7► Молниеносный рывок к врагу",
            "§7► Урон: высокий | Скорость: максимальная"
    }),
    WIND("Ветер", "§a", false, new String[]{
            "§7► Отбрасывает всех врагов вокруг",
            "§7► Урон: низкий | Контроль: высокий"
    }),
    STONE("Камень", "§8", false, new String[]{
            "§7► Броня + оглушение врага",
            "§7► Урон: средний | Защита: высокая"
    }),
    INSECT("Насекомое", "§d", false, new String[]{
            "§7► Яд + скорость передвижения",
            "§7► Урон: низкий | Яд: очень высокий"
    }),
    SERPENT("Змея", "§2", false, new String[]{
            "§7► Дезориентация и слабость врага",
            "§7► Урон: средний | Контроль: высокий"
    }),
    FLOWER("Цветок", "§d", false, new String[]{
            "§7► Лечение + скорость",
            "§7► Урон: низкий | Лечение: высокое"
    }),

    // 💎 Донат стили
    SUN("Солнце", "§6", true, new String[]{
            "§6§l★ ДОНАТ СТИЛЬ ★",
            "§7► Слепота + высокий урон",
            "§7► Самый мощный стиль охотника"
    }),
    MOON("Луна", "§5", true, new String[]{
            "§5§l★ ДОНАТ СТИЛЬ ★",
            "§7► Невидимость + критический урон",
            "§7► Эксклюзивный стиль демона"
    });

    private final String displayName;
    private final String color;
    private final boolean isDonation;
    private final String[] description;

    BreathStyle(String displayName, String color, boolean isDonation, String[] description) {
        this.displayName = displayName;
        this.color = color;
        this.isDonation = isDonation;
        this.description = description;
    }

    public String getDisplayName() { return displayName; }
    public String getColor() { return color; }
    public boolean isDonation() { return isDonation; }
    public String[] getDescription() { return description; }
    public String getColoredName() { return color + displayName; }
}
