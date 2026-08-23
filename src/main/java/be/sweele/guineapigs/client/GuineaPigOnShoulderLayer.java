package be.sweele.guineapigs.client;

import be.sweele.guineapigs.GuineaPigsMod;
import be.sweele.guineapigs.variant.GuineaPigVariant;
import be.sweele.guineapigs.variant.GuineaPigVariants;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;

/**
 * Draws a carried guinea pig on the player's shoulder.
 *
 * <p>The animal itself is an item while carried — Minecraft will not let
 * anything ride a player. This is the same trick vanilla uses for a parrot on
 * your shoulder: the shoulder slot itself is parrot-typed and unusable here, but
 * a render layer on the player is not.
 *
 * <p>The coat comes from a synced component on the held stack, because the
 * render state keeps the raw {@link ItemStack} for both hands.
 */
public class GuineaPigOnShoulderLayer
        extends RenderLayer<AvatarRenderState, PlayerModel> {

    private final GuineaPigModel model;

    public GuineaPigOnShoulderLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent,
                                    EntityModelSet models) {
        super(parent);
        this.model = new GuineaPigModel(models.bakeLayer(GuineaPigsClient.ADULT_LAYER));
    }

    @Override
    public void submit(PoseStack poses, SubmitNodeCollector collector, int light,
                       AvatarRenderState state, float yRot, float xRot) {
        boolean rightHand = state.rightHandItemStack.is(GuineaPigsMod.GUINEA_PIG_IN_HAND);
        boolean leftHand = state.leftHandItemStack.is(GuineaPigsMod.GUINEA_PIG_IN_HAND);
        if (!rightHand && !leftHand) {
            return;
        }
        ItemStack stack = rightHand ? state.rightHandItemStack : state.leftHandItemStack;
        Identifier texture = coatTexture(stack);
        if (texture == null) {
            return;
        }

        // Mirror of vanilla's parrot placement, lowered for a shorter animal.
        poses.pushPose();
        poses.translate(rightHand ? -0.35F : 0.35F, -1.4F, -0.1F);

        GuineaPigRenderState pig = new GuineaPigRenderState();
        pig.texture = texture;
        pig.isSitting = true;
        pig.ageInTicks = state.ageInTicks;
        pig.walkAnimationPos = 0.0F;
        pig.walkAnimationSpeed = 0.0F;
        pig.yRot = 0.0F;
        pig.xRot = 0.0F;
        this.model.setupAnim(pig);

        collector.submitModel(this.model, pig, poses, texture, light,
                OverlayTexture.NO_OVERLAY, -1, null);
        poses.popPose();
    }

    /** Resolves the stack's coat id to its texture, falling back to any coat. */
    private static Identifier coatTexture(ItemStack stack) {
        Minecraft client = Minecraft.getInstance();
        if (client.level == null) {
            return null;
        }
        RegistryAccess access = client.level.registryAccess();
        Identifier coat = stack.get(GuineaPigsMod.COAT);
        Holder<GuineaPigVariant> variant = null;
        if (coat != null) {
            variant = access.lookupOrThrow(GuineaPigVariants.REGISTRY_KEY)
                    .get(ResourceKey.create(GuineaPigVariants.REGISTRY_KEY, coat))
                    .map(h -> (Holder<GuineaPigVariant>) h)
                    .orElse(null);
        }
        if (variant == null) {
            variant = GuineaPigVariants.any(access);
        }
        return variant == null ? null : variant.value().assetInfo(false).texturePath();
    }
}
