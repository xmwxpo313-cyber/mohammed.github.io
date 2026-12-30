package com.asrar.cast.client;

import com.asrar.cast.AsrarCastMod;
import com.asrar.cast.AsrarActor;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.util.Identifier;

public final class AsrarActorRenderer extends MobEntityRenderer<AsrarActor, BipedEntityRenderState, BipedEntityModel<BipedEntityRenderState>> {
    private final Identifier texture;

    public AsrarActorRenderer(EntityRendererFactory.Context context, String character) {
        super(context, new BipedEntityModel<>(context.getPart(EntityModelLayers.PLAYER)), 0.32f);
        this.texture = Identifier.of(AsrarCastMod.MOD_ID, "textures/entity/" + character + ".png");
    }

    @Override
    public BipedEntityRenderState createRenderState() {
        return new BipedEntityRenderState();
    }

    @Override
    public Identifier getTexture(BipedEntityRenderState state) {
        return texture;
    }
}
