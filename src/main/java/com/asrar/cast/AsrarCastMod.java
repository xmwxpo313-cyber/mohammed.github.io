package com.asrar.cast;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AsrarCastMod implements ModInitializer {
    public static final String MOD_ID = "asrar_cast";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final EntityType<AsrarActor> ADAM = register("adam");
    public static final EntityType<AsrarActor> SAIF = register("saif");
    public static final EntityType<AsrarActor> LAYAN = register("layan");
    public static final EntityType<AsrarActor> RAED = register("raed");
    public static final EntityType<AsrarActor> UNKNOWN = register("unknown");

    private static EntityType<AsrarActor> register(String name) {
        Identifier id = Identifier.of(MOD_ID, name);
        RegistryKey<EntityType<?>> key = RegistryKey.of(RegistryKeys.ENTITY_TYPE, id);
        EntityType<AsrarActor> type = EntityType.Builder.create(AsrarActor::new, SpawnGroup.CREATURE)
                .dimensions(0.6f, 1.8f).maxTrackingRange(10).trackingTickInterval(2).build(key);
        return Registry.register(Registries.ENTITY_TYPE, key, type);
    }
    @Override
    public void onInitialize() {
        AiConfig.load();
        var attributes = AsrarActor.createAttributes();
        FabricDefaultAttributeRegistry.register(ADAM, attributes);
        FabricDefaultAttributeRegistry.register(SAIF, attributes);
        FabricDefaultAttributeRegistry.register(LAYAN, attributes);
        FabricDefaultAttributeRegistry.register(RAED, attributes);
        FabricDefaultAttributeRegistry.register(UNKNOWN, attributes);
        CastCommands.register();
        LOGGER.info("Asrar Al-Madina Cast loaded. {}", AiConfig.get().status());
    }
}
