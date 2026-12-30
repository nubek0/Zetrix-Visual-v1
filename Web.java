package zetrix.visual;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.*;
import java.lang.reflect.Method;

/** Связь с модом MCEF. Через reflection, чтобы Zetrix собирался и работал без него. */
public class Web {
    public static Object browser;

    public static boolean installed() { return FabricLoader.getInstance().isModLoaded("mcef"); }

    private static Object invoke(Object target, Class<?> type, String name, Object... args) {
        for (Method m : type.getMethods()) {
            if (!m.getName().equals(name) || m.getParameterCount() != args.length) continue;
            Class<?>[] p = m.getParameterTypes();
            Object[] a = args.clone();
            for (int i = 0; i < a.length; i++) {
                if (a[i] instanceof Number n) {
                    if (p[i] == int.class) a[i] = n.intValue();
                    else if (p[i] == long.class) a[i] = n.longValue();
                    else if (p[i] == double.class) a[i] = n.doubleValue();
                } else if (a[i] instanceof Character ch && p[i] == int.class) a[i] = (int) ch;
            }
            try { return m.invoke(target, a); }
            catch (IllegalArgumentException wrongOverload) { continue; }
            catch (Exception e) { e.printStackTrace(); return null; }
        }
        return null;
    }

    public static void call(String name, Object... args) {
        if (browser != null) invoke(browser, browser.getClass(), name, args);
    }

    public static boolean open(String url) {
        if (!installed()) return false;
        try {
            Class<?> mcef = Class.forName("com.cinemamod.mcef.MCEF");
            if (!Boolean.TRUE.equals(invoke(null, mcef, "isInitialized"))) return false;
            if (browser == null) browser = invoke(null, mcef, "createBrowser", url, false);
            else call("loadURL", url);
        } catch (Exception e) { e.printStackTrace(); }
        return browser != null;
    }

    public static void close() {
        call("close");
        browser = null;
    }

    public static void draw(DrawContext c, int x, int y, int w, int h) {
        if (browser == null) return;
        Object renderer = invoke(browser, browser.getClass(), "getRenderer");
        if (renderer == null) return;
        Object id = invoke(renderer, renderer.getClass(), "getTextureID");
        if (!(id instanceof Integer texture)) return;
        c.draw();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
        RenderSystem.setShaderTexture(0, texture);
        var matrix = c.getMatrices().peek().getPositionMatrix();
        var buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        buffer.vertex(matrix, x, y + h, 0).texture(0, 1).color(-1);
        buffer.vertex(matrix, x + w, y + h, 0).texture(1, 1).color(-1);
        buffer.vertex(matrix, x + w, y, 0).texture(1, 0).color(-1);
        buffer.vertex(matrix, x, y, 0).texture(0, 0).color(-1);
        BufferRenderer.drawWithGlobalProgram(buffer.end());
    }

    // маленький экран во время игры
    public static void hud(DrawContext c) {
        var mc = MinecraftClient.getInstance();
        if (browser == null || !Config.on("videohud") || mc.options.hudHidden || mc.currentScreen instanceof BrowserScreen) return;
        int w = c.getScaledWindowWidth() / 4, h = w * 9 / 16;
        draw(c, c.getScaledWindowWidth() - w - 6, 6, w, h);
    }
}
