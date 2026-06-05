package fr.mrghastien.vivens;

import fr.mrghastien.vivens.registry.Attachments;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.loading.modscan.ModAnnotation;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import javax.annotation.Nullable;

public class SoilSimulator {

    private static final int TICK_INTERVAL = 100;

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if(event.getLevel().isClientSide())
            return;

        ServerLevel level = (ServerLevel) event.getLevel();
        long tickNumber = level.getGameTime();

        for(ChunkPos pos : ChunkTracker.getLoadedChunks(level.dimension())) {
            long hash = Math.abs(pos.hashCode());
            if((tickNumber + hash) % TICK_INTERVAL == 0) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(pos.x, pos.z);
                updateSoilOfChunk(level, chunk);
            }
        }
    }

    private static void updateSoilOfChunk(ServerLevel level, LevelChunk chunk) {
        if(chunk == null)
            return;
        ChunkPos pos = chunk.getPos();

        SoilData data = chunk.getData(Attachments.SOIL_DATA);

        for (int i = 0; i < SoilData.SECTION_COUNT; i++) {
            updateSoilSection(data.getSectionFromIndex(i));
        }

        SoilData north = getDataIfLoaded(level, pos.x, pos.z - 1);
        SoilData south = getDataIfLoaded(level, pos.x, pos.z + 1);
        SoilData east = getDataIfLoaded(level, pos.x + 1, pos.z);
        SoilData west = getDataIfLoaded(level, pos.x - 1, pos.z);

        diffuse(data, north, south, east, west);

        chunk.setUnsaved(true);
    }

    private static SoilData getDataIfLoaded(ServerLevel level, int x, int z) {
        LevelChunk chunk = level.getChunkSource().getChunkNow(x, z);
        return chunk != null ? chunk.getData(Attachments.SOIL_DATA) : null;
    }

    private static void updateSoilSection(SoilData.SectionData data) {
        // 1. Organic matter fragmentation (coarse -> fine)

        float frag = data.coarseOrganicMatter * data.fauna * 0.1f;
        data.coarseOrganicMatter -= frag;
        data.fineOrganicMatter += frag * 0.8f;
        data.humus += frag * 0.2f;

        // 2. Mineralization (nitrates from bacteria)
        float bacterialWork = data.fineOrganicMatter * data.bacteria * 0.15f;
        data.fineOrganicMatter -= bacterialWork;
        data.nitrates += bacterialWork * 0.7f;
        data.humus += bacterialWork * 0.3f;

        // 3. Mineralization (phosphates + alkalines from fungi)
        float fungiWork = data.fineOrganicMatter * data.fungi * data.humidity * 0.1f;
        data.fineOrganicMatter -= fungiWork;
        data.phosphates += fungiWork * 0.5f;
        data.alkalines += fungiWork * 0.3f;
        data.humus += fungiWork * 0.2f;

        // 4. Metals
        data.metals += data.humus * 0.01f;
        data.metals += data.fineOrganicMatter * data.fauna * 0.02f;

        // 5. Bacteria reproduction
        float bacteriaGrowth = data.fineOrganicMatter * 0.2f - (1f - data.fineOrganicMatter) * 0.05f;
        data.bacteria += bacteriaGrowth * 0.1f;

        // 6. Fungi reproduction
        float fungiGrowth = data.fineOrganicMatter * data.humidity * 0.15f - (1f - data.humidity) * 0.08f;
        data.fungi += fungiGrowth * 0.1f;

        // 7. Fauna reproduction
        float faunaGrowth = (data.coarseOrganicMatter * 0.6f + data.humus * 0.4f) * 0.1f
                            - (1f - data.coarseOrganicMatter) * 0.06f;
        data.fauna += faunaGrowth * 0.1f;

        // 7. Drying

        data.humidity -= (1f - data.humus) * 0.02f;

        // 8. Negative effects
        if (data.nitrates > 0.8f) {
            data.metals -= (data.nitrates - 0.8f) * 0.1f;
        }

        if (data.phosphates > 0.8f) {
            data.alkalines -= (data.phosphates - 0.8f) * 0.1f;
        }

    }

    private static void diffuse(SoilData data, @Nullable SoilData north, @Nullable SoilData south, @Nullable SoilData east, @Nullable SoilData west) {
        for (int i = 0; i < SoilData.SECTION_COUNT; i++) {
            SoilData.SectionData current = data.getSection(i);
            SoilData.SectionData below = i > 0 ? data.getSectionFromIndex(i - 1) : null;

            if(below != null) {
                float leach = current.nitrates * current.humidity * 0.02f;
                current.nitrates -= leach;
                below.nitrates += leach;
            }

            float lateralDiffusionRate = 0.01f; // très lent

            for (SoilData.SectionData neighbor : new SoilData.SectionData[]{north == null ? null : north.getSectionFromIndex(i),
                    south == null ? null : south.getSectionFromIndex(i),
                    east == null ? null : east.getSectionFromIndex(i),
                    west == null ? null : west.getSectionFromIndex(i)}) {
                if (neighbor == null)
                    continue;

                current.nitrates   += (neighbor.nitrates   - current.nitrates)   * lateralDiffusionRate;
                current.phosphates += (neighbor.phosphates - current.phosphates) * lateralDiffusionRate;
                current.alkalines   += (neighbor.alkalines   - current.alkalines)   * lateralDiffusionRate;
                current.metals     += (neighbor.metals     - current.metals)     * lateralDiffusionRate;
                current.fauna      += (neighbor.fauna      - current.fauna)      * lateralDiffusionRate * 0.5f;
            }
        }

    }

}
