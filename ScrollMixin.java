package zetrix.visual.mixin;

import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zetrix.visual.Freelook;

@Mixin(Mouse.class)
public abstract class ScrollMixin {
    @Inject(method = "onMouseScroll", at = @At("HEAD"), cancellable = true, require = 0)
    private void zetrix$scroll(long window, double horizontal, double vertical, CallbackInfo ci) {
        if (Freelook.active) {
            Freelook.distance = Math.max(1.5f, Math.min(12f, Freelook.distance - (float) vertical * 0.5f));
            ci.cancel();
        }
    }
}
