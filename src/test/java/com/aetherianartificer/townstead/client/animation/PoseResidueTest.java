package com.aetherianartificer.townstead.client.animation;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.world.entity.LivingEntity;
import com.aetherianartificer.townstead.TestBootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PoseResidueTest {
    @BeforeAll static void bootstrap() { TestBootstrap.ensure(); }

    private static HumanoidModel<LivingEntity> model() {
        return new HumanoidModel<>(LayerDefinition.create(
                HumanoidModel.createMesh(CubeDeformation.NONE, 0), 64, 64).bakeRoot());
    }

    @Test void hostResidueIsClearedBeforeThePoseAndScaleIsKept() {
        var model = model();
        model.body.xRot = 1f;
        model.body.yRot = 1f;
        model.head.zRot = 1f;
        model.leftArm.x = 9f;
        model.leftArm.xScale = 2f;
        McaAnimationBridge.clearHostResidue(model);
        assertEquals(0f, model.body.xRot);
        assertEquals(0f, model.body.yRot);
        assertEquals(0f, model.head.zRot);
        assertEquals(5f, model.leftArm.x);
        assertEquals(2f, model.leftArm.xScale);
    }

    @Test void rigKeepsTheAttackTwistAndDropsStaleBodyRotation() {
        var model = model();
        model.attackTime = 0.3f;
        model.body.xRot = 1f;
        model.body.yRot = 0.15f;
        model.rightArm.x = -4.9f;
        model.rightArm.z = 0.7f;
        McaAnimationBridge.clearRigPart("body", model.body, model);
        McaAnimationBridge.clearRigPart("right_arm", model.rightArm, model);
        assertEquals(0f, model.body.xRot);
        assertEquals(0.15f, model.body.yRot);
        assertEquals(-4.9f, model.rightArm.x, 1e-5f);
        assertEquals(0.7f, model.rightArm.z, 1e-5f);

        model.attackTime = 0f;
        McaAnimationBridge.clearRigPart("body", model.body, model);
        McaAnimationBridge.clearRigPart("right_arm", model.rightArm, model);
        assertEquals(0f, model.body.yRot);
        assertEquals(-5f, model.rightArm.x, 1e-5f);
        assertEquals(0f, model.rightArm.z, 1e-5f);
    }
}
