package zetrix.visual;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.session.Session;
import net.minecraft.text.Text;
import net.minecraft.util.Uuids;
import zetrix.visual.mixin.SessionMixin;
import java.nio.file.*;
import java.util.*;

/** Офлайн-ники: сохраняются и меняются без перезапуска игры. */
public class AccountScreen extends Screen {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("zetrix_accounts.json");
    private static Session original;
    private final Screen parent;
    private final List<String> names = load();
    private TextFieldWidget input;

    public AccountScreen(Screen parent) {
        super(Text.literal("Сменить ник"));
        this.parent = parent;
    }

    private static List<String> load() {
        try {
            String[] data = new Gson().fromJson(Files.readString(FILE), String[].class);
            if (data != null) return new ArrayList<>(Arrays.asList(data));
        } catch (Exception ignored) { }
        return new ArrayList<>();
    }

    private void save() {
        try { Files.writeString(FILE, new Gson().toJson(names)); }
        catch (Exception e) { e.printStackTrace(); }
    }

    private static void use(Session session) {
        var mc = MinecraftClient.getInstance();
        if (original == null) original = mc.getSession();
        ((SessionMixin) (Object) mc).zetrix$setSession(session);
    }

    private void button(String text, int x, int y, int w, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(text), b -> action.run()).dimensions(x, y, w, 20).build());
    }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        input = new TextFieldWidget(textRenderer, x, 34, 130, 20, Text.literal("Ник"));
        input.setMaxLength(16);
        input.setPlaceholder(Text.literal("Новый ник"));
        addDrawableChild(input);
        button("Добавить", x + 134, 34, 66, () -> {
            String n = input.getText().trim();
            if (!n.matches("[A-Za-z0-9_]{3,16}") || names.contains(n) || names.size() >= 6) return;
            names.add(n);
            save();
            clearAndInit();
        });
        for (int i = 0; i < names.size(); i++) {
            String n = names.get(i);
            int y = 62 + i * 22;
            button(n, x, y, 176, () -> {
                use(new Session(n, Uuids.getOfflinePlayerUuid(n), "0", Optional.empty(), Optional.empty(),
                        Session.AccountType.LEGACY));
                clearAndInit();
            });
            button("✖", x + 180, y, 20, () -> {
                names.remove(n);
                save();
                clearAndInit();
            });
        }
        button("Мой обычный аккаунт", x, height - 52, 200, () -> {
            if (original != null) use(original);
            clearAndInit();
        });
        button("Назад", x, height - 28, 200, this::close);
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        super.render(c, mx, my, delta);
        c.drawCenteredTextWithShadow(textRenderer, "Сейчас: " + client.getSession().getUsername(), width / 2, 14, Config.accent());
    }

    @Override
    public void close() { client.setScreen(parent); }
}
