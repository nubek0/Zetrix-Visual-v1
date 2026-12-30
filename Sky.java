package zetrix.visual;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import java.util.Random;

/** Звёздное небо, Млечный Путь, падающие звёзды, лепестки и снежинки. */
public class Sky {
    private static final int STARS = 1800, MILKY = 3000;
    private static final int[] TINTS = {0xFFFFFF, 0xFFFFFF, 0xCBDCFF, 0xAEC8FF, 0xFFF1D6, 0xFFD9B0};
    // x, y, z, размер, яркость, фаза мерцания
    private static final float[][] stars = make(STARS, false), milky = make(MILKY, true);
    private static final int[] tint = new int[STARS];

    static {
        Random r = new Random(7);
        for (int i = 0; i < STARS; i++) tint[i] = TINTS[r.nextInt(TINTS.length)];
    }

    private static float[][] make(int count, boolean band) {
        Random r = new Random(band ? 11 : 3);
        float[][] out = new float[count][];
        for (int i = 0; i < count; i++) {
            double a = r.nextDouble() * Math.PI * 2;
            // полоса: узко вокруг большого круга, наклонённого к горизонту
            double h = band ? r.nextGaussian() * 0.13 : r.nextDouble() * 2 - 1;
            h = Math.max(-1, Math.min(1, h));
            double s = Math.sqrt(1 - h * h), x = s * Math.cos(a), y = s * Math.sin(a), z = h;
            if (band) {
                double z2 = z * 0.82 + x * 0.57;
                x = x * 0.82 - z * 0.57;
                z = z2;
            }
            double bright = Math.pow(r.nextDouble(), 3);
            float size = band ? 0.0007f + r.nextFloat() * 0.0007f : (float) (0.0008 + bright * 0.0022);
            float light = band ? 0.15f + r.nextFloat() * 0.3f : (float) (0.35 + bright * 0.65);
            out[i] = new float[]{(float) x, (float) y, (float) z, size, light, r.nextFloat() * 6.28f};
        }
        return out;
    }

    public static void init() {
        WorldRenderEvents.AFTER_ENTITIES.register(Sky::render);
        ClientTickEvents.END_CLIENT_TICK.register(Sky::tick);
    }

    private static void tick(MinecraftClient mc) {
        var p = mc.player;
        if (p == null || mc.world == null || mc.isPaused()) return;
        var r = p.getRandom();
        for (int i = 0; i < 2; i++) {
            double x = p.getX() + r.nextDouble() * 24 - 12, z = p.getZ() + r.nextDouble() * 24 - 12;
            if (Config.on("petals") && r.nextInt(3) == 0)
                mc.particleManager.addParticle(ParticleTypes.CHERRY_LEAVES, x, p.getY() + 4 + r.nextDouble() * 5, z, 0, 0, 0);
            if (Config.on("snowfall"))
                mc.particleManager.addParticle(ParticleTypes.SNOWFLAKE, x, p.getY() + 3 + r.nextDouble() * 6, z, 0, -0.05, 0);
        }
    }

    // 0 днём, 1 ночью, плавно на закате и рассвете
    private static float night(long time) {
        float t = Math.floorMod(time, 24000L);
        return Math.max(0, Math.min(1, Math.min((t - 12500) / 1500f, (23500 - t) / 1500f)));
    }

    private static void render(WorldRenderContext context) {
        var world = context.world();
        if (!Config.on("stars") || context.consumers() == null
                || !world.getRegistryKey().getValue().getPath().equals("overworld")) return;
        float alpha = night(world.getTimeOfDay()) * (1 - world.getRainGradient(1f))
                * Setting.value("stars", "bright");
        if (alpha <= 0.01f) return;
        var mc = MinecraftClient.getInstance();
        float radius = mc.options.getClampedViewDistance() * 16 * 1.7f;
        double turn = world.getTimeOfDay() % 24000 / 24000.0 * Math.PI * 2;
        float cos = (float) Math.cos(turn), sin = (float) Math.sin(turn);
        Matrix4f matrix = context.matrixStack().peek().getPositionMatrix();
        VertexConsumer out = context.consumers().getBuffer(RenderLayer.getDebugQuads());
        float now = (System.currentTimeMillis() % 1_000_000) / 1000f;
        int share = Math.round(Setting.value("stars", "count"));

        for (int i = 0; i < STARS * share / 100; i++) {
            float[] s = stars[i];
            float twinkle = 0.8f + 0.2f * (float) Math.sin(now * 2.5f + s[5]);
            star(out, matrix, s, cos, sin, radius, tint[i], alpha * s[4] * twinkle);
        }
        if (Config.on("milkyway"))
            for (int i = 0; i < MILKY * share / 100; i++)
                star(out, matrix, milky[i], cos, sin, radius, i % 3 == 0 ? 0xD9C8FF : 0xC4D8FF, alpha * milky[i][4]);
        if (Config.on("meteors")) meteor(out, matrix, radius, alpha, now);
    }

    private static void star(VertexConsumer out, Matrix4f m, float[] s, float cos, float sin,
                             float radius, int rgb, float alpha) {
        float x = s[0] * cos - s[1] * sin, y = s[0] * sin + s[1] * cos, z = s[2];
        if (y < -0.05f) return;
        Vec3d dir = new Vec3d(x, y, z);
        Vec3d side = dir.crossProduct(Math.abs(y) < 0.99f ? new Vec3d(0, 1, 0) : new Vec3d(1, 0, 0)).normalize();
        Vec3d up = side.crossProduct(dir);
        Vec3d c = dir.multiply(radius), a = side.multiply(s[3] * radius), b = up.multiply(s[3] * radius);
        int color = (int) (Math.min(1, alpha) * 255) << 24 | rgb;
        // ромб читается как круглая точка лучше квадрата
        vertex(out, m, c.add(a), color);
        vertex(out, m, c.add(b), color);
        vertex(out, m, c.subtract(a), color);
        vertex(out, m, c.subtract(b), color);
    }

    private static void meteor(VertexConsumer out, Matrix4f m, float radius, float alpha, float now) {
        int number = (int) (now / 7);
        float part = (now - number * 7) / 0.9f;
        if (part > 1) return;
        Random r = new Random(number);
        double a = r.nextDouble() * Math.PI * 2;
        Vec3d start = new Vec3d(Math.cos(a), 0.5 + r.nextDouble() * 0.6, Math.sin(a)).normalize();
        Vec3d move = new Vec3d(-Math.sin(a), -0.35, Math.cos(a)).multiply(0.45);
        Vec3d head = start.add(move.multiply(part)).normalize().multiply(radius);
        Vec3d tail = start.add(move.multiply(Math.max(0, part - 0.35))).normalize().multiply(radius);
        Vec3d width = head.subtract(tail).crossProduct(head).normalize().multiply(radius * 0.0018);
        int color = (int) (Math.min(1, alpha) * (1 - part) * 255) << 24 | 0xFFFFFF;
        vertex(out, m, head.add(width), color);
        vertex(out, m, head.subtract(width), color);
        vertex(out, m, tail, 0x00FFFFFF);
        vertex(out, m, tail, 0x00FFFFFF);
    }

    private static void vertex(VertexConsumer out, Matrix4f m, Vec3d v, int color) {
        out.vertex(m, (float) v.x, (float) v.y, (float) v.z).color(color);
    }
}
