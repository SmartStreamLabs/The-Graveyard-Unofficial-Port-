package com.finallion.graveyard.init;

import com.finallion.graveyard.TheGraveyard;
import com.finallion.graveyard.world.structures.TGJigsawStructure;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.neoforged.neoforge.registries.DeferredHolder;

public class TGStructureType<S extends Structure> {
    public static final DeferredHolder<StructureType<?>, StructureType<TGJigsawStructure>> TG_JIGSAW = TGConfiguredStructureFeatures.TG_JIGSAW;

    public static void init() {
        TheGraveyard.LOGGER.debug("Graveyard legacy jigsaw structure type is registered as '{}:tg_jigsaw'", TheGraveyard.MOD_ID);
    }
}
