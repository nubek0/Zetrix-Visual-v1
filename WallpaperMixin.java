package zetrix.visual.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zetrix.visual.Config;
import zetrix.visual.Wallpaper;

@Mixin(Screen.class)
public abstract class WallpaperMixin {
    @Inject(method = "renderPanoramaBackground", at = @At("HEAD"), cancellable = true)
    private void zetrix$wallpaper(DrawContext context, float delta, CallbackInfo ci) {
        if (Config.on("wallpaper")) {
            Wallpaper.draw(context);
            ci.cancel();
        }
    }
}
