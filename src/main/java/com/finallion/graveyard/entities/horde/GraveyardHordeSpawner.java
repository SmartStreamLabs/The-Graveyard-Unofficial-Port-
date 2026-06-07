package com.finallion.graveyard.entities.horde;

import com.finallion.graveyard.config.GraveyardConfig;
import com.finallion.graveyard.entities.HordeGraveyardEntity;
import com.finallion.graveyard.entities.HostileGraveyardEntity;
import com.finallion.graveyard.init.TGEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.Fluids;

public class GraveyardHordeSpawner {
    private static final TagKey<Biome> WITHOUT_PATROL_SPAWNS = TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("minecraft", "without_patrol_spawns"));
    private int nextTick;

    public GraveyardHordeSpawner(MinecraftServer server) {
    }

    public int tick(Level level) {
        if (!GraveyardConfig.COMMON.enableHorde.get()) {
            return 0;
        } else {
            RandomSource random = level.getRandom();
            --this.nextTick;
            if (this.nextTick > 0) {
                return 0;
            } else {
                this.nextTick += GraveyardConfig.COMMON.ticksUntilSpawnHorde.get() +  GraveyardConfig.COMMON.additionalRandomizedTicks.get();
                if (level.isDarkOutside()) {
                    if (random.nextInt(5) != 0) {
                        return 0;
                    } else {
                        int j = level.players().size();
                        if (j < 1) {
                            return 0;
                        } else {
                            Player player = level.players().get(random.nextInt(j));
                            if (player.isSpectator()) {
                                return 0;
                            } else {
                                int k = (24 + random.nextInt(24)) * (random.nextBoolean() ? -1 : 1);
                                int l = (24 + random.nextInt(24)) * (random.nextBoolean() ? -1 : 1);
                                BlockPos.MutableBlockPos blockpos$mutableblockpos = player.blockPosition().mutable().move(k, 0, l);
                                int i1 = 10;
                                if (!level.hasChunksAt(blockpos$mutableblockpos.getX() - 10, blockpos$mutableblockpos.getZ() - 10, blockpos$mutableblockpos.getX() + 10, blockpos$mutableblockpos.getZ() + 10)) {
                                    return 0;
                                } else {
                                    Holder<Biome> holder = level.getBiome(blockpos$mutableblockpos);
                                    if (holder.is(WITHOUT_PATROL_SPAWNS)) {
                                        return 0;
                                    } else {
                                        int j1 = 0;
                                        int k1 = GraveyardConfig.COMMON.mobSpawnAttempts.get();
                                        boolean illagerSpawn = random.nextBoolean();

                                        for (int l1 = 0; l1 < k1; ++l1) {
                                            ++j1;
                                            blockpos$mutableblockpos.setY(level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, blockpos$mutableblockpos).getY());
                                            if (l1 == 0) {
                                                if (!this.spawnHordeEntity(level, blockpos$mutableblockpos, random, true, illagerSpawn)) {
                                                    break;
                                                }
                                            } else {
                                                this.spawnHordeEntity(level, blockpos$mutableblockpos, random, false, illagerSpawn);
                                            }

                                            blockpos$mutableblockpos.setX(blockpos$mutableblockpos.getX() + random.nextInt(5) - random.nextInt(5));
                                            blockpos$mutableblockpos.setZ(blockpos$mutableblockpos.getZ() + random.nextInt(5) - random.nextInt(5));
                                        }

                                        return j1;
                                    }
                                }
                            }
                        }
                    }
                } else {
                    return 0;
                }
            }
        }
    }

    private boolean spawnHordeEntity(Level p_64565_, BlockPos p_64566_, RandomSource p_64567_, boolean p_64568_, boolean illagerSpawn) {
        if (!(p_64565_ instanceof ServerLevel serverLevel)) {
            return false;
        }

        BlockState blockstate = p_64565_.getBlockState(p_64566_);
        BlockState downState = p_64565_.getBlockState(p_64566_.below());
        if (!NaturalSpawner.isValidEmptySpawnBlock(p_64565_, p_64566_, blockstate, blockstate.getFluidState(), TGEntities.GHOUL.get())) {
            return false;
        } else if (p_64565_.getLightEmission(p_64566_) > 1) {
            return false;
        } else if (blockstate.getFluidState().is(Fluids.WATER) || downState.getFluidState().is(Fluids.WATER) ) {
            return false;
        } else if (!HostileGraveyardEntity.checkAnyLightMonsterSpawnRules(TGEntities.GHOUL.get(), p_64565_, EntitySpawnReason.PATROL, p_64566_, p_64567_)) {
            return false;
        } else {
            HordeGraveyardEntity hordeEntity;

            if (!illagerSpawn) {
                if (p_64567_.nextBoolean()) {
                    hordeEntity = TGEntities.GHOUL.get().create(p_64565_, EntitySpawnReason.PATROL);
                } else {
                    hordeEntity = TGEntities.REVENANT.get().create(p_64565_, EntitySpawnReason.PATROL);
                }
            } else {
                int rand = p_64567_.nextInt(5);
                switch (rand) {
                    case 0, 1 -> hordeEntity = TGEntities.CORRUPTED_PILLAGER.get().create(p_64565_, EntitySpawnReason.PATROL);
                    case 2, 3 -> hordeEntity = TGEntities.CORRUPTED_VINDICATOR.get().create(p_64565_, EntitySpawnReason.PATROL);
                    default -> hordeEntity = TGEntities.ACOLYTE.get().create(p_64565_, EntitySpawnReason.PATROL);
                }
            }

            if (hordeEntity != null) {
                if (p_64568_) {
                    hordeEntity.setPatrolLeader(true);
                    hordeEntity.findPatrolTarget();
                }
                hordeEntity.setPos((double)p_64566_.getX(), (double)p_64566_.getY(), (double)p_64566_.getZ());
                //if(net.neoforged.neoforge.common.ForgeHooks.canEntitySpawn(hordeEntity, p_64565_, p_64566_.getX(), p_64566_.getY(), p_64566_.getZ(), null, EntitySpawnReason.PATROL) == -1) return false;
                hordeEntity.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(p_64566_), EntitySpawnReason.PATROL, (SpawnGroupData)null);
                serverLevel.tryAddFreshEntityWithPassengers(hordeEntity);
                return true;
            } else {
                return false;
            }
        }
    }
}
