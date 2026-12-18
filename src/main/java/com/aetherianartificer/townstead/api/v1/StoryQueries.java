package com.aetherianartificer.townstead.api.v1;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.UUID;

/**
 * Personas, the authored characters a world places in its villages, and the story and costume
 * interactions around them. Server thread only. None loads a chunk or an entity, and a null
 * argument reads false.
 *
 * <p>Added in API revision 3.</p>
 */
public final class StoryQueries {
    private static final String IMPLEMENTATION = "com.aetherianartificer.townstead.api.impl.v1.StoryQueriesImpl";
    private static volatile MethodHandle[] handles;

    private StoryQueries() {}

    /**
     * Whether the entity is a Persona in this world. Read from the saved Persona records, so it
     * answers for an entity that is not loaded, and stays true while Personas are turned off.
     */
    public static boolean isPersona(MinecraftServer server, UUID entity) {
        return server != null && entity != null && call(0, server, entity);
    }

    /**
     * Whether the entity gave this player a quest they have not finished: a story quest or a held
     * contract, the same people the quest marks point to. Read from the player's saved data. Story
     * quests do not count while stories are turned off; contracts still do.
     */
    public static boolean isActiveStoryGiver(ServerPlayer player, UUID entity) {
        return player != null && entity != null && call(1, player, entity);
    }

    /**
     * Whether the entity is a costumed body that talks to this player as the person it shows:
     * alive, in the player's level, and not hostile to the player. Answered from loaded entities
     * only, so an unloaded costumed mob reads false. The id may be the mob's or the shown person's.
     */
    public static boolean isCostumeHost(ServerPlayer player, UUID entity) {
        return player != null && entity != null && call(2, player, entity);
    }

    private static boolean call(int which, Object first, UUID entity) {
        try {
            return (boolean) handles()[which].invoke(first, entity);
        } catch (Throwable unavailable) {
            return false;
        }
    }

    private static MethodHandle[] handles() throws ReflectiveOperationException {
        MethodHandle[] found = handles;
        if (found == null) {
            Class<?> impl = Class.forName(IMPLEMENTATION);
            MethodHandles.Lookup lookup = MethodHandles.publicLookup();
            found = new MethodHandle[]{
                    lookup.findStatic(impl, "isPersona", MethodType.methodType(boolean.class, MinecraftServer.class, UUID.class)),
                    lookup.findStatic(impl, "isActiveStoryGiver", MethodType.methodType(boolean.class, ServerPlayer.class, UUID.class)),
                    lookup.findStatic(impl, "isCostumeHost", MethodType.methodType(boolean.class, ServerPlayer.class, UUID.class))};
            handles = found;
        }
        return found;
    }
}
