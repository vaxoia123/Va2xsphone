package com.va2xs.phone.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.va2xs.phone.client.PhoneModel;
import com.va2xs.phone.client.PhoneOverlay;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** While the phone is open, draw your arm holding the 3D phone in the hand opposite your main hand. */
@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class PhoneHandMixin {
    @Shadow
    protected abstract void renderPlayerArm(PoseStack poseStack, SubmitNodeCollector collector, int light,
                                            float equip, float swing, HumanoidArm arm, PlayerRenderState state);

    @Inject(method = "submitArmWithItem", at = @At("HEAD"), cancellable = true)
    private void va2xs$holdPhone(PlayerRenderState playerState, FirstPersonHandsAndItemsRenderState handsState,
                                 float tickProgress, float pitch, InteractionHand hand, float swingProgress,
                                 ItemStack item, float equipProgress, PoseStack matrices,
                                 SubmitNodeCollector queue, int light, CallbackInfo ci) {
        if (!PhoneOverlay.open || hand != InteractionHand.OFF_HAND) return;
        AbstractClientPlayer player = Minecraft.getInstance().player;
        if (player == null) return;
        HumanoidArm arm = player.getMainArm().getOpposite();
        if (!player.isInvisible()) {
            matrices.pushPose();
            this.renderPlayerArm(matrices, queue, light, 0.0F, 0.0F, arm, playerState);
            matrices.popPose();
        }
        PhoneModel.draw(matrices, queue, light, arm == HumanoidArm.RIGHT);
        ci.cancel();
    }
}
