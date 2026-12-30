package zetrix.visual;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;

/** Атмосфера, ауры и следы из частиц. Режим: 0 небо, 1 аура, 2 след, 3 у земли. */
public class Atmos {
    private record Fx(String id, ParticleEffect type, int mode) { }
    private static final Fx[] ALL = {
            new Fx("stardust", ParticleTypes.END_ROD, 0),
            new Fx("fireworks", ParticleTypes.FIREWORK, 0),
            new Fx("paleleaves", ParticleTypes.PALE_OAK_LEAVES, 0),
            new Fx("blossom", ParticleTypes.SPORE_BLOSSOM_AIR, 0),
            new Fx("crimson", ParticleTypes.CRIMSON_SPORE, 0),
            new Fx("warped", ParticleTypes.WARPED_SPORE, 0),
            new Fx("glowsky", ParticleTypes.GLOW, 0),
            new Fx("sparks", ParticleTypes.ELECTRIC_SPARK, 0),
            new Fx("ashfall", ParticleTypes.ASH, 0),
            new Fx("soulsky", ParticleTypes.SOUL, 0),
            new Fx("aurahearts", ParticleTypes.HEART, 1),
            new Fx("auranotes", ParticleTypes.NOTE, 1),
            new Fx("auraflame", ParticleTypes.FLAME, 1),
            new Fx("aurasoul", ParticleTypes.SOUL_FIRE_FLAME, 1),
            new Fx("aurarunes", ParticleTypes.ENCHANT, 1),
            new Fx("auraportal", ParticleTypes.PORTAL, 1),
            new Fx("trailmagic", ParticleTypes.WITCH, 2),
            new Fx("trailtotem", ParticleTypes.TOTEM_OF_UNDYING, 2),
            new Fx("trailgreen", ParticleTypes.HAPPY_VILLAGER, 2),
            new Fx("trailcloud", ParticleTypes.CLOUD, 2),
            new Fx("wfire", ParticleTypes.SMALL_FLAME, 3),
            new Fx("wsnow", ParticleTypes.SNOWFLAKE, 3),
            new Fx("wwax", ParticleTypes.WAX_ON, 3),
            new Fx("wcopper", ParticleTypes.SCRAPE, 3),
            new Fx("wwhite", ParticleTypes.WAX_OFF, 3),
            new Fx("wmycel", ParticleTypes.MYCELIUM, 3),
            new Fx("wbubble", ParticleTypes.BUBBLE_POP, 3),
            new Fx("wsmoke", ParticleTypes.CLOUD, 3),
            new Fx("wportal", ParticleTypes.REVERSE_PORTAL, 3),
            new Fx("wdragon", ParticleTypes.DRAGON_BREATH, 3)
    };
    private static int ticks;

    public static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(Atmos::tick);
    }

    private static void tick(MinecraftClient mc) {
        var p = mc.player;
        if (p == null || mc.world == null || mc.isPaused()) return;
        ticks++;
        var r = p.getRandom();
        boolean moving = p.getX() != p.prevX || p.getZ() != p.prevZ;
        boolean outside = mc.options.getPerspective() != Perspective.FIRST_PERSON;
        for (Fx fx : ALL) {
            if (!Config.on(fx.id)) continue;
            double x = p.getX(), y = p.getY(), z = p.getZ();
            if (fx.mode == 0) {
                if (ticks % 3 != 0) continue;
                x += r.nextDouble() * 30 - 15;
                y += 5 + r.nextDouble() * 8;
                z += r.nextDouble() * 30 - 15;
            } else if (fx.mode == 1) {
                // от первого лица аура не нужна: мешает обзору
                if (!outside || ticks % 4 != 0) continue;
                double a = ticks * 0.25;
                x += Math.cos(a) * 0.8;
                y += 0.4 + r.nextDouble() * 1.4;
                z += Math.sin(a) * 0.8;
            } else if (fx.mode == 2) {
                if (!moving || ticks % 2 != 0) continue;
                y += 0.2;
            } else {
                if (ticks % 3 != 0) continue;
                x += r.nextDouble() * 20 - 10;
                y += r.nextDouble() * 1.5;
                z += r.nextDouble() * 20 - 10;
            }
            mc.particleManager.addParticle(fx.type, x, y, z, 0, 0.01, 0);
        }
    }
}
