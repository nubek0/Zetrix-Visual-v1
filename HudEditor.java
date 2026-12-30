package zetrix.visual;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class HudEditor extends Screen {
    private int drag = -1;
    private double ox, oy;

    public HudEditor() { super(Text.literal("HUD")); }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        c.fill(0, 0, width, height, 0x60000000);
        for (int i = 0; i < Hud.IDS.length; i++) if (Config.on(Hud.IDS[i])) Hud.draw(c, i, true);
        c.drawCenteredTextWithShadow(textRenderer, "Тяните мышкой • колесо — размер • ПКМ — сброс • Esc — назад",
                width / 2, 8, 0xFFFFFFFF);
    }

    private int at(double mx, double my) {
        for (int i = Hud.IDS.length - 1; i >= 0; i--)
            if (Config.on(Hud.IDS[i]) && Hud.hit(i, mx, my)) return i;
        return -1;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int i = at(mx, my);
        if (i < 0) return false;
        if (button == 1) Config.data.pos.remove(Hud.IDS[i]);
        else { drag = i; ox = mx - Hud.pos(i)[0]; oy = my - Hud.pos(i)[1]; }
        return true;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (drag < 0) return false;
        float[] p = Hud.pos(drag);
        p[0] = (float) Math.max(0, Math.min(width - 10, mx - ox));
        p[1] = (float) Math.max(0, Math.min(height - 10, my - oy));
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) { drag = -1; return true; }

    @Override
    public boolean mouseScrolled(double mx, double my, double h, double v) {
        int i = at(mx, my);
        if (i < 0) return false;
        float[] p = Hud.pos(i);
        p[2] = (float) Math.max(0.5, Math.min(2.5, p[2] + v * 0.1));
        return true;
    }

    @Override
    public void close() { Config.save(); client.setScreen(new MenuScreen()); }

    @Override
    public boolean shouldPause() { return false; }
}
