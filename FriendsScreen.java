package zetrix.visual;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.text.Text;

public class FriendsScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget nick, url;

    public FriendsScreen(Screen parent) {
        super(Text.literal("Друзья"));
        this.parent = parent;
    }

    private ButtonWidget button(String text, int x, int y, int w, Runnable action) {
        return addDrawableChild(ButtonWidget.builder(Text.literal(text), b -> action.run()).dimensions(x, y, w, 20).build());
    }

    private static boolean playing(String server) { return !server.isEmpty() && server.contains("."); }

    @Override
    protected void init() {
        int x = width / 2 - 160;
        url = new TextFieldWidget(textRenderer, x, 24, 200, 20, Text.literal("База"));
        url.setMaxLength(200);
        url.setPlaceholder(Text.literal("Адрес базы Firebase"));
        url.setText(Social.data.url);
        url.setChangedListener(s -> { Social.data.url = s.trim(); Social.save(); });
        addDrawableChild(url);
        button(Social.data.share ? "Мой статус: виден" : "Мой статус: скрыт", x + 204, 24, 116, () -> {
            Social.data.share = !Social.data.share;
            Social.save();
            Social.refresh();
            clearAndInit();
        });
        nick = new TextFieldWidget(textRenderer, x, 48, 200, 20, Text.literal("Ник"));
        nick.setMaxLength(16);
        nick.setPlaceholder(Text.literal("Ник друга"));
        addDrawableChild(nick);
        button("Добавить друга", x + 204, 48, 116, () -> {
            String n = nick.getText().trim();
            if (!n.matches("[A-Za-z0-9_]{3,16}") || Social.data.friends.contains(n) || Social.data.friends.size() >= 6) return;
            Social.data.friends.add(n);
            Social.save();
            Social.refresh();
            clearAndInit();
        });
        for (int i = 0; i < Social.data.friends.size(); i++) {
            String f = Social.data.friends.get(i);
            int y = 76 + i * 24;
            button("Чат", x + 190, y, 34, () -> client.setScreen(new MessengerScreen(this, f)));
            button("IP", x + 226, y, 22, () -> {
                String s = Social.status.getOrDefault(f, "");
                if (playing(s)) client.keyboard.setClipboard(s);
            });
            button("Зайти", x + 250, y, 46, () -> {
                String s = Social.status.getOrDefault(f, "");
                if (playing(s) && client.world == null)
                    ConnectScreen.connect(this, client, ServerAddress.parse(s),
                            new ServerInfo(f, s, ServerInfo.ServerType.OTHER), false, null);
            });
            button("✖", x + 298, y, 22, () -> {
                Social.data.friends.remove(f);
                Social.save();
                clearAndInit();
            });
        }
        button("Назад", width / 2 - 60, height - 28, 120, this::close);
        Social.refresh();
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        super.render(c, mx, my, delta);
        c.drawCenteredTextWithShadow(textRenderer, "Друзья Zetrix", width / 2, 9, Config.accent());
        int x = width / 2 - 160;
        for (int i = 0; i < Social.data.friends.size(); i++) {
            String f = Social.data.friends.get(i), s = Social.status.getOrDefault(f, "");
            c.drawTextWithShadow(textRenderer, f, x, 78 + i * 24, 0xFFFFFFFF);
            c.drawTextWithShadow(textRenderer, s.isEmpty() ? "офлайн" : "онлайн: " + s, x, 88 + i * 24,
                    s.isEmpty() ? 0xFF888899 : 0xFF5CE68A);
        }
    }

    @Override
    public void close() { client.setScreen(parent); }
}
