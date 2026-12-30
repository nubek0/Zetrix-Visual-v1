package zetrix.visual;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/** Свои конфиги: создать, загрузить, поделиться кодом, добавить по коду. */
public class ConfigScreen extends Screen {
    private static final String PREFIX = "ZV1-";
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("zetrix_configs.json");
    // то, что чужой код не должен включать сам
    private static final List<String> RISKY = List.of("afk", "autorun", "respawn", "refill", "binds");

    private static class Entry {
        String name, code;
        boolean fav;
        Entry(String name, String code) { this.name = name; this.code = code; }
    }

    private final List<Entry> list = load();
    private TextFieldWidget input;
    private String status = "";
    private Entry removing;
    private int scroll;

    public ConfigScreen() { super(Text.literal("Конфиги")); }

    private static List<Entry> load() {
        try {
            if (Files.exists(FILE)) {
                Entry[] data = new Gson().fromJson(Files.readString(FILE), Entry[].class);
                if (data != null) return new ArrayList<>(Arrays.asList(data));
            }
        } catch (Exception e) { e.printStackTrace(); }
        List<Entry> out = new ArrayList<>();
        // переносим старые слоты 1–5
        for (int n = 1; n <= 5; n++) {
            try {
                Path old = FILE.resolveSibling("zetrix_profile_" + n + ".json");
                if (Files.exists(old)) out.add(new Entry("Слот " + n, pack(Files.readString(old))));
            } catch (Exception e) { e.printStackTrace(); }
        }
        return out;
    }

    private void save() {
        try { Files.writeString(FILE, new Gson().toJson(list)); }
        catch (Exception e) { e.printStackTrace(); }
    }

    private static String pack(String json) throws IOException {
        var bytes = new ByteArrayOutputStream();
        try (var zip = new GZIPOutputStream(bytes)) { zip.write(json.getBytes(StandardCharsets.UTF_8)); }
        return PREFIX + Base64.getUrlEncoder().withoutPadding().encodeToString(bytes.toByteArray());
    }

    private static Config unpack(String code) throws IOException {
        if (!code.startsWith(PREFIX) || code.length() > 20_000) throw new IOException("не код Zetrix");
        byte[] bytes = Base64.getUrlDecoder().decode(code.substring(PREFIX.length()));
        try (var zip = new GZIPInputStream(new ByteArrayInputStream(bytes))) {
            Config c = new Gson().fromJson(new String(zip.readNBytes(100_000), StandardCharsets.UTF_8), Config.class);
            if (c == null || c.enabled == null) throw new IOException("пустой конфиг");
            if (c.values == null) c.values = new HashMap<>();
            if (c.pos == null) c.pos = new HashMap<>();
            c.values.values().removeIf(Objects::isNull);
            c.pos.values().removeIf(p -> p == null || p.length != 3);
            return c;
        }
    }

    // бинды команд и картинки всегда остаются твоими
    private static void keepOwn(Config c) {
        c.binds = Config.data.binds;
        c.wallpaper = Config.data.wallpaper;
        c.photo = Config.data.photo;
    }

    private static String current() throws IOException {
        return pack(new Gson().toJson(Config.data));
    }

    // бинды (там бывают пароли) и пути к картинкам наружу не отдаём
    private static String clean(String code) throws IOException {
        var json = new Gson().toJsonTree(unpack(code)).getAsJsonObject();
        json.remove("binds");
        json.remove("wallpaper");
        json.remove("photo");
        return pack(json.toString());
    }

    private void share(Entry e) {
        status = "Создаю ключ...";
        var mc = client;
        new Thread(() -> {
            String copy = null, message;
            try {
                copy = clean(e.code);
                String abc = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
                var random = new java.security.SecureRandom();
                StringBuilder key = new StringBuilder();
                for (int i = 0; i < 8; i++) key.append(abc.charAt(random.nextInt(abc.length())));
                Social.send("PUT", "configs/" + key, new Gson().toJson(copy));
                copy = key.toString();
                message = "§aКлюч " + copy + " скопирован";
            } catch (Exception x) {
                x.printStackTrace();
                message = copy == null ? "§cКонфиг повреждён" : "§eБаза недоступна, скопирован длинный код";
            }
            String result = copy, text = message;
            mc.execute(() -> {
                if (result != null) mc.keyboard.setClipboard(result);
                status = text;
            });
        }, "zetrix-share").start();
    }

    private void importCode(String code, String name) {
        try {
            var json = new Gson().toJsonTree(unpack(clean(code))).getAsJsonObject();
            Config c = new Gson().fromJson(json, Config.class);
            c.enabled.removeAll(RISKY);
            c.binds = new ArrayList<>();
            add(name, pack(new Gson().toJson(c)));
            status = "§aКонфиг добавлен, нажми «Загрузить»";
        } catch (Exception e) { status = "§cНе получилось прочитать конфиг"; }
        clearAndInit();
    }

    private void importText(String text, String name) {
        String key = text.toUpperCase();
        if (!key.matches("[A-Z0-9]{8}")) {
            importCode(text, name);
            return;
        }
        status = "Ищу ключ...";
        var mc = client;
        new Thread(() -> {
            String code = null;
            try { code = new Gson().fromJson(Social.send("GET", "configs/" + key, null), String.class); }
            catch (Exception e) { e.printStackTrace(); }
            String found = code;
            mc.execute(() -> {
                if (mc.currentScreen != this) return;
                if (found == null) status = "§cКлюч не найден или база недоступна";
                else importCode(found, name);
            });
        }, "zetrix-key").start();
    }

    private void add(String name, String code) {
        list.add(new Entry(name.isBlank() ? "Конфиг " + (list.size() + 1) : name.trim(), code));
        save();
    }

    private int cardW() { return Math.min(200, (width - 24) / 2); }
    private int rows() { return Math.max(1, (height - 100) / 50); }
    private int cardX(int i) { return width / 2 - cardW() - 3 + i % 2 * (cardW() + 6); }
    private int cardY(int i) { return 62 + i / 2 * 50; }

    private List<Entry> shown() {
        List<Entry> sorted = new ArrayList<>(list);
        sorted.sort(Comparator.comparing((Entry e) -> !e.fav));
        scroll = Math.max(0, Math.min(scroll, (sorted.size() + 1) / 2 - rows()));
        return sorted.subList(Math.min(sorted.size(), scroll * 2), Math.min(sorted.size(), (scroll + rows()) * 2));
    }

    private void button(String text, int x, int y, int w, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(text), b -> action.run()).dimensions(x, y, w, 18).build());
    }

    @Override
    protected void init() {
        int x = width / 2 - 170;
        input = new TextFieldWidget(textRenderer, x, 24, 160, 18, Text.literal("Название"));
        input.setMaxLength(24);
        input.setPlaceholder(Text.literal("Название конфига"));
        addDrawableChild(input);
        button("Создать", x + 164, 24, 84, () -> {
            try {
                add(input.getText(), current());
                status = "§aСоздан";
            } catch (IOException e) { status = "§cНе получилось"; }
            clearAndInit();
        });
        button("По ключу", x + 252, 24, 88,
                () -> importText(client.keyboard.getClipboard().trim(), input.getText()));
        int i = 0, w = cardW();
        for (Entry e : shown()) {
            int cx = cardX(i), cy = cardY(i++) + 22;
            button("Загрузить", cx + 4, cy, w - 74, () -> {
                try {
                    Config c = unpack(e.code);
                    keepOwn(c);
                    Config.data = c;
                    Config.save();
                    status = "§aЗагружен: " + e.name;
                } catch (Exception x2) { status = "§cКонфиг повреждён"; }
            });
            button(e.fav ? "★" : "☆", cx + w - 68, cy, 20, () -> {
                e.fav = !e.fav;
                save();
                clearAndInit();
            });
            button("⧉", cx + w - 46, cy, 20, () -> share(e));
            button(removing == e ? "§c?" : "✖", cx + w - 24, cy, 20, () -> {
                if (removing == e) {
                    list.remove(e);
                    save();
                    status = "Удалён";
                } else {
                    removing = e;
                    status = "Нажми ещё раз, чтобы удалить";
                }
                clearAndInit();
            });
        }
        button("Назад", width / 2 - 50, height - 24, 100, this::close);
    }

    @Override
    public void renderBackground(DrawContext c, int mx, int my, float delta) {
        super.renderBackground(c, mx, my, delta);
        int i = 0;
        for (Entry e : shown()) {
            int x = cardX(i), y = cardY(i++);
            Hud.box(c, x, y, cardW(), 45);
            c.fill(x + 6, y + 8, x + 12, y + 14, Config.accent());
            c.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(e.name, cardW() - 24), x + 17, y + 7, 0xFFFFFFFF);
        }
        c.drawCenteredTextWithShadow(textRenderer, "Конфиги Zetrix", width / 2, 9, Config.accent());
        c.drawCenteredTextWithShadow(textRenderer, status.isEmpty() && list.isEmpty()
                ? "Пока пусто: введи название и нажми «Создать»" : status, width / 2, 48, 0xFFBBBBCC);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        scroll -= (int) Math.signum(vertical);
        clearAndInit();
        return true;
    }

    @Override
    public void close() { client.setScreen(new MenuScreen()); }
}
