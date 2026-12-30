package zetrix.visual;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;

public class ZetrixVisual implements ClientModInitializer {
    public static KeyBinding zoomKey;
    private KeyBinding menuKey, shotKey, chatKey;
    private Integer oldFov;
    private boolean gaveVision, sprinting;
    private int ticks;

    @Override
    public void onInitializeClient() {
        Add.init();
        Sky.init();
        Badge.init();
        Marker.init();
        Atmos.init();
        ChatEditor.init();
        Freelook.init();
        Marks.init();
        Recorder.init();
        net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            boolean title = screen instanceof net.minecraft.client.gui.screen.TitleScreen;
            if (!title && !(screen instanceof net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen)) return;
            net.fabricmc.fabric.api.client.screen.v1.Screens.getButtons(screen).add(
                    net.minecraft.client.gui.widget.ButtonWidget.builder(net.minecraft.text.Text.literal("Сменить ник"),
                            b -> client.setScreen(new AccountScreen(screen)))
                            .dimensions(w - 86, title ? 78 : 6, 80, 20).build());
        });
        Anim.init();
        net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (!(screen instanceof net.minecraft.client.gui.screen.GameMenuScreen)) return;
            long start = System.currentTimeMillis();
            net.fabricmc.fabric.api.client.screen.v1.Screens.getButtons(screen).add(
                    net.minecraft.client.gui.widget.ButtonWidget.builder(net.minecraft.text.Text.literal("Браузер"),
                            b -> client.setScreen(new BrowserScreen(screen))).dimensions(8, 8, 80, 20).build());
            net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.afterRender(screen).register((s, c, mx, my, delta) -> {
                if (!Config.on("pauseanim")) return;
                float t = Math.min(1f, (System.currentTimeMillis() - start) / 350f);
                int x = w - Math.round(116 * (1 - (1 - t) * (1 - t)));
                c.fill(x, 8, x + 110, 48, 0xC0101018);
                c.fill(x, 8, x + 2, 48, Config.accent());
                c.drawTextWithShadow(client.textRenderer, "Zetrix Visual", x + 8, 14, Config.accent());
                c.drawTextWithShadow(client.textRenderer, client.getSession().getUsername(), x + 8, 26, 0xFFFFFFFF);
                c.drawTextWithShadow(client.textRenderer, "FPS: " + client.getCurrentFps(), x + 8, 36, 0xFFBBBBBB);
            });
        });
        net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (!overlay) Extras.chat(message.getString());
        });
        net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof net.minecraft.client.gui.screen.TitleScreen)
                net.fabricmc.fabric.api.client.screen.v1.Screens.getButtons(screen).add(
                        net.minecraft.client.gui.widget.ButtonWidget.builder(net.minecraft.text.Text.literal("Друзья"),
                                b -> client.setScreen(new FriendsScreen(screen))).dimensions(w - 86, 6, 80, 20).build());
            if (screen instanceof net.minecraft.client.gui.screen.TitleScreen)
                net.fabricmc.fabric.api.client.screen.v1.Screens.getButtons(screen).add(
                        net.minecraft.client.gui.widget.ButtonWidget.builder(net.minecraft.text.Text.literal("Обои"),
                                b -> client.setScreen(new WallpaperScreen(screen))).dimensions(w - 86, 30, 80, 20).build());
            if (screen instanceof net.minecraft.client.gui.screen.TitleScreen)
                net.fabricmc.fabric.api.client.screen.v1.Screens.getButtons(screen).add(
                        net.minecraft.client.gui.widget.ButtonWidget.builder(net.minecraft.text.Text.literal("Браузер"),
                                b -> client.setScreen(new BrowserScreen(screen))).dimensions(w - 86, 54, 80, 20).build());
        });
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("Меню Zetrix Visual",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "Zetrix Visual"));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("Зум",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, "Zetrix Visual"));
        shotKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("Скриншот Zetrix",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_F4, "Zetrix Visual"));
        chatKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("Мессенджер (с Shift)",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_M, "Zetrix Visual"));
        HudRenderCallback.EVENT.register((ctx, tick) -> {
            Hud.render(ctx);
            Web.hud(ctx);
        });
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient && Config.on("hit")) {
                MinecraftClient mc = MinecraftClient.getInstance();
                Styles.hit(entity);
            }
            if (world.isClient) Extras.attack(entity);
            return ActionResult.PASS;
        });
    }

    private void tick(MinecraftClient mc) {
        while (menuKey.wasPressed()) mc.setScreen(new MenuScreen());
        Social.tick(mc);
        while (chatKey.wasPressed())
            if (net.minecraft.client.gui.screen.Screen.hasShiftDown()) mc.setScreen(new FriendsScreen(null));
        while (shotKey.wasPressed())
            net.minecraft.client.util.ScreenshotRecorder.saveScreenshot(mc.runDirectory, mc.getFramebuffer(),
                    msg -> mc.execute(() -> mc.inGameHud.getChatHud().addMessage(msg)));

        // зум: временно ставим FOV 30
        boolean zoom = mc.currentScreen == null && (Config.on("zoom") && zoomKey.isPressed()
                || Config.on("bowzoom") && mc.player != null && mc.player.isUsingItem()
                && mc.player.getActiveItem().isOf(net.minecraft.item.Items.BOW));
        if (zoom && oldFov == null) {
            oldFov = mc.options.getFov().getValue();
            mc.options.getFov().setValue(30);
        } else if (!zoom && oldFov != null) {
            mc.options.getFov().setValue(oldFov);
            oldFov = null;
        }

        var p = mc.player;
        if (p == null || mc.world == null) { gaveVision = false; return; }
        ticks++;
        Extras.tick(mc);

        if (Config.on("bright")) {
            var cur = p.getStatusEffect(StatusEffects.NIGHT_VISION);
            if (cur == null || (gaveVision && cur.getDuration() < 300)) {
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 1000, 0, false, false, false));
                gaveVision = true;
            }
        } else if (gaveVision) {
            p.removeStatusEffect(StatusEffects.NIGHT_VISION);
            gaveVision = false;
        }

        if (Config.on("sprint") && mc.options.forwardKey.isPressed()) {
            mc.options.sprintKey.setPressed(true);
            sprinting = true;
        } else if (sprinting) {
            mc.options.sprintKey.setPressed(false);
            sprinting = false;
        }

        boolean moved = p.getX() != p.prevX || p.getZ() != p.prevZ;
        if (Config.on("trail") && moved)
            mc.particleManager.addParticle(ParticleTypes.END_ROD, p.getX(), p.getY() + 0.1, p.getZ(), 0, 0.01, 0);

        // нимб виден только от 3-го лица, чтобы не мешал обзору
        if (Config.on("halo") && mc.options.getPerspective() != Perspective.FIRST_PERSON) {
            double a = ticks * 0.4;
            for (int i = 0; i < 3; i++) {
                double r = a + i * Math.PI * 2 / 3;
                mc.particleManager.addParticle(ParticleTypes.WAX_ON, p.getX() + Math.cos(r) * 0.45,
                        p.getY() + p.getHeight() + 0.25, p.getZ() + Math.sin(r) * 0.45, 0, 0, 0);
            }
        }
    }
}
