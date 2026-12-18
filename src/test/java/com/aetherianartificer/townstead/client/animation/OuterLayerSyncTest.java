package com.aetherianartificer.townstead.client.animation;

import com.aetherianartificer.townstead.TestBootstrap;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.world.entity.LivingEntity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OuterLayerSyncTest {
    @BeforeAll
    static void bootstrap() {
        TestBootstrap.ensure();
    }

    @Test
    void jacketSleevesAndTrousersFollowTheLimbsTheyCover() {
        var model = new PlayerModel<LivingEntity>(LayerDefinition.create(
                PlayerModel.createMesh(CubeDeformation.NONE, false), 64, 64).bakeRoot(), false);
        model.body.y = 5.4f;
        model.rightArm.x = -4f;
        model.leftArm.zRot = 0.7f;
        model.rightLeg.yScale = 1.5f;
        model.leftLeg.xScale = 0f;

        McaAnimationBridge.syncOuterLayer(model);

        assertEquals(5.4f, model.jacket.y);
        assertEquals(-4f, model.rightSleeve.x);
        assertEquals(0.7f, model.leftSleeve.zRot);
        assertEquals(1.5f, model.rightPants.yScale);
        assertEquals(0f, model.leftPants.xScale);
    }
}
