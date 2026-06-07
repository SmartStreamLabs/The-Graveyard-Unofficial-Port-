package com.finallion.graveyard.world.processors;

import com.finallion.graveyard.config.GraveyardConfig;
import com.finallion.graveyard.init.TGProcessors;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SpawnerBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

public class SwitchSpawnerProcessor extends StructureProcessor {
    public static final MapCodec<SwitchSpawnerProcessor> CODEC = MapCodec.unit(SwitchSpawnerProcessor::new);

    @Override
    public StructureTemplate.StructureBlockInfo processBlock(LevelReader worldReader, BlockPos pos, BlockPos pos2, StructureTemplate.StructureBlockInfo infoIn1, StructureTemplate.StructureBlockInfo structureBlockInfo2, StructurePlaceSettings settings) {
        if (structureBlockInfo2.state().getBlock() instanceof SpawnerBlock && GraveyardConfig.COMMON.disableWitherSkeletonSpawner.get()) {
            BlockPos worldPos = structureBlockInfo2.pos();
            BlockEntity blockEntity = worldReader.getBlockEntity(worldPos);
            if (blockEntity instanceof SpawnerBlockEntity spawnerBlockEntity) {
                CompoundTag nbt = structureBlockInfo2.nbt();
                if (nbt != null) {
                    CompoundTag nbtCompound = nbt.contains("SpawnData", Tag.TAG_COMPOUND) ? nbt.getCompound("SpawnData") : new CompoundTag();
                    if (nbtCompound.toString().contains("wither_skeleton")) {
                        spawnerBlockEntity.setEntityId(EntityType.SKELETON, settings.getRandom(worldPos));
                    }
                }
            }
        }
        return structureBlockInfo2;
    }

    @Override
    protected StructureProcessorType<?> getType() {
        TGProcessors.register();
        return TGProcessors.SWITCH_SPAWNER;
    }
}
