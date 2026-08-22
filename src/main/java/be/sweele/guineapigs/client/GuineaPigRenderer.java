package be.sweele.guineapigs.client;

import be.sweele.guineapigs.entity.GuineaPig;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.AgeableMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.resources.Identifier;

public class GuineaPigRenderer
        extends AgeableMobRenderer<GuineaPig, GuineaPigRenderState, GuineaPigModel> {

    private static final float BABY_SCALE = 0.6F;

    public GuineaPigRenderer(EntityRendererProvider.Context context,
                             ModelLayerLocation adultLayer,
                             ModelLayerLocation babyLayer) {
        super(context,
                new GuineaPigModel(context.bakeLayer(adultLayer)),
                new GuineaPigModel(context.bakeLayer(babyLayer)),
                0.2F);
    }

    @Override
    public GuineaPigRenderState createRenderState() {
        return new GuineaPigRenderState();
    }

    @Override
    public void extractRenderState(GuineaPig entity, GuineaPigRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        // Resolve the variant here so nothing touches the entity during drawing.
        state.texture = entity.getVariant().value().assetInfo(entity.isBaby()).texturePath();
        state.isSitting = entity.isInSittingPose();
    }

    @Override
    public Identifier getTextureLocation(GuineaPigRenderState state) {
        return state.texture;
    }

    /**
     * Babies render at 60%. AgeableMobRenderer only swaps models, and ours is
     * the same geometry for both ages, so the size difference happens here.
     */
    @Override
    protected void scale(GuineaPigRenderState state, PoseStack poses) {
        if (state.isBaby) {
            poses.scale(BABY_SCALE, BABY_SCALE, BABY_SCALE);
        }
        super.scale(state, poses);
    }
}
