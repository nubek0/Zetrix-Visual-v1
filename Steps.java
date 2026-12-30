package zetrix.visual;

import net.minecraft.client.MinecraftClient;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import java.util.ArrayDeque;

/** Следы под ногами, исчезают через 5 секунд. */
public class Steps {
    public static final String[] NAMES = {"Чёрные", "Снежные", "Огненные", "Синий огонь", "Фиолетовые", "Золотые"};
    private record Print(double x, double y, double z, long time) { }
    private static final ArrayDeque<Print> prints = new ArrayDeque<>();
    private static Object world;
    private static int ticks;

    public static void tick(MinecraftClient mc) {
        var p = mc.player;
        long now = System.currentTimeMillis();
        ticks++;
        if (world != mc.world) {
            world = mc.world;
            prints.clear();
        }
        if (!Config.on("snowsteps")) {
            prints.clear();
            return;
        }
        if (p.isOnGround() && ticks % 5 == 0 && (p.getX() != p.prevX || p.getZ() != p.prevZ)) {
            double side = ticks % 10 == 0 ? 0.18 : -0.18, a = Math.toRadians(p.getYaw());
            prints.add(new Print(p.getX() + Math.cos(a) * side, p.getY() + 0.02, p.getZ() + Math.sin(a) * side, now));
        }
        while (!prints.isEmpty() && now - prints.peek().time > 5000) prints.poll();
        if (ticks % 4 != 0) return;
        ParticleEffect[] types = {new DustParticleEffect(0x050505, 0.9f), new DustParticleEffect(0xFFFFFF, 0.9f),
                ParticleTypes.SMALL_FLAME, ParticleTypes.SOUL_FIRE_FLAME,
                new DustParticleEffect(0x9B3BFF, 0.9f), new DustParticleEffect(0xFFC400, 0.9f)};
        var type = types[Math.floorMod(Config.data.stepStyle, types.length)];
        for (Print s : prints)
            for (int i = -1; i <= 1; i += 2)
                mc.particleManager.addParticle(type, s.x + i * 0.05, s.y, s.z + i * 0.05, 0, 0, 0);
    }
}
