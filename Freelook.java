package zetrix.visual;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class Freelook {
    public static boolean active;
    public static float yaw, pitch, distance = 4f;
    public static KeyBinding key;
    private static Perspective old;

    public static void init() {
        key = KeyBindingHelper.registerKeyBinding(new KeyBinding("Обзор 360",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_ALT, "Zetrix Visual"));
    }

    public static void tick(MinecraftClient mc) {
        boolean want = Config.on("freelook") && key.isPressed() && mc.currentScreen == null;
        if (want && !active) {
            old = mc.options.getPerspective();
            yaw = mc.player.getYaw();
            pitch = mc.player.getPitch();
            mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
        } else if (!want && active) mc.options.setPerspective(old);
        active = want;
    }
}
