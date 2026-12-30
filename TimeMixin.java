package zetrix.visual.mixin;

import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zetrix.visual.Config;
import zetrix.visual.Styles;

@Mixin(ClientWorld.Properties.class)
public abstract class TimeMixin {
    @Inject(method = "getTimeOfDay", at = @At("HEAD"), cancellable = true, require = 0)
    private void zetrix$time(CallbackInfoReturnable<Long> cir) {
        if (Config.on("timeset"))
            cir.setReturnValue(Styles.TIME_VALUES[Math.floorMod(Config.data.timeStyle, Styles.TIME_VALUES.length)]);
    }
}
