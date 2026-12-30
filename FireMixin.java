package zetrix.visual.mixin;

import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zetrix.visual.Config;

@Mixin(InGameOverlayRenderer.class)
public abstract class FireMixin {
    @Inject(method = "renderFireOverlay", at = @At("HEAD"), require = 0)
    private static void zetrix$push(MatrixStack m, VertexConsumerProvider v, CallbackInfo ci) {
        m.push();
        m.translate(0f, -Config.data.fireDown, 0f);
    }

    @Inject(method = "renderFireOverlay", at = @At("RETURN"), require = 0)
    private static void zetrix$pop(MatrixStack m, VertexConsumerProvider v, CallbackInfo ci) {
        m.pop();
    }
}
