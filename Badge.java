package zetrix.visual;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import java.nio.file.*;
import java.util.*;

/** Значок Zv после ника у тех, кто пользуется модом. */
public class Badge {
    private static final String PNG = String.join("",
            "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");
    private static volatile Set<String> users = Set.of();
    private static boolean ready;

    public static void init() {
        ClientLifecycleEvents.CLIENT_STARTED.register(Badge::install);
    }

    // значок — это символ своего шрифта из маленького ресурспака
    private static void install(MinecraftClient mc) {
        try {
            Path pack = mc.getResourcePackDir().resolve("ZetrixIcon");
            Path png = pack.resolve("assets/zetrix/textures/font/zv.png");
            Path font = pack.resolve("assets/zetrix/font/icon.json");
            Files.createDirectories(png.getParent());
            Files.createDirectories(font.getParent());
            Files.write(png, Base64.getDecoder().decode(PNG));
            Files.writeString(font, "{\"providers\":[{\"type\":\"bitmap\",\"file\":\"zetrix:font/zv.png\","
                    + "\"ascent\":8,\"height\":9,\"chars\":[\"\\uE000\"]}]}");
            Files.writeString(pack.resolve("pack.mcmeta"),
                    "{\"pack\":{\"pack_format\":46,\"description\":\"Zetrix Icon\"}}");
            var manager = mc.getResourcePackManager();
            manager.scanPacks();
            if (manager.enable("file/ZetrixIcon")) mc.options.refreshResourcePacks(manager);
            ready = true;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // вызывается из потока друзей, если настроена база Firebase
    static void sync(String me) throws Exception {
        if (!Config.on("badge")) return;
        Social.send("PUT", "badge/" + me, "{\".sv\":\"timestamp\"}");
        JsonElement all = JsonParser.parseString(Social.send("GET", "badge", null));
        if (!all.isJsonObject()) return;
        Set<String> found = new HashSet<>();
        for (var e : all.getAsJsonObject().entrySet())
            if (System.currentTimeMillis() - e.getValue().getAsLong() < 120_000) found.add(e.getKey());
        users = found;
    }

    public static Text add(Text name, String nick) {
        if (!ready || !Config.on("badge")) return name;
        String low = nick.toLowerCase();
        var session = MinecraftClient.getInstance().getSession();
        if (!users.contains(low) && !session.getUsername().equalsIgnoreCase(nick)
                && Social.data.friends.stream().noneMatch(nick::equalsIgnoreCase)) return name;
        return Text.empty().append(name).append(" ").append(Text.literal("\uE000").setStyle(
                Style.EMPTY.withFont(Identifier.of("zetrix", "icon")).withColor(Formatting.WHITE)));
    }
}
