package zetrix.visual;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/** Фигуры вокруг цели под прицелом и волна при ударе. */
public class Marker {
    public static final String[] SHAPES = {"Круг", "Квадрат", "Треугольник", "Ромб", "Звезда"};
    private static LivingEntity hit;
    private static long hitAt;

    public static void init() {
        WorldRenderEvents.AFTER_ENTITIES.register(Marker::render);
    }

    public static void hit(LivingEntity e) {
        hit = e;
        hitAt = System.currentTimeMillis();
    }

    private static void render(WorldRenderContext context) {
        var mc = MinecraftClient.getInstance();
        if (mc.player == null || context.consumers() == null) return;
        float delta = context.tickCounter().getTickDelta(false);
        long now = System.currentTimeMillis();
        Vec3d camera = context.camera().getPos();
        Matrix4f m = context.matrixStack().peek().getPositionMatrix();
        VertexConsumer out = context.consumers().getBuffer(RenderLayer.getDebugQuads());
        int rgb = Config.accent() & 0xFFFFFF;

        if (Config.on("marker") && mc.targetedEntity instanceof LivingEntity t && t.isAlive()) {
            Vec3d at = t.getLerpedPos(delta).subtract(camera)
                    .add(0, t.getHeight() * (0.5 + 0.4 * Math.sin(now / 400.0)), 0);
            shape(out, m, at, (int) Setting.value("marker", "style"),
                    t.getWidth() * Setting.value("marker", "size"), now / 700.0, 0xE0000000 | rgb);
        }
        float part = (now - hitAt) / 450f;
        if (Config.on("hitwave") && hit != null && part < 1 && hit.getWorld() == mc.world) {
            Vec3d at = hit.getLerpedPos(delta).subtract(camera).add(0, hit.getHeight() / 2, 0);
            shape(out, m, at, (int) Setting.value("hitwave", "style"),
                    0.3 + part * Setting.value("hitwave", "size"), 0, (int) ((1 - part) * 230) << 24 | rgb);
        }
    }

    private static void shape(VertexConsumer out, Matrix4f m, Vec3d center, int style, double radius,
                              double turn, int color) {
        int points = switch (style) {
            case 1, 3 -> 4;
            case 2 -> 3;
            case 4 -> 10;
            default -> 32;
        };
        // квадрат и ромб отличаются поворотом и вытянутостью
        if (style == 1) turn += Math.PI / 4;
        double stretch = style == 3 ? 0.6 : 1;
        for (int i = 0; i < points; i++) {
            Vec3d a = point(center, style, radius, turn, stretch, i, points);
            Vec3d b = point(center, style, radius, turn, stretch, i + 1, points);
            vertex(out, m, a, color);
            vertex(out, m, b, color);
            vertex(out, m, b.add(0, 0.06, 0), color);
            vertex(out, m, a.add(0, 0.06, 0), color);
        }
    }

    private static Vec3d point(Vec3d c, int style, double radius, double turn, double stretch, int i, int points) {
        double a = turn + i * Math.PI * 2 / points;
        double r = style == 4 && i % 2 == 1 ? radius * 0.5 : radius;
        double x = Math.cos(i * Math.PI * 2 / points) * r, z = Math.sin(i * Math.PI * 2 / points) * r * stretch;
        if (style != 3) return c.add(Math.cos(a) * r, 0, Math.sin(a) * r);
        return c.add(x * Math.cos(turn) - z * Math.sin(turn), 0, x * Math.sin(turn) + z * Math.cos(turn));
    }

    private static void vertex(VertexConsumer out, Matrix4f m, Vec3d v, int color) {
        out.vertex(m, (float) v.x, (float) v.y, (float) v.z).color(color);
    }
}
