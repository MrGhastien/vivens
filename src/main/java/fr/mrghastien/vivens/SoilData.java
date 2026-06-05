package fr.mrghastien.vivens;

import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public class SoilData {

    public static final int SECTION_COUNT = 24;

    public static final Codec<SectionData> SECTION_CODEC = RecordCodecBuilder.create(inst ->
        inst.group(
            Codec.FLOAT.fieldOf("nitrates").forGetter(d -> d.nitrates),
            Codec.FLOAT.fieldOf("phosphates").forGetter(d -> d.phosphates),
            Codec.FLOAT.fieldOf("alkalines").forGetter(d -> d.alkalines),
            Codec.FLOAT.fieldOf("metals").forGetter(d -> d.metals),
            Codec.FLOAT.fieldOf("humus").forGetter(d -> d.humus),
            Codec.FLOAT.fieldOf("coarseOrganicMatter").forGetter(d -> d.coarseOrganicMatter),
            Codec.FLOAT.fieldOf("fineOrganicMatter").forGetter(d -> d.fineOrganicMatter),
            Codec.FLOAT.fieldOf("fungi").forGetter(d -> d.fungi),
            Codec.FLOAT.fieldOf("bacteria").forGetter(d -> d.bacteria),
            Codec.FLOAT.fieldOf("fauna").forGetter(d -> d.fauna),
            Codec.FLOAT.fieldOf("humidity").forGetter(d -> d.humidity)
        ).apply(inst, SectionData::new)
    );

    public static final StreamCodec<FriendlyByteBuf, SectionData> STREAM_SECTION_CODEC = StreamCodec.ofMember(
        SectionData::encode, SectionData::new
    );

    public static final Codec<SoilData> CODEC = SECTION_CODEC.listOf().xmap(list -> {
        SoilData data = new SoilData();
        for(int i = 0; i < Math.min(list.size(), SECTION_COUNT); i++) {
            data.sections[i] = list.get(i);
        }
        return data;
    }, data -> List.of(data.sections));

    private final SectionData[] sections = new SectionData[SECTION_COUNT];

    public SoilData() {
        for (int i = 0; i < SECTION_COUNT; i++) {
            sections[i] = new SectionData();
        }
    }

    public static int sectionIndex(int y) {
        return (y + 64) >> 4;
    }

    public SectionData getSection(int y) {
        int idx = sectionIndex(y);
        if(idx < 0 || idx >= SECTION_COUNT)
            return null;
        return sections[idx];
    }

    public SectionData getSectionFromIndex(int i) {
        return sections[i];
    }

    public static class SectionData {

        // Nutrients
        public float nitrates;
        public float phosphates;
        public float alkalines;
        public float metals;

        // Intermediate compounds
        public float humus;
        public float coarseOrganicMatter;
        public float fineOrganicMatter;

        // Population
        public float fungi;
        public float bacteria;
        public float fauna;

        // Environment
        public float humidity;


        // Other ?
        // temperature (biome defined ?)
        // pH
        // compactness
        // saltness

        public SectionData() {
            nitrates = 0.5f;
            phosphates = 0.5f;
            alkalines = 0.5f;
            metals = 0.5f;
            humus = 0.5f;
            coarseOrganicMatter = 0.5f;
            fineOrganicMatter = 0.5f;
            fungi = 0.5f;
            bacteria = 0.5f;
            fauna = 0.5f;
            humidity = 0.5f;
        }

        public SectionData(float nitrates, float phosphates, float alkalines, float metals, float humus, float coarseOrganicMatter, float fineOrganicMatter, float fungi, float bacteria, float fauna, float humidity) {
            this.nitrates = nitrates;
            this.phosphates = phosphates;
            this.alkalines = alkalines;
            this.metals = metals;
            this.humus = humus;
            this.coarseOrganicMatter = coarseOrganicMatter;
            this.fineOrganicMatter = fineOrganicMatter;
            this.fungi = fungi;
            this.bacteria = bacteria;
            this.fauna = fauna;
            this.humidity = humidity;
        }

        private SectionData(FriendlyByteBuf buffer) {
            nitrates = buffer.readFloat();
            phosphates = buffer.readFloat();
            alkalines = buffer.readFloat();
            metals = buffer.readFloat();
            humus = buffer.readFloat();
            coarseOrganicMatter = buffer.readFloat();
            fineOrganicMatter = buffer.readFloat();
            fungi = buffer.readFloat();
            bacteria = buffer.readFloat();
            fauna = buffer.readFloat();
            humidity = buffer.readFloat();
        }

        private void encode(FriendlyByteBuf buffer) {
            buffer.writeFloat(nitrates);
            buffer.writeFloat(phosphates);
            buffer.writeFloat(alkalines);
            buffer.writeFloat(metals);
            buffer.writeFloat(humus);
            buffer.writeFloat(coarseOrganicMatter);
            buffer.writeFloat(fineOrganicMatter);
            buffer.writeFloat(fungi);
            buffer.writeFloat(bacteria);
            buffer.writeFloat(fauna);
            buffer.writeFloat(humidity);
        }


    }

};
