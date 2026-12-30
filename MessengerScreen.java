package zetrix.visual;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class MessengerScreen extends Screen {
    private final Screen parent;
    private final String friend;
    private TextFieldWidget input;

    public MessengerScreen(Screen parent, String friend) {
        super(Text.literal("Чат"));
        this.parent = parent;
        this.friend = friend;
    }

    @Override
    protected void init() {
        input = new TextFieldWidget(textRenderer, width / 2 - 150, height - 32, 300, 20, Text.literal("Сообщение"));
        input.setMaxLength(80);
        input.setPlaceholder(Text.literal("Напишите и нажмите Enter"));
        addDrawableChild(input);
        setInitialFocus(input);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_ENTER && !input.getText().isBlank()) {
            Social.message(friend, input.getText().trim());
            input.setText("");
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        super.render(c, mx, my, delta);
        c.drawCenteredTextWithShadow(textRenderer, "Чат: " + friend, width / 2, 10, Config.accent());
        var lines = Social.data.history.stream().filter(s -> s.startsWith(friend + "|")).toList();
        int y = height - 46;
        for (int i = lines.size() - 1; i >= 0 && y > 24; i--, y -= 12) {
            String[] p = lines.get(i).split("\\|", 3);
            c.drawTextWithShadow(textRenderer, p[1] + ": " + p[2], width / 2 - 150, y,
                    p[1].equals("Вы") ? Config.accent() : 0xFFFFFFFF);
        }
    }

    @Override
    public void close() { client.setScreen(parent); }
}
