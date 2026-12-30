package zetrix.visual;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.text.Text;

public class Extras {
    private static boolean wasGround = true, wasDead, chunks;
    private static Double oldTilt;
    private static Integer oldFov;
    private static Boolean oldSmooth;
    private static int ticks, jumpAge = -1;
    private static double jumpX, jumpY, jumpZ;

    private static void ring(MinecraftClient mc, ParticleEffect type, double x, double y, double z, double r) {
        for (int i = 0; i < 24; i++) {
            double a = i * Math.PI / 12;
            mc.particleManager.addParticle(type, x + Math.cos(a) * r, y, z + Math.sin(a) * r, 0, 0, 0);
        }
    }

    private static LivingEntity victim;
    private static long hitAt;
    static int combo, hits;

    private static double lx, ly, lz;
    private static float health;
    private static boolean running, boxes;

    private static void killed() {
        if (victim != null && Config.on("killfx")) Styles.kill(victim, lx, ly, lz);
        victim = null;
    }

    // многие серверы сообщают об убийстве только текстом в чате
    public static void chat(String text) {
        var p = MinecraftClient.getInstance().player;
        if (victim == null || p == null || System.currentTimeMillis() - hitAt > 3000) return;
        if (text.contains(victim.getName().getString()) && text.contains(p.getName().getString())) killed();
    }

    public static void attack(net.minecraft.entity.Entity e) {
        var p = MinecraftClient.getInstance().player;
        if (!(e instanceof LivingEntity t) || p == null) return;
        if (System.currentTimeMillis() - hitAt > 3000) combo = 0;
        victim = t;
        hitAt = System.currentTimeMillis();
        Marks.hitAt = hitAt;
        lx = t.getX();
        ly = t.getY();
        lz = t.getZ();
        health = t.getHealth();
        combo++;
        Marker.hit(t);
        hits++;
        if (Config.on("bubbles")) {
            var mc = MinecraftClient.getInstance();
            var r = p.getRandom();
            for (int i = 0; i < 16; i++)
                mc.particleManager.addParticle(ParticleTypes.BUBBLE_POP, t.getX() + r.nextDouble() - 0.5,
                        t.getY() + r.nextDouble() * t.getHeight(), t.getZ() + r.nextDouble() - 0.5, 0, 0.03, 0);
        }
        if (Config.on("hitsound")) Styles.sound();
        if (Config.on("combo")) p.sendMessage(Text.literal("§dКомбо x" + combo), true);
    }

    public static void tick(MinecraftClient mc) {
        var p = mc.player;
        var o = mc.options;
        ticks++;
        Freelook.tick(mc);
        Pve.tick(mc);
        Marks.tick(mc);
        if (Config.on("hitboxes") != boxes) {
            boxes = Config.on("hitboxes");
            mc.getEntityRenderDispatcher().setRenderHitboxes(boxes);
        }
        if (Config.on("respawn") && p.isDead() && ticks % 20 == 0) {
            p.requestRespawn();
            mc.setScreen(null);
        }
        // шляпа видна только от третьего лица
        if (Config.on("chinahat") && ticks % 2 == 0 && o.getPerspective() != net.minecraft.client.option.Perspective.FIRST_PERSON)
            for (int ring = 0; ring < 4; ring++)
                for (int i = 0; i < 6 + ring * 4; i++) {
                    double a = i * Math.PI * 2 / (6 + ring * 4), r = 0.08 + ring * 0.17;
                    mc.particleManager.addParticle(ParticleTypes.WAX_OFF, p.getX() + Math.cos(a) * r,
                            p.getY() + p.getHeight() + 0.45 - ring * 0.1, p.getZ() + Math.sin(a) * r, 0, 0, 0);
                }
        if (Config.on("ghosts") && mc.targetedEntity instanceof LivingEntity t)
            for (int i = 0; i < 3; i++) {
                double a = ticks * 0.3 + i * Math.PI * 2 / 3;
                mc.particleManager.addParticle(ParticleTypes.SOUL_FIRE_FLAME, t.getX() + Math.cos(a) * 0.8,
                        t.getY() + t.getHeight() / 2 + Math.sin(a * 2) * 0.5, t.getZ() + Math.sin(a) * 0.8, 0, 0, 0);
            }
        if (Config.on("autorun") && mc.currentScreen == null) {
            o.forwardKey.setPressed(true);
            running = true;
        } else if (running) {
            o.forwardKey.setPressed(false);
            running = false;
        }
        var rnd = p.getRandom();
        if (Config.on("fireflies") && ticks % 3 == 0)
            mc.particleManager.addParticle(ParticleTypes.WAX_ON, p.getX() + rnd.nextDouble() * 16 - 8, p.getY() + rnd.nextDouble() * 3,
                    p.getZ() + rnd.nextDouble() * 16 - 8, 0, 0.5, 0);
        if (Config.on("haze"))
            for (int i = 0; i < 4; i++)
                mc.particleManager.addParticle(ParticleTypes.WHITE_ASH, p.getX() + rnd.nextDouble() * 20 - 10, p.getY() + rnd.nextDouble() * 4,
                        p.getZ() + rnd.nextDouble() * 20 - 10, 0, 0, 0);
        Steps.tick(mc);
        if (Config.on("spiral") && mc.targetedEntity instanceof LivingEntity t)
            for (int i = 0; i < 2; i++) {
                double a = ticks * 0.45 + i * Math.PI;
                mc.particleManager.addParticle(ParticleTypes.END_ROD, t.getX() + Math.cos(a) * t.getWidth(),
                        t.getY() + (ticks % 20) / 20.0 * t.getHeight(), t.getZ() + Math.sin(a) * t.getWidth(), 0, 0, 0);
            }
        if (Config.on("worldfx"))
            for (int i = 0; i < 2; i++)
                mc.particleManager.addParticle(ParticleTypes.END_ROD, p.getX() + rnd.nextDouble() * 30 - 15,
                        p.getY() + rnd.nextDouble() * 10 - 2, p.getZ() + rnd.nextDouble() * 30 - 15, 0, 0.01, 0);
        if (p.hurtTime > 0) combo = 0;
        if (victim != null) {
            long since = System.currentTimeMillis() - hitAt;
            if (victim.getHealth() < health) {
                Marks.damage = health - victim.getHealth();
                Marks.damageAt = System.currentTimeMillis();
                health = victim.getHealth();
            }
            // смерть, исчезновение или мгновенный телепорт сразу после удара
            boolean gone = since < 2000 && (victim.isRemoved() || victim.squaredDistanceTo(lx, ly, lz) > 64);
            if (since < 5000 && (victim.isDead() || gone)) killed();
            else if (since > 5000) victim = null;
            else {
                lx = victim.getX();
                ly = victim.getY();
                lz = victim.getZ();
            }
        }

        boolean ground = p.isOnGround();
        if (Config.on("jump") && wasGround && !ground && p.getVelocity().y > 0)
            {
            jumpX = p.getX();
            jumpY = p.prevY + 0.1;
            jumpZ = p.getZ();
            jumpAge = 0;
        }
        wasGround = ground;
        float time = Setting.value("jump", "time");
        if (jumpAge >= 0) {
            ParticleEffect[] styles = {ParticleTypes.END_ROD, ParticleTypes.WAX_OFF,
                    ParticleTypes.FLAME, ParticleTypes.WITCH};
            ring(mc, styles[Math.floorMod(Math.round(Setting.value("jump", "style")), 4)], jumpX, jumpY, jumpZ,
                    Setting.value("jump", "size") * Math.min(1, ++jumpAge / time));
            if (jumpAge >= time) jumpAge = -1;
        }

        if (mc.targetedEntity instanceof LivingEntity t) {
            if (Config.on("circle") && ticks % 4 == 0)
                ring(mc, ParticleTypes.WAX_OFF, t.getX(), t.getY() + 0.1, t.getZ(),
                        t.getWidth() * Setting.value("circle", "size"));
            if (Config.on("range"))
                p.sendMessage(Text.literal(String.format("Дистанция: %.1f", p.distanceTo(t))), true);
        }

        if (Config.on("death") && p.isDead() && !wasDead)
            p.sendMessage(Text.literal("§d[Zetrix] §fСмерть: " + p.getBlockX() + " " + p.getBlockY() + " " + p.getBlockZ()
                    + " (" + mc.world.getRegistryKey().getValue().getPath() + ")"), false);
        wasDead = p.isDead();

        if (Config.on("durawarn") && ticks % 40 == 0) {
            ItemStack s = p.getMainHandStack();
            for (ItemStack a : p.getArmorItems()) if (low(a)) s = a;
            if (low(s)) p.sendMessage(Text.literal("§cПочти сломано: " + s.getName().getString()), true);
        }

        if (Config.on("arrows"))
            for (var e : mc.world.getEntities())
                if (e instanceof PersistentProjectileEntity && e.getVelocity().lengthSquared() > 0.1)
                    mc.particleManager.addParticle(ParticleTypes.END_ROD, e.getX(), e.getY(), e.getZ(), 0, 0, 0);

        if (Config.on("norain")) {
            mc.world.setRainGradient(0);
            mc.world.setThunderGradient(0);
        }

        if (Config.on("nohurt")) {
            if (oldTilt == null) oldTilt = o.getDamageTiltStrength().getValue();
            o.getDamageTiltStrength().setValue(0.0);
        } else if (oldTilt != null) {
            o.getDamageTiltStrength().setValue(oldTilt);
            oldTilt = null;
        }

        if (Config.on("smooth")) {
            if (oldSmooth == null) oldSmooth = o.smoothCameraEnabled;
            o.smoothCameraEnabled = true;
        } else if (oldSmooth != null) {
            o.smoothCameraEnabled = oldSmooth;
            oldSmooth = null;
        }

        if (Config.on("fov") && oldFov == null) {
            oldFov = o.getFov().getValue();
            o.getFov().setValue(100);
        } else if (!Config.on("fov") && oldFov != null) {
            o.getFov().setValue(oldFov);
            oldFov = null;
        }

        if (Config.on("chunks") != chunks) chunks = mc.debugRenderer.toggleShowChunkBorder();
    }

    private static boolean low(ItemStack s) {
        return s.isDamageable() && s.getMaxDamage() - s.getDamage() < s.getMaxDamage() / 10;
    }
}
