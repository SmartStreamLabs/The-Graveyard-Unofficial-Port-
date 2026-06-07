package com.finallion.graveyard.item;

import com.finallion.graveyard.entities.GhoulingEntity;
import com.finallion.graveyard.entities.GraveyardMinionEntity;
import com.finallion.graveyard.init.TGEntities;
import com.finallion.graveyard.init.TGItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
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
    private final byte ghoulVariant;
    public static Map<UUID, UUID> ownerGhoulingMapping = new HashMap<>();

    public BoneStaffItem(byte ghoulVariant) {
        super(TGItems.properties().stacksTo(1));
        this.ghoulVariant = ghoulVariant;
    }



    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level world = context.getLevel();
        BlockPos blockPos = context.getClickedPos();
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();

        /*
        There only exists one BoneStaffItem, so to use nbt and create a unique mob, that only can be summoned if the
        previous mob died, we need to use ItemStacks nbt.
        On creation, the staff passes an ItemStack to the summoned Ghouling with Player UUID and Ghouling UUID.
        It saves this pair in a map. Why? Because if the Ghouling unloads and reloads, the ItemStack passed and saved in the Ghouling
        will not be the same but a copy. Therefore, there is no way to tell the staff from the Ghouling the difference between being unloaded and dead.
        Or that the Ghoulings status has changed in some other way.
        We only want to summon a new Ghouling if the previous died, not if the previous was unloaded.
        (Searching the server with the Ghouling UUID will return null, if the Ghouling is unloaded, as unloaded entities are saved in chunk nbt.)
        On use, the staff checks with its nbt, if the player using it is the owner of the staff and if there exists a Ghouling with an
        UUID (in the Map) that matches the UUID in the staff ItemStack nbt.
        On death, the Ghouling deletes its entry in the map.
        Other way: a NBT to the player with its Ghoulings UUID ?
         */

        if (player != null && !world.isClientSide()) {
            // TAG OWNER UUID CHECK
            /* Does the OwnerUUID in the NBT match the user of the staff*/
            CompoundTag stackTag = getCustomTag(stack);
            if (stackTag.contains("OwnerUUID")) {
                UUID ownerUuid = getUuid(stackTag, "OwnerUUID");
                if (ownerUuid != null && ownerUuid.compareTo(player.getUUID()) != 0) {
                    return InteractionResult.PASS;
                }
            }

            /* Is the Ghouling with the UUID saved in the NBT still alive?*/
            if (stackTag.contains("GhoulingUUID")) {
                UUID ghoulingUuid = getUuid(stackTag, "GhoulingUUID");
                if (ghoulingUuid != null && ownerGhoulingMapping.containsKey(ghoulingUuid)) {
                    return InteractionResult.PASS;
                }
            }

            /*
            If owner match and Ghouling dead, summon new one
            - Create new NBT
            - Pass data to Ghouling
            - Save Owner-Ghouling in Map
             */
            GhoulingEntity ghouling = TGEntities.GHOULING.get().create(world, EntitySpawnReason.MOB_SUMMONED);
            ghouling.setPos((double)blockPos.getX() + 0.5D, blockPos.getY() + 1.0D, (double)blockPos.getZ() + 0.5D);
            ghouling.setOwner(player);
            ghouling.setVariant(ghoulVariant);

            /* TAG INPUTS BOUND TO ITEM STACK */
            updateCustomTag(stack, tag -> putUuid(tag, "GhoulingUUID", ghouling.getUUID()));

            if (!getCustomTag(stack).contains("OwnerUUID")) {
                updateCustomTag(stack, tag -> putUuid(tag, "OwnerUUID", player.getUUID()));
                player.sendOverlayMessage(Component.translatable("entity.graveyard.ghouling.spawn"));
            } else {
                player.sendOverlayMessage(Component.translatable("entity.graveyard.ghouling.respawn"));
            }


            /* END TAG INPUT */
            ownerGhoulingMapping.putIfAbsent(ghouling.getUUID(), player.getUUID());

            ghouling.setStaff(stack); // pass stack to ghouling
            ghouling.onSummoned();
            world.addFreshEntity(ghouling);
            return InteractionResult.SUCCESS;
        }

        return super.useOn(context);
    }


    @Override
    public InteractionResult use(Level world, Player user, InteractionHand hand) {
        ItemStack stack = user.getMainHandItem();
        CompoundTag nbt = getCustomTag(stack);
        if (!world.isClientSide()) {
            if (nbt.contains("GhoulingUUID") && nbt.contains("OwnerUUID")) {
                UUID ownerUuid = getUuid(nbt, "OwnerUUID");
                UUID ghoulingUUID = getUuid(nbt, "GhoulingUUID");
                if (ownerUuid == null || ghoulingUUID == null) {
                    return InteractionResult.FAIL;
                }
                if (user.getUUID().compareTo(ownerUuid) != 0) { // case wrong owner
                    user.sendOverlayMessage(Component.translatable("entity.graveyard.ghouling.obey"));
                    return InteractionResult.FAIL;
                } else {
                    GhoulingEntity ghouling = world.getEntitiesOfClass(GhoulingEntity.class, user.getBoundingBox().inflate(100), Objects::nonNull).stream().filter(entity -> entity.getUUID().compareTo(ghoulingUUID) == 0).findFirst().orElse(null);
                    if (ghouling != null) {
                        if (user.isCrouching()) {
                            ghouling.setTarget(null);
                            ghouling.setAggressive(false);
                            ghouling.setTeleportTimer(15);
                            ghouling.teleportTo(user.getX(), user.getY(), user.getZ());
                        } else {
                            Predicate<Entity> predicate = entity -> {
                                if (entity instanceof LivingEntity) {
                                    if (entity instanceof TamableAnimal tameableEntity) {
                                        if (tameableEntity.getOwnerReference() != null) {
                                            return tameableEntity.getOwnerReference().getUUID().compareTo(ownerUuid) != 0;
                                        }
                                    } else if (entity instanceof GraveyardMinionEntity minion) {
                                        if (minion.getOwnerUuid() != null) {
                                            return minion.getOwnerUuid().compareTo(ownerUuid) != 0;
                                        }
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
                            if (result != null && result.getType() == HitResult.Type.ENTITY) {
                                Entity entity = ((EntityHitResult) result).getEntity();
                                if (entity instanceof LivingEntity livingEntity) {
                                    ghouling.setTarget(livingEntity);
                                    ghouling.setAggressive(true);
                                    ghouling.setSitting(false);
                                }
                            }
                        }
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
        return tag.read(key, UUIDUtil.CODEC).orElse(null);
    }

    private static void putUuid(CompoundTag tag, String key, UUID uuid) {
        tag.store(key, UUIDUtil.CODEC, uuid);
    }

}

