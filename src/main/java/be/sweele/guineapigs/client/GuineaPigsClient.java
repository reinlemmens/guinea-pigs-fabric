package be.sweele.guineapigs.client;

import be.sweele.guineapigs.GuineaPigsMod;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;

public class GuineaPigsClient implements ClientModInitializer {
    public static final ModelLayerLocation ADULT_LAYER =
            new ModelLayerLocation(GuineaPigsMod.id("guinea_pig"), "main");
    public static final ModelLayerLocation BABY_LAYER =
            new ModelLayerLocation(GuineaPigsMod.id("guinea_pig"), "baby");

    @Override
    public void onInitializeClient() {
        ModelLayerRegistry.registerModelLayer(ADULT_LAYER, GuineaPigModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(BABY_LAYER, GuineaPigModel::createBodyLayer);
        EntityRendererRegistry.register(GuineaPigsMod.GUINEA_PIG,
                context -> new GuineaPigRenderer(context, ADULT_LAYER, BABY_LAYER));

        // Show a carried guinea pig on the player's shoulder, the way vanilla
        // shows a parrot. The vanilla shoulder slot only holds a parrot variant,
        // but nothing stops us adding our own layer.
        LivingEntityRenderLayerRegistrationCallback.EVENT.register(
                (entityType, renderer, helper, context) -> {
                    if (renderer instanceof net.minecraft.client.renderer.entity.player.AvatarRenderer) {
                        helper.register(new GuineaPigOnShoulderLayer(
                                (net.minecraft.client.renderer.entity.RenderLayerParent<
                                        net.minecraft.client.renderer.entity.state.AvatarRenderState,
                                        net.minecraft.client.model.player.PlayerModel>) renderer,
                                context.getModelSet()));
                    }
                });
    }
}
