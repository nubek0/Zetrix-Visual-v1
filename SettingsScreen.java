package zetrix.visual;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import java.util.List;

public class SettingsScreen extends Screen {
    private static final int W = 220;
    private final Screen parent;
    private final List<Setting> list;
    private Setting drag;

    public SettingsScreen(Screen parent, String module) {
        super(Text.literal("Настройки"));
        this.parent = parent;
        list = Setting.of(module);
    }

    private int x() { return (width - W) / 2; }
    private int y(int i) { return height / 2 - list.size() * 15 + i * 30; }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        c.fill(0, 0, width, height, 0x90000000);
        c.fill(x() - 10, y(0) - 24, x() + W + 10, y(list.size()) + 14, 0xE6101017);
        c.drawCenteredTextWithShadow(textRenderer, "Zetrix • настройки", width / 2, y(0) - 16, Config.accent());
        for (int i = 0; i < list.size(); i++) {
            Setting s = list.get(i);
            int fill = Math.round((s.get() - s.min()) / (s.max() - s.min()) * W);
            c.drawTextWithShadow(textRenderer, s.name() + ": " + (s.key().equals("style")
                    ? (s.module().equals("jump") ? new String[]{"Обычный", "Искры", "Огонь", "Волшебный"} : Marker.SHAPES)[Math.round(s.get())] : s.get()), x(), y(i), 0xFFFFFFFF);
            c.fill(x(), y(i) + 14, x() + W, y(i) + 18, 0xFF333340);
            c.fill(x(), y(i) + 14, x() + fill, y(i) + 18, Config.accent());
            c.fill(x() + fill - 2, y(i) + 11, x() + fill + 2, y(i) + 21, 0xFFFFFFFF);
        }
        c.drawCenteredTextWithShadow(textRenderer, "Esc — назад", width / 2, y(list.size()) + 2, 0xFF888899);
    }

    private void apply(double mx) {
        drag.set(drag.min() + (float) ((mx - x()) / W) * (drag.max() - drag.min()));
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (int i = 0; i < list.size(); i++)
            if (mx >= x() - 4 && mx <= x() + W + 4 && my >= y(i) + 8 && my <= y(i) + 24) {
                drag = list.get(i);
                apply(mx);
                return true;
            }
        return false;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (drag == null) return false;
        apply(mx);
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        drag = null;
        return true;
    }

    @Override
    public void close() {
        Config.save();
        client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() { return false; }
}
