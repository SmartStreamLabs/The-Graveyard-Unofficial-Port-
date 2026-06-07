package com.finallion.graveyard.util;

import com.finallion.graveyard.TheGraveyard;
import com.finallion.graveyard.config.GraveyardConfig;
import com.finallion.graveyard.init.TGEntities;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class SpawnRules {

    public record ModSpawnModifier(HolderSet<Biome> biomes,
                                   MobSpawnSettings.SpawnerData spawn) implements BiomeModifier {
        private static final DeferredHolder<MapCodec<? extends BiomeModifier>, MapCodec<ModSpawnModifier>> SERIALIZER = DeferredHolder.create(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID, "mobspawns"));

        public ModSpawnModifier {
            TheGraveyard.LOGGER.debug("Loaded Graveyard biome modifier '{}:mobspawns' for spawn type '{}'", TheGraveyard.MOD_ID, spawn.type());
        }

        @Override
        public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
            if (phase == Phase.ADD) {
                if (biome.is(Biomes.MUSHROOM_FIELDS)) {
                    return;
                }

                if (this.spawn.type() == TGEntities.GHOUL.get() && GraveyardConfig.COMMON.enableGhoul.get() && biome.is(TGTags.GHOUL_SPAWNS)) {
                    MobSpawnSettings.SpawnerData data = new MobSpawnSettings.SpawnerData(this.spawn.type(), GraveyardConfig.COMMON.minGroupSizeGhoul.get(), GraveyardConfig.COMMON.maxGroupSizeGhoul.get());
                    builder.getMobSpawnSettings().addSpawn(this.spawn.type().getCategory(), GraveyardConfig.COMMON.weightGhoul.get(), data);
                    logBiomeModifierApplied(biome, data);
                } else if (this.spawn.type() == TGEntities.REVENANT.get() && GraveyardConfig.COMMON.enableRevenant.get() && biome.is(TGTags.REVENANT_SPAWNS)) {
                    MobSpawnSettings.SpawnerData data = new MobSpawnSettings.SpawnerData(this.spawn.type(), GraveyardConfig.COMMON.minGroupSizeRevenant.get(), GraveyardConfig.COMMON.maxGroupSizeRevenant.get());
                    builder.getMobSpawnSettings().addSpawn(this.spawn.type().getCategory(), GraveyardConfig.COMMON.weightRevenant.get(), data);
                    logBiomeModifierApplied(biome, data);
                } else if (this.spawn.type() == TGEntities.REAPER.get() && GraveyardConfig.COMMON.enableReaper.get() && biome.is(TGTags.REAPER_SPAWNS)) {
                    MobSpawnSettings.SpawnerData data = new MobSpawnSettings.SpawnerData(this.spawn.type(), GraveyardConfig.COMMON.minGroupSizeReaper.get(), GraveyardConfig.COMMON.maxGroupSizeReaper.get());
                    builder.getMobSpawnSettings().addSpawn(this.spawn.type().getCategory(), GraveyardConfig.COMMON.weightReaper.get(), data);
                    logBiomeModifierApplied(biome, data);
                } else if (this.spawn.type() == TGEntities.NIGHTMARE.get() && GraveyardConfig.COMMON.enableNightmare.get() && biome.is(TGTags.NIGHTMARE_SPAWNS)) {
                    MobSpawnSettings.SpawnerData data = new MobSpawnSettings.SpawnerData(this.spawn.type(), GraveyardConfig.COMMON.minGroupSizeNightmare.get(), GraveyardConfig.COMMON.maxGroupSizeNightmare.get());
                    builder.getMobSpawnSettings().addSpawn(this.spawn.type().getCategory(), GraveyardConfig.COMMON.weightNightmare.get(), data);
                    logBiomeModifierApplied(biome, data);
                }  else if (this.spawn.type() == TGEntities.SKELETON_CREEPER.get() && GraveyardConfig.COMMON.enableSkeletonCreeper.get() && biome.is(TGTags.SKELETON_CREEPER_SPAWNS)) {
                    MobSpawnSettings.SpawnerData data = new MobSpawnSettings.SpawnerData(this.spawn.type(), GraveyardConfig.COMMON.minGroupSizeSkeletonCreeper.get(), GraveyardConfig.COMMON.maxGroupSizeSkeletonCreeper.get());
                    builder.getMobSpawnSettings().addSpawn(this.spawn.type().getCategory(), GraveyardConfig.COMMON.weightSkeletonCreeper.get(), data);
                    logBiomeModifierApplied(biome, data);

                }
            }
        }

        @Override
        public MapCodec<? extends BiomeModifier> codec() {
            return SERIALIZER.get();
        }

        public static MapCodec<ModSpawnModifier> makeCodec() {
            TheGraveyard.LOGGER.debug("Creating Graveyard biome modifier codec '{}:mobspawns'", TheGraveyard.MOD_ID);
            return RecordCodecBuilder.mapCodec(builder -> builder.group(
                    Biome.LIST_CODEC.fieldOf("biomes").forGetter(SpawnRules.ModSpawnModifier::biomes),
                    MobSpawnSettings.SpawnerData.CODEC.fieldOf("spawn").forGetter(SpawnRules.ModSpawnModifier::spawn)
            ).apply(builder, ModSpawnModifier::new));
        }

        private static void logBiomeModifierApplied(Holder<Biome> biome, MobSpawnSettings.SpawnerData data) {
            TheGraveyard.LOGGER.debug("Applied Graveyard biome modifier spawn '{}' to biome '{}'", data.type(), biome.getRegisteredName());
        }
    }
}
