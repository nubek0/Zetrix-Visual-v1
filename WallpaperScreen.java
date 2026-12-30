package zetrix.visual;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import java.nio.file.*;
import java.util.*;

public class WallpaperScreen extends Screen {
    private static final String[][] GAME = {{"sunset", "Закат"}, {"sea", "Море"}, {"wanderer", "Странник"},
            {"creebet", "Крипер"}, {"fighters", "Бойцы"}, {"skull_and_roses", "Череп и розы"}};
    private final Screen parent;
    private boolean toHud;
    private int page;

    public WallpaperScreen(Screen parent) {
        super(Text.literal("Обои и фото"));
        this.parent = parent;
    }

    private List<Path> photos() {
        List<Path> out = new ArrayList<>();
        for (Path dir : new Path[]{Wallpaper.DIR, client.runDirectory.toPath().resolve("screenshots")}) {
            try (var files = Files.list(dir)) {
                files.filter(f -> f.toString().toLowerCase().matches(".*\\.(png|jpg|jpeg)"))
                        .sorted().forEach(out::add);
            } catch (Exception ignored) { }
        }
        return out;
    }

    private void choose(String name) {
        if (toHud) {
            Config.data.photo = name;
            Config.data.enabled.add("photo");
        } else {
            Config.data.wallpaper = name;
            Config.data.enabled.add("wallpaper");
        }
        Config.save();
    }

    private void button(String text, int x, int y, int w, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(text), b -> action.run()).dimensions(x, y, w, 20).build());
    }

    @Override
    protected void init() {
        try { Files.createDirectories(Wallpaper.DIR); } catch (Exception ignored) { }
        int x = width / 2 - 154;
        button(toHud ? "Ставить: фото на HUD" : "Ставить: обои меню", x, 24, 150, () -> { toHud = !toHud; clearAndInit(); });
        button("Открыть папку фото", x + 158, 24, 150, () -> Util.getOperatingSystem().open(Wallpaper.DIR.toFile()));
        for (int i = 0; i < GAME.length; i++) {
            String id = "mc:" + GAME[i][0];
            button(GAME[i][1], x, 50 + i * 22, 100, () -> choose(id));
        }
        List<Path> all = photos();
        if (page * 6 >= all.size()) page = 0;
        for (int i = page * 6; i < Math.min(all.size(), page * 6 + 6); i++) {
            Path f = all.get(i);
            String name = f.getFileName().toString();
            button(name.length() > 30 ? name.substring(0, 30) + "…" : name, x + 108, 50 + (i % 6) * 22, 176,
                    () -> choose(f.toString()));
            addDrawableChild(ButtonWidget.builder(Text.literal("✖"), b -> {
                // удаление только со второго нажатия
                if (!b.getMessage().getString().equals("?")) { b.setMessage(Text.literal("?")); return; }
                try { Files.deleteIfExists(f); } catch (Exception e) { e.printStackTrace(); }
                clearAndInit();
            }).dimensions(x + 288, 50 + (i % 6) * 22, 20, 20).build());
        }
        button("Сменить цвет кнопок", width / 2 - 100, height - 52, 200, () -> {
            Config.data.color = (Config.data.color + 1) % Config.COLORS.length;
            Config.save();
        });
        button("Ещё фото", x, height - 28, 100, () -> { page++; clearAndInit(); });
        button("Обычный фон", x + 104, height - 28, 100, () -> {
            Config.data.enabled.remove("wallpaper");
            Config.save();
        });
        button("Назад", x + 208, height - 28, 100, this::close);
    }

    public void onFilesDropped(List<Path> paths) {
        for (Path p : paths)
            try { Files.copy(p, Wallpaper.DIR.resolve(p.getFileName()), StandardCopyOption.REPLACE_EXISTING); }
            catch (Exception e) { e.printStackTrace(); }
        clearAndInit();
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        super.render(c, mx, my, delta);
        c.drawCenteredTextWithShadow(textRenderer, "Перетащите фото прямо в это окно", width / 2, 10, Config.accent());
    }

    @Override
    public void close() { client.setScreen(parent); }
}
