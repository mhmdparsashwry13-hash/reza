package com.lostfilm;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;

public class ActorRenderer extends LivingEntityRenderer<ActorEntity, PlayerModel<ActorEntity>> {
    private static final ResourceLocation STEVE = new ResourceLocation("textures/entity/steve.png");
    private static final ResourceLocation ALEX = new ResourceLocation("textures/entity/alex.png");
    private final PlayerModel<ActorEntity> wide;
    private final PlayerModel<ActorEntity> slim;

    public ActorRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new PlayerModel<>(ctx.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
        this.wide = this.model;
        this.slim = new PlayerModel<>(ctx.bakeLayer(ModelLayers.PLAYER_SLIM), true);
    }

    @Override
    public void render(ActorEntity e, float yaw, float pt, PoseStack ps, MultiBufferSource buf, int light) {
        this.model = e.getRole() == 1 ? slim : wide;
        super.render(e, yaw, pt, ps, buf, light);
    }

    @Override
    public ResourceLocation getTextureLocation(ActorEntity e) {
        return e.getRole() == 1 ? ALEX : STEVE;
    }

    /** Always show the name above the head (even when the GUI is hidden for filming). */
    @Override
    protected boolean shouldShowName(ActorEntity e) {
        return e.hasCustomName();
    }
}
