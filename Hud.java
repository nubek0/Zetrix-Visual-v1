package zetrix.visual;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;

public class Hud {
    private static final int BG = 0xB0101016, WHITE = 0xFFFFFFFF;
    private static LivingEntity target;
    private static long seen;

    private static float slotAt;
    private static long lastFrame;

    private static void hotbar(DrawContext c, int selected) {
        long now = System.currentTimeMillis();
        float[] speeds = {6f, 14f, 30f};
        float step = Math.min(1f, (now - lastFrame) / 1000f * speeds[Math.floorMod(Config.data.hotbarSpeed, 3)]);
        lastFrame = now;
        slotAt += (selected - slotAt) * step;
        int x = c.getScaledWindowWidth() / 2 - 92 + Math.round(slotAt * 20), y = c.getScaledWindowHeight() - 23, a = Config.accent();
        c.fill(x, y, x + 24, y + 2, a);
        c.fill(x, y + 21, x + 24, y + 23, a);
        c.fill(x, y + 2, x + 2, y + 21, a);
        c.fill(x + 22, y + 2, x + 24, y + 21, a);
    }

    public static final String[] IDS = {"watermark", "info", "keys", "armor", "target",
            "potions", "inventory", "durability", "cps", "compass", "clock", "server", "session", "biome", "modules", "photo", "totems", "speed", "food", "notice", "minimap",
            "island", "coords", "cooldowns", "keybinds", "friendshud", "gps",
            "arrowcount", "ram", "helditem", "slots", "fighttime", "light", "days", "date",
            "chunk", "online", "lookblock", "xplevel", "hpnum", "armorpts", "axis", "gametime", "moon", "hostiles",
            "totemwarn", "gapples", "pearls", "crystals", "potions", "xpbottles", "shieldcd", "targethp", "targetdist", "targetarmor", "targetitem", "weakarmor", "charge", "bowcharge", "healhint", "effectend", "combohud", "hits", "deaths", "combatwarn", "auction",
            "food_count", "torches", "diamonds", "iron", "goldore", "emeralds", "rockets", "wings", "water", "sleep"};
    private static final int[][] SIZE = {{90, 16}, {120, 43}, {64, 86}, {72, 18}, {120, 56},
            {100, 50}, {164, 56}, {70, 46}, {70, 13}, {100, 13}, {60, 13}, {130, 13}, {90, 13}, {120, 13}, {90, 80}, {96, 54}, {80, 13}, {90, 13}, {100, 13}, {130, 108}, {96, 96},
            {200, 13}, {120, 27}, {130, 41}, {110, 27}, {130, 55}, {80, 13},
            {80, 13}, {130, 13}, {150, 13}, {110, 13}, {90, 13}, {110, 13}, {90, 13}, {80, 13},
            {120, 13}, {120, 13}, {120, 13}, {120, 13}, {120, 13}, {120, 13}, {120, 13}, {120, 13}, {120, 13}, {120, 13},
            {150, 13}, {150, 13}, {150, 13}, {150, 13}, {150, 13}, {150, 13}, {150, 13}, {150, 13}, {150, 13}, {150, 13}, {150, 13}, {150, 13}, {150, 13}, {150, 13}, {150, 13}, {150, 13}, {150, 13}, {150, 13}, {150, 13}, {150, 13}, {150, 13},
            {120, 13}, {120, 13}, {120, 13}, {120, 13}, {120, 13}, {120, 13}, {120, 13}, {120, 13}, {120, 13}, {120, 13}};
    private static final long START = System.currentTimeMillis();
    private static final java.util.ArrayDeque<Long> LEFT = new java.util.ArrayDeque<>(), RIGHT = new java.util.ArrayDeque<>();
    private static boolean wasLeft, wasRight;

    public static float[] pos(int i) {
        float[][] def = {{6, 6}, {6, 26}, {6, 75}, {6, 145}, {6, 170},
            {140, 6}, {140, 62}, {140, 124}, {250, 6}, {250, 22}, {250, 38}, {250, 54}, {250, 70}, {250, 86}, {340, 6}, {340, 100}, {140, 190}, {140, 206}, {140, 222}, {340, 160}, {380, 8},
            {140, 4}, {6, 190}, {250, 110}, {250, 160}, {250, 195}, {140, 240},
            {380, 120}, {380, 136}, {380, 152}, {380, 168}, {380, 184}, {380, 200}, {380, 216}, {380, 232},
            {6, 190}, {6, 205}, {6, 220}, {6, 235}, {6, 250}, {130, 190}, {130, 205}, {130, 220}, {130, 235}, {130, 250},
            {6, 40}, {6, 55}, {6, 70}, {6, 85}, {6, 100}, {6, 115}, {6, 130}, {6, 145}, {6, 160}, {6, 175}, {6, 190}, {146, 40}, {146, 55}, {146, 70}, {146, 85}, {146, 100}, {146, 115}, {146, 130}, {146, 145}, {146, 160}, {146, 175},
            {286, 40}, {286, 55}, {286, 70}, {286, 85}, {286, 100}, {286, 115}, {286, 130}, {286, 145}, {286, 160}, {286, 175}};
        return Config.data.pos.computeIfAbsent(IDS[i], k -> new float[]{def[i][0], def[i][1], 1f});
    }

    public static boolean hit(int i, double mx, double my) {
        float[] p = pos(i);
        return mx >= p[0] && my >= p[1] && mx < p[0] + SIZE[i][0] * p[2] && my < p[1] + SIZE[i][1] * p[2];
    }

    public static void render(DrawContext c) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden || mc.getDebugHud().shouldShowDebugHud()
                || mc.currentScreen instanceof HudEditor) return;
        if (Config.on("hotbar") && !mc.player.isSpectator()) hotbar(c, mc.player.getInventory().selectedSlot);
        long now = System.currentTimeMillis();
        boolean l = mc.options.attackKey.isPressed(), r = mc.options.useKey.isPressed();
        if (l && !wasLeft) LEFT.add(now);
        if (r && !wasRight) RIGHT.add(now);
        wasLeft = l;
        wasRight = r;
        while (!LEFT.isEmpty() && now - LEFT.peek() > 1000) LEFT.poll();
        while (!RIGHT.isEmpty() && now - RIGHT.peek() > 1000) RIGHT.poll();
        for (int i = 0; i < IDS.length; i++) if (Config.on(IDS[i])) draw(c, i, false);
        Add.toast(c);
        if (Config.on("crosshair")) {
            int x = c.getScaledWindowWidth() / 2, y = c.getScaledWindowHeight() / 2, a = Config.accent();
            int len = Math.round(Setting.value("crosshair", "length"));
            int gap = Math.round(Setting.value("crosshair", "gap"));
            c.fill(x - gap - len, y, x - gap, y + 1, a);
            c.fill(x + gap + 1, y, x + gap + 1 + len, y + 1, a);
            c.fill(x, y - gap - len, x + 1, y - gap, a);
            c.fill(x, y + gap + 1, x + 1, y + gap + 1 + len, a);
        }
    }

    public static void draw(DrawContext c, int i, boolean preview) {
        MinecraftClient mc = MinecraftClient.getInstance();
        var p = mc.player;
        var tr = mc.textRenderer;
        float[] at = pos(i);
        c.getMatrices().push();
        c.getMatrices().translate(at[0], at[1], 0);
        c.getMatrices().scale(at[2], at[2], 1);
        if (i == 0) {
            box(c, 0, 0, 90, 16);
            c.drawTextWithShadow(tr, "Zetrix Visual", 8, 4, Config.accent());
        } else if (i == 1) {
            var net = mc.getNetworkHandler();
            var e = net == null ? null : net.getPlayerListEntry(p.getUuid());
            String[] lines = {"FPS: " + mc.getCurrentFps(), "Пинг: " + (e == null ? 0 : e.getLatency()) + " мс",
                    "XYZ: " + p.getBlockX() + " " + p.getBlockY() + " " + p.getBlockZ()};
            box(c, 0, 0, 120, 43);
            for (int n = 0; n < 3; n++) c.drawTextWithShadow(tr, lines[n], 7, 4 + n * 13, WHITE);
        } else if (i == 2) {
            var o = mc.options;
            key(c, "W", 22, 0, 20, o.forwardKey);
            key(c, "A", 0, 22, 20, o.leftKey);
            key(c, "S", 22, 22, 20, o.backKey);
            key(c, "D", 44, 22, 20, o.rightKey);
            key(c, "ЛКМ", 0, 44, 31, o.attackKey);
            key(c, "ПКМ", 33, 44, 31, o.useKey);
            key(c, "ПРОБЕЛ", 0, 66, 64, o.jumpKey);
        } else if (i == 3) {
            if (preview) box(c, 0, 0, 72, 18);
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            for (int n = 0; n < 4; n++) {
                ItemStack s = p.getEquippedStack(slots[n]);
                c.drawItem(s, n * 18, 0);
                c.drawStackOverlay(tr, s, n * 18, 0);
            }
        } else if (i == 4) {
            long now = System.currentTimeMillis();
            if (mc.targetedEntity instanceof LivingEntity e) { target = e; seen = now; }
            LivingEntity t = preview ? p : target;
            if (t != null && t.isAlive() && (preview || now - seen < 2000)) {
                float part = Math.min(1f, t.getHealth() / t.getMaxHealth());
                box(c, 0, 0, 120, 56);
                c.drawTextWithShadow(tr, t.getName(), 6, 5, WHITE);
                c.drawTextWithShadow(tr, String.format("HP: %.1f", t.getHealth()), 6, 16, 0xFFBBBBBB);
                c.fill(6, 28, 114, 32, 0xFF333340);
                c.fill(6, 28, 6 + (int) (108 * part), 32, Config.accent());
                EquipmentSlot[] gear = {EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND, EquipmentSlot.HEAD,
                        EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
                for (int n = 0; n < 6; n++) {
                    ItemStack st = t.getEquippedStack(gear[n]);
                    c.drawItem(st, 6 + n * 18, 36);
                    c.drawStackOverlay(tr, st, 6 + n * 18, 36);
                }
            }
        }
        if (i == 5) {
            java.util.List<String> rows = new java.util.ArrayList<>();
            for (var e : p.getStatusEffects()) {
                if (rows.size() >= 6) break;
                int sec = e.getDuration() / 20;
                String time = e.isInfinite() ? "∞" : String.format("%d:%02d", sec / 60, sec % 60);
                rows.add(e.getEffectType().value().getName().getString() + " " + (e.getAmplifier() + 1) + "  " + time);
            }
            if (preview && rows.isEmpty()) rows.add("Скорость 1  1:30");
            if (!rows.isEmpty()) card(c, "Эффекты", rows);
        } else if (i == 6) {
            box(c, 0, 0, 164, 56);
            for (int n = 0; n < 27; n++) {
                ItemStack st = p.getInventory().main.get(n + 9);
                int x = 3 + n % 9 * 18, y = 2 + n / 9 * 18;
                c.drawItem(st, x, y);
                c.drawStackOverlay(tr, st, x, y);
            }
        } else if (i == 7) {
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            String[] names = {"Шлем", "Нагр.", "Поножи", "Ботинки"};
            int y = 0;
            for (int n = 0; n < 4; n++) {
                ItemStack st = p.getEquippedStack(slots[n]);
                if (!st.isDamageable()) continue;
                line(c, names[n] + " " + (st.getMaxDamage() - st.getDamage()) * 100 / st.getMaxDamage() + "%", y);
                y += 11;
            }
            if (preview && y == 0) line(c, "Прочность", 0);
        } else if (i == 8) {
            line(c, "CPS " + LEFT.size() + " | " + RIGHT.size(), 0);
        } else if (i == 9) {
            String[] dirs = {"Юг", "Ю-З", "Запад", "С-З", "Север", "С-В", "Восток", "Ю-В"};
            float yaw = ((p.getYaw() % 360) + 360) % 360;
            line(c, dirs[Math.round(yaw / 45) % 8] + "  " + (int) yaw + "°", 0);
        } else if (i == 10) {
            line(c, java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")), 0);
        } else if (i == 11) {
            var server = mc.getCurrentServerEntry();
            line(c, server == null ? "Одиночная игра" : server.address, 0);
        } else if (i == 12) {
            long sec = (System.currentTimeMillis() - START) / 1000;
            line(c, String.format("Сессия %d:%02d:%02d", sec / 3600, sec / 60 % 60, sec % 60), 0);
        } else if (i == 13) {
            var key = mc.world.getBiome(p.getBlockPos()).getKey();
            key.ifPresent(k -> line(c, net.minecraft.text.Text.translatable(
                    "biome." + k.getValue().getNamespace() + "." + k.getValue().getPath()).getString(), 0));
        } else if (i == 14) {
            int y = 0;
            for (String[] m : Config.MODULES) {
                if (!Config.on(m[0]) || m[0].equals("modules")) continue;
                line(c, m[1], y);
                y += 11;
            }
        }
        if (i == 15 && !Wallpaper.image(c, Config.data.photo, 0, 0, 96, 54) && preview) line(c, "Выберите фото", 0);
        if (i == 16) line(c, "Тотемы: " + p.getInventory().count(net.minecraft.item.Items.TOTEM_OF_UNDYING), 0);
        if (i == 17) line(c, String.format("%.1f бл/с", Math.hypot(p.getX() - p.prevX, p.getZ() - p.prevZ) * 20), 0);
        if (i == 18) line(c, String.format("Насыщение: %.1f", p.getHungerManager().getSaturationLevel()), 0);
        if (i == 19) {
            // только те, кого видно: за стенами окно не ищет
            var seenPlayers = mc.world.getPlayers().stream()
                    .filter(o -> o != p && !o.isInvisible() && p.distanceTo(o) <= 300 && p.canSee(o))
                    .sorted(java.util.Comparator.comparingDouble(p::distanceTo)).limit(7).toList();
            box(c, 0, 0, 130, 20 + Math.max(1, seenPlayers.size()) * 12);
            c.drawTextWithShadow(tr, "Игроки рядом", 8, 5, Config.accent());
            int y = 18;
            for (var other : seenPlayers) {
                c.drawTextWithShadow(tr, other.getName().getString(), 8, y, WHITE);
                String far = (int) p.distanceTo(other) + " м";
                c.drawTextWithShadow(tr, far, 124 - tr.getWidth(far), y, 0xFFBBBBBB);
                y += 12;
            }
            if (seenPlayers.isEmpty()) c.drawTextWithShadow(tr, "никого не видно", 8, y, 0xFF888899);
        }
        if (i == 20) Minimap.draw(c);
        if (i >= 21) Add.draw(c, i, preview);
        c.getMatrices().pop();
    }

    static void line(DrawContext c, String text, int y) {
        var tr = MinecraftClient.getInstance().textRenderer;
        box(c, 0, y, tr.getWidth(text) + 18, 13);
        c.fill(5, y + 5, 8, y + 8, Config.accent());
        c.drawTextWithShadow(tr, text, 12, y + 3, WHITE);
    }

    // карточка: заголовок, ниже строки «название  значение»
    static void card(DrawContext c, String title, java.util.List<String> rows) {
        var tr = MinecraftClient.getInstance().textRenderer;
        int w = Math.max(110, tr.getWidth(title) + 30);
        for (String row : rows) w = Math.max(w, tr.getWidth(row) + 24);
        box(c, 0, 0, w, 20 + rows.size() * 12);
        c.drawTextWithShadow(tr, title, 8, 5, WHITE);
        c.fill(w - 13, 6, w - 8, 11, Config.accent());
        c.fill(6, 16, w - 6, 17, 0x30FFFFFF);
        for (int n = 0; n < rows.size(); n++) {
            String[] part = rows.get(n).split("  ", 2);
            c.drawTextWithShadow(tr, part[0], 8, 20 + n * 12, 0xFFCCCCD8);
            if (part.length > 1) c.drawTextWithShadow(tr, part[1], w - 8 - tr.getWidth(part[1]), 20 + n * 12, Config.accent());
        }
    }

    // shape: квадрат, круглые углы, скошенные углы, полукруг; если «Форма HUD» выключена — круглые углы
    static void box(DrawContext c, int x, int y, int w, int h) {
        int shape = Config.on("shape") ? Math.floorMod(Config.data.shape, 4) : 1;
        int r = shape == 1 ? 5 : shape == 2 ? 6 : Math.min(h / 2, 9);
        for (int row = 0; row < h; row++) {
            int edge = Math.min(row, h - 1 - row), inset = 0;
            if (shape != 0 && edge < r) {
                double d = r - edge - 0.5;
                inset = shape == 2 ? r - edge : (int) Math.round(r - Math.sqrt(r * r - d * d));
            }
            c.fill(x + inset, y + row, x + w - inset, y + row + 1, BG);
        }
    }

    private static void key(DrawContext c, String name, int x, int y, int w, KeyBinding k) {
        var tr = MinecraftClient.getInstance().textRenderer;
        c.fill(x, y, x + w, y + 20, k.isPressed() ? Config.accent() : BG);
        c.drawCenteredTextWithShadow(tr, name, x + w / 2, y + 6, WHITE);
    }
}
