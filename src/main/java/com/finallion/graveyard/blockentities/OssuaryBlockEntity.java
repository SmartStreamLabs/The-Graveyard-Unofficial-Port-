package com.finallion.graveyard.blockentities;


import com.finallion.graveyard.blocks.OssuaryBlock;
import com.finallion.graveyard.init.TGSounds;
import com.finallion.graveyard.init.TGTileEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import com.geckolib.animatable.GeoBlockEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;
import com.geckolib.util.GeckoLibUtil;


public class OssuaryBlockEntity extends BlockEntity implements GeoBlockEntity {
    private final AnimatableInstanceCache factory = GeckoLibUtil.createInstanceCache(this);
    private final RawAnimation OPEN = RawAnimation.begin().thenPlayAndHold("open");
    private final RawAnimation CLOSE = RawAnimation.begin().thenPlayAndHold("close");
    private final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");
    private boolean playedSound = false;

    public OssuaryBlockEntity(BlockPos pos, BlockState state) {
        super(TGTileEntities.OSSUARY_BLOCK_ENTITY.get(), pos, state);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar data) {
        data.add(new AnimationController<>("controller", 0, event -> {
            if (this.getBlockState().getValue(OssuaryBlock.OPEN)) {
                if (!playedSound) {
                    playedSound = true;
                }
                return event.setAndContinue(OPEN);
            } else if (playedSound) {
                playedSound = false;
                return event.setAndContinue(CLOSE);
            }
            return event.setAndContinue(IDLE);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return factory;
    }

    public static void tick(Level world, BlockPos pos, BlockState state, OssuaryBlockEntity blockEntity) {
        if (world.isClientSide()) {
            return;
        }

        if (world.getRandom().nextInt(100) == 0) {
            world.playSound(null, pos, SoundEvents.SOUL_ESCAPE.value(), SoundSource.BLOCKS, 4.0F, 0.75F);
        }

        Player playerEntity = world.getNearestPlayer((double)pos.getX() + 0.5D, (double)pos.getY() + 0.5D, (double)pos.getZ() + 0.5D, 4.0D, false);
        if (playerEntity != null && !state.getValue(OssuaryBlock.OPEN)) {
            world.setBlock(pos, state.setValue(OssuaryBlock.OPEN, true), 3);
            world.playSound(null, pos, TGSounds.OSSUARY_OPEN.get(), SoundSource.BLOCKS, 1.0F, 0.75F);
        } else if (playerEntity == null && state.getValue(OssuaryBlock.OPEN)) {
            world.setBlock(pos, state.setValue(OssuaryBlock.OPEN, false), 3);
            //world.playSound((PlayerEntity) null, pos.getX(), pos.getY(), pos.getZ(), SoundEvents.BLOCK_ENDER_CHEST_CLOSE, SoundCategory.BLOCKS, 0.5F, -3.0F);
        }

    }
}
