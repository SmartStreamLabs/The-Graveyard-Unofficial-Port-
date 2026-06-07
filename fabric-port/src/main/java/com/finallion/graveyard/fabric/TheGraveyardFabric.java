package com.finallion.graveyard.fabric;

import com.finallion.graveyard.fabric.registry.TGFabricBlockEntities;
import com.finallion.graveyard.fabric.registry.TGFabricBlocks;
import com.finallion.graveyard.fabric.registry.TGFabricCreativeTabs;
import com.finallion.graveyard.fabric.registry.TGFabricEntities;
import com.finallion.graveyard.fabric.registry.TGFabricItems;
import com.finallion.graveyard.fabric.worldgen.TGFabricWorldgen;
import com.finallion.graveyard.config.GraveyardConfig;
import com.finallion.graveyard.init.TGAdvancements;
import com.finallion.graveyard.init.TGParticles;
import com.finallion.graveyard.init.TGScreens;
import com.finallion.graveyard.fabric.registry.TGFabricSounds;
import com.finallion.graveyard.recipe.TGRecipeTypes;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class TheGraveyardFabric implements ModInitializer {
    public static final String MOD_ID = "graveyard";
    public static final Logger LOGGER = LoggerFactory.getLogger("The Graveyard");

    @Override
    public void onInitialize() {
        GraveyardConfig.init();
        TGFabricSounds.register();
        TGRecipeTypes.register();
        TGScreens.register();
        TGAdvancements.register();
        TGFabricBlocks.register();
        TGParticles.register();
        TGFabricEntities.register();
        TGFabricEntities.registerAttributes();
        TGFabricEntities.registerSpawnPlacements();
        TGFabricWorldgen.register();
        TGFabricItems.register();
        TGFabricBlockEntities.register();
        TGFabricCreativeTabs.register();
        LOGGER.info("The Graveyard Fabric bootstrap loaded.");
    }
}
