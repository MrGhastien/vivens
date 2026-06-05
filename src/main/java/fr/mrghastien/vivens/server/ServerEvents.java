package fr.mrghastien.vivens.server;

import fr.mrghastien.vivens.SoilData;
import fr.mrghastien.vivens.network.SoilDataPacket;
import fr.mrghastien.vivens.registry.Attachments;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.level.block.CropGrowEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

public class ServerEvents {

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.tickCount % 20 != 0)
            return; // toutes les secondes

        BlockPos pos = player.blockPosition();
        LevelChunk chunk = player.serverLevel().getChunkAt(pos);
        SoilData data = chunk.getData(Attachments.SOIL_DATA);
        SoilData.SectionData section = data.getSection(pos.getY());

        PacketDistributor.sendToPlayer(player,
                new SoilDataPacket(section, SoilData.sectionIndex(pos.getY())));
    }

    @SubscribeEvent
    public static void onCropGrowCheck(CropGrowEvent.Pre event) {

    }

    @SubscribeEvent
    public static void onCropGrow(CropGrowEvent.Post event) {

    }
}
