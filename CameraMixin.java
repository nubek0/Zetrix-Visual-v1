package zetrix.visual.mixin;

import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import zetrix.visual.Freelook;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @ModifyArgs(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/Camera;setRotation(FF)V"), require = 0)
    private void zetrix$rotation(Args args) {
        if (Freelook.active) {
            args.set(0, Freelook.yaw);
            args.set(1, Freelook.pitch);
        }
    }

    @ModifyVariable(method = "clipToSpace", at = @At("HEAD"), argsOnly = true, require = 0)
    private float zetrix$distance(float value) {
        return Freelook.active ? Freelook.distance : value;
    }
}
