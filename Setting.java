package zetrix.visual;

import java.util.List;

/** Числовая настройка функции (ползунок). */
public record Setting(String module, String key, String name, float min, float max, float def) {
    public static final List<Setting> ALL = List.of(
            new Setting("jump", "size", "Размер круга", 0.4f, 3f, 1f),
            new Setting("jump", "time", "Время расширения (тики)", 2f, 20f, 8f),
            new Setting("jump", "style", "Вид", 0f, 3f, 0f),
            new Setting("stars", "bright", "Яркость звёзд", 0.3f, 1.5f, 1f),
            new Setting("stars", "count", "Количество, % (меньше — выше FPS)", 20f, 100f, 100f),
            new Setting("auction", "minutes", "Напоминать каждые (мин)", 1f, 300f, 60f),
            new Setting("marker", "style", "Фигура", 0f, 4f, 0f),
            new Setting("marker", "size", "Размер", 0.6f, 2.5f, 1.1f),
            new Setting("hitwave", "style", "Фигура", 0f, 4f, 1f),
            new Setting("hitwave", "size", "Размах", 0.5f, 3f, 1.5f),
            new Setting("circle", "size", "Размер круга под целью", 0.5f, 3f, 1f),
            new Setting("crosshair", "length", "Длина линий", 1f, 12f, 4f),
            new Setting("crosshair", "gap", "Отступ от центра", 0f, 10f, 2f));

    public static List<Setting> of(String module) {
        return ALL.stream().filter(s -> s.module.equals(module)).toList();
    }

    public static float value(String module, String key) {
        for (Setting s : of(module)) if (s.key.equals(key)) return s.get();
        throw new IllegalArgumentException(module + "." + key);
    }

    public float get() {
        return Math.max(min, Math.min(max, Config.data.values.getOrDefault(module + "." + key, def)));
    }

    public void set(float v) {
        Config.data.values.put(module + "." + key, key.equals("style") ? Math.round(Math.max(min, Math.min(max, v)))
                : Math.round(Math.max(min, Math.min(max, v)) * 10) / 10f);
    }
}
