package com.finallion.graveyard.blocks;

import com.finallion.graveyard.config.GraveyardConfig;
import com.finallion.graveyard.init.TGParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BonemealableFeaturePlacerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.data.worldgen.features.CaveFeatures;

public class TGMossBlock extends BonemealableFeaturePlacerBlock {


    public TGMossBlock(Properties settings) {
        super(CaveFeatures.MOSS_PATCH_BONEMEAL, settings);
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader p_49823_, BlockPos p_49824_, BlockState p_49825_, boolean includeData) {
        return new ItemStack(Items.MOSS_BLOCK);
    }

    // graveyard fog
    public void animateTick(BlockState p_180655_1_, Level world, BlockPos pos, RandomSource random) {
        super.animateTick(p_180655_1_, world, pos, random);

        if (GraveyardConfig.COMMON.enableMossParticle.get()) {
            if (random.nextInt(GraveyardConfig.COMMON.particleFrequency.get()) == 0) {
                if (world.isClientSide()) {
                    world.addParticle(TGParticles.GRAVEYARD_FOG_PARTICLE.get(), (double) pos.getX() + random.nextDouble(), (double) pos.getY() + random.nextDouble(), (double) pos.getZ() + random.nextDouble(), 0.0D, 0.0D, 0.0D);
                }

            }

            if (random.nextInt(250) == 0) {
                world.addParticle(TGParticles.GRAVEYARD_HAND_PARTICLE.get(), (double)pos.getX() + random.nextDouble(), (double)pos.getY() + 1.2D, (double)pos.getZ() + random.nextDouble(), 0.0D, 0.0D, 0.0D);
            }
        }


    }


}
