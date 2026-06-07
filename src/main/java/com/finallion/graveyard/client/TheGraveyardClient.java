package com.finallion.graveyard.client;


import com.finallion.graveyard.TheGraveyard;
import com.finallion.graveyard.blockentities.render.BrazierBlockEntityRenderer;
import com.finallion.graveyard.blockentities.render.GravestoneBlockEntityRenderer;
import com.finallion.graveyard.blockentities.render.OssuaryBlockEntityRenderer;
import com.finallion.graveyard.blockentities.render.SarcophagusBlockEntityRenderer;
import com.finallion.graveyard.client.gui.OssuaryScreen;
import com.finallion.graveyard.client.gui.OssuaryScreenHandler;
import com.finallion.graveyard.entities.models.CorruptedIllagerModel;
import com.finallion.graveyard.entities.renders.*;
import com.finallion.graveyard.init.*;
import com.finallion.graveyard.particles.GraveyardFogParticle;
import com.finallion.graveyard.particles.GraveyardHandParticle;
import com.finallion.graveyard.particles.GraveyardSoulParticle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SonicBoomParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.function.Function;


public class TheGraveyardClient {
    public static final ModelLayerLocation CORRUPTED_ILLAGER_MODEL_LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath(TheGraveyard.MOD_ID, "corrupted_illager"), "main");

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(TheGraveyardClient::clientInit);
        modEventBus.addListener(TheGraveyardClient::initParticles);
        modEventBus.addListener(TheGraveyardClient::onBlockColorsInit);
        modEventBus.addListener(TheGraveyardClient::registerEntityRenderers);
        modEventBus.addListener(TheGraveyardClient::registerLayerDefinition);
        modEventBus.addListener(TheGraveyardClient::initScreens);
    }


    @SubscribeEvent
    public static void initScreens(final RegisterMenuScreensEvent event) {
        registerOssuaryScreen(event);
    }

    @SubscribeEvent
    public static void registerLayerDefinition(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(CORRUPTED_ILLAGER_MODEL_LAYER, CorruptedIllagerModel::createBodyModel);
    }

    @SubscribeEvent
    public static void clientInit(FMLClientSetupEvent event) {
    }

    @SubscribeEvent
    public static void initParticles(RegisterParticleProvidersEvent event){
        registerSpriteParticle(event, TGParticles.GRAVEYARD_FOG_PARTICLE.get(), GraveyardFogParticle.FogFactory::new);
        registerSpriteParticle(event, TGParticles.GRAVEYARD_SOUL_PARTICLE.get(), GraveyardSoulParticle.Provider::new);
        registerSpriteParticle(event, TGParticles.GRAVEYARD_HAND_PARTICLE.get(), GraveyardHandParticle.Provider::new);
        registerSpriteParticle(event, TGParticles.GRAVEYARD_LEFT_HAND_PARTICLE.get(), GraveyardHandParticle.Provider::new);
        registerSpriteParticle(event, TGParticles.GRAVEYARD_SOUL_BEAM_PARTICLE.get(), SonicBoomParticle.Provider::new);
    }

    private static void registerOssuaryScreen(RegisterMenuScreensEvent event) {
        try {
            Class<?> screenConstructorClass = Class.forName("net.minecraft.client.gui.screens.MenuScreens$ScreenConstructor");
            Object screenConstructor = Proxy.newProxyInstance(TheGraveyardClient.class.getClassLoader(), new Class<?>[]{screenConstructorClass}, (proxy, method, args) -> {
                if ("create".equals(method.getName())) {
                    return new OssuaryScreen((OssuaryScreenHandler) args[0], (Inventory) args[1], (Component) args[2]);
                }

                if ("fromPacket".equals(method.getName())) {
                    Component title = (Component) args[0];
                    MenuType<?> menuType = (MenuType<?>) args[1];
                    Minecraft minecraft = (Minecraft) args[2];
                    int containerId = (Integer) args[3];
                    if (minecraft.player != null) {
                        Inventory inventory = minecraft.player.getInventory();
                        minecraft.setScreen(new OssuaryScreen((OssuaryScreenHandler) menuType.create(containerId, inventory), inventory, title));
                    }
                    return null;
                }

                return handleProxyObjectMethod(proxy, method, args, "OssuaryScreenConstructor");
            });
            Method register = RegisterMenuScreensEvent.class.getMethod("register", MenuType.class, screenConstructorClass);
            register.invoke(event, TGScreens.OSSUARY_SCREEN_HANDLER.get(), screenConstructor);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Failed to register Graveyard menu screens", exception);
        }
    }

    private static <T extends ParticleOptions> void registerSpriteParticle(RegisterParticleProvidersEvent event, ParticleType<T> particleType, Function<SpriteSet, ParticleProvider<T>> providerFactory) {
        try {
            Class<?> registrationClass = Class.forName("net.minecraft.client.particle.ParticleResources$SpriteParticleRegistration");
            Object registration = Proxy.newProxyInstance(TheGraveyardClient.class.getClassLoader(), new Class<?>[]{registrationClass}, (proxy, method, args) -> {
                if ("create".equals(method.getName())) {
                    return providerFactory.apply((SpriteSet) args[0]);
                }

                return handleProxyObjectMethod(proxy, method, args, "GraveyardSpriteParticleRegistration");
            });
            Method register = RegisterParticleProvidersEvent.class.getMethod("registerSpriteSet", ParticleType.class, registrationClass);
            register.invoke(event, particleType, registration);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Failed to register Graveyard particles", exception);
        }
    }

    private static Object handleProxyObjectMethod(Object proxy, Method method, Object[] args, String name) {
        return switch (method.getName()) {
            case "toString" -> name;
            case "hashCode" -> System.identityHashCode(proxy);
            case "equals" -> proxy == args[0];
            default -> null;
        };
    }

    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(TGEntities.SKELETON_CREEPER.get(), SkeletonCreeperRender::new);
        event.registerEntityRenderer(TGEntities.ACOLYTE.get(), AcolyteRender::new);
        event.registerEntityRenderer(TGEntities.GHOUL.get(), GhoulRenderer::new);
        event.registerEntityRenderer(TGEntities.REAPER.get(), ReaperRenderer::new);
        event.registerEntityRenderer(TGEntities.REVENANT.get(), RevenantRenderer::new);
        event.registerEntityRenderer(TGEntities.NIGHTMARE.get(), NightmareRenderer::new);
        event.registerEntityRenderer(TGEntities.CORRUPTED_PILLAGER.get(), CorruptedPillagerRenderer::new);
        event.registerEntityRenderer(TGEntities.CORRUPTED_VINDICATOR.get(), CorruptedVindicatorRenderer::new);
        event.registerEntityRenderer(TGEntities.WRAITH.get(), WraithRenderer::new);
        event.registerEntityRenderer(TGEntities.LICH.get(), LichRenderer::new);
        event.registerEntityRenderer(TGEntities.FALLING_CORPSE.get(), FallingCorpseRenderer::new);
        event.registerEntityRenderer(TGEntities.SKULL.get(), SkullEntityRenderer::new);
        event.registerEntityRenderer(TGEntities.GHOULING.get(), GhoulingRenderer::new);
        event.registerEntityRenderer(TGEntities.NAMELESS_HANGED.get(), NamelessHangedRenderer::new);


        event.registerBlockEntityRenderer(TGTileEntities.GRAVESTONE_BLOCK_ENTITY.get(), GravestoneBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(TGTileEntities.SARCOPHAGUS_BLOCK_ENTITY.get(), SarcophagusBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(TGTileEntities.BRAZIER_BLOCK_ENTITY.get(), BrazierBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(TGTileEntities.OSSUARY_BLOCK_ENTITY.get(), OssuaryBlockEntityRenderer::new);
    }

    @SubscribeEvent
    public static void onBlockColorsInit(RegisterColorHandlersEvent.BlockTintSources event) {
        event.register(List.of(BlockTintSources.grassBlock()), TGBlocks.TG_GRASS_BLOCK.get());
    }

}
