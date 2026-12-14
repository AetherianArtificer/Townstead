package com.aetherianartificer.townstead.mixin.client;

import com.aetherianartificer.townstead.client.species.FirstPersonArmPose;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Things drawn in the first-person arm event (gloves and other worn items) follow the hand that model
 * mods animate, instead of the resting arm the event sees. Model mods pose the arm while it draws, so
 * while it is animated the hand is drawn first and the event follows with that frame's pose; the event
 * is asked beforehand, drawing nothing, whether it replaces the arm.
 *
 * <p>1.20.1 Forge SRG: {@code m_117770_} renderRightHand, {@code m_117813_} renderLeftHand,
 * {@code m_117775_} renderHand.</p>
 */
@Mixin(value = PlayerRenderer.class, priority = 1100)
public abstract class PlayerArmEventPoseMixin {

    //? if neoforge {
    @Shadow
    private void renderHand(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player,
                            ModelPart arm, ModelPart sleeve) {
        throw new AssertionError();
    }
    //?} else {
    /*@Shadow(remap = false)
    private void m_117775_(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player,
                           ModelPart arm, ModelPart sleeve) {
        throw new AssertionError();
    }
    *///?}

    //? if neoforge {
    @WrapOperation(method = {"renderRightHand", "renderLeftHand"}, expect = 2,
            at = @At(value = "INVOKE",
                    target = "Lnet/neoforged/neoforge/client/ClientHooks;renderSpecificFirstPersonArm(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/player/AbstractClientPlayer;Lnet/minecraft/world/entity/HumanoidArm;)Z"))
    //?} else {
    /*@WrapOperation(method = {"m_117770_", "m_117813_"}, remap = false, expect = 2,
            at = @At(value = "INVOKE", remap = false,
                    target = "Lnet/minecraftforge/client/ForgeHooksClient;renderSpecificFirstPersonArm(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/player/AbstractClientPlayer;Lnet/minecraft/world/entity/HumanoidArm;)Z"))
    *///?}
    private boolean townstead$armEventOnDrawnArm(PoseStack pose, MultiBufferSource buffers, int light,
                                                 AbstractClientPlayer player, HumanoidArm arm,
                                                 Operation<Boolean> original) {
        boolean left = arm == HumanoidArm.LEFT;
        if (!FirstPersonArmPose.animated(left)
                || original.call(pose, FirstPersonArmPose.DISCARD, light, player, arm)) {
            return original.call(pose, buffers, light, player, arm);
        }
        PlayerModel<AbstractClientPlayer> model = ((PlayerRenderer) (Object) this).getModel();
        //? if neoforge {
        renderHand(pose, buffers, light, player, left ? model.leftArm : model.rightArm,
                left ? model.leftSleeve : model.rightSleeve);
        //?} else {
        /*m_117775_(pose, buffers, light, player, left ? model.leftArm : model.rightArm,
                left ? model.leftSleeve : model.rightSleeve);
        *///?}
        pose.pushPose();
        try {
            FirstPersonArmPose.apply(pose, left);
            original.call(pose, buffers, light, player, arm);
        } finally {
            pose.popPose();
        }
        // The hand is drawn; the game must not draw it again.
        return true;
    }
}
