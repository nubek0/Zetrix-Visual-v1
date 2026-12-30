package zetrix.visual.mixin;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ModelTransformationMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zetrix.visual.Config;

@Mixin(HeldItemRenderer.class)
public abstract class HandMixin {
    @Inject(method = "renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ModelTransformationMode;ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V", at = @At("HEAD"), require = 0)
    private void zetrix$push(LivingEntity e, ItemStack s, ModelTransformationMode mode, boolean left, MatrixStack m, VertexConsumerProvider v, int light, CallbackInfo ci) {
        m.push();
        float k = Config.data.handScale;
        m.scale(k, k, k);
    }

    @Inject(method = "renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ModelTransformationMode;ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V", at = @At("RETURN"), require = 0)
    private void zetrix$pop(LivingEntity e, ItemStack s, ModelTransformationMode mode, boolean left, MatrixStack m, VertexConsumerProvider v, int light, CallbackInfo ci) {
        m.pop();
    }
}
