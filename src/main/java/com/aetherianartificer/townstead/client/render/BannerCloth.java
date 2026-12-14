package com.aetherianartificer.townstead.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;

/**
 * A banner item's flag with its patterns, laid out as the vanilla banner model does: 20 by 40 pixels,
 * hanging down from the origin, front face toward -Z.
 */
public final class BannerCloth {
    private static ModelPart flag;

    private BannerCloth() {}

    public static void render(ItemStack banner, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        DyeColor base = banner.getItem() instanceof BannerItem item ? item.getColor() : DyeColor.WHITE;
        //? if >=1.21 {
        var patterns = banner.getOrDefault(net.minecraft.core.component.DataComponents.BANNER_PATTERNS,
                net.minecraft.world.level.block.entity.BannerPatternLayers.EMPTY);
        BannerRenderer.renderPatterns(pose, buffers, light, overlay, flag(), ModelBakery.BANNER_BASE, true, base, patterns);
        //?} else {
        /*var patterns = net.minecraft.world.level.block.entity.BannerBlockEntity.createPatterns(base,
                net.minecraft.world.level.block.entity.BannerBlockEntity.getItemPatterns(banner));
        BannerRenderer.renderPatterns(pose, buffers, light, overlay, flag(), ModelBakery.BANNER_BASE, true, patterns);
        *///?}
    }

    private static ModelPart flag() {
        if (flag == null) {
            MeshDefinition mesh = new MeshDefinition();
            mesh.getRoot().addOrReplaceChild("flag", CubeListBuilder.create().texOffs(0, 0).addBox(-10.0F, 0.0F, -2.0F, 20.0F, 40.0F, 1.0F),
                    PartPose.ZERO);
            flag = LayerDefinition.create(mesh, 64, 64).bakeRoot().getChild("flag");
        }
        return flag;
    }
}
