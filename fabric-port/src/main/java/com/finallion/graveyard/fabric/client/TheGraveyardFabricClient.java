package com.finallion.graveyard.fabric.client;

import com.finallion.graveyard.client.TheGraveyardClient;
import com.finallion.graveyard.entities.renders.AcolyteRender;
import com.finallion.graveyard.entities.renders.CorruptedPillagerRenderer;
import com.finallion.graveyard.entities.renders.CorruptedVindicatorRenderer;
import com.finallion.graveyard.entities.renders.FallingCorpseRenderer;
import com.finallion.graveyard.entities.renders.GhoulingRenderer;
import com.finallion.graveyard.entities.renders.GhoulRenderer;
import com.finallion.graveyard.entities.renders.LichRenderer;
import com.finallion.graveyard.entities.renders.NamelessHangedRenderer;
import com.finallion.graveyard.entities.renders.NightmareRenderer;
import com.finallion.graveyard.entities.renders.ReaperRenderer;
import com.finallion.graveyard.entities.renders.RevenantRenderer;
import com.finallion.graveyard.entities.renders.SkeletonCreeperRender;
import com.finallion.graveyard.entities.renders.SkullEntityRenderer;
import com.finallion.graveyard.entities.renders.WraithRenderer;
import com.finallion.graveyard.entities.models.CorruptedIllagerModel;
import com.finallion.graveyard.client.gui.OssuaryScreen;
import com.finallion.graveyard.client.gui.OssuaryScreenHandler;
import com.finallion.graveyard.fabric.TheGraveyardFabric;
import com.finallion.graveyard.fabric.registry.TGFabricBlockEntities;
import com.finallion.graveyard.fabric.registry.TGFabricBlocks;
import com.finallion.graveyard.fabric.registry.TGFabricEntities;
import com.finallion.graveyard.fabric.renderer.BrazierFabricBlockEntityRenderer;
import com.finallion.graveyard.fabric.renderer.OssuaryFabricBlockEntityRenderer;
import com.finallion.graveyard.fabric.renderer.SarcophagusFabricBlockEntityRenderer;
import com.finallion.graveyard.init.TGScreens;
import com.finallion.graveyard.init.TGParticles;
import com.finallion.graveyard.particles.GraveyardFogParticle;
import com.finallion.graveyard.particles.GraveyardHandParticle;
import com.finallion.graveyard.particles.GraveyardSoulParticle;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.minecraft.client.particle.SonicBoomParticle;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Map;

public final class TheGraveyardFabricClient implements ClientModInitializer {
    public static final List<String> ENTITY_RENDERER_IDS = List.of(
            "skeleton_creeper",
            "acolyte",
            "ghoul",
            "reaper",
            "revenant",
            "nightmare",
            "corrupted_pillager",
            "corrupted_vindicator",
            "wraith",
            "lich",
            "falling_corpse",
            "skull",
            "ghouling",
            "nameless_hanged"
    );

    public static final List<String> BLOCK_ENTITY_RENDERER_IDS = List.of(
            "sarcophagus_block_entity",
            "brazier_block_entity"
    );

    public static final List<String> PARTICLE_IDS = List.of(
            "graveyard_fog_particle",
            "graveyard_soul_particle",
            "graveyard_hand_particle",
            "graveyard_left_hand_particle",
            "graveyard_soul_beam_particle"
    );

    @Override
    public void onInitializeClient() {
        TheGraveyardFabric.LOGGER.info("The Graveyard Fabric client initializer running");
        registerModelLayers();
        registerScreens();
        registerBlockRenderLayers();
        registerEntityRenderers();
        registerBlockEntityRenderers();
        registerParticles();
    }

    private static void registerModelLayers() {
        EntityModelLayerRegistry.registerModelLayer(TheGraveyardClient.CORRUPTED_ILLAGER_MODEL_LAYER, CorruptedIllagerModel::createBodyModel);
    }

    private static void registerScreens() {
        try {
            Class<?> constructorType = findScreenConstructorType();
            Object constructor = Proxy.newProxyInstance(
                    constructorType.getClassLoader(),
                    new Class<?>[]{constructorType},
                    (proxy, method, args) -> {
                        if ("create".equals(method.getName())) {
                            return new OssuaryScreen((OssuaryScreenHandler) args[0], (Inventory) args[1], (Component) args[2]);
                        }
                        if ("toString".equals(method.getName())) {
                            return "GraveyardOssuaryScreenConstructor";
                        }
                        if ("hashCode".equals(method.getName())) {
                            return System.identityHashCode(proxy);
                        }
                        if ("equals".equals(method.getName())) {
                            return proxy == args[0];
                        }
                        return null;
                    }
            );
            Field screensField = findScreensField();
            screensField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<MenuType<?>, Object> screens = (Map<MenuType<?>, Object>) screensField.get(null);
            screens.put(TGScreens.OSSUARY_SCREEN_HANDLER.get(), constructor);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to register the Graveyard ossuary screen.", e);
        }
    }

    private static Class<?> findScreenConstructorType() throws ClassNotFoundException {
        for (Class<?> nestedClass : MenuScreens.class.getDeclaredClasses()) {
            for (Method method : nestedClass.getDeclaredMethods()) {
                if ("create".equals(method.getName()) && method.getParameterCount() == 3) {
                    return nestedClass;
                }
            }
        }

        throw new ClassNotFoundException("MenuScreens ScreenConstructor");
    }

    private static Field findScreensField() throws NoSuchFieldException {
        for (Field field : MenuScreens.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(field.getType())) {
                return field;
            }
        }

        throw new NoSuchFieldException("MenuScreens screens map");
    }

    private static void registerBlockRenderLayers() {
        BlockRenderLayerMap.INSTANCE.putBlocks(
                RenderType.cutout(),
                TGFabricBlocks.get("dark_iron_bars"),
                TGFabricBlocks.get("dark_iron_door"),
                TGFabricBlocks.get("dark_iron_trapdoor")
        );
    }

    private static void registerEntityRenderers() {
        EntityRendererRegistry.register(TGFabricEntities.SKELETON_CREEPER, SkeletonCreeperRender::new);
        EntityRendererRegistry.register(TGFabricEntities.ACOLYTE, AcolyteRender::new);
        EntityRendererRegistry.register(TGFabricEntities.GHOUL, GhoulRenderer::new);
        EntityRendererRegistry.register(TGFabricEntities.REAPER, ReaperRenderer::new);
        EntityRendererRegistry.register(TGFabricEntities.REVENANT, RevenantRenderer::new);
        EntityRendererRegistry.register(TGFabricEntities.NIGHTMARE, NightmareRenderer::new);
        EntityRendererRegistry.register(TGFabricEntities.CORRUPTED_PILLAGER, CorruptedPillagerRenderer::new);
        EntityRendererRegistry.register(TGFabricEntities.CORRUPTED_VINDICATOR, CorruptedVindicatorRenderer::new);
        EntityRendererRegistry.register(TGFabricEntities.WRAITH, WraithRenderer::new);
        EntityRendererRegistry.register(TGFabricEntities.LICH, LichRenderer::new);
        EntityRendererRegistry.register(TGFabricEntities.FALLING_CORPSE, FallingCorpseRenderer::new);
        EntityRendererRegistry.register(TGFabricEntities.SKULL, SkullEntityRenderer::new);
        EntityRendererRegistry.register(TGFabricEntities.GHOULING, GhoulingRenderer::new);
        EntityRendererRegistry.register(TGFabricEntities.NAMELESS_HANGED, NamelessHangedRenderer::new);
    }

    private static void registerBlockEntityRenderers() {
        TheGraveyardFabric.LOGGER.info("Registering Graveyard Fabric block entity renderers.");
        TheGraveyardFabric.LOGGER.info("Registering coffin renderer");
        BlockEntityRendererRegistry.register(TGFabricBlockEntities.SARCOPHAGUS_BLOCK_ENTITY, SarcophagusFabricBlockEntityRenderer::new);
        BlockEntityRendererRegistry.register(TGFabricBlockEntities.BRAZIER_BLOCK_ENTITY, BrazierFabricBlockEntityRenderer::new);
        BlockEntityRendererRegistry.register(TGFabricBlockEntities.OSSUARY_BLOCK_ENTITY, OssuaryFabricBlockEntityRenderer::new);
    }

    private static void registerParticles() {
        ParticleFactoryRegistry registry = ParticleFactoryRegistry.getInstance();
        registry.register(TGParticles.GRAVEYARD_FOG_PARTICLE.get(), GraveyardFogParticle.FogFactory::new);
        registry.register(TGParticles.GRAVEYARD_SOUL_PARTICLE.get(), GraveyardSoulParticle.Provider::new);
        registry.register(TGParticles.GRAVEYARD_HAND_PARTICLE.get(), GraveyardHandParticle.Provider::new);
        registry.register(TGParticles.GRAVEYARD_LEFT_HAND_PARTICLE.get(), GraveyardHandParticle.Provider::new);
        registry.register(TGParticles.GRAVEYARD_SOUL_BEAM_PARTICLE.get(), SonicBoomParticle.Provider::new);
    }
}
