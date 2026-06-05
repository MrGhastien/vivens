package fr.mrghastien.vivens.network;

import fr.mrghastien.vivens.SoilData;
import fr.mrghastien.vivens.Vivens;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SoilDataPacket(SoilData.SectionData section, int sectionIndex)
        implements CustomPacketPayload {

    public static final Type<SoilDataPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Vivens.MODID, "soil_data"));

    public static final StreamCodec<FriendlyByteBuf, SoilDataPacket> STREAM_CODEC =
            StreamCodec.composite(
                    SoilData.STREAM_SECTION_CODEC, SoilDataPacket::section,
                    ByteBufCodecs.INT,        SoilDataPacket::sectionIndex,
                    SoilDataPacket::new
            );

    @Override
    public Type<SoilDataPacket> type() { return TYPE; }
}