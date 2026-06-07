package com.finallion.graveyard.advancements;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

public class TGAdvancementTrigger extends SimpleCriterionTrigger<TGAdvancementTrigger.Condition> {
    private static final Codec<Condition> CODEC = RecordCodecBuilder.create(builder -> builder.group(
            ContextAwarePredicate.CODEC.optionalFieldOf("player").forGetter(Condition::player)
    ).apply(builder, Condition::new));

    @Override
    public Codec<Condition> codec() {
        return CODEC;
    }

    public void trigger(ServerPlayer player) {
        trigger(player, condition -> true);
    }

    public record Condition(Optional<ContextAwarePredicate> player) implements SimpleCriterionTrigger.SimpleInstance {
    }
}
