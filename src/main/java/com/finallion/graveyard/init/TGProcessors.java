package com.finallion.graveyard.init;

import com.finallion.graveyard.TheGraveyard;
import com.finallion.graveyard.world.processors.RemoveWaterloggedCryptProcessor;
import com.finallion.graveyard.world.processors.RemoveWaterloggedProcessor;
import com.finallion.graveyard.world.processors.SwitchSpawnerProcessor;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.neoforged.neoforge.registries.DeferredRegister;

public class TGProcessors {
    public static final DeferredRegister<StructureProcessorType<?>> PROCESSORS = DeferredRegister.create(Registries.STRUCTURE_PROCESSOR, TheGraveyard.MOD_ID);

    // Processor uses:
    // Haunted House
    // Small Crypt
    // Wither Mill

    public static final StructureProcessorType<RemoveWaterloggedProcessor> REMOVE_WATERLOGGED = register("remove_waterlogged_processor", () -> RemoveWaterloggedProcessor.CODEC);
    public static final StructureProcessorType<SwitchSpawnerProcessor> SWITCH_SPAWNER = register("switch_spawner_processor", () -> SwitchSpawnerProcessor.CODEC);
    public static final StructureProcessorType<RemoveWaterloggedCryptProcessor> REMOVE_WATERLOGGED_CRYPT = register("waterlogged_crypt_processor", () -> RemoveWaterloggedCryptProcessor.CODEC);

    private static <T extends StructureProcessor> StructureProcessorType<T> register(String name, StructureProcessorType<T> processorType) {
        TheGraveyard.LOGGER.debug("Queued Graveyard structure processor registration '{}:{}'", TheGraveyard.MOD_ID, name);
        PROCESSORS.register(name, () -> processorType);
        return processorType;
    }
}
