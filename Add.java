package zetrix.visual;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/** Остров, координаты, кулдауны, клавиши, друзья, стрелка, уведомления, время в чате. */
public class Add {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    private static Set<String> before;
    private static String note = "", gpsWorld = "";
    private static long noteAt;
    private static double[] gps;
    private static int deaths;
    private static boolean dead;
    private static long auctionAt = System.currentTimeMillis();

    public static void init() {
        ClientReceiveMessageEvents.MODIFY_GAME.register((message, overlay) ->
                overlay || !Config.on("chattime") ? message
                        : Text.literal("§7[" + LocalTime.now().format(TIME) + "] §r").append(message));
        ClientTickEvents.END_CLIENT_TICK.register(Add::tick);
    }

    private static void tick(MinecraftClient mc) {
        Set<String> now = new HashSet<>(Config.data.enabled);
        if (before != null && now.contains("notify"))
            for (String[] m : Config.MODULES)
                if (now.contains(m[0]) != before.contains(m[0])) {
                    note = (now.contains(m[0]) ? "§a✔ §f" : "§c✖ §f") + m[1];
                    noteAt = System.currentTimeMillis();
                }
        before = now;

        var p = mc.player;
        if (p != null) {
            if (p.isDead() && !dead) deaths++;
            dead = p.isDead();
            long wait = (long) (Setting.value("auction", "minutes") * 60_000);
            if (!now.contains("auction")) auctionAt = System.currentTimeMillis();
            else if (System.currentTimeMillis() - auctionAt > wait) {
                auctionAt = System.currentTimeMillis();
                p.sendMessage(Text.literal("§d[Zetrix] §fПора проверить лоты на аукционе"), false);
            }
        }
        if (p == null || mc.world == null || !now.contains("gps")) {
            if (!now.contains("gps")) gps = null;
            return;
        }
        // цель: где включили стрелку, после смерти — место смерти
        if (gps == null || p.isDead()) {
            gps = new double[]{p.getX(), p.getZ()};
            gpsWorld = mc.world.getRegistryKey().getValue().getPath();
        }
    }

    private static int percent(ItemStack s) {
        return (s.getMaxDamage() - s.getDamage()) * 100 / s.getMaxDamage();
    }

    public static void toast(DrawContext c) {
        if (!Config.on("notify") || System.currentTimeMillis() - noteAt > 2000) return;
        var tr = MinecraftClient.getInstance().textRenderer;
        int w = tr.getWidth(note) + 14;
        c.getMatrices().push();
        c.getMatrices().translate(c.getScaledWindowWidth() - w - 6, c.getScaledWindowHeight() - 40, 0);
        Hud.box(c, 0, 0, w, 17);
        c.drawTextWithShadow(tr, note, 8, 5, 0xFFFFFFFF);
        c.getMatrices().pop();
    }

    public static void draw(DrawContext c, int i, boolean preview) {
        MinecraftClient mc = MinecraftClient.getInstance();
        var p = mc.player;
        String id = Hud.IDS[i];
        List<String> lines = new ArrayList<>();
        if (id.equals("island")) {
            var net = mc.getNetworkHandler();
            var e = net == null ? null : net.getPlayerListEntry(p.getUuid());
            lines.add("Zetrix  •  " + mc.getCurrentFps() + " FPS  •  " + (e == null ? 0 : e.getLatency())
                    + " мс  •  " + LocalTime.now().format(TIME));
        } else if (id.equals("coords")) {
            int x = p.getBlockX(), z = p.getBlockZ();
            lines.add("XYZ " + x + " " + p.getBlockY() + " " + z);
            String world = mc.world.getRegistryKey().getValue().getPath();
            if (world.equals("overworld")) lines.add("Ад: " + Math.floorDiv(x, 8) + " " + Math.floorDiv(z, 8));
            else if (world.equals("the_nether")) lines.add("Обычный мир: " + x * 8 + " " + z * 8);
        } else if (id.equals("cooldowns")) {
            var manager = p.getItemCooldownManager();
            List<ItemStack> all = new ArrayList<>(p.getInventory().main);
            all.addAll(p.getInventory().offHand);
            Set<String> added = new LinkedHashSet<>();
            for (ItemStack s : all)
                if (!s.isEmpty() && manager.isCoolingDown(s)) {
                    String name = s.getItem().getName().getString();
                    if (added.add(name))
                        lines.add(name + "  " + (int) Math.ceil(manager.getCooldownProgress(s, 0f) * 100) + "%");
                }
            if (preview && lines.isEmpty()) lines.add("Кулдауны");
        } else if (id.equals("keybinds")) {
            lines.add("Зум  " + ZetrixVisual.zoomKey.getBoundKeyLocalizedText().getString());
            lines.add("Обзор 360  " + Freelook.key.getBoundKeyLocalizedText().getString());
        } else if (id.equals("friendshud")) {
            for (String friend : Social.data.friends) {
                if (lines.size() >= 6) break;
                String server = Social.status.getOrDefault(friend, "");
                lines.add(friend + (server.isEmpty() ? "  §7не в сети" : "  §a" + server));
            }
            if (preview && lines.isEmpty()) lines.add("Друзья");
        } else if (id.equals("gps") && gps != null) {
            if (!mc.world.getRegistryKey().getValue().getPath().equals(gpsWorld)) lines.add("Цель в другом измерении");
            else {
                double dx = gps[0] - p.getX(), dz = gps[1] - p.getZ();
                double angle = Math.toDegrees(Math.atan2(-dx, dz)) - p.getYaw();
                String[] arrows = {"↑", "↗", "→", "↘", "↓", "↙", "←", "↖"};
                lines.add(arrows[Math.floorMod((int) Math.round(angle / 45), 8)] + "  " + (int) Math.hypot(dx, dz) + " м");
            }
        }
        if (id.equals("arrowcount")) {
            var inv = p.getInventory();
            lines.add("Стрелы: " + (inv.count(net.minecraft.item.Items.ARROW)
                    + inv.count(net.minecraft.item.Items.SPECTRAL_ARROW) + inv.count(net.minecraft.item.Items.TIPPED_ARROW)));
        } else if (id.equals("ram")) {
            Runtime r = Runtime.getRuntime();
            lines.add("ОЗУ: " + (r.totalMemory() - r.freeMemory()) / 1048576 + " / " + r.maxMemory() / 1048576 + " МБ");
        } else if (id.equals("helditem")) {
            ItemStack s = p.getMainHandStack();
            if (!s.isEmpty()) lines.add(s.getName().getString() + "  " + (s.isDamageable()
                    ? (s.getMaxDamage() - s.getDamage()) + "/" + s.getMaxDamage() : "x" + s.getCount()));
            else if (preview) lines.add("Предмет в руке");
        } else if (id.equals("slots")) {
            long free = p.getInventory().main.stream().filter(ItemStack::isEmpty).count();
            lines.add("Свободно: " + free);
        }
        if (id.equals("fighttime")) {
            long since = (System.currentTimeMillis() - Marks.hitAt) / 1000;
            if (since < 15) lines.add("В бою: " + since + " с");
            else if (preview) lines.add("Таймер боя");
        }
        if (id.equals("light")) {
            int level = mc.world.getLightLevel(net.minecraft.world.LightType.BLOCK, p.getBlockPos());
            lines.add("Свет блоков: " + (level == 0 ? "§c" : "§a") + level);
        } else if (id.equals("days")) lines.add("День " + (mc.world.getTime() / 24000 + 1));
        else if (id.equals("date"))
            lines.add(java.time.LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")));
        switch (id) {
            case "chunk" -> lines.add("Чанк " + (p.getBlockX() >> 4) + " " + (p.getBlockZ() >> 4)
                    + "  [" + (p.getBlockX() & 15) + " " + (p.getBlockZ() & 15) + "]");
            case "online" -> {
                var net = mc.getNetworkHandler();
                if (net != null) lines.add("Онлайн: " + net.getPlayerList().size());
            }
            case "lookblock" -> {
                if (mc.crosshairTarget instanceof net.minecraft.util.hit.BlockHitResult hit
                        && hit.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK)
                    lines.add(mc.world.getBlockState(hit.getBlockPos()).getBlock().getName().getString());
                else if (preview) lines.add("Блок");
            }
            case "xplevel" -> lines.add("Уровень " + p.experienceLevel + "  " + (int) (p.experienceProgress * 100) + "%");
            case "hpnum" -> lines.add(String.format("HP %.1f", p.getHealth() + p.getAbsorptionAmount()));
            case "armorpts" -> lines.add("Броня " + p.getArmor() + "/20");
            case "axis" -> lines.add("Взгляд: " + switch (p.getHorizontalFacing()) {
                case NORTH -> "-Z";
                case SOUTH -> "+Z";
                case WEST -> "-X";
                default -> "+X";
            });
            case "gametime" -> {
                long t = Math.floorMod(mc.world.getTimeOfDay() + 6000, 24000L);
                lines.add(String.format("В мире %02d:%02d", t / 1000, t % 1000 * 60 / 1000));
            }
            case "moon" -> {
                String[] phases = {"Полнолуние", "Убывающая", "Последняя четверть", "Старый серп",
                        "Новолуние", "Молодой серп", "Первая четверть", "Растущая"};
                lines.add(phases[(int) Math.floorMod(mc.world.getTimeOfDay() / 24000, 8L)]);
            }
            case "hostiles" -> {
                int count = 0;
                for (var e : mc.world.getEntities())
                    if (e instanceof net.minecraft.entity.mob.Monster && p.canSee(e) && p.distanceTo(e) <= 16) count++;
                lines.add("Мобов рядом: " + count);
            }
            default -> { }
        }
        var inv = p.getInventory();
        var foe = mc.targetedEntity instanceof LivingEntity t ? t : null;
        switch (id) {
            case "totemwarn" -> {
                if (!p.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) lines.add("§cНет тотема в руке!");
            }
            case "gapples" -> lines.add("Яблоки: " + inv.count(Items.GOLDEN_APPLE) + " / §d" + inv.count(Items.ENCHANTED_GOLDEN_APPLE));
            case "pearls" -> lines.add("Жемчуг: " + inv.count(Items.ENDER_PEARL));
            case "crystals" -> lines.add("Кристаллы: " + inv.count(Items.END_CRYSTAL) + "  Обсидиан: " + inv.count(Items.OBSIDIAN));
            case "potions" -> lines.add("Взрывные зелья: " + inv.count(Items.SPLASH_POTION));
            case "xpbottles" -> lines.add("Опыт: " + inv.count(Items.EXPERIENCE_BOTTLE));
            case "shieldcd" -> lines.add(p.getItemCooldownManager().isCoolingDown(new ItemStack(Items.SHIELD))
                    ? "§cЩит сбит" : "§aЩит готов");
            case "targethp" -> {
                if (foe != null) lines.add(String.format("Цель: %.1f HP", foe.getHealth() + foe.getAbsorptionAmount()));
            }
            case "targetdist" -> {
                if (foe != null) lines.add(String.format("До цели: %.1f", p.distanceTo(foe)));
            }
            case "targetarmor" -> {
                StringBuilder text = new StringBuilder("Броня цели:");
                if (foe != null) {
                    for (ItemStack s : foe.getArmorItems())
                        if (s.isDamageable()) text.append(' ').append(percent(s)).append('%');
                    lines.add(text.toString());
                }
            }
            case "targetitem" -> {
                if (foe != null && !foe.getMainHandStack().isEmpty())
                    lines.add("У цели: " + foe.getMainHandStack().getName().getString());
            }
            case "weakarmor" -> {
                ItemStack worst = null;
                for (ItemStack s : p.getArmorItems())
                    if (s.isDamageable() && (worst == null || percent(s) < percent(worst))) worst = s;
                if (worst != null) lines.add(worst.getName().getString() + " " + percent(worst) + "%");
            }
            case "charge" -> lines.add("Удар: " + (int) (p.getAttackCooldownProgress(0f) * 100) + "%");
            case "bowcharge" -> {
                if (p.isUsingItem() && p.getActiveItem().isOf(Items.BOW))
                    lines.add("Лук: " + Math.min(100, p.getItemUseTime() * 5) + "%");
            }
            case "healhint" -> {
                if (p.getHealth() <= 8 && inv.count(Items.GOLDEN_APPLE) + inv.count(Items.ENCHANTED_GOLDEN_APPLE) > 0)
                    lines.add("§eСъешь яблоко!");
            }
            case "effectend" -> {
                for (var e : p.getStatusEffects())
                    if (!e.isInfinite() && e.getDuration() < 200)
                        lines.add("§6" + e.getEffectType().value().getName().getString() + ": " + e.getDuration() / 20 + " с");
            }
            case "combohud" -> lines.add("Комбо: " + Extras.combo);
            case "hits" -> lines.add("Ударов: " + Extras.hits);
            case "deaths" -> lines.add("Смертей: " + deaths);
            case "combatwarn" -> {
                if (System.currentTimeMillis() - Marks.hitAt < 15_000) lines.add("§cТы в бою — не выходи");
            }
            case "auction" -> lines.add("Аукцион через " + Math.max(0,
                    (long) (Setting.value("auction", "minutes") * 60) - (System.currentTimeMillis() - auctionAt) / 1000) + " с");
            case "food_count" -> {
                int food = 0;
                for (ItemStack s : inv.main)
                    if (s.contains(net.minecraft.component.DataComponentTypes.FOOD)) food += s.getCount();
                lines.add("Еда: " + food);
            }
            case "torches" -> lines.add("Факелы: " + inv.count(Items.TORCH));
            case "diamonds" -> lines.add("Алмазы: " + inv.count(Items.DIAMOND));
            case "iron" -> lines.add("Железо: " + inv.count(Items.IRON_INGOT) + " + " + inv.count(Items.RAW_IRON));
            case "goldore" -> lines.add("Золото: " + inv.count(Items.GOLD_INGOT) + " + " + inv.count(Items.RAW_GOLD));
            case "emeralds" -> lines.add("Изумруды: " + inv.count(Items.EMERALD));
            case "rockets" -> lines.add("Фейерверки: " + inv.count(Items.FIREWORK_ROCKET));
            case "wings" -> {
                ItemStack chest = p.getEquippedStack(net.minecraft.entity.EquipmentSlot.CHEST);
                if (chest.isOf(Items.ELYTRA)) lines.add("Элитры: " + percent(chest) + "%");
            }
            case "water" -> lines.add(inv.count(Items.WATER_BUCKET) > 0 ? "§bВода есть" : "§cНет ведра воды");
            case "sleep" -> {
                long t = Math.floorMod(mc.world.getTimeOfDay(), 24000L);
                if (t > 12542 && t < 23000) lines.add("§eМожно спать");
            }
            default -> { }
        }
        // в редакторе HUD пустые панели тоже должно быть видно
        if (preview && lines.isEmpty())
            for (String[] m : Config.MODULES) if (m[0].equals(id)) lines.add(m[1]);
        String title = switch (id) {
            case "keybinds" -> "Клавиши";
            case "cooldowns" -> "Кулдауны";
            case "friendshud" -> "Друзья";
            default -> null;
        };
        if (title != null) {
            if (!lines.isEmpty()) Hud.card(c, title, lines);
        } else for (int n = 0; n < lines.size(); n++) Hud.line(c, lines.get(n), n * 14);
    }
}
