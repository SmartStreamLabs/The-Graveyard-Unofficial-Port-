package com.finallion.graveyard.init;

import com.finallion.graveyard.fabric.TheGraveyardFabric;
import com.finallion.graveyard.fabric.worldgen.TGFabricWorldgen;
import com.finallion.graveyard.world.structures.TGJigsawStructure;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.LinkedHashMap;
import java.util.Map;

public final class TGConfiguredStructureFeatures {
    private static final Map<String, StructureType<TGJigsawStructure>> STRUCTURE_TYPES = new LinkedHashMap<>();

    public static StructureType<TGJigsawStructure> TG_JIGSAW;

    public static void register() {
        if (!STRUCTURE_TYPES.isEmpty()) {
            return;
        }

        for (String structureId : TGFabricWorldgen.STRUCTURE_IDS) {
            registerStructure(structureId);
        }
        TG_JIGSAW = registerStructure("tg_jigsaw");
        TheGraveyardFabric.LOGGER.info("Registered {} Graveyard Fabric structure types.", STRUCTURE_TYPES.size());
    }

    public static StructureType<TGJigsawStructure> getStructureType(String structureName) {
        register();
        return STRUCTURE_TYPES.getOrDefault(structureName, TG_JIGSAW);
    }

    private static StructureType<TGJigsawStructure> registerStructure(String name) {
        TheGraveyardFabric.LOGGER.debug("Registering Graveyard Fabric structure type '{}:{}'", TheGraveyardFabric.MOD_ID, name);
        StructureType<TGJigsawStructure> type = explicitStructureTypeTyping(TGJigsawStructure.CODEC);
        StructureType<TGJigsawStructure> registered = Registry.register(BuiltInRegistries.STRUCTURE_TYPE, id(name), type);
        STRUCTURE_TYPES.put(name, registered);
        return registered;
    }

    private static <T extends Structure> StructureType<T> explicitStructureTypeTyping(MapCodec<T> structureCodec) {
        return () -> structureCodec;
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(TheGraveyardFabric.MOD_ID, path);
    }

    private TGConfiguredStructureFeatures() {
    }
}
