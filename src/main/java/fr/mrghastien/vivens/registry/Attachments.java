package fr.mrghastien.vivens.registry;

import java.util.function.Supplier;

import fr.mrghastien.vivens.SoilData;
import fr.mrghastien.vivens.Vivens;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class Attachments {

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, Vivens.MODID);

    public static final Supplier<AttachmentType<SoilData>> SOIL_DATA = ATTACHMENT_TYPES.register("soil", () -> AttachmentType.builder(() -> new SoilData()).build() );

}
