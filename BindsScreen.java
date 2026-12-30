package zetrix.visual;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class BindsScreen extends Screen {
    private int waiting = -1;

    public BindsScreen() { super(Text.literal("Бинды")); }

    private static String name(int key) {
        return key <= 0 ? "Клавиша" : InputUtil.fromKeyCode(key, 0).getLocalizedText().getString();
    }

    @Override
    protected void init() {
        while (Config.data.binds.size() < 7) Config.data.binds.add(new Config.Bind());
        for (int i = 0; i < 7; i++) {
            int n = i, y = 30 + i * 24;
            Config.Bind bind = Config.data.binds.get(i);
            var field = new TextFieldWidget(textRenderer, width / 2 - 150, y, 210, 20, Text.literal("Команда"));
            field.setMaxLength(100);
            field.setPlaceholder(Text.literal("/spawn или сообщение"));
            field.setText(bind.command);
            field.setChangedListener(s -> bind.command = s);
            addDrawableChild(field);
            addDrawableChild(ButtonWidget.builder(Text.literal(waiting == n ? "> ? <" : name(bind.key)), b -> {
                waiting = n;
                b.setMessage(Text.literal("> ? <"));
            }).dimensions(width / 2 + 64, y, 86, 20).build());
        }
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (waiting < 0) return super.keyPressed(key, scan, mods);
        Config.data.binds.get(waiting).key = key == GLFW.GLFW_KEY_ESCAPE ? 0 : key;
        waiting = -1;
        clearAndInit();
        return true;
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        super.render(c, mx, my, delta);
        c.drawCenteredTextWithShadow(textRenderer, "Бинды команд (Esc при выборе — убрать клавишу)", width / 2, 12, Config.accent());
    }

    @Override
    public void close() {
        Config.save();
        client.setScreen(new MenuScreen());
    }
}
