package zetrix.visual;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;

/** Карта местности 96×96 блоков, север сверху. */
public class Minimap {
    private static final int N = 48;
    private static final int[] colors = new int[N * N];
    private static long updated;

    private static void update(MinecraftClient mc) {
        var world = mc.world;
        var pos = new BlockPos.Mutable();
        int px = mc.player.getBlockX(), pz = mc.player.getBlockZ();
        for (int i = 0; i < N; i++) {
            int previous = 0;
            for (int j = 0; j < N; j++) {
                int x = px + (i - N / 2) * 2, z = pz + (j - N / 2) * 2;
                int y = world.getTopY(Heightmap.Type.WORLD_SURFACE, x, z) - 1;
                pos.set(x, y, z);
                int rgb = world.getBlockState(pos).getMapColor(world, pos).color;
                // выше соседа — светлее, ниже — темнее
                float shade = j == 0 || y == previous ? 0.86f : y > previous ? 1f : 0.7f;
                previous = y;
                colors[i * N + j] = rgb == 0 ? 0xFF101016 : 0xFF000000
                        | (int) ((rgb >> 16 & 255) * shade) << 16
                        | (int) ((rgb >> 8 & 255) * shade) << 8
                        | (int) ((rgb & 255) * shade);
            }
        }
    }

    public static void draw(DrawContext c) {
        var mc = MinecraftClient.getInstance();
        if (System.currentTimeMillis() - updated > 500) {
            updated = System.currentTimeMillis();
            update(mc);
        }
        c.fill(-2, -2, N * 2 + 2, N * 2 + 2, Config.accent());
        for (int i = 0; i < N; i++)
            for (int j = 0; j < N; j++)
                c.fill(i * 2, j * 2, i * 2 + 2, j * 2 + 2, colors[i * N + j]);
        c.drawTextWithShadow(mc.textRenderer, "С", N - 3, 2, 0xFFFFFFFF);
        // стрелка игрока по направлению взгляда
        c.getMatrices().push();
        c.getMatrices().translate(N, N, 0);
        c.getMatrices().multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Z.rotationDegrees(mc.player.getYaw() + 180));
        for (int row = 0; row < 7; row++)
            c.fill(-row / 2 - 1, row - 4, row / 2 + 1, row - 3, 0xFFFF3030);
        c.getMatrices().pop();
    }
}
