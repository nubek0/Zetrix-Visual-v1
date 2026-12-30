package zetrix.visual;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/** Запись игры в AVI (MJPEG), 20 кадров в секунду, без звука. */
public class Recorder {
    private static final int FPS = 20;
    private static ExecutorService worker;
    private static final AtomicInteger pending = new AtomicInteger();
    private static long start;
    // дальше — только для потока записи
    private static RandomAccessFile out;
    private static final List<int[]> index = new ArrayList<>();
    private static byte[] last;
    private static int width, height;
    private static volatile boolean full;

    public static void init() {
        KeyBinding key = KeyBindingHelper.registerKeyBinding(new KeyBinding("Запись видео",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_F6, "Zetrix Visual"));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (key.wasPressed()) if (worker == null) begin(mc); else stop(mc);
            if (full) stop(mc);
            if (worker != null) capture(mc);
        });
        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> {
            var w = worker;
            stop(mc);
            try { if (w != null) w.awaitTermination(10, TimeUnit.SECONDS); }
            catch (InterruptedException ignored) { }
        });
        HudRenderCallback.EVENT.register((c, tick) -> {
            if (worker == null) return;
            long s = (System.currentTimeMillis() - start) / 1000;
            c.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer,
                    String.format("● REC %d:%02d", s / 60, s % 60), c.getScaledWindowWidth() / 2, 4, 0xFFFF4444);
        });
    }

    private static void say(MinecraftClient mc, String text) {
        if (mc.player != null) mc.player.sendMessage(Text.literal("§d[Zetrix] §f" + text), false);
    }

    private static void begin(MinecraftClient mc) {
        try {
            Path dir = mc.runDirectory.toPath().resolve("Zetrix Visual").resolve("Videos");
            Files.createDirectories(dir);
            String name = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss")) + ".avi";
            File file = dir.resolve(name).toFile();
            worker = Executors.newSingleThreadExecutor();
            worker.execute(() -> {
                try {
                    out = new RandomAccessFile(file, "rw");
                    index.clear();
                    last = null;
                    width = height = 0;
                    out.write(new byte[224]); // место под заголовок
                } catch (IOException e) { e.printStackTrace(); }
            });
            start = System.currentTimeMillis();
            say(mc, "Запись началась. F6 — остановить");
        } catch (IOException e) {
            e.printStackTrace();
            say(mc, "Не удалось начать запись");
        }
    }

    private static void capture(MinecraftClient mc) {
        if (pending.get() >= 4) { // компьютер не успевает: повторяем прошлый кадр
            worker.execute(() -> write(last));
            return;
        }
        int w, h;
        int[] pixels;
        try (var image = ScreenshotRecorder.takeScreenshot(mc.getFramebuffer())) {
            w = image.getWidth();
            h = image.getHeight();
            pixels = image.copyPixelsArgb();
        }
        pending.incrementAndGet();
        worker.execute(() -> {
            try {
                if (width == 0) {
                    width = Math.min(854, w) & ~1;
                    height = (h * width / w) & ~1;
                }
                var full = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
                full.setRGB(0, 0, w, h, pixels, 0, w);
                var small = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
                var g = small.createGraphics();
                g.drawImage(full, 0, 0, width, height, null);
                g.dispose();
                var jpg = new ByteArrayOutputStream();
                ImageIO.write(small, "jpg", jpg);
                last = jpg.toByteArray();
                write(last);
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                pending.decrementAndGet();
            }
        });
    }

    private static void write(byte[] frame) {
        if (frame == null || out == null) return;
        try {
            long at = out.getFilePointer();
            if (at > 1_800_000_000L) { full = true; return; }
            out.write(le(8).put("00dc".getBytes()).putInt(frame.length).array());
            out.write(frame);
            if (frame.length % 2 == 1) out.write(0);
            index.add(new int[]{(int) (at - 220), frame.length});
        } catch (IOException e) { e.printStackTrace(); }
    }

    private static ByteBuffer le(int size) { return ByteBuffer.allocate(size).order(ByteOrder.LITTLE_ENDIAN); }

    private static void finish() {
        try {
            long moviEnd = out.getFilePointer();
            var idx = le(8 + index.size() * 16).put("idx1".getBytes()).putInt(index.size() * 16);
            for (int[] e : index) idx.put("00dc".getBytes()).putInt(16).putInt(e[0]).putInt(e[1]);
            out.write(idx.array());
            var b = le(224);
            b.put("RIFF".getBytes()).putInt((int) (out.length() - 8)).put("AVI ".getBytes());
            b.put("LIST".getBytes()).putInt(192).put("hdrl".getBytes());
            b.put("avih".getBytes()).putInt(56);
            for (int v : new int[]{1_000_000 / FPS, 0, 0, 16, index.size(), 0, 1, 0, width, height, 0, 0, 0, 0}) b.putInt(v);
            b.put("LIST".getBytes()).putInt(116).put("strl".getBytes());
            b.put("strh".getBytes()).putInt(56).put("vids".getBytes()).put("MJPG".getBytes());
            for (int v : new int[]{0, 0, 0, 1, FPS, 0, index.size(), 0, -1, 0}) b.putInt(v);
            b.putShort((short) 0).putShort((short) 0).putShort((short) width).putShort((short) height);
            b.put("strf".getBytes()).putInt(40).putInt(40).putInt(width).putInt(height);
            b.putShort((short) 1).putShort((short) 24).put("MJPG".getBytes()).putInt(width * height * 3);
            b.putInt(0).putInt(0).putInt(0).putInt(0);
            b.put("LIST".getBytes()).putInt((int) (moviEnd - 220)).put("movi".getBytes());
            out.seek(0);
            out.write(b.array());
            out.close();
        } catch (IOException e) { e.printStackTrace(); }
        out = null;
    }

    private static void stop(MinecraftClient mc) {
        full = false;
        if (worker == null) return;
        worker.execute(Recorder::finish);
        worker.shutdown();
        worker = null;
        say(mc, "Видео сохранено в папке Zetrix Visual/Videos");
    }
}
