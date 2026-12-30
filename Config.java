package zetrix.visual;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;
import java.util.*;

public class Config {
    public static final String[][] MODULES = {
        {"watermark", "Ватермарка"}, {"info", "FPS / Пинг / XYZ"},
        {"keys", "Клавиши WASD"}, {"armor", "Броня"},
        {"target", "Target HUD"}, {"crosshair", "Прицел"},
        {"hit", "Эффект удара"}, {"trail", "След"},
        {"halo", "Нимб"}, {"bright", "Яркость"},
        {"sprint", "Авто-спринт"}, {"zoom", "Зум (C)"},
        {"potions", "Эффекты зелий"}, {"inventory", "Инвентарь"},
        {"durability", "Прочность брони"}, {"cps", "CPS"},
        {"compass", "Компас"}, {"clock", "Часы"},
        {"server", "Сервер"}, {"session", "Время сессии"},
        {"biome", "Биом"}, {"modules", "Список функций"},
        {"jump", "Круги при прыжке"}, {"circle", "Круг под целью"},
        {"arrows", "След стрел"}, {"range", "Дистанция до цели"},
        {"durawarn", "Предупреждение о поломке"}, {"death", "Координаты смерти"},
        {"chunks", "Границы чанков"}, {"norain", "Без дождя"},
        {"nohurt", "Без тряски от урона"}, {"smooth", "Плавная камера"}, {"fov", "FOV 100"}, {"wallpaper", "Свои обои в меню"},
        {"photo", "Фото на экране"}, {"hitsound", "Звук удара"}, {"killfx", "Эффект убийства"}, {"combo", "Счётчик комбо"}, {"marks", "Метки (B / N)"}, {"hitmarker", "Маркер попадания"},
        {"damage", "Показ урона"}, {"autorun", "Авто-бег"}, {"bowzoom", "Авто-зум с луком"},
        {"totems", "Счётчик тотемов"}, {"speed", "Скорость"}, {"food", "Насыщение"},
        {"chinahat", "Китайская шляпа"}, {"ghosts", "Призраки вокруг цели"},
        {"hitboxes", "Хитбоксы"}, {"respawn", "Авто-возрождение"},
        {"binds", "Бинды команд (ПКМ)"}, {"refill", "Пополнение хотбара"}, {"lowhp", "Мало здоровья"},
        {"hungerwarn", "Напоминание о еде"}, {"invfull", "Инвентарь полон"},
        {"minimap", "Мини-карта"}, {"afk", "АФК-удар по мобам"}, {"notice", "Окно игроков рядом"}, {"elytra", "Полёт на элитрах"}, {"fall", "Опасное падение"},
        {"breaktime", "Напоминание отдохнуть"},
        {"shape", "Форма HUD"}, {"menuanim", "Анимация меню"}, {"hotbar", "Плавный хотбар"}, {"pauseanim", "Анимация паузы"},
        {"timeset", "Время суток"}, {"fireflies", "Светлячки"}, {"haze", "Дымка"},
        {"snowsteps", "Следы"}, {"freelook", "Обзор 360 (левый Alt)"},
        {"island", "Остров"}, {"coords", "Координаты"}, {"cooldowns", "Кулдауны"}, {"keybinds", "Мои клавиши"}, {"friendshud", "Друзья на экране"}, {"gps", "Стрелка GPS"}, {"notify", "Уведомления"}, {"chattime", "Время в чате"},
        {"arrowcount", "Счётчик стрел"}, {"ram", "Память"}, {"helditem", "Предмет в руке"}, {"slots", "Свободные слоты"},
        {"stars", "Звёздное небо"}, {"milkyway", "Млечный Путь"}, {"meteors", "Падающие звёзды"}, {"petals", "Лепестки"}, {"snowfall", "Снежинки"},
        {"spiral", "Спираль цели"}, {"bubbles", "Пузыри при ударе"}, {"worldfx", "Мировые частицы"}, {"fighttime", "Таймер боя"},
        {"light", "Уровень света"}, {"days", "День в мире"}, {"date", "Дата"},
        {"chunk", "Чанк"}, {"online", "Онлайн"}, {"lookblock", "Блок под прицелом"}, {"xplevel", "Опыт"}, {"hpnum", "Здоровье числом"}, {"armorpts", "Очки брони"}, {"axis", "Ось взгляда"}, {"gametime", "Часы мира"}, {"moon", "Фаза луны"}, {"hostiles", "Мобы рядом"},
        {"totemwarn", "Нет тотема"}, {"gapples", "Золотые яблоки"}, {"pearls", "Жемчуг"}, {"crystals", "Кристаллы"}, {"potions", "Взрывные зелья"}, {"xpbottles", "Пузырьки опыта"}, {"shieldcd", "Щит"}, {"targethp", "HP цели"}, {"targetdist", "Дальность цели"}, {"targetarmor", "Броня цели"}, {"targetitem", "Оружие цели"}, {"weakarmor", "Слабая броня"}, {"charge", "Заряд удара"}, {"bowcharge", "Натяжение лука"}, {"healhint", "Пора лечиться"}, {"effectend", "Эффект кончается"}, {"combohud", "Комбо на экране"}, {"hits", "Удары за сессию"}, {"deaths", "Смерти за сессию"}, {"combatwarn", "Не выходи из боя"}, {"auction", "Напомнить про аукцион"}, {"badge", "Значок Zv у ника"},
        {"marker", "Маркер цели"}, {"hitwave", "Волна при ударе"},
        {"food_count", "Запас еды"}, {"torches", "Факелы"}, {"diamonds", "Алмазы"}, {"iron", "Железо"}, {"goldore", "Золото"}, {"emeralds", "Изумруды"}, {"rockets", "Фейерверки"}, {"wings", "Прочность элитр"}, {"water", "Ведро воды"}, {"sleep", "Пора спать"},
        {"stardust", "Звёздная пыль"}, {"fireworks", "Искры в небе"}, {"paleleaves", "Бледные листья"}, {"blossom", "Пыльца"}, {"crimson", "Алые споры"}, {"warped", "Бирюзовые споры"}, {"glowsky", "Светящиеся огни"}, {"sparks", "Электроискры"}, {"ashfall", "Пепел"}, {"soulsky", "Души в небе"}, {"aurahearts", "Аура сердец"}, {"auranotes", "Музыкальная аура"}, {"auraflame", "Огненная аура"}, {"aurasoul", "Синее пламя"}, {"aurarunes", "Руны"}, {"auraportal", "Портальная аура"}, {"trailmagic", "Волшебный след"}, {"trailtotem", "След тотема"}, {"trailgreen", "Зелёный след"}, {"trailcloud", "Облачный след"}, {"wfire", "Огоньки у земли"}, {"wsnow", "Позёмка"}, {"wwax", "Золотая пыль"}, {"wcopper", "Медная пыль"}, {"wwhite", "Белые искры"}, {"wmycel", "Споры грибницы"}, {"wbubble", "Мыльные пузыри"}, {"wsmoke", "Лёгкий туман"}, {"wportal", "Магия мира"}, {"wdragon", "Дыхание дракона"}
    };
    public static final int[] COLORS = {0xFFFF5FA2, 0xFF9B6BFF, 0xFF4FC3FF, 0xFF5CE68A, 0xFFFFB84D, 0xFF39FF14, 0xFFFF4D4D, 0xFFFFE600, 0xFFE8E8F0};
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("zetrix_visual.json");

    public static class Bind {
        public int key;
        public String command = "";
    }
    public List<Bind> binds = new ArrayList<>();
    public Set<String> enabled = new HashSet<>(List.of("badge", "watermark", "info", "keys", "armor", "target", "hit", "zoom"));
    public int color = 0;
    public boolean blur = true;
    public int hitSound = 0, killStyle = 0, timeStyle = 2, hitStyle = 0, shape = 1, menuAnim = 0, hotbarSpeed = 1, stepStyle = 0;
    public String wallpaper = "mc:sunset", photo = "";
    public float handScale = 1f, fireDown = 0f;
    public Map<String, Float> values = new HashMap<>();
    public Map<String, float[]> pos = new HashMap<>();

    public static Config data = load();

    public static boolean on(String id) { return data.enabled.contains(id); }
    public static int accent() { return COLORS[Math.floorMod(data.color, COLORS.length)]; }

    private static Path slot(int n) { return FILE.resolveSibling("zetrix_profile_" + n + ".json"); }

    public static void saveSlot(int n) {
        try { Files.writeString(slot(n), new Gson().toJson(data)); }
        catch (Exception e) { e.printStackTrace(); }
    }

    public static void deleteSlot(int n) {
        try { Files.deleteIfExists(slot(n)); }
        catch (Exception e) { e.printStackTrace(); }
    }

    public static boolean loadSlot(int n) {
        try {
            Config c = new Gson().fromJson(Files.readString(slot(n)), Config.class);
            if (c == null || c.enabled == null) return false;
            data = c;
            save();
            return true;
        } catch (Exception e) { return false; }
    }

    private static Config load() {
        try {
            Config c = new Gson().fromJson(Files.readString(FILE), Config.class);
            if (c != null && c.enabled != null) return c;
        } catch (Exception ignored) { }
        return new Config();
    }

    public static void save() {
        try { Files.writeString(FILE, new Gson().toJson(data)); }
        catch (Exception e) { e.printStackTrace(); }
    }
}
