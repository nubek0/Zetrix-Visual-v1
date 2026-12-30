package zetrix.visual;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;
import javax.imageio.ImageIO;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public class Wallpaper {
    public static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("zetrix_photos");
    private static final Map<String, Optional<Identifier>> CACHE = new HashMap<>();
    private static int next;

    // "mc:имя" — картина из игры, иначе путь к фото (png или jpg)
    private static Optional<Identifier> load(String name) {
        if (name.startsWith("mc:"))
            return Optional.of(Identifier.ofVanilla("textures/painting/" + name.substring(3) + ".png"));
        try {
            var source = ImageIO.read(new File(name));
            var png = new ByteArrayOutputStream();
            ImageIO.write(source, "png", png);
            var texture = new NativeImageBackedTexture(NativeImage.read(new ByteArrayInputStream(png.toByteArray())));
            Identifier id = Identifier.of("zetrix_visual", "photo_" + next++);
            MinecraftClient.getInstance().getTextureManager().registerTexture(id, texture);
            return Optional.of(id);
        } catch (Exception e) {
            e.printStackTrace();
            return Optional.empty();
        }
    }

    public static boolean image(DrawContext c, String name, int x, int y, int w, int h) {
        if (name == null || name.isEmpty()) return false;
        var id = CACHE.computeIfAbsent(name, Wallpaper::load);
        id.ifPresent(i -> c.drawTexture(RenderLayer::getGuiTextured, i, x, y, 0f, 0f, w, h, w, h));
        return id.isPresent();
    }

    public static void draw(DrawContext c) {
        int w = c.getScaledWindowWidth(), h = c.getScaledWindowHeight();
        if (!image(c, Config.data.wallpaper, 0, 0, w, h))
            c.fillGradient(0, 0, w, h, 0xFF0B0B14, (Config.accent() & 0x00FFFFFF) | 0xFF000000);
    }
}
