package com.aetherianartificer.townstead.mixin;

import com.aetherianartificer.townstead.switchboard.ContentGates;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.Collection;

/**
 * Recipes for the items of a switched-off system never enter a player's recipe book, whoever awards
 * them. Without this, anything that unlocks recipes at login put them back after the login sync took
 * them out, and the game showed them as newly unlocked every time.
 */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerGatedRecipesMixin {

    //? if >=1.21 {
    @ModifyVariable(method = "awardRecipes", at = @At("HEAD"), argsOnly = true)
    private Collection<net.minecraft.world.item.crafting.RecipeHolder<?>> townstead$withoutGated(
            Collection<net.minecraft.world.item.crafting.RecipeHolder<?>> recipes) {
        ServerPlayer self = (ServerPlayer) (Object) this;
        if (recipes == null || recipes.isEmpty()) return recipes;
        boolean any = false;
        for (var holder : recipes) {
            if (!ContentGates.enabled(holder.value().getResultItem(self.level().registryAccess()))) { any = true; break; }
        }
        if (!any) return recipes;
        return recipes.stream()
                .filter(holder -> ContentGates.enabled(holder.value().getResultItem(self.level().registryAccess())))
                .toList();
    }
    //?} else {
    /*@ModifyVariable(method = "m_7281_", remap = false, at = @At("HEAD"), argsOnly = true)
    private Collection<net.minecraft.world.item.crafting.Recipe<?>> townstead$withoutGated(
            Collection<net.minecraft.world.item.crafting.Recipe<?>> recipes) {
        ServerPlayer self = (ServerPlayer) (Object) this;
        if (recipes == null || recipes.isEmpty()) return recipes;
        boolean any = false;
        for (var recipe : recipes) {
            if (!ContentGates.enabled(recipe.getResultItem(self.level().registryAccess()))) { any = true; break; }
        }
        if (!any) return recipes;
        return recipes.stream()
                .filter(recipe -> ContentGates.enabled(recipe.getResultItem(self.level().registryAccess())))
                .toList();
    }
    *///?}
}
