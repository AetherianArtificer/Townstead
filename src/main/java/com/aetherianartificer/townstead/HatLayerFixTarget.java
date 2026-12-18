package com.aetherianartificer.townstead;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.transformer.IMixinTransformer;
import org.spongepowered.asm.mixin.transformer.ext.Extensions;
import org.spongepowered.asm.mixin.transformer.ext.IExtension;
import org.spongepowered.asm.mixin.transformer.ext.ITargetClassContext;

/**
 * MCA Hat Layer Fix hooks {@code VillagerLayer.renderFinal} and shadows {@code model} with its old type.
 * Newer MCA has neither, which stops the game while MCA registers its renderers. This adds the two
 * missing members, unused, so the hook lands there. Members MCA has itself are left alone.
 *
 * <p>Mixin checks the shadows of every mixin before it calls any config plugin, so this has to be an
 * extension, which sees the class first.
 */
final class HatLayerFixTarget implements IExtension {
    private static final String VILLAGER_LAYER = "net/conczin/mca/client/render/layer/VillagerLayer";
    private static final String HUMANOID_MODEL_DESC = "Lnet/minecraft/client/model/HumanoidModel;";
    private static final String RENDER_FINAL_DESC = "(Lcom/mojang/blaze3d/vertex/PoseStack;"
            + "Lnet/minecraft/client/renderer/MultiBufferSource;I"
            + "Lnet/minecraft/world/entity/LivingEntity;FZZ)V";

    /** Has to run while the mixin configs load: the active extensions are chosen right after. */
    static void register() {
        if (MixinEnvironment.getCurrentEnvironment().getActiveTransformer() instanceof IMixinTransformer transformer
                && transformer.getExtensions() instanceof Extensions extensions) {
            extensions.add(new HatLayerFixTarget());
        }
    }

    static boolean addMissing(ClassNode target) {
        if (!VILLAGER_LAYER.equals(target.name)) return false;
        boolean added = false;
        if (target.fields.stream().noneMatch(field ->
                "model".equals(field.name) && HUMANOID_MODEL_DESC.equals(field.desc))) {
            target.fields.add(new FieldNode(Opcodes.ACC_PRIVATE | Opcodes.ACC_SYNTHETIC, "model",
                    HUMANOID_MODEL_DESC, null, null));
            added = true;
        }
        if (target.methods.stream().noneMatch(method -> "renderFinal".equals(method.name))) {
            MethodNode stand = new MethodNode(Opcodes.ACC_PRIVATE | Opcodes.ACC_SYNTHETIC, "renderFinal",
                    RENDER_FINAL_DESC, null, null);
            stand.instructions.add(new InsnNode(Opcodes.RETURN));
            stand.maxStack = 0;
            stand.maxLocals = 8;
            target.methods.add(stand);
            added = true;
        }
        return added;
    }

    @Override
    public boolean checkActive(MixinEnvironment environment) {
        return true;
    }

    @Override
    public void preApply(ITargetClassContext context) {
        addMissing(context.getClassNode());
    }

    @Override
    public void postApply(ITargetClassContext context) {
    }

    @Override
    public void export(MixinEnvironment env, String name, boolean force, ClassNode classNode) {
    }
}
