package fr.mrghastien.vivens.client;

import fr.mrghastien.vivens.SoilData;
import fr.mrghastien.vivens.network.SoilDataPacket;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class ClientSoilCache {
    public static SoilData.SectionData currentSection = null;
    public static int currentSectionIndex = -1;

    public static void handle(SoilDataPacket packet, IPayloadContext ctx) {
        currentSection = packet.section();
        currentSectionIndex = packet.sectionIndex();
    }
}
