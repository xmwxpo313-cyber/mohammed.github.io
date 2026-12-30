package com.asrar.cast.client;

import com.asrar.cast.AsrarCastMod;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public final class AsrarCastClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(AsrarCastMod.ADAM, ctx -> new AsrarActorRenderer(ctx, "adam"));
        EntityRendererRegistry.register(AsrarCastMod.SAIF, ctx -> new AsrarActorRenderer(ctx, "saif"));
        EntityRendererRegistry.register(AsrarCastMod.LAYAN, ctx -> new AsrarActorRenderer(ctx, "layan"));
        EntityRendererRegistry.register(AsrarCastMod.RAED, ctx -> new AsrarActorRenderer(ctx, "raed"));
        EntityRendererRegistry.register(AsrarCastMod.UNKNOWN, ctx -> new AsrarActorRenderer(ctx, "unknown"));
    }
}
