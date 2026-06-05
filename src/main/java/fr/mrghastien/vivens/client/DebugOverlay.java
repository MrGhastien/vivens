package fr.mrghastien.vivens.client;

import fr.mrghastien.vivens.SoilData;
import fr.mrghastien.vivens.Vivens;
import fr.mrghastien.vivens.registry.Attachments;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;

import java.util.List;

@EventBusSubscriber(modid = Vivens.MODID)
public class DebugOverlay {

    @SubscribeEvent
    public static void onRenderDebug(CustomizeGuiOverlayEvent.DebugText event) {
        Minecraft mc = Minecraft.getInstance();
        if (!mc.getDebugOverlay().showDebugScreen())
            return;

        BlockPos pos = mc.player.blockPosition();
        ClientLevel level = mc.level;

        // Récupère les données du chunk côté client
        SoilData.SectionData section = ClientSoilCache.currentSection;

        if (section == null) return;

        List<String> lines = event.getRight(); // colonne droite du F3
        lines.add("");
        lines.add("§a[Vivens] Section " + SoilData.sectionIndex(pos.getY()));
        lines.add("Coarse OM : " + format(section.coarseOrganicMatter));
        lines.add("Fine OM : " + format(section.fineOrganicMatter));
        lines.add("Bacteria : " + format(section.bacteria));
        lines.add("Fungi : " + format(section.fungi));
        lines.add("Fauna : " + format(section.fauna));
        lines.add("Nitrates : " + format(section.nitrates));
        lines.add("Phosphates : " + format(section.phosphates));
        lines.add("Alkalines : " + format(section.alkalines));
        lines.add("Metals : " + format(section.metals));
        lines.add("Humus : " + format(section.humus));
        lines.add("Humidity : " + format(section.humidity));
    }

    private static String format(float value) {
        return String.format("%.4f", value);
    }
}