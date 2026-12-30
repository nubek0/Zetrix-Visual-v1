package zetrix.visual;

import com.google.gson.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import java.net.URI;
import java.net.http.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;

/** Друзья и сообщения через Firebase Realtime Database. */
public class Social {
    public static class Data {
        public String url = "";
        public boolean share = false;
        public List<String> friends = new CopyOnWriteArrayList<>();
        public List<String> history = new CopyOnWriteArrayList<>(); // ник|кто|текст
    }
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("zetrix_social.json");
    public static final Data data = load();
    // ник -> сервер; пустая строка = не в сети или не добавил вас в ответ
    public static final Map<String, String> status = new ConcurrentHashMap<>();
    private static final HttpClient HTTP = HttpClient.newHttpClient();
    private static final ScheduledExecutorService POOL = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "zetrix-social");
        t.setDaemon(true);
        return t;
    });
    private static volatile String me = "", where = "";
    private static boolean started;

    private static Data load() {
        Data d = null;
        try { d = new Gson().fromJson(Files.readString(FILE), Data.class); }
        catch (Exception ignored) { }
        if (d == null) d = new Data();
        // общая база мода: значок, ключи конфигов, друзья
        if (d.url == null || d.url.isBlank()) d.url = "https://zetrix-visual-a5261-default-rtdb.firebaseio.com/";
        return d;
    }

    public static synchronized void save() {
        try { Files.writeString(FILE, new Gson().toJson(data)); }
        catch (Exception e) { e.printStackTrace(); }
    }

    static String send(String method, String path, String body) throws Exception {
        var request = HttpRequest.newBuilder(URI.create(data.url.replaceAll("/+$", "") + "/" + path + ".json"))
                .timeout(java.time.Duration.ofSeconds(8))
                .method(method, body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(body))
                .build();
        var response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) throw new IllegalStateException("HTTP " + response.statusCode());
        return response.body();
    }

    public static void tick(MinecraftClient mc) {
        me = mc.getSession().getUsername().toLowerCase();
        var server = mc.getCurrentServerEntry();
        where = mc.world == null ? "в меню" : server == null ? "одиночная игра" : server.address;
        if (!started) {
            started = true;
            POOL.scheduleWithFixedDelay(Social::sync, 1, 10, TimeUnit.SECONDS);
        }
    }

    public static void refresh() { POOL.execute(Social::sync); }

    private static void sync() {
        if (!data.url.startsWith("https://")) return;
        try {
            try { Badge.sync(me); }
            catch (Exception e) { e.printStackTrace(); }
            if (data.share) {
                JsonObject o = new JsonObject();
                o.addProperty("server", where);
                JsonObject time = new JsonObject();
                time.addProperty(".sv", "timestamp");
                o.add("time", time);
                o.add("friends", new Gson().toJsonTree(data.friends.stream().map(String::toLowerCase).toList()));
                send("PUT", "users/" + me, o.toString());
            } else send("DELETE", "users/" + me, null);

            for (String friend : data.friends) {
                JsonElement e = JsonParser.parseString(send("GET", "users/" + friend.toLowerCase(), null));
                String server = "";
                if (e.isJsonObject()) {
                    JsonObject o = e.getAsJsonObject();
                    boolean mutual = o.has("friends") && o.getAsJsonArray("friends").contains(new JsonPrimitive(me));
                    if (mutual && System.currentTimeMillis() - o.get("time").getAsLong() < 90_000)
                        server = o.get("server").getAsString();
                }
                status.put(friend, server);
            }

            JsonElement inbox = JsonParser.parseString(send("GET", "inbox/" + me, null));
            if (!inbox.isJsonObject()) return;
            for (var entry : inbox.getAsJsonObject().entrySet()) {
                JsonObject m = entry.getValue().getAsJsonObject();
                String from = m.get("from").getAsString(), text = m.get("text").getAsString();
                send("DELETE", "inbox/" + me + "/" + entry.getKey(), null);
                String friend = data.friends.stream().filter(from::equalsIgnoreCase).findFirst().orElse(null);
                if (friend == null) continue; // пишут только друзья
                data.history.add(friend + "|" + friend + "|" + text);
                save();
                var mc = MinecraftClient.getInstance();
                mc.execute(() -> {
                    if (mc.player != null) mc.player.sendMessage(Text.literal("§d[Zetrix] " + friend + ": §f" + text), false);
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void message(String friend, String text) {
        data.history.add(friend + "|Вы|" + text);
        while (data.history.size() > 500) data.history.remove(0);
        save();
        POOL.execute(() -> {
            try {
                JsonObject m = new JsonObject();
                m.addProperty("from", me);
                m.addProperty("text", text);
                send("POST", "inbox/" + friend.toLowerCase(), m.toString());
            } catch (Exception e) {
                data.history.add(friend + "|Zetrix|не отправлено: " + text);
            }
        });
    }
}
