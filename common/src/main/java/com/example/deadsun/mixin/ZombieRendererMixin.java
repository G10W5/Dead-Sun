package com.example.deadsun.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.AbstractZombieRenderer;
import net.minecraft.client.renderer.entity.DrownedRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class ZombieRendererMixin {

    @Inject(method = "setupRotations", at = @At("TAIL"))
    private void deadsun$rotateSwimmingZombie(
            LivingEntityRenderState state, PoseStack poseStack, float bodyRot, float scale, CallbackInfo ci) {
        if ((Object) this instanceof AbstractZombieRenderer<?, ?, ?>
                && !((Object) this instanceof DrownedRenderer)
                && state instanceof ZombieRenderState zombieState) {
            float swimAmount = zombieState.swimAmount;
            if (swimAmount > 0.0F) {
                float clampedXRot = Mth.clamp(zombieState.xRot, -45.0F, 45.0F);
                float targetPitch = zombieState.isInWater ? -90.0F - clampedXRot : -90.0F;
                float pitch = Mth.lerp(swimAmount, 0.0F, targetPitch);
                poseStack.rotateAround(Axis.XP.rotationDegrees(pitch), 0.0F, 0.0F, 0.0F);
                if (zombieState.isVisuallySwimming) {
                    poseStack.translate(0.0F, -0.75F, 0.35F);
                }
            }
        }
    }
}
