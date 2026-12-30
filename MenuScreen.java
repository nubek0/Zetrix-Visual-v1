package zetrix.visual;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import java.util.*;

public class MenuScreen extends Screen {
    private static final int SIDE = 100, CARD = 27, STEP = 30;
    private static final Map<String, String> DESC = Map.ofEntries(
        Map.entry("island", "Название, FPS, пинг, время"),
        Map.entry("coords", "С пересчётом для Ада"),
        Map.entry("cooldowns", "Перезарядка предметов"),
        Map.entry("keybinds", "Зум и обзор 360"),
        Map.entry("friendshud", "Кто в сети и где"),
        Map.entry("gps", "Назад к точке или смерти"),
        Map.entry("notify", "Что включил и выключил"),
        Map.entry("chattime", "У сообщений сервера"),
        Map.entry("arrowcount", "Сколько стрел осталось"),
        Map.entry("ram", "Сколько ОЗУ занято"),
        Map.entry("helditem", "Прочность или количество"),
        Map.entry("slots", "Место в инвентаре"),
        Map.entry("stars", "Видно ночью"),
        Map.entry("milkyway", "Нужны «Звёздное небо»"),
        Map.entry("meteors", "Нужны «Звёздное небо»"),
        Map.entry("petals", "Летят с неба"),
        Map.entry("snowfall", "Тихий снег вокруг"),
        Map.entry("spiral", "Вьётся вокруг цели"),
        Map.entry("bubbles", "Всплеск у цели"),
        Map.entry("worldfx", "Искорки по всему миру"),
        Map.entry("fighttime", "Секунды после удара"),
        Map.entry("light", "Где могут появиться мобы"),
        Map.entry("days", "Возраст мира в днях"),
        Map.entry("date", "Сегодняшнее число"),
        Map.entry("chunk", "Номер чанка и место в нём"),
        Map.entry("online", "Игроков на сервере"),
        Map.entry("lookblock", "Что это за блок"),
        Map.entry("xplevel", "Уровень и прогресс"),
        Map.entry("hpnum", "С жёлтыми сердцами"),
        Map.entry("armorpts", "Защита от 0 до 20"),
        Map.entry("axis", "Куда растут X и Z"),
        Map.entry("gametime", "Время в игре"),
        Map.entry("moon", "Какая сегодня луна"),
        Map.entry("hostiles", "Враждебные в 16 блоках"),
        Map.entry("totemwarn", "Тотем не в левой руке"),
        Map.entry("gapples", "Обычные и зачарованные"),
        Map.entry("pearls", "Сколько осталось"),
        Map.entry("crystals", "Кристаллы и обсидиан"),
        Map.entry("potions", "Сколько осталось"),
        Map.entry("xpbottles", "Для починки"),
        Map.entry("shieldcd", "Сбит или готов"),
        Map.entry("targethp", "Здоровье противника"),
        Map.entry("targetdist", "Блоков до противника"),
        Map.entry("targetarmor", "Прочность по частям"),
        Map.entry("targetitem", "Что в руке"),
        Map.entry("weakarmor", "Самая изношенная часть"),
        Map.entry("charge", "Готовность в процентах"),
        Map.entry("bowcharge", "В процентах"),
        Map.entry("healhint", "Мало HP и есть яблоко"),
        Map.entry("effectend", "Меньше 10 секунд"),
        Map.entry("combohud", "Удары подряд"),
        Map.entry("hits", "Общий счётчик"),
        Map.entry("deaths", "Счётчик"),
        Map.entry("combatwarn", "15 секунд после удара"),
        Map.entry("auction", "Пора проверить лоты"),
        Map.entry("stardust", "В небе над тобой"),
        Map.entry("fireworks", "В небе над тобой"),
        Map.entry("paleleaves", "В небе над тобой"),
        Map.entry("blossom", "В небе над тобой"),
        Map.entry("crimson", "В небе над тобой"),
        Map.entry("warped", "В небе над тобой"),
        Map.entry("glowsky", "В небе над тобой"),
        Map.entry("sparks", "В небе над тобой"),
        Map.entry("ashfall", "В небе над тобой"),
        Map.entry("soulsky", "В небе над тобой"),
        Map.entry("aurahearts", "Вокруг тебя"),
        Map.entry("auranotes", "Вокруг тебя"),
        Map.entry("auraflame", "Вокруг тебя"),
        Map.entry("aurasoul", "Вокруг тебя"),
        Map.entry("aurarunes", "Вокруг тебя"),
        Map.entry("auraportal", "Вокруг тебя"),
        Map.entry("trailmagic", "За тобой при ходьбе"),
        Map.entry("trailtotem", "За тобой при ходьбе"),
        Map.entry("trailgreen", "За тобой при ходьбе"),
        Map.entry("trailcloud", "За тобой при ходьбе"),
        Map.entry("wfire", "По местности вокруг"),
        Map.entry("wsnow", "По местности вокруг"),
        Map.entry("wwax", "По местности вокруг"),
        Map.entry("wcopper", "По местности вокруг"),
        Map.entry("wwhite", "По местности вокруг"),
        Map.entry("wmycel", "По местности вокруг"),
        Map.entry("wbubble", "По местности вокруг"),
        Map.entry("wsmoke", "По местности вокруг"),
        Map.entry("wportal", "По местности вокруг"),
        Map.entry("wdragon", "По местности вокруг"),
        Map.entry("food_count", "Сколько еды с собой"),
        Map.entry("torches", "Сколько осталось"),
        Map.entry("diamonds", "В инвентаре"),
        Map.entry("iron", "Слитки и сырое"),
        Map.entry("goldore", "Слитки и сырое"),
        Map.entry("emeralds", "Для торговли"),
        Map.entry("rockets", "Для элитр"),
        Map.entry("wings", "В процентах"),
        Map.entry("water", "Есть ли с собой"),
        Map.entry("sleep", "Напоминает ночью"),
        Map.entry("marker", "Фигура вокруг цели"),
        Map.entry("hitwave", "Расходится от удара"),
        Map.entry("badge", "Виден с модом"),
        Map.entry("watermark", "Название мода на экране"),
        Map.entry("info", "FPS, пинг и координаты"),
        Map.entry("keys", "Нажатия WASD и мыши"),
        Map.entry("armor", "Надетая броня"),
        Map.entry("target", "Здоровье и вещи цели"),
        Map.entry("crosshair", "Свой прицел"),
        Map.entry("hit", "Частицы при ударе"),
        Map.entry("trail", "Частицы за игроком"),
        Map.entry("halo", "Кольцо над головой"),
        Map.entry("bright", "Ночное зрение"),
        Map.entry("sprint", "Бег без зажатой клавиши"),
        Map.entry("zoom", "Приближение камеры"),
        Map.entry("potions", "Активные эффекты"),
        Map.entry("inventory", "Инвентарь на экране"),
        Map.entry("durability", "Прочность в процентах"),
        Map.entry("cps", "Клики в секунду"),
        Map.entry("compass", "Направление взгляда"),
        Map.entry("clock", "Текущее время"),
        Map.entry("server", "Адрес сервера"),
        Map.entry("session", "Сколько ты в игре"),
        Map.entry("biome", "Где ты сейчас"),
        Map.entry("modules", "Что сейчас включено"),
        Map.entry("jump", "Кольцо при прыжке"),
        Map.entry("circle", "Кольцо вокруг цели"),
        Map.entry("arrows", "Шлейф за стрелами"),
        Map.entry("range", "Расстояние до цели"),
        Map.entry("durawarn", "Вещь скоро сломается"),
        Map.entry("death", "Где ты погиб"),
        Map.entry("chunks", "Линии чанков"),
        Map.entry("norain", "Убирает дождь"),
        Map.entry("nohurt", "Камера не дёргается"),
        Map.entry("smooth", "Мягкое движение камеры"),
        Map.entry("fov", "Широкий обзор"),
        Map.entry("wallpaper", "Картинка в главном меню"),
        Map.entry("photo", "Своя картинка в HUD"),
        Map.entry("hitsound", "Звук при попадании"),
        Map.entry("killfx", "Эффект после победы"),
        Map.entry("combo", "Удары подряд"),
        Map.entry("marks", "Метки на местности"),
        Map.entry("hitmarker", "Крестик при попадании"),
        Map.entry("damage", "Сколько урона нанесено"),
        Map.entry("autorun", "Бег вперёд сам"),
        Map.entry("bowzoom", "Зум при натяжении лука"),
        Map.entry("totems", "Сколько тотемов"),
        Map.entry("speed", "Блоков в секунду"),
        Map.entry("food", "Запас насыщения"),
        Map.entry("chinahat", "Шляпа из частиц"),
        Map.entry("ghosts", "Огоньки у цели"),
        Map.entry("hitboxes", "Рамки существ"),
        Map.entry("respawn", "Возрождает сам"),
        Map.entry("binds", "Команды на клавиши"),
        Map.entry("refill", "Берёт такой же предмет"),
        Map.entry("lowhp", "Сигнал о здоровье"),
        Map.entry("hungerwarn", "Сигнал о голоде"),
        Map.entry("invfull", "Нет свободных слотов"),
        Map.entry("minimap", "Карта в углу"),
        Map.entry("afk", "Бьёт мобов под прицелом"),
        Map.entry("notice", "Кто виден поблизости"),
        Map.entry("elytra", "Высота, скорость, прочность"),
        Map.entry("fall", "Предупреждает о высоте"),
        Map.entry("breaktime", "Раз в час"),
        Map.entry("shape", "Углы панелей"),
        Map.entry("menuanim", "Как открывается меню"),
        Map.entry("hotbar", "Рамка выбранного слота"),
        Map.entry("pauseanim", "Карточка в паузе"),
        Map.entry("timeset", "Своё время на небе"),
        Map.entry("fireflies", "Огоньки вокруг"),
        Map.entry("haze", "Пылинки в воздухе"),
        Map.entry("snowsteps", "Отпечатки за игроком"),
        Map.entry("freelook", "Камера вокруг игрока"));
    private static final String[] TABS = {"✦ Интерфейс", "❄ Эффекты", "⚡ Игрок", "☀ Инфо", "❖ Мир", "⚔ PvP", "✿ Небо", "⛏ PvE"};
    private static final List<List<String>> GROUPS = List.of(
            List.of("badge", "watermark", "info", "keys", "armor", "target", "crosshair", "island", "keybinds", "friendshud", "notify"),
            List.of("aurahearts", "auranotes", "auraflame", "aurasoul", "aurarunes", "auraportal", "trailmagic", "trailtotem", "trailgreen", "trailcloud", "hit", "trail", "halo", "chinahat", "hitboxes", "shape", "menuanim", "hotbar", "pauseanim"),
            List.of("bright", "sprint", "zoom"),
            List.of("potions", "inventory", "durability", "cps", "compass", "clock", "server", "session", "biome", "modules", "photo", "totems", "speed", "food", "minimap", "coords", "cooldowns", "gps", "chattime", "arrowcount", "ram", "helditem", "slots", "light", "days", "date",
                    "chunk", "online", "lookblock", "xplevel", "hpnum", "armorpts", "axis", "gametime", "moon", "hostiles"),
            List.of("wfire", "wsnow", "wwax", "wcopper", "wwhite", "wmycel", "wbubble", "wsmoke", "wportal", "wdragon", "jump", "circle", "arrows", "range", "durawarn", "death", "chunks", "norain", "nohurt", "smooth", "fov", "wallpaper"),
            List.of("marker", "hitwave", "spiral", "bubbles", "fighttime", "hitsound",
                    "totemwarn", "gapples", "pearls", "crystals", "potions", "xpbottles", "shieldcd", "targethp", "targetdist", "targetarmor", "targetitem", "weakarmor", "charge", "bowcharge", "healhint", "effectend", "combohud", "hits", "deaths", "combatwarn", "auction", "killfx", "combo", "hit", "circle", "range", "durawarn", "hitmarker", "damage", "autorun", "bowzoom", "ghosts", "respawn"),
            List.of("worldfx", "stardust", "fireworks", "paleleaves", "blossom", "crimson", "warped", "glowsky", "sparks", "ashfall", "soulsky", "stars", "milkyway", "meteors", "petals", "snowfall", "timeset", "fireflies", "haze", "snowsteps", "freelook", "norain", "marks"),
            List.of("food_count", "torches", "diamonds", "iron", "goldore", "emeralds", "rockets", "wings", "water", "sleep",
                    "binds", "refill", "lowhp", "hungerwarn", "invfull", "respawn", "durawarn", "death", "notice", "elytra", "fall", "breaktime", "afk"));
    private static int tab;
    private final Map<String, Float> anim = new HashMap<>();
    private String search = "";
    private float open;
    private int scroll;

    public MenuScreen() { super(Text.literal("Zetrix Visual")); }

    private int w() { return Math.min(440, width - 8); }
    private int h() { return Math.min(280, height - 8); }
    private int left() { return (width - w()) / 2; }
    private int top() { return (height - h()) / 2; }
    private int rows() { return (h() - 38) / STEP; }
    private int cardW() { return (w() - SIDE - 14) / 2; }
    private int cardX(int i) { return left() + SIDE + 6 + i % 2 * (cardW() + 4); }
    private int cardY(int i) { return top() + 32 + i / 2 * STEP; }

    private List<String[]> found() {
        List<String[]> out = new ArrayList<>();
        for (String[] m : Config.MODULES)
            if (search.isEmpty() ? GROUPS.get(tab).contains(m[0])
                    : m[1].toLowerCase().contains(search.toLowerCase())) out.add(m);
        return out;
    }

    private int maxScroll() { return Math.max(0, (found().size() + 1) / 2 - rows()); }

    // только карточки, которые сейчас помещаются в окно
    private List<String[]> shown() {
        List<String[]> all = found();
        scroll = Math.max(0, Math.min(scroll, maxScroll()));
        return all.subList(Math.min(all.size(), scroll * 2), Math.min(all.size(), (scroll + rows()) * 2));
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        popup = null;
        scroll = Math.max(0, Math.min(maxScroll(), scroll - (int) Math.signum(vertical)));
        return true;
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private static void round(DrawContext c, int x, int y, int w, int h, int color) {
        c.fill(x + 3, y, x + w - 3, y + h, color);
        c.fill(x + 1, y + 1, x + 3, y + h - 1, color);
        c.fill(x + w - 3, y + 1, x + w - 1, y + h - 1, color);
        c.fill(x, y + 3, x + 1, y + h - 3, color);
        c.fill(x + w - 1, y + 3, x + w, y + h - 3, color);
    }

    private void button(DrawContext c, String text, int x, int y, int w, int color) {
        round(c, x, y, w, 18, color);
        c.drawCenteredTextWithShadow(textRenderer, text, x + w / 2, y + 5, 0xFFFFFFFF);
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        if (Config.data.blur) renderBackground(c, mx, my, delta);
        else c.fill(0, 0, width, height, 0x90000000);
        open += ((closing ? 0 : 1) - open) * Math.min(1, delta * 0.5f);
        if (closing && open < 0.05f) {
            super.close();
            return;
        }
        c.getMatrices().push();
        float off = Config.on("menuanim") ? 1 - open : 0;
        switch (Math.floorMod(Config.data.menuAnim, 5)) {
            case 0 -> c.getMatrices().translate(0, off * height, 0);
            case 1 -> c.getMatrices().translate(0, -off * height, 0);
            case 2 -> c.getMatrices().translate(-off * width, 0, 0);
            case 3 -> c.getMatrices().translate(off * width, 0, 0);
            default -> {
                c.getMatrices().translate(width / 2f * off, height / 2f * off, 0);
                c.getMatrices().scale(1 - off, 1 - off, 1);
            }
        }
        int x = left(), y = top(), a = Config.accent(), W = w(), H = h();

        round(c, x - 1, y - 1, W + 2, H + 2, a & 0x66FFFFFF);
        round(c, x, y, W, H, 0xD80E0E15);
        round(c, x + 4, y + 4, SIDE - 6, H - 8, 0xC0181822);
        c.drawCenteredTextWithShadow(textRenderer, "ZETRIX v15", x + SIDE / 2 + 1, y + 14, a);
        for (int i = 0; i < TABS.length; i++) {
            int ty = y + 34 + i * 19;
            if (i == tab && search.isEmpty()) round(c, x + 9, ty, SIDE - 16, 17, a);
            else if (in(mx, my, x + 9, ty, SIDE - 16, 17)) round(c, x + 9, ty, SIDE - 16, 17, 0xFF262635);
            c.drawTextWithShadow(textRenderer, TABS[i], x + 15, ty + 5, 0xFFFFFFFF);
        }
        button(c, "Конфиги", x + 9, y + H - 48, SIDE - 16, 0xFF2C2C3C);
        button(c, "HUD", x + 9, y + H - 27, 36, 0xFF2C2C3C);
        button(c, "✎", x + 48, y + H - 27, 18, a);
        button(c, Config.data.blur ? "◐" : "○", x + 69, y + H - 27, 24, 0xFF2C2C3C);

        round(c, x + SIDE + 6, y + 8, W - SIDE - 152, 18, 0xFF1C1C27);
        button(c, "Рисовать", x + W - 142, y + 8, 64, 0xFF2C2C3C);
        button(c, "Браузер", x + W - 74, y + 8, 66, a);
        c.drawTextWithShadow(textRenderer, search.isEmpty() ? "Поиск..." : search + "_",
                x + SIDE + 13, y + 13, search.isEmpty() ? 0xFF6B6B7D : 0xFFFFFFFF);

        int i = 0, cw = cardW();
        for (String[] m : shown()) {
            int cx = cardX(i), cy = cardY(i++);
            boolean on = Config.on(m[0]);
            float t = anim.getOrDefault(m[0], on ? 1f : 0f);
            t += ((on ? 1 : 0) - t) * Math.min(1, delta * 0.4f);
            anim.put(m[0], t);
            round(c, cx, cy, cw, CARD, in(mx, my, cx, cy, cw, CARD) ? 0xFF2B2B3A : 0xC01A1A24);
            boolean extra = !Setting.of(m[0]).isEmpty() || options(m[0]).length > 0 || m[0].equals("binds") || m[0].equals("zoom") || m[0].equals("freelook");
            c.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(m[1], cw - 36), cx + 6, cy + 5,
                    on ? 0xFFFFFFFF : 0xFFB0B0BE);
            c.getMatrices().push();
            c.getMatrices().translate(cx + 6, cy + 17, 0);
            c.getMatrices().scale(0.75f, 0.75f, 1);
            String info = (extra ? "⚙ ПКМ · " : "") + value(m[0]);
            c.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(info, (int) ((cw - 10) / 0.75f)), 0, 0, 0xFF77778A);
            c.getMatrices().pop();
            round(c, cx + cw - 28, cy + 4, 22, 9, on ? a : 0xFF44444F);
            int knob = cx + cw - 27 + Math.round(t * 13);
            c.fill(knob, cy + 5, knob + 7, cy + 12, 0xFFFFFFFF);
        }
        if (maxScroll() > 0) {
            int total = (found().size() + 1) / 2, track = rows() * STEP - 3;
            int sy = y + 32 + track * scroll / total;
            c.fill(x + W - 4, sy, x + W - 2, sy + track * rows() / total, a);
        }
        if (popup != null) {
            c.getMatrices().push();
            c.getMatrices().translate(0, 0, 300);
            String[] list = options(popup);
            for (int n = 0; n < list.length; n++) {
                int ry = popupY + n * 13;
                c.fill(popupX, ry, popupX + 120, ry + 13, in(mx, my, popupX, ry, 120, 13) ? a : 0xFF1E1E2A);
                c.drawTextWithShadow(textRenderer, list[n], popupX + 6, ry + 3, 0xFFFFFFFF);
            }
            c.getMatrices().pop();
        }
        if (waiting != null)
            c.drawCenteredTextWithShadow(textRenderer, "Нажмите новую клавишу (Esc — отмена)", width / 2, y - 12, 0xFFFFFF55);
        c.getMatrices().pop();
    }

    private String popup, waiting;
    private boolean closing;

    @Override
    public void close() {
        if (Config.on("menuanim") && !closing) closing = true;
        else super.close();
    }
    private int popupX, popupY;

    // выбранный вариант или описание функции
    private String value(String id) {
        if (id.equals("zoom")) return ZetrixVisual.zoomKey.getBoundKeyLocalizedText().getString();
        if (id.equals("freelook")) return Freelook.key.getBoundKeyLocalizedText().getString();
        int i = switch (id) {
            case "hit" -> Config.data.hitStyle;
            case "killfx" -> Config.data.killStyle;
            case "hitsound" -> Config.data.hitSound;
            case "timeset" -> Config.data.timeStyle;
            case "snowsteps" -> Config.data.stepStyle;
            case "shape" -> Config.data.shape;
            case "menuanim" -> Config.data.menuAnim;
            case "hotbar" -> Config.data.hotbarSpeed;
            default -> -1;
        };
        return i < 0 ? DESC.getOrDefault(id, "") : options(id)[Math.floorMod(i, options(id).length)];
    }

    private static String[] options(String id) {
        return switch (id) {
            case "hit" -> Styles.HITS;
            case "killfx" -> Styles.KILLS;
            case "hitsound" -> Styles.SOUNDS;
            case "timeset" -> Styles.TIMES;
            case "snowsteps" -> Steps.NAMES;
            case "shape" -> new String[]{"Квадрат", "Круглые углы", "Скошенные", "Полукруг"};
            case "menuanim" -> new String[]{"Снизу", "Сверху", "Слева", "Справа", "Увеличение"};
            case "hotbar" -> new String[]{"Очень плавно", "Плавно", "Быстро"};
            default -> new String[0];
        };
    }

    private void choose(String id, int i) {
        Config.data.enabled.add(id);
        if (id.equals("hit")) Config.data.hitStyle = i;
        if (id.equals("shape")) Config.data.shape = i;
        if (id.equals("snowsteps")) Config.data.stepStyle = i;
        if (id.equals("menuanim")) Config.data.menuAnim = i;
        if (id.equals("hotbar")) Config.data.hotbarSpeed = i;
        if (id.equals("timeset")) Config.data.timeStyle = i;
        if (id.equals("hitsound")) {
            Config.data.hitSound = i;
            Styles.sound();
        }
        if (id.equals("killfx")) {
            Config.data.killStyle = i;
            Styles.preview();
        }
        Config.save();
    }

    @Override
    public boolean mouseClicked(double mx, double my, int b) {
        int x = left(), y = top(), W = w(), H = h();
        if (popup != null) {
            String[] list = options(popup);
            for (int i = 0; i < list.length; i++)
                if (in(mx, my, popupX, popupY + i * 13, 120, 13)) choose(popup, i);
            popup = null;
            return true;
        }
        if (b == 0 && in(mx, my, x + W - 142, y + 8, 64, 18)) {
            client.setScreen(new PaintScreen(this));
            return true;
        }
        if (b == 0 && in(mx, my, x + W - 74, y + 8, 66, 18)) {
            client.setScreen(new BrowserScreen(null));
            return true;
        }
        if (b == 1) {
            int i = 0;
            for (String[] m : shown()) {
                int cx = cardX(i), cy = cardY(i++);
                if (!in(mx, my, cx, cy, cardW(), CARD)) continue;
                if (m[0].equals("binds")) client.setScreen(new BindsScreen());
                else if (!Setting.of(m[0]).isEmpty()) client.setScreen(new SettingsScreen(this, m[0]));
                else if (m[0].equals("freelook") || m[0].equals("zoom")) waiting = m[0];
                else if (options(m[0]).length > 0) {
                    popup = m[0];
                    popupX = Math.min(cx, width - 122);
                    popupY = Math.min(cy + CARD, height - options(m[0]).length * 13 - 2);
                }
            }
            return true;
        }
        if (b != 0) return false;
        for (int i = 0; i < TABS.length; i++)
            if (in(mx, my, x + 9, y + 34 + i * 19, SIDE - 16, 17)) { tab = i; search = ""; scroll = 0; return true; }
        if (in(mx, my, x + 9, y + H - 48, SIDE - 16, 18)) { client.setScreen(new ConfigScreen()); return true; }
        if (in(mx, my, x + 9, y + H - 27, 36, 18)) { client.setScreen(new HudEditor()); return true; }
        if (in(mx, my, x + 48, y + H - 27, 18, 18)) Config.data.color = (Config.data.color + 1) % Config.COLORS.length;
        else if (in(mx, my, x + 69, y + H - 27, 24, 18)) Config.data.blur = !Config.data.blur;
        else {
            int i = 0;
            for (String[] m : shown()) {
                int cx = cardX(i), cy = cardY(i++);
                if (in(mx, my, cx, cy, cardW(), CARD) && !Config.data.enabled.remove(m[0])) Config.data.enabled.add(m[0]);
            }
        }
        Config.save();
        return true;
    }

    @Override
    public boolean charTyped(char ch, int mods) {
        if (search.length() < 20) search += ch;
        scroll = 0;
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (waiting != null) {
            if (key != GLFW.GLFW_KEY_ESCAPE) {
                var bind = waiting.equals("zoom") ? ZetrixVisual.zoomKey : Freelook.key;
                bind.setBoundKey(net.minecraft.client.util.InputUtil.fromKeyCode(key, scan));
                net.minecraft.client.option.KeyBinding.updateKeysByCode();
                client.options.write();
            }
            waiting = null;
            return true;
        }
        if (key == GLFW.GLFW_KEY_RIGHT_SHIFT) { close(); return true; }
        if (key == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
            search = search.substring(0, search.length() - 1);
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean shouldPause() { return false; }
}
