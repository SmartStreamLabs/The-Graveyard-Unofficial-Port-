package com.finallion.graveyard.init;

import net.minecraft.core.registries.Registries;

import com.finallion.graveyard.TheGraveyard;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class TGParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, TheGraveyard.MOD_ID);

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> GRAVEYARD_FOG_PARTICLE = PARTICLES.register("graveyard_fog_particle", () -> new SimpleParticleType(true) {});
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> GRAVEYARD_SOUL_PARTICLE = PARTICLES.register("graveyard_soul_particle", () -> new SimpleParticleType(true) {});
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> GRAVEYARD_HAND_PARTICLE = PARTICLES.register("graveyard_hand_particle", () -> new SimpleParticleType(true) {});
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> GRAVEYARD_LEFT_HAND_PARTICLE = PARTICLES.register("graveyard_left_hand_particle", () -> new SimpleParticleType(true) {});
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> GRAVEYARD_SOUL_BEAM_PARTICLE = PARTICLES.register("graveyard_soul_beam_particle", () -> new SimpleParticleType(true) {});


}
