package zetrix.visual;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screen.Screen;

/** Анимация открытия для окон мода — та же, что выбрана для меню. */
public class Anim {
    private static Screen last;
    private static long start;

    public static void init() {
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (!(screen instanceof BrowserScreen || screen instanceof FriendsScreen || screen instanceof WallpaperScreen
                    || screen instanceof ConfigScreen || screen instanceof BindsScreen || screen instanceof MessengerScreen))
                return;
            if (screen != last) {
                last = screen;
                start = System.currentTimeMillis();
            }
            ScreenEvents.beforeRender(screen).register((s, c, mx, my, delta) -> {
                float t = Math.min(1f, (System.currentTimeMillis() - start) / 300f);
                float off = Config.on("menuanim") ? (1 - t) * (1 - t) : 0;
                c.getMatrices().push();
                switch (Math.floorMod(Config.data.menuAnim, 5)) {
                    case 0 -> c.getMatrices().translate(0, off * h, 0);
                    case 1 -> c.getMatrices().translate(0, -off * h, 0);
                    case 2 -> c.getMatrices().translate(-off * w, 0, 0);
                    case 3 -> c.getMatrices().translate(off * w, 0, 0);
                    default -> {
                        c.getMatrices().translate(w / 2f * off, h / 2f * off, 0);
                        c.getMatrices().scale(1 - off, 1 - off, 1);
                    }
                }
            });
            ScreenEvents.afterRender(screen).register((s, c, mx, my, delta) -> c.getMatrices().pop());
        });
    }
}
