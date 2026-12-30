package zetrix.visual;

import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

public class Styles {
    public static final String[] SOUNDS = {"Опыт", "Колокол", "Наковальня", "Стрела", "Кот", "Скример"};
    public static final String[] KILLS = {"Тотем", "Маяк", "Молния", "Каменные кубики", "Под землю",
            "Фейерверк", "Сердца", "Души", "Огонь", "Снежный взрыв"};
    public static final String[] TIMES = {"День", "Закат", "Ночь", "Рассвет"};
    public static final long[] TIME_VALUES = {6000L, 12800L, 18000L, 23200L};

    public static final String[] HITS = {"Криты", "Сердца", "Искры", "Огонь", "Души", "Ноты", "Снег"};

    public static void hit(net.minecraft.entity.Entity t) {
        ParticleEffect[] types = {ParticleTypes.CRIT, ParticleTypes.HEART, ParticleTypes.ELECTRIC_SPARK,
                ParticleTypes.FLAME, ParticleTypes.SOUL, ParticleTypes.NOTE, ParticleTypes.SNOWFLAKE};
        var type = types[Math.floorMod(Config.data.hitStyle, types.length)];
        for (int i = 0; i < 14; i++)
            add(type, t.getX() + Math.random() - 0.5, t.getY() + Math.random() * t.getHeight(),
                    t.getZ() + Math.random() - 0.5, (Math.random() - 0.5) * 0.2, Math.random() * 0.1, (Math.random() - 0.5) * 0.2);
    }

    public static void sound() {
        SoundEvent[] list = {SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundEvents.BLOCK_BELL_USE,
                SoundEvents.BLOCK_ANVIL_LAND, SoundEvents.ENTITY_ARROW_HIT_PLAYER,
                SoundEvents.ENTITY_CAT_AMBIENT, SoundEvents.ENTITY_GHAST_SCREAM};
        var p = MinecraftClient.getInstance().player;
        if (p != null) p.playSound(list[Math.floorMod(Config.data.hitSound, list.length)], 0.6f, 1f);
    }

    private static void add(ParticleEffect type, double x, double y, double z, double vx, double vy, double vz) {
        MinecraftClient.getInstance().particleManager.addParticle(type, x, y, z, vx, vy, vz);
    }

    public static void kill(LivingEntity t) {
        kill(t, t.getX(), t.getY(), t.getZ());
    }

    // показ эффекта в трёх блоках перед игроком
    public static void preview() {
        var p = MinecraftClient.getInstance().player;
        if (p == null) return;
        double a = Math.toRadians(p.getYaw());
        kill(p, p.getX() - Math.sin(a) * 3, p.getY(), p.getZ() + Math.cos(a) * 3);
    }

    public static void kill(LivingEntity t, double x, double y, double z) {
        var mc = MinecraftClient.getInstance();
        var random = t.getRandom();
        int style = Math.floorMod(Config.data.killStyle, KILLS.length);
        if (style == 0) {
            for (int i = 0; i < 200; i++)
                add(ParticleTypes.TOTEM_OF_UNDYING, x, y + 1, z, random.nextGaussian() * 0.3,
                        random.nextGaussian() * 0.3, random.nextGaussian() * 0.3);
        }
        else if (style == 1) {
            for (int i = 0; i < 80; i++) add(ParticleTypes.END_ROD, x, y + i * 0.3, z, 0, 0.02, 0);
        } else if (style == 2) {
            double dx = x, dz = z;
            for (int i = 0; i < 60; i++) {
                if (i % 5 == 0) { dx = x + random.nextDouble() - 0.5; dz = z + random.nextDouble() - 0.5; }
                add(ParticleTypes.ELECTRIC_SPARK, dx, y + i * 0.2, dz, 0, 0, 0);
            }
            mc.player.playSound(SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, 0.5f, 1f);
        } else if (style >= 5) {
            ParticleEffect[] types = {ParticleTypes.FIREWORK, ParticleTypes.HEART, ParticleTypes.SOUL,
                    ParticleTypes.FLAME, ParticleTypes.SNOWFLAKE};
            for (int i = 0; i < 60; i++)
                add(types[style - 5], x + random.nextDouble() - 0.5, y + random.nextDouble() * 2, z + random.nextDouble() - 0.5,
                        random.nextGaussian() * 0.08, random.nextDouble() * 0.12, random.nextGaussian() * 0.08);
        } else {
            var block = style == 3 ? Blocks.STONE.getDefaultState() : Blocks.DIRT.getDefaultState();
            var type = new BlockStateParticleEffect(ParticleTypes.BLOCK, block);
            double height = style == 3 ? t.getHeight() : 0.3;
            for (int i = 0; i < 150; i++)
                add(type, x + random.nextDouble() - 0.5, y + random.nextDouble() * height,
                        z + random.nextDouble() - 0.5, 0, 0, 0);
        }
    }
}
