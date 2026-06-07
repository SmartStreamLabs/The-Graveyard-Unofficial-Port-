package com.finallion.graveyard.init;

import com.finallion.graveyard.fabric.registry.TGFabricBlocks;
import net.minecraft.world.level.block.Block;

public final class TGBlocks {
    public static final RegistryRef<Block> SARCOPHAGUS = block("sarcophagus");
    public static final RegistryRef<Block> OAK_COFFIN = block("oak_coffin");
    public static final RegistryRef<Block> DARK_OAK_COFFIN = block("dark_oak_coffin");
    public static final RegistryRef<Block> SPRUCE_COFFIN = block("spruce_coffin");
    public static final RegistryRef<Block> BIRCH_COFFIN = block("birch_coffin");
    public static final RegistryRef<Block> JUNGLE_COFFIN = block("jungle_coffin");
    public static final RegistryRef<Block> ACACIA_COFFIN = block("acacia_coffin");
    public static final RegistryRef<Block> MANGROVE_COFFIN = block("mangrove_coffin");
    public static final RegistryRef<Block> WARPED_COFFIN = block("warped_coffin");
    public static final RegistryRef<Block> CRIMSON_COFFIN = block("crimson_coffin");
    public static final RegistryRef<Block> CREEPER_SKELETON = block("creeper_skeleton");
    public static final RegistryRef<Block> ALTAR = block("altar");
    public static final RegistryRef<Block> OSSUARY = block("ossuary");

    private static RegistryRef<Block> block(String id) {
        return new RegistryRef<>(() -> {
            TGFabricBlocks.register();
            return TGFabricBlocks.get(id);
        });
    }

    private TGBlocks() {
    }
}
