package com.finallion.graveyard;

import com.finallion.graveyard.config.GraveyardConfig;
import com.finallion.graveyard.init.*;
import com.finallion.graveyard.recipe.TGRecipeTypes;
import com.finallion.graveyard.util.SpawnRules;
import com.finallion.graveyard.util.TGTags;
import com.finallion.graveyard.util.WorldgenDebugLogger;
import com.mojang.serialization.MapCodec;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


@Mod("graveyard")
public class TheGraveyard {
    public static final String MOD_ID = "graveyard";
    public static final Logger LOGGER = LogManager.getLogger();
    private static final String CLIENT_SETUP_CLASS = "com.finallion.graveyard.client.TheGraveyardClient";

    public TheGraveyard(IEventBus modEventBus, ModContainer modContainer) {
        GraveyardConfig.register(modContainer);

        if (FMLEnvironment.getDist() == Dist.CLIENT) {
            registerClientEventListeners(modEventBus);
        }

        modEventBus.addListener(this::setup);
        modEventBus.addListener(TGEntities::registerAttributes);
        modEventBus.addListener(TGEntities::registerEntities);

        TGCreativeTabs.CREATIVE_TABS.register(modEventBus);
        TGBlocks.BLOCKS.register(modEventBus);
        TGItems.ITEMS.register(modEventBus);
        TGSounds.SOUNDS.register(modEventBus);
        TGEntities.ENTITIES.register(modEventBus);
        TGConfiguredStructureFeatures.STRUCTURES.register(modEventBus);
        TGScreens.MENUS.register(modEventBus);
        TGRecipeTypes.RECIPE_TYPES.register(modEventBus);
        TGRecipeTypes.RECIPE_SERIALIZERS.register(modEventBus);
        TGTileEntities.TILE_ENTITIES.register(modEventBus);
        TGParticles.PARTICLES.register(modEventBus);
        TGAdvancements.ADVANCEMENT_TRIGGERS.register(modEventBus);
        TGProcessors.PROCESSORS.register(modEventBus);

        final DeferredRegister<MapCodec<? extends BiomeModifier>> serializers = DeferredRegister.create(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, MOD_ID);
        serializers.register("mobspawns", SpawnRules.ModSpawnModifier::makeCodec);
        serializers.register(modEventBus);
    }

    private static void registerClientEventListeners(IEventBus modEventBus) {
        try {
            Class.forName(CLIENT_SETUP_CLASS).getMethod("register", IEventBus.class).invoke(null, modEventBus);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Failed to register client event listeners", exception);
        }
    }

    public void setup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            TGTags.init();
            TGStructureType.init();
            WorldgenDebugLogger.logBundledWorldgenResources();
        });
    }
}
