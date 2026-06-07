package com.finallion.graveyard.item;

import com.finallion.graveyard.entities.GhoulingEntity;
import com.finallion.graveyard.entities.GraveyardMinionEntity;
import com.finallion.graveyard.init.TGEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class BoneStaffItem extends Item {
    public static final Map<UUID, UUID> ownerGhoulingMapping = new HashMap<>();
    private final byte ghoulVariant;

    public BoneStaffItem(byte ghoulVariant, Properties properties) {
        super(properties);
        this.ghoulVariant = ghoulVariant;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos blockPos = context.getClickedPos();
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();

        if (player != null && !level.isClientSide()) {
            CompoundTag stackTag = getCustomTag(stack);
            if (stackTag.contains("OwnerUUID")) {
                UUID ownerUuid = getUuid(stackTag, "OwnerUUID");
                if (ownerUuid != null && ownerUuid.compareTo(player.getUUID()) != 0) {
                    return InteractionResult.PASS;
                }
            }

            if (stackTag.contains("GhoulingUUID")) {
                UUID ghoulingUuid = getUuid(stackTag, "GhoulingUUID");
                if (ghoulingUuid != null && ownerGhoulingMapping.containsKey(ghoulingUuid)) {
                    return InteractionResult.PASS;
                }
            }

            GhoulingEntity ghouling = TGEntities.GHOULING.get().create(level);
            if (ghouling == null) {
                return InteractionResult.FAIL;
            }
            ghouling.setPos((double) blockPos.getX() + 0.5D, blockPos.getY() + 1.0D, (double) blockPos.getZ() + 0.5D);
            ghouling.setOwner(player);
            ghouling.setVariant(ghoulVariant);
            updateCustomTag(stack, tag -> putUuid(tag, "GhoulingUUID", ghouling.getUUID()));

            if (!getCustomTag(stack).contains("OwnerUUID")) {
                updateCustomTag(stack, tag -> putUuid(tag, "OwnerUUID", player.getUUID()));
                player.displayClientMessage(Component.translatable("entity.graveyard.ghouling.spawn"), true);
            } else {
                player.displayClientMessage(Component.translatable("entity.graveyard.ghouling.respawn"), true);
            }

            ownerGhoulingMapping.putIfAbsent(ghouling.getUUID(), player.getUUID());
            ghouling.setStaff(stack);
            ghouling.onSummoned();
            level.addFreshEntity(ghouling);
            return InteractionResult.SUCCESS;
        }

        return super.useOn(context);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
        ItemStack stack = user.getMainHandItem();
        CompoundTag nbt = getCustomTag(stack);
        if (!world.isClientSide() && nbt.contains("GhoulingUUID") && nbt.contains("OwnerUUID")) {
            UUID ownerUuid = getUuid(nbt, "OwnerUUID");
            UUID ghoulingUuid = getUuid(nbt, "GhoulingUUID");
            if (ownerUuid == null || ghoulingUuid == null || user.getUUID().compareTo(ownerUuid) != 0) {
                user.displayClientMessage(Component.translatable("entity.graveyard.ghouling.obey"), true);
                return InteractionResultHolder.fail(stack);
            }

            GhoulingEntity ghouling = world.getEntitiesOfClass(GhoulingEntity.class, user.getBoundingBox().inflate(100.0D), Objects::nonNull).stream()
                    .filter(entity -> entity.getUUID().compareTo(ghoulingUuid) == 0)
                    .findFirst()
                    .orElse(null);
            if (ghouling != null) {
                if (user.isCrouching()) {
                    ghouling.setTarget(null);
                    ghouling.setAggressive(false);
                    ghouling.setTeleportTimer(15);
                    ghouling.teleportTo(user.getX(), user.getY(), user.getZ());
                } else {
                    Predicate<Entity> predicate = entity -> {
                        if (entity instanceof LivingEntity) {
                            if (entity instanceof TamableAnimal tameable && tameable.getOwnerUUID() != null) {
                                return tameable.getOwnerUUID().compareTo(ownerUuid) != 0;
                            }
                            if (entity instanceof GraveyardMinionEntity minion && minion.getOwnerUuid() != null) {
                                return minion.getOwnerUuid().compareTo(ownerUuid) != 0;
                            }
                            return true;
                        }
                        return false;
                    };
                    int distance = 100;
                    Vec3 start = user.getEyePosition();
                    Vec3 rot = user.getViewVector(1.0F).scale(distance);
                    Vec3 end = start.add(rot);
                    AABB box = user.getBoundingBox().expandTowards(rot).inflate(1.0D);
                    HitResult result = ProjectileUtil.getEntityHitResult(user, start, end, box, predicate, distance * distance);
                    if (result != null && result.getType() == HitResult.Type.ENTITY && ((EntityHitResult) result).getEntity() instanceof LivingEntity livingEntity) {
                        ghouling.setTarget(livingEntity);
                        ghouling.setAggressive(true);
                        ghouling.setSitting(false);
                    }
                }
            }
        }

        return super.use(world, user, hand);
    }

    private static CompoundTag getCustomTag(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    private static void updateCustomTag(ItemStack stack, Consumer<CompoundTag> updater) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, updater);
    }

    private static UUID getUuid(CompoundTag tag, String key) {
        return tag.hasUUID(key) ? tag.getUUID(key) : null;
    }

    private static void putUuid(CompoundTag tag, String key, UUID uuid) {
        tag.putUUID(key, uuid);
    }
}
