package fr.mrghastien.vivens;

import java.util.*;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;

public class ChunkTracker {

    private static final Map<ResourceKey<Level>, Set<ChunkPos>> loadedChunks = new HashMap<>();

    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        if (event.getLevel().isClientSide())
            return;
        ServerLevel level = (ServerLevel) event.getLevel();
        loadedChunks
            .computeIfAbsent(level.dimension(), k -> new HashSet<>())
            .add(event.getChunk().getPos());
    }

    @SubscribeEvent
    public static void onChunkUnload(ChunkEvent.Unload event) {
        if (event.getLevel().isClientSide())
            return;
        ServerLevel level = (ServerLevel) event.getLevel();
        Set<ChunkPos> set = loadedChunks.get(level.dimension());
        if (set != null)
            set.remove(event.getChunk().getPos());
    }

    public static Set<ChunkPos> getLoadedChunks(ResourceKey<Level> dimension) {
        return loadedChunks.getOrDefault(dimension, Collections.emptySet());
    }
    
}
