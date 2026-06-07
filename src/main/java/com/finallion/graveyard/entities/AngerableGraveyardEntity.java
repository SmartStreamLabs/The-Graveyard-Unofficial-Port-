package com.finallion.graveyard.entities;


import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

public abstract class AngerableGraveyardEntity extends HordeGraveyardEntity implements NeutralMob {
    private static final Identifier SPEED_MODIFIER_ATTACKING_ID = Identifier.fromNamespaceAndPath("graveyard", "angerable_attacking_speed_boost");
    private static final AttributeModifier SPEED_MODIFIER_ATTACKING = new AttributeModifier(SPEED_MODIFIER_ATTACKING_ID, (double)0.15F, AttributeModifier.Operation.ADD_VALUE);
    private static final EntityDataAccessor<Boolean> ANGRY = SynchedEntityData.defineId(AngerableGraveyardEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> PROVOKED = SynchedEntityData.defineId(AngerableGraveyardEntity.class, EntityDataSerializers.BOOLEAN);
    private static final UniformInt ANGER_TIME = TimeUtil.rangeOfSeconds(20, 39);
    private EntityReference<LivingEntity> target;
    private int ageWhenTargetSet;
    private long angerEndTime;

    public AngerableGraveyardEntity(EntityType<? extends Monster> entityType, Level world, String name) {
        super(entityType, world, name);
    }

    public void aiStep() {
        if (!this.level().isClientSide()) {
            this.updatePersistentAnger((ServerLevel) this.level(), true);
        }
        super.aiStep();
    }


    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ANGRY, false);
        builder.define(PROVOKED, false);
    }

    protected void addAdditionalSaveData(ValueOutput p_32520_) {
        super.addAdditionalSaveData(p_32520_);
        this.addPersistentAngerSaveData(p_32520_);
    }

    protected void readAdditionalSaveData(ValueInput p_32511_) {
        super.readAdditionalSaveData(p_32511_);
        this.readPersistentAngerSaveData(this.level(), p_32511_);
    }


    public boolean hasAngerTime() {
        return this.entityData.get(ANGRY);
    }

    @Nullable
    public EntityReference<LivingEntity> getPersistentAngerTarget() {
        return this.target;
    }

    public void setPersistentAngerTarget(@javax.annotation.Nullable EntityReference<LivingEntity> p_32509_) {
        this.target = p_32509_;
    }

    public void startPersistentAngerTimer() {
        this.setTimeToRemainAngry(ANGER_TIME.sample(this.random));
    }


    @Override
    public long getPersistentAngerEndTime() {
        return this.angerEndTime;
    }

    @Override
    public void setPersistentAngerEndTime(long angerEndTime) {
        this.angerEndTime = angerEndTime;
    }


    public void setTarget(@Nullable LivingEntity target) {
        AttributeInstance attributeinstance = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (target == null) {
            this.ageWhenTargetSet = 0;
            this.entityData.set(ANGRY, false);
            this.entityData.set(PROVOKED, false);
            attributeinstance.removeModifier(SPEED_MODIFIER_ATTACKING);
        } else {
            this.ageWhenTargetSet = this.tickCount;
            this.entityData.set(ANGRY, true);
            if (!attributeinstance.hasModifier(SPEED_MODIFIER_ATTACKING.id())) {
                attributeinstance.addTransientModifier(SPEED_MODIFIER_ATTACKING);
            }
        }
        super.setTarget(target);
    }




}
