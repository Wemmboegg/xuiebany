package ru.wizorigins;

public enum MageClass {
    ARCANE("Чародей", 0xFFB45CFF, "Пассивно: скорость и ночное зрение", "G: рывок-телепорт вперёд", 8),
    FIRE("Пиромант", 0xFFFF7A30, "Пассивно: огнестойкость и сила", "G: поджечь врагов вокруг", 12),
    FROST("Криомант", 0xFF5FD8FF, "Пассивно: сопротивление урону", "G: заморозить врагов вокруг", 12),
    NATURE("Друид", 0xFF62E06B, "Пассивно: прыгучесть и медленное падение", "G: исцелить себя", 20);

    public final String title, passive, active;
    public final int color, cooldown;

    MageClass(String title, int color, String passive, String active, int cooldown) {
        this.title = title;
        this.color = color;
        this.passive = passive;
        this.active = active;
        this.cooldown = cooldown;
    }

    public static MageClass byName(String name) {
        for (MageClass c : values()) if (c.name().equals(name)) return c;
        return null;
    }
}
