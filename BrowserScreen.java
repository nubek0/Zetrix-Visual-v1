package zetrix.visual;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class BrowserScreen extends Screen {
    private static final int TOP = 28;
    private final Screen parent;
    private TextFieldWidget input;
    private String message = "";

    public BrowserScreen(Screen parent) {
        super(Text.literal("Браузер"));
        this.parent = parent;
    }

    private void go(String text) {
        String q = text.trim();
        if (q.isEmpty()) return;
        String url = q.startsWith("https://") ? q
                : "https://www.youtube.com/results?search_query=" + URLEncoder.encode(q, StandardCharsets.UTF_8);
        if (!Web.open(url))
            message = Web.installed() ? "MCEF ещё загружается, подождите и попробуйте снова" : "Установите мод MCEF для Fabric 1.21.4";
        else {
            resizeBrowser();
            unfocus();
        }
    }

    private void resizeBrowser() {
        double s = client.getWindow().getScaleFactor();
        Web.call("resize", (int) ((width - 8) * s), (int) ((height - TOP - 4) * s));
        Web.call("setFocus", true);
    }

    private void unfocus() {
        input.setFocused(false);
        setFocused(null);
    }

    private void button(String text, int x, int w, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(text), b -> action.run()).dimensions(x, 4, w, 20).build());
    }

    @Override
    protected void init() {
        button("<", 4, 20, () -> Web.call("goBack"));
        button(">", 26, 20, () -> Web.call("goForward"));
        button("YouTube", 48, 56, () -> go("https://www.youtube.com"));
        input = new TextFieldWidget(textRenderer, 108, 4, width - 108 - 112, 20, Text.literal("Поиск"));
        input.setMaxLength(300);
        input.setPlaceholder(Text.literal("Поиск в YouTube или https://, затем Enter"));
        addDrawableChild(input);
        button(Config.on("videohud") ? "Мини: да" : "Мини: нет", width - 108, 62, () -> {
            if (!Config.data.enabled.remove("videohud")) Config.data.enabled.add("videohud");
            Config.save();
            clearAndInit();
        });
        button("Стоп", width - 44, 40, Web::close);
        if (Web.browser != null) resizeBrowser();
    }

    private boolean inView(double x, double y) { return Web.browser != null && y >= TOP && y < height - 4 && x >= 4 && x < width - 4; }

    private int px(double x) { return (int) ((x - 4) * client.getWindow().getScaleFactor()); }

    private int py(double y) { return (int) ((y - TOP) * client.getWindow().getScaleFactor()); }

    @Override
    public boolean mouseClicked(double x, double y, int b) {
        if (!inView(x, y)) return super.mouseClicked(x, y, b);
        unfocus();
        Web.call("sendMousePress", px(x), py(y), b);
        return true;
    }

    @Override
    public boolean mouseReleased(double x, double y, int b) {
        if (inView(x, y)) Web.call("sendMouseRelease", px(x), py(y), b);
        return super.mouseReleased(x, y, b);
    }

    @Override
    public void mouseMoved(double x, double y) {
        if (inView(x, y)) Web.call("sendMouseMove", px(x), py(y));
    }

    @Override
    public boolean mouseScrolled(double x, double y, double h, double v) {
        if (!inView(x, y)) return false;
        Web.call("sendMouseWheel", px(x), py(y), v, 0);
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            close();
            return true;
        }
        if (input.isFocused()) {
            if (key == GLFW.GLFW_KEY_ENTER) {
                go(input.getText());
                return true;
            }
            return super.keyPressed(key, scan, mods);
        }
        Web.call("sendKeyPress", key, scan, mods);
        return true;
    }

    @Override
    public boolean keyReleased(int key, int scan, int mods) {
        if (!input.isFocused()) Web.call("sendKeyRelease", key, scan, mods);
        return true;
    }

    @Override
    public boolean charTyped(char ch, int mods) {
        if (input.isFocused()) return super.charTyped(ch, mods);
        Web.call("sendKeyTyped", ch, mods);
        return true;
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        super.render(c, mx, my, delta);
        Web.draw(c, 4, TOP, width - 8, height - TOP - 4);
        if (Web.browser == null)
            c.drawCenteredTextWithShadow(textRenderer, message.isEmpty() ? "Нажмите YouTube или введите запрос" : message,
                    width / 2, height / 2, Config.accent());
    }

    @Override
    public void close() { client.setScreen(parent); }
}
