package zetrix.visual;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import java.io.InputStream;
import java.nio.file.*;

/** Пиксельный редактор предметов: сохраняет свой ресурспак ZetrixPaint. */
public class PaintScreen extends Screen {
    private static final String[] ITEMS = {"netherite_sword", "diamond_sword", "iron_sword", "golden_sword",
            "netherite_pickaxe", "netherite_axe", "diamond_pickaxe", "golden_apple", "enchanted_golden_apple",
            "ender_pearl", "totem_of_undying", "end_crystal", "mace", "arrow"};
    private static final int[] PALETTE = {0xFF000000, 0xFF555555, 0xFFAAAAAA, 0xFFFFFFFF, 0xFFFF3B3B, 0xFFFF8A00,
            0xFFFFE600, 0xFF39D353, 0xFF00C2A8, 0xFF4FC3FF, 0xFF2F5BFF, 0xFF9B6BFF, 0xFFFF5FA2, 0xFF8B4A1F,
            0xFF5A0F1F, 0xFF0F2A4A};
    private final Screen parent;
    private String item = ITEMS[0], status = "";
    private int[][] pixels;
    private int color = PALETTE[4];

    public PaintScreen(Screen parent) {
        super(Text.literal("Редактор предметов"));
        this.parent = parent;
    }

    private Path pack() { return client.getResourcePackDir().resolve("ZetrixPaint"); }
    private Path file() { return pack().resolve("assets/minecraft/textures/item/" + item + ".png"); }

    private void load(String name) {
        item = name;
        pixels = null;
        status = "";
        try {
            InputStream stream;
            if (Files.exists(file())) stream = Files.newInputStream(file());
            else {
                var found = client.getResourceManager().getResource(Identifier.ofVanilla("textures/item/" + name + ".png"));
                if (found.isEmpty()) { status = "§cУ этого предмета нет плоской картинки"; return; }
                stream = found.get().getInputStream();
            }
            try (stream; NativeImage image = NativeImage.read(stream)) {
                int size = image.getWidth();
                if (size != image.getHeight() || size > 32) { status = "§cТакую картинку редактор не открывает"; return; }
                pixels = new int[size][size];
                for (int x = 0; x < size; x++)
                    for (int y = 0; y < size; y++) pixels[x][y] = image.getColorArgb(x, y);
            }
        } catch (Exception e) {
            e.printStackTrace();
            status = "§cНе удалось открыть";
        }
    }

    private void apply() {
        try (NativeImage image = new NativeImage(pixels.length, pixels.length, true)) {
            for (int x = 0; x < pixels.length; x++)
                for (int y = 0; y < pixels.length; y++) image.setColorArgb(x, y, pixels[x][y]);
            Files.createDirectories(file().getParent());
            image.writeTo(file());
            reload();
            status = "§aСохранено";
        } catch (Exception e) {
            e.printStackTrace();
            status = "§cНе удалось сохранить";
        }
    }

    private void reload() throws Exception {
        Files.createDirectories(pack());
        Files.writeString(pack().resolve("pack.mcmeta"),
                "{\"pack\":{\"pack_format\":46,\"description\":\"Zetrix Paint\"}}");
        var manager = client.getResourcePackManager();
        manager.scanPacks();
        if (manager.enable("file/ZetrixPaint")) client.options.refreshResourcePacks(manager);
        else client.reloadResources();
    }

    private void button(String text, int x, int y, int w, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(text), b -> action.run()).dimensions(x, y, w, 18).build());
    }

    private void step(int by) {
        int at = java.util.Arrays.asList(ITEMS).indexOf(item);
        load(ITEMS[Math.floorMod(at + by, ITEMS.length)]);
    }

    private int cell() { return Math.max(4, Math.min(12, (height - 60) / (pixels == null ? 16 : pixels.length))); }
    private int left() { return width / 2 - 130; }

    @Override
    protected void init() {
        if (pixels == null && status.isEmpty()) load(item);
        int x = width / 2 + 70;
        button("◀", x, 30, 28, () -> step(-1));
        button("▶", x + 72, 30, 28, () -> step(1));
        button("В руке", x + 30, 30, 40, () -> {
            var stack = client.player == null ? null : client.player.getMainHandStack();
            if (stack != null && !stack.isEmpty()) load(Registries.ITEM.getId(stack.getItem()).getPath());
        });
        button("Применить", x, height - 72, 100, () -> { if (pixels != null) apply(); });
        button("Вернуть как было", x, height - 50, 100, () -> {
            try {
                Files.deleteIfExists(file());
                reload();
                load(item);
                status = "§aВозвращено, перезайди в редактор";
            } catch (Exception e) { status = "§cНе получилось"; }
        });
        button("Назад", x, height - 28, 100, this::close);
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        super.render(c, mx, my, delta);
        c.drawCenteredTextWithShadow(textRenderer, item, width / 2, 8, Config.accent());
        c.drawCenteredTextWithShadow(textRenderer, status, width / 2, 19, 0xFFFFFFFF);
        if (pixels != null) {
            int s = cell(), x0 = left(), y0 = 32;
            for (int x = 0; x < pixels.length; x++)
                for (int y = 0; y < pixels.length; y++) {
                    int px = x0 + x * s, py = y0 + y * s;
                    c.fill(px, py, px + s, py + s, (x + y) % 2 == 0 ? 0xFF2A2A33 : 0xFF33333E);
                    c.fill(px, py, px + s, py + s, pixels[x][y]);
                }
        }
        int x = width / 2 + 70;
        for (int i = 0; i < PALETTE.length; i++) {
            int px = x + i % 4 * 25, py = 54 + i / 4 * 17;
            if (PALETTE[i] == color) c.fill(px - 1, py - 1, px + 24, py + 16, 0xFFFFFFFF);
            c.fill(px, py, px + 23, py + 15, PALETTE[i]);
        }
        c.drawTextWithShadow(textRenderer, "ПКМ — стереть", x, 126, 0xFF9999AA);
        c.drawTextWithShadow(textRenderer, "Колёсико — взять цвет", x, 137, 0xFF9999AA);
    }

    private boolean paint(double mx, double my, int button) {
        if (pixels == null || mx < left() || my < 32) return false;
        int x = (int) (mx - left()) / cell(), y = (int) (my - 32) / cell();
        if (x >= pixels.length || y >= pixels.length) return false;
        if (button == 2) { if (pixels[x][y] != 0) color = pixels[x][y]; }
        else pixels[x][y] = button == 1 ? 0 : color;
        return true;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int x = width / 2 + 70;
        for (int i = 0; i < PALETTE.length; i++) {
            int px = x + i % 4 * 25, py = 54 + i / 4 * 17;
            if (mx >= px && mx < px + 23 && my >= py && my < py + 15) { color = PALETTE[i]; return true; }
        }
        return paint(mx, my, button) || super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        return paint(mx, my, button) || super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public void close() { client.setScreen(parent); }
}
