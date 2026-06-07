package com.finallion.graveyard.init;

import com.finallion.graveyard.fabric.TheGraveyardFabric;
import com.finallion.graveyard.world.processors.RemoveWaterloggedCryptProcessor;
import com.finallion.graveyard.world.processors.RemoveWaterloggedProcessor;
import com.finallion.graveyard.world.processors.SwitchSpawnerProcessor;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;

public final class TGProcessors {
    public static StructureProcessorType<RemoveWaterloggedProcessor> REMOVE_WATERLOGGED;
    public static StructureProcessorType<SwitchSpawnerProcessor> SWITCH_SPAWNER;
    public static StructureProcessorType<RemoveWaterloggedCryptProcessor> REMOVE_WATERLOGGED_CRYPT;

    private static boolean registered;

    public static void register() {
        if (registered) {
            return;
        }

        REMOVE_WATERLOGGED = register("remove_waterlogged_processor", () -> RemoveWaterloggedProcessor.CODEC);
        SWITCH_SPAWNER = register("switch_spawner_processor", () -> SwitchSpawnerProcessor.CODEC);
        REMOVE_WATERLOGGED_CRYPT = register("waterlogged_crypt_processor", () -> RemoveWaterloggedCryptProcessor.CODEC);
        registered = true;
        TheGraveyardFabric.LOGGER.info("Registered 3 Graveyard Fabric structure processors.");
    }

    private static <T extends StructureProcessor> StructureProcessorType<T> register(String name, StructureProcessorType<T> processorType) {
        TheGraveyardFabric.LOGGER.debug("Registering Graveyard Fabric structure processor '{}:{}'", TheGraveyardFabric.MOD_ID, name);
        return Registry.register(BuiltInRegistries.STRUCTURE_PROCESSOR, id(name), processorType);
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(TheGraveyardFabric.MOD_ID, path);
    }

    private TGProcessors() {
    }
}
