package com.aetherianartificer.townstead;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.MethodNode;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HatLayerFixTargetTest {
    @Test
    void addsTheOldTargetsBesideMcasOwnModel() {
        ClassNode layer = new ClassNode();
        layer.name = "net/conczin/mca/client/render/layer/VillagerLayer";
        layer.fields.add(new FieldNode(Opcodes.ACC_PUBLIC, "model",
                "Lnet/conczin/mca/client/model/VillagerOverlayModel;", null, null));

        assertTrue(HatLayerFixTarget.addMissing(layer));
        assertFalse(HatLayerFixTarget.addMissing(layer));
        assertEquals("Lnet/conczin/mca/client/model/VillagerOverlayModel;", layer.fields.get(0).desc);
        assertEquals(2, layer.fields.size());
        assertEquals(1, layer.methods.size());
    }

    @Test
    void targetsMcaStillHasAreLeftAlone() {
        ClassNode layer = new ClassNode();
        layer.name = "net/conczin/mca/client/render/layer/VillagerLayer";
        layer.fields.add(new FieldNode(Opcodes.ACC_PUBLIC, "model",
                "Lnet/minecraft/client/model/HumanoidModel;", null, null));
        layer.methods.add(new MethodNode(Opcodes.ACC_PUBLIC, "renderFinal", "()V", null, null));

        assertFalse(HatLayerFixTarget.addMissing(layer));
        assertEquals(1, layer.fields.size());
        assertEquals(1, layer.methods.size());
    }

    @Test
    void otherClassesAreLeftAlone() {
        ClassNode other = new ClassNode();
        other.name = "example/Other";
        assertFalse(HatLayerFixTarget.addMissing(other));
        assertTrue(other.fields.isEmpty());
    }
}
