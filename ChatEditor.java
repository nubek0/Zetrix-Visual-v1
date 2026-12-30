package zetrix.visual;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;

public class ChatEditor {
    private static int drag = -1;
    private static double ox, oy;

    public static void init() {
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (!(screen instanceof ChatScreen)) return;
            drag = -1;
            ScreenEvents.afterRender(screen).register((s, c, mx, my, delta) -> {
                if (drag >= 0) {
                    float[] p = Hud.pos(drag);
                    p[0] = (float) Math.max(0, mx - ox);
                    p[1] = (float) Math.max(0, my - oy);
                }
                var tr = MinecraftClient.getInstance().textRenderer;
                String[] rows = {String.format("Рука %.1f", Config.data.handScale), String.format("Огонь ниже %.1f", Config.data.fireDown)};
                for (int i = 0; i < 2; i++) {
                    int y = h - 60 + i * 16, x = w - 140;
                    c.fill(x, y, x + 136, y + 14, 0xC0101016);
                    c.drawTextWithShadow(tr, "[-]", x + 4, y + 3, Config.accent());
                    c.drawCenteredTextWithShadow(tr, rows[i], x + 68, y + 3, 0xFFFFFFFF);
                    c.drawTextWithShadow(tr, "[+]", x + 114, y + 3, Config.accent());
                }
            });
            ScreenMouseEvents.allowMouseClick(screen).register((s, mx, my, button) -> {
                if (button != 0) return true;
                for (int i = 0; i < 2; i++) {
                    int y = h - 60 + i * 16, x = w - 140;
                    if (my < y || my >= y + 14 || mx < x || mx >= x + 136) continue;
                    float step = mx < x + 26 ? -0.1f : mx > x + 110 ? 0.1f : 0;
                    if (i == 0) Config.data.handScale = clamp(Config.data.handScale + step, 0.3f, 2f);
                    else Config.data.fireDown = clamp(Config.data.fireDown + step, 0f, 0.6f);
                    Config.save();
                    return false;
                }
                for (int i = Hud.IDS.length - 1; i >= 0; i--)
                    if (Config.on(Hud.IDS[i]) && Hud.hit(i, mx, my)) {
                        drag = i;
                        ox = mx - Hud.pos(i)[0];
                        oy = my - Hud.pos(i)[1];
                        return false;
                    }
                return true;
            });
            ScreenMouseEvents.afterMouseRelease(screen).register((s, mx, my, button) -> {
                if (drag >= 0) Config.save();
                drag = -1;
            });
        });
    }

    private static float clamp(float v, float min, float max) { return Math.max(min, Math.min(max, v)); }
}
