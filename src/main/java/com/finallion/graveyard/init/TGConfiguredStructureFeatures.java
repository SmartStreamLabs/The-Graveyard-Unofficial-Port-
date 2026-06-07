package com.finallion.graveyard.init;

import com.finallion.graveyard.TheGraveyard;
import com.finallion.graveyard.world.structures.TGJigsawStructure;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.List;

public class TGConfiguredStructureFeatures {
    public static List<Structure> structures = new ArrayList<>();

    public static final DeferredRegister<StructureType<?>> STRUCTURES = DeferredRegister.create(Registries.STRUCTURE_TYPE, TheGraveyard.MOD_ID);

    public static final DeferredHolder<StructureType<?>, StructureType<TGJigsawStructure>> ALTAR = registerStructure("altar");
    public static final DeferredHolder<StructureType<?>, StructureType<TGJigsawStructure>> DEAD_TREE = registerStructure("dead_tree");
    public static final DeferredHolder<StructureType<?>, StructureType<TGJigsawStructure>> CRYPT = registerStructure("crypt");
    public static final DeferredHolder<StructureType<?>, StructureType<TGJigsawStructure>> GIANT_MUSHROOM = registerStructure("giant_mushroom");
    public static final DeferredHolder<StructureType<?>, StructureType<TGJigsawStructure>> HAUNTED_HOUSE = registerStructure("haunted_house");
    public static final DeferredHolder<StructureType<?>, StructureType<TGJigsawStructure>> LARGE_GRAVEYARD = registerStructure("large_graveyard");
    public static final DeferredHolder<StructureType<?>, StructureType<TGJigsawStructure>> LICH_PRISON = registerStructure("lich_prison");
    public static final DeferredHolder<StructureType<?>, StructureType<TGJigsawStructure>> MEDIUM_GRAVEYARD = registerStructure("medium_graveyard");
    public static final DeferredHolder<StructureType<?>, StructureType<TGJigsawStructure>> MEMORIAL_TREE = registerStructure("memorial_tree");
    public static final DeferredHolder<StructureType<?>, StructureType<TGJigsawStructure>> MUSHROOM_GRAVE = registerStructure("mushroom_grave");
    public static final DeferredHolder<StructureType<?>, StructureType<TGJigsawStructure>> RUINS = registerStructure("ruins");
    public static final DeferredHolder<StructureType<?>, StructureType<TGJigsawStructure>> SMALL_DESERT_GRAVE = registerStructure("small_desert_grave");
    public static final DeferredHolder<StructureType<?>, StructureType<TGJigsawStructure>> SMALL_DESERT_GRAVEYARD = registerStructure("small_desert_graveyard");
    public static final DeferredHolder<StructureType<?>, StructureType<TGJigsawStructure>> SMALL_GRAVE = registerStructure("small_grave");
    public static final DeferredHolder<StructureType<?>, StructureType<TGJigsawStructure>> SMALL_GRAVEYARD = registerStructure("small_graveyard");
    public static final DeferredHolder<StructureType<?>, StructureType<TGJigsawStructure>> SMALL_MOUNTAIN_GRAVE = registerStructure("small_mountain_grave");
    public static final DeferredHolder<StructureType<?>, StructureType<TGJigsawStructure>> SMALL_SAVANNA_GRAVE = registerStructure("small_savanna_grave");
    public static final DeferredHolder<StructureType<?>, StructureType<TGJigsawStructure>> TG_JIGSAW = registerStructure("tg_jigsaw");

    public static StructureType<TGJigsawStructure> getStructureType(String structureName) {
        return switch (structureName) {
            case "altar" -> ALTAR.get();
            case "dead_tree" -> DEAD_TREE.get();
            case "crypt" -> CRYPT.get();
            case "giant_mushroom" -> GIANT_MUSHROOM.get();
            case "haunted_house" -> HAUNTED_HOUSE.get();
            case "large_graveyard" -> LARGE_GRAVEYARD.get();
            case "lich_prison" -> LICH_PRISON.get();
            case "medium_graveyard" -> MEDIUM_GRAVEYARD.get();
            case "memorial_tree" -> MEMORIAL_TREE.get();
            case "mushroom_grave" -> MUSHROOM_GRAVE.get();
            case "ruins" -> RUINS.get();
            case "small_desert_grave" -> SMALL_DESERT_GRAVE.get();
            case "small_desert_graveyard" -> SMALL_DESERT_GRAVEYARD.get();
            case "small_grave" -> SMALL_GRAVE.get();
            case "small_graveyard" -> SMALL_GRAVEYARD.get();
            case "small_mountain_grave" -> SMALL_MOUNTAIN_GRAVE.get();
            case "small_savanna_grave" -> SMALL_SAVANNA_GRAVE.get();
            default -> TG_JIGSAW.get();
        };
    }

    private static DeferredHolder<StructureType<?>, StructureType<TGJigsawStructure>> registerStructure(String name) {
        TheGraveyard.LOGGER.debug("Queued Graveyard structure type registration '{}:{}'", TheGraveyard.MOD_ID, name);
        return STRUCTURES.register(name, () -> {
            TheGraveyard.LOGGER.debug("Registering Graveyard structure type '{}:{}'", TheGraveyard.MOD_ID, name);
            return explicitStructureTypeTyping(TGJigsawStructure.CODEC);
        });
    }

    private static <T extends Structure> StructureType<T> explicitStructureTypeTyping(MapCodec<T> structureCodec) {
        return () -> structureCodec;
    }
}
