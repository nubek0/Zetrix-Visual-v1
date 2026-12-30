package zetrix.visual.mixin;

import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zetrix.visual.Badge;

@Mixin(PlayerListHud.class)
public abstract class TabMixin {
    @Inject(method = "getPlayerName", at = @At("RETURN"), cancellable = true, require = 0)
    private void zetrix$badge(PlayerListEntry entry, CallbackInfoReturnable<Text> cir) {
        cir.setReturnValue(Badge.add(cir.getReturnValue(), entry.getProfile().getName()));
    }
}
