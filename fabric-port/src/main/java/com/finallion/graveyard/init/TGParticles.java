package com.finallion.graveyard.init;

import com.finallion.graveyard.TheGraveyard;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

import java.util.LinkedHashMap;
import java.util.Map;

public final class TGParticles {
    private static final Map<String, SimpleParticleType> PARTICLES = new LinkedHashMap<>();

    public static final RegistryRef<SimpleParticleType> GRAVEYARD_FOG_PARTICLE = particle("graveyard_fog_particle");
    public static final RegistryRef<SimpleParticleType> GRAVEYARD_SOUL_PARTICLE = particle("graveyard_soul_particle");
    public static final RegistryRef<SimpleParticleType> GRAVEYARD_HAND_PARTICLE = particle("graveyard_hand_particle");
    public static final RegistryRef<SimpleParticleType> GRAVEYARD_LEFT_HAND_PARTICLE = particle("graveyard_left_hand_particle");
    public static final RegistryRef<SimpleParticleType> GRAVEYARD_SOUL_BEAM_PARTICLE = particle("graveyard_soul_beam_particle");

    public static void register() {
        if (!PARTICLES.isEmpty()) {
            return;
        }

        register("graveyard_fog_particle");
        register("graveyard_soul_particle");
        register("graveyard_hand_particle");
        register("graveyard_left_hand_particle");
        register("graveyard_soul_beam_particle");
    }

    private static void register(String id) {
        ResourceLocation resourceLocation = ResourceLocation.fromNamespaceAndPath(TheGraveyard.MOD_ID, id);
        SimpleParticleType particle = Registry.register(BuiltInRegistries.PARTICLE_TYPE, resourceLocation, new SimpleParticleType(true) {});
        PARTICLES.put(id, particle);
    }

    private static RegistryRef<SimpleParticleType> particle(String id) {
        return new RegistryRef<>(() -> {
            register();
            return PARTICLES.get(id);
        });
    }

    private TGParticles() {
    }
}
