package com.aetherianartificer.townstead.compat.punchy;

import com.aetherianartificer.townstead.Townstead;
import com.aetherianartificer.townstead.client.species.HandFade;
import com.aetherianartificer.townstead.client.species.RigModels;
import com.aetherianartificer.townstead.client.species.SkinOverlayLayer;
import com.aetherianartificer.townstead.compat.ModCompat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.conczin.mca.MCAClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * Punchy draws first-person arms itself, from the account skin. Through its addon API it is asked to
 * keep its motion but let the game draw the arm, which is where MCA's skin and Townstead's rig arms,
 * fades and skin overlays are drawn. Reflection only; a Punchy without the API is left alone.
 */
public final class PunchyArms {
    private static final String MOD = "punchy";
    private static final String API = "punchy.api.PunchyApi";
    /** Punchy's LAYER_ARM: everything it draws on an arm, but not the held item. */
    private static final int WHOLE_ARM = 767;

    private static Method player, leftArm, light, poseStack, sink, armPart;

    private PunchyArms() {}

    public static void register(Object modBus) {
        if (!ModCompat.isLoaded(MOD)) return;
        //? if neoforge {
        ((net.neoforged.bus.api.IEventBus) modBus).addListener(
                (net.neoforged.fml.event.lifecycle.FMLClientSetupEvent event) -> event.enqueueWork(PunchyArms::registerArms));
        //?} else {
        /*((net.minecraftforge.eventbus.api.IEventBus) modBus).addListener(
                (net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent event) -> event.enqueueWork(PunchyArms::registerArms));
        *///?}
    }

    private static void registerArms() {
        try {
            Class<?> api = Class.forName(API);
            Class<?> draw = Class.forName(API + "$ArmDraw");
            player = draw.getMethod("player");
            leftArm = draw.getMethod("leftArm");
            light = draw.getMethod("light");
            poseStack = draw.getMethod("poseStack");
            sink = draw.getMethod("sink");
            armPart = draw.getMethod("armPart");
            add(api, "useMinecraftHandsFor", "ArmCondition", args -> changesArm(args[0], (Boolean) args[1]));
            add(api, "hideLayers", "LayerLook", args -> replacesArm(args[0]) ? WHOLE_ARM : 0);
            add(api, "drawOnArm", "ArmDrawHandler", args -> {
                drawRigArm(args[0]);
                return null;
            });
        } catch (ReflectiveOperationException | LinkageError e) {
            Townstead.LOGGER.warn("[Punchy] Arm API unavailable (seen in Punchy 3.2b); first-person arms show the account skin: {}",
                    e.toString());
        }
    }

    private interface Body {
        Object call(Object[] args) throws ReflectiveOperationException;
    }

    private static void add(Class<?> api, String method, String type, Body body) throws ReflectiveOperationException {
        Class<?> handler = Class.forName(API + "$" + type);
        InvocationHandler calls = (proxy, called, args) -> switch (called.getName()) {
            case "toString" -> "Townstead " + method;
            case "hashCode" -> System.identityHashCode(proxy);
            case "equals" -> proxy == args[0];
            default -> body.call(args);
        };
        Object proxy = Proxy.newProxyInstance(handler.getClassLoader(), new Class<?>[]{handler}, calls);
        api.getMethod(method, String.class, handler).invoke(null, Townstead.MOD_ID, proxy);
    }

    /** The game's own hand path draws something other than the account skin for this player. */
    private static boolean changesArm(Object entity, boolean left) {
        if (!(entity instanceof AbstractClientPlayer self)) return false;
        return RigModels.isAlternate(RigModels.rigBaseFor(self))
                || com.aetherianartificer.townstead.compat.mca.McaClientCompat.drawsArm(self, left ? "left_arm" : "right_arm")
                || HandFade.alpha(self) < 1f
                || SkinOverlayLayer.paints(self);
    }

    /** Punchy's arm-shaped effects and armor have nothing to sit on: a non-humanoid arm, or a fully faded one. */
    private static boolean replacesArm(Object entity) {
        return entity instanceof AbstractClientPlayer self
                && (HandFade.alpha(self) <= 0f || hasGenericArm(self));
    }

    private static boolean hasGenericArm(AbstractClientPlayer self) {
        String rig = RigModels.rigBaseFor(self);
        return RigModels.isAlternate(rig) && RigModels.isGeneric(rig);
    }

    /** Hiding layers turns the game's hand path off, so a non-humanoid arm is drawn here, in Punchy's pose. */
    private static void drawRigArm(Object draw) throws ReflectiveOperationException {
        if (!(player.invoke(draw) instanceof AbstractClientPlayer self)
                || !hasGenericArm(self) || HandFade.alpha(self) <= 0f) return;
        if (!(Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(self) instanceof PlayerRenderer renderer)) return;
        boolean left = (Boolean) leftArm.invoke(draw);
        PoseStack pose = (PoseStack) poseStack.invoke(draw);
        MultiBufferSource buffers = (MultiBufferSource) sink.invoke(draw);
        int packedLight = (Integer) light.invoke(draw);
        pose.pushPose();
        try {
            ((ModelPart) armPart.invoke(draw)).translateAndRotate(pose);
            // Step back out of the resting arm, to the frame the game draws a hand in.
            pose.mulPose(Axis.ZP.rotation(left ? 0.1f : -0.1f));
            pose.translate(left ? -5f / 16f : 5f / 16f, -2f / 16f, 0f);
            if (left) renderer.renderLeftHand(pose, buffers, packedLight, self);
            else renderer.renderRightHand(pose, buffers, packedLight, self);
        } finally {
            pose.popPose();
        }
    }
}
