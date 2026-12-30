package zetrix.visual;

import com.google.gson.Gson;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import java.nio.file.*;
import java.util.*;

/** Метки (B — поставить, N — убрать ближайшую), маркер попадания и урон. */
public class Marks {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("zetrix_waypoints.json");
    private static final List<String> all = load(); // сервер|мир|x|y|z
    private static KeyBinding add, remove;
    public static long hitAt, damageAt;
    public static float damage;
    private static int ticks;

    private static List<String> load() {
        try {
            String[] data = new Gson().fromJson(Files.readString(FILE), String[].class);
            if (data != null) return new ArrayList<>(Arrays.asList(data));
        } catch (Exception ignored) { }
        return new ArrayList<>();
    }

    private static void save() {
        try { Files.writeString(FILE, new Gson().toJson(all)); }
        catch (Exception e) { e.printStackTrace(); }
    }

    public static void init() {
        add = KeyBindingHelper.registerKeyBinding(new KeyBinding("Поставить метку",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_B, "Zetrix Visual"));
        remove = KeyBindingHelper.registerKeyBinding(new KeyBinding("Убрать ближайшую метку",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_N, "Zetrix Visual"));
        HudRenderCallback.EVENT.register((c, tick) -> render(c));
    }

    private static String here(MinecraftClient mc) {
        var server = mc.getCurrentServerEntry();
        return (server == null ? "local" : server.address) + "|" + mc.world.getRegistryKey().getValue().getPath() + "|";
    }

    private static double[] xyz(String mark) {
        String[] s = mark.split("\\|");
        return new double[]{Double.parseDouble(s[2]), Double.parseDouble(s[3]), Double.parseDouble(s[4])};
    }

    public static void tick(MinecraftClient mc) {
        var p = mc.player;
        ticks++;
        while (add.wasPressed()) {
            if (!Config.on("marks")) continue;
            all.add(here(mc) + p.getBlockX() + "|" + p.getBlockY() + "|" + p.getBlockZ());
            save();
            p.sendMessage(Text.literal("§d[Zetrix] §fМетка поставлена"), true);
        }
        while (remove.wasPressed()) {
            String prefix = here(mc);
            all.stream().filter(m -> m.startsWith(prefix)).min(Comparator.comparingDouble(m -> {
                double[] v = xyz(m);
                return p.squaredDistanceTo(v[0], v[1], v[2]);
            })).ifPresent(m -> { all.remove(m); save(); });
        }
        if (!Config.on("marks") || ticks % 5 != 0) return;
        String prefix = here(mc);
        for (String m : all) {
            if (!m.startsWith(prefix)) continue;
            double[] v = xyz(m);
            for (int i = 0; i < 20; i++)
                mc.particleManager.addParticle(ParticleTypes.END_ROD, v[0] + 0.5, v[1] + i * 1.5, v[2] + 0.5, 0, 0, 0);
        }
    }

    private static void render(DrawContext c) {
        MinecraftClient mc = MinecraftClient.getInstance();
        var p = mc.player;
        if (p == null || mc.world == null || mc.options.hudHidden) return;
        int w = c.getScaledWindowWidth(), h = c.getScaledWindowHeight();
        long now = System.currentTimeMillis();
        if (Config.on("hitmarker") && now - hitAt < 200)
            for (int i = 3; i < 8; i++)
                for (int sx = -1; sx <= 1; sx += 2)
                    for (int sy = -1; sy <= 1; sy += 2)
                        c.fill(w / 2 + i * sx, h / 2 + i * sy, w / 2 + i * sx + 1, h / 2 + i * sy + 1, Config.accent());
        if (Config.on("damage") && now - damageAt < 900)
            c.drawTextWithShadow(mc.textRenderer, String.format("-%.1f ❤", damage), w / 2 + 12,
                    h / 2 - 12 - (int) ((now - damageAt) / 60), 0xFFFF5F5F);
        if (!Config.on("marks")) return;
        String prefix = here(mc);
        for (String m : all) {
            if (!m.startsWith(prefix)) continue;
            double[] v = xyz(m);
            double dx = v[0] + 0.5 - p.getX(), dz = v[2] + 0.5 - p.getZ();
            float angle = (float) Math.toDegrees(Math.atan2(-dx, dz)) - p.getYaw();
            angle = ((angle % 360) + 540) % 360 - 180;
            String text = (angle < -70 ? "◀ " : "◆ ") + (int) Math.sqrt(dx * dx + dz * dz) + " м" + (angle > 70 ? " ▶" : "");
            int x = w / 2 + (int) (Math.max(-70, Math.min(70, angle)) / 70 * (w / 2 - 40));
            c.drawCenteredTextWithShadow(mc.textRenderer, text, x, 18, Config.accent());
        }
    }
}
