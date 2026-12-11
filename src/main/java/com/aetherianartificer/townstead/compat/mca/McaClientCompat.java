package com.aetherianartificer.townstead.compat.mca;

import com.aetherianartificer.townstead.mixin.accessor.McaClientPlayerDataAccessor;
import net.conczin.mca.MCAClient;
import net.conczin.mca.entity.VillagerLike;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
//? if neoforge {
import net.conczin.mca.client.model.VillagerPlayerModel;
import net.conczin.mca.client.render.DynamicSkinCache;
import net.minecraft.client.model.PlayerModel;
//?} else {
/*import net.conczin.mca.client.model.CommonVillagerModel;
import net.conczin.mca.client.model.PlayerEntityExtendedModel;
import net.conczin.mca.client.model.VillagerEntityBaseModelMCA;
*///?}

import java.util.Map;
import java.util.UUID;

/** MCA's client player-appearance API, which MCA 7.8 reshaped on 1.21.1. */
public final class McaClientCompat {
    private McaClientCompat() {}

    /** The MCA appearance an entity renders with: itself for a villager, MCA's stand-in for a player. */
    public static VillagerLike<?> villager(Entity entity) {
        //? if neoforge {
        return MCAClient.resolveVillager(entity);
        //?} else {
        /*return CommonVillagerModel.getVillager(entity);
        *///?}
    }

    /**
     * The entity drawn with this appearance: the villager itself, or the player whose stand-in it is.
     * Null when it is a stand-in whose player is not in the client level.
     */
    public static LivingEntity drawnEntity(VillagerLike<?> appearance) {
        Entity drawn = appearance.asEntity();
        if (!(drawn instanceof LivingEntity self)) return null;
        if (self.level().getEntity(self.getId()) == self) return self;
        for (Map.Entry<UUID, VillagerLike<?>> entry : playerData().entrySet()) {
            if (entry.getValue() != appearance) continue;
            Minecraft minecraft = Minecraft.getInstance();
            return minecraft.level == null ? null : minecraft.level.getPlayerByUUID(entry.getKey());
        }
        return self;
    }

    /** The player is drawn with MCA's villager body. */
    public static boolean usesVillagerModel(UUID player) {
        //? if neoforge {
        return MCAClient.getRenderedVillagerPlayerData(player).isPresent();
        //?} else {
        /*return MCAClient.useVillagerRenderer(player);
        *///?}
    }

    /** MCA draws this player's first-person arm with something other than the account skin. */
    public static boolean drawsArm(AbstractClientPlayer player, String arm) {
        //? if neoforge {
        return DynamicSkinCache.getBakedPlayerSkin(player) != null;
        //?} else {
        /*return MCAClient.renderArms(player.getUUID(), arm);
        *///?}
    }

    /** MCA's synced stand-in villagers by player UUID. Writes change what MCA renders for that player. */
    public static Map<UUID, VillagerLike<?>> playerData() {
        return McaClientPlayerDataAccessor.townstead$playerData();
    }

    /** Fixes skin, clothing and hair ids the loaded catalog does not have. */
    public static void validateAppearance(VillagerLike<?> villager) {
        //? if neoforge {
        villager.validateAppearance();
        //?} else {
        /*villager.validateClothes();
        *///?}
    }

    /** MCA's own villager body model (or a layer copy of it). */
    public static boolean isVillagerModel(HumanoidModel<?> model) {
        //? if neoforge {
        return model instanceof VillagerPlayerModel<?>;
        //?} else {
        /*return model instanceof VillagerEntityBaseModelMCA<?>;
        *///?}
    }

    /**
     * The renderer's own player model, which every player shares on MCA 7.8, so a body shaped for one
     * player has to be put back before the next one draws.
     */
    public static boolean isSharedPlayerModel(HumanoidModel<?> model, Entity entity) {
        //? if neoforge {
        return model instanceof PlayerModel<?> && !(model instanceof VillagerPlayerModel<?>)
                && entity instanceof AbstractClientPlayer;
        //?} else {
        /*return false;
        *///?}
    }

    /** The model draws a player whose body MCA shapes from its stand-in villager's genetics. */
    public static boolean isGeneticsPlayerModel(HumanoidModel<?> model, Entity entity) {
        //? if neoforge {
        return model instanceof PlayerModel<?> && !(model instanceof VillagerPlayerModel<?>)
                && entity instanceof AbstractClientPlayer player
                && MCAClient.useGeneticsRenderer(player.getUUID());
        //?} else {
        /*return model instanceof PlayerEntityExtendedModel<?>;
        *///?}
    }
}
