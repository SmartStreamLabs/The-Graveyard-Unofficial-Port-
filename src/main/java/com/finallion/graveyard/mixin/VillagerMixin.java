package com.finallion.graveyard.mixin;

import com.finallion.graveyard.entities.HostileGraveyardEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Villager.class)
public abstract class VillagerMixin extends AbstractVillager {

    public VillagerMixin(EntityType<? extends Villager> entityType, Level world) {
        super(entityType, world);
    }

    @Inject(method = "<init>*", at = @At(value = "TAIL"))
    private void inject(CallbackInfo ci) {
        this.goalSelector.addGoal(1, new AvoidEntityGoal<>(this, HostileGraveyardEntity.class, 10.0F, 0.7D, 1.0D));
    }
}
