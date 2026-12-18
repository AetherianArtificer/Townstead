package com.aetherianartificer.townstead.api.impl.v1;

import com.aetherianartificer.townstead.api.v1.StoryQueries;
import com.aetherianartificer.townstead.contract.Contracts;
import com.aetherianartificer.townstead.persona.PersonaInstances;
import com.aetherianartificer.townstead.replace.WildCostume;
import com.aetherianartificer.townstead.root.disposition.Disposition;
import com.aetherianartificer.townstead.root.disposition.Dispositions;
import com.aetherianartificer.townstead.story.StoryService;
import com.aetherianartificer.townstead.switchboard.Systems;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/** {@link StoryQueries} over the saved Persona list, players' saved quests and loaded costumes. */
public final class StoryQueriesImpl {
    private StoryQueriesImpl() {}

    public static boolean isPersona(MinecraftServer server, UUID entity) {
        return PersonaInstances.get(server).isPersona(entity);
    }

    public static boolean isActiveStoryGiver(ServerPlayer player, UUID entity) {
        // Story quests and contracts while stories are on; contracts alone while they are off.
        return Systems.on(Systems.STORIES) ? StoryService.activeGivers(player).contains(entity)
                : Contracts.givers(player).contains(entity);
    }

    public static boolean isCostumeHost(ServerPlayer player, UUID entity) {
        Entity found = loaded(player.server, entity);
        Mob mob = found instanceof Mob costumed && WildCostume.has(costumed) ? costumed : WildCostume.wearerOf(entity);
        return mob != null && mob.isAlive() && mob.level() == player.level()
                && Dispositions.between(mob, player) != Disposition.HOSTILE;
    }

    /** The entity with this id in any level, without loading a chunk. */
    private static @Nullable Entity loaded(MinecraftServer server, UUID id) {
        for (ServerLevel level : server.getAllLevels()) {
            Entity entity = level.getEntity(id);
            if (entity != null) return entity;
        }
        return null;
    }
}
