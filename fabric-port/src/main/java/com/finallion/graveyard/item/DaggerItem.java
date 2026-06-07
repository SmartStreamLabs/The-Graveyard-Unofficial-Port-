package com.finallion.graveyard.item;

import com.finallion.graveyard.config.GraveyardConfig;
import com.finallion.graveyard.init.TGItems;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StainedGlassBlock;
import net.minecraft.world.level.block.StainedGlassPaneBlock;
import net.minecraft.world.level.block.TintedGlassBlock;
import net.minecraft.world.level.block.state.BlockState;

public class DaggerItem extends SwordItem {
    public DaggerItem(Tier material, float effectiveDamage, float effectiveSpeed, Item.Properties settings) {
        super(material, settings.attributes(SwordItem.createAttributes(material, (int) (effectiveDamage - material.getAttackDamageBonus()), effectiveSpeed)));
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        if (state.is(Blocks.COBWEB) || state.is(Blocks.GLASS) || state.getBlock() instanceof TintedGlassBlock || state.getBlock() instanceof StainedGlassBlock || state.getBlock() instanceof StainedGlassPaneBlock) {
            return 30.0F;
        }
        return state.is(BlockTags.SWORD_EFFICIENT) ? 1.5F : 1.0F;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (target.isDeadOrDying() && GraveyardConfig.COMMON.isBloodCollectableEntity.get().contains(target.getType().toString()) && attacker instanceof Player player) {
            ItemStack offhand = attacker.getOffhandItem();
            if (offhand.is(TGItems.VIAL_OF_BLOOD.get())) {
                VialOfBlood.setBlood(offhand, VialOfBlood.getBlood(offhand) + 0.1F);
            } else if (offhand.is(Items.GLASS_BOTTLE)) {
                offhand.shrink(1);
                ItemStack vial = new ItemStack(TGItems.VIAL_OF_BLOOD.get());
                if (offhand.isEmpty()) {
                    player.getInventory().add(40, vial);
                } else {
                    player.getInventory().add(vial);
                }
            }
        }
        return super.hurtEnemy(stack, target, attacker);
    }
}
