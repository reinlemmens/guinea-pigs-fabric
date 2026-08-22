package be.sweele.guineapigs.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Guinea pig geometry: body, head, two ears, four stubby legs, no tail.
 *
 * <p>The UV offsets here MUST match tools/generate_textures.py's LAYOUT. If you
 * move a box, move the corresponding region there too — a mismatch shows up as
 * scrambled colours rather than an error.
 */
public class GuineaPigModel extends EntityModel<GuineaPigRenderState> {
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart legFrontLeft;
    private final ModelPart legFrontRight;
    private final ModelPart legBackLeft;
    private final ModelPart legBackRight;

    public GuineaPigModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.legFrontLeft = root.getChild("leg_fl");
        this.legFrontRight = root.getChild("leg_fr");
        this.legBackLeft = root.getChild("leg_bl");
        this.legBackRight = root.getChild("leg_br");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // body 6w x 5h x 10d at UV (0,0)
        root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -5.0F, -5.0F, 6.0F, 5.0F, 10.0F),
                PartPose.offset(0.0F, 21.0F, 0.0F));

        // head 5w x 5h x 5d at UV (32,0), sitting at the front of the body
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(32, 0).addBox(-2.5F, -3.5F, -5.0F, 5.0F, 5.0F, 5.0F),
                PartPose.offset(0.0F, 19.5F, -5.0F));

        // ears 1w x 2h x 2d at UV (52,0) and (52,5), on the sides of the head
        head.addOrReplaceChild("ear_l",
                CubeListBuilder.create().texOffs(52, 0).addBox(2.5F, -3.2F, -2.5F, 1.0F, 2.0F, 2.0F),
                PartPose.ZERO);
        head.addOrReplaceChild("ear_r",
                CubeListBuilder.create().texOffs(52, 5).addBox(-3.5F, -3.2F, -2.5F, 1.0F, 2.0F, 2.0F),
                PartPose.ZERO);

        // legs 2w x 3h x 2d at UV (0,16) (10,16) (20,16) (30,16)
        root.addOrReplaceChild("leg_fl",
                CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offset(2.0F, 21.0F, -3.0F));
        root.addOrReplaceChild("leg_fr",
                CubeListBuilder.create().texOffs(10, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offset(-2.0F, 21.0F, -3.0F));
        root.addOrReplaceChild("leg_bl",
                CubeListBuilder.create().texOffs(20, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offset(2.0F, 21.0F, 3.0F));
        root.addOrReplaceChild("leg_br",
                CubeListBuilder.create().texOffs(30, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offset(-2.0F, 21.0F, 3.0F));

        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(GuineaPigRenderState state) {
        super.setupAnim(state);

        this.head.xRot = state.xRot * ((float) Math.PI / 180F);
        this.head.yRot = state.yRot * ((float) Math.PI / 180F);

        if (state.isSitting) {
            // Squat: body drops, legs tuck out of sight under it.
            this.body.y = 22.5F;
            this.head.y = 21.0F;
            this.legFrontLeft.y = 23.0F;
            this.legFrontRight.y = 23.0F;
            this.legBackLeft.y = 23.0F;
            this.legBackRight.y = 23.0F;
            return;
        }

        this.body.y = 21.0F;
        this.head.y = 19.5F;

        float swing = state.walkAnimationPos;
        float speed = state.walkAnimationSpeed;
        this.legFrontLeft.y = 21.0F;
        this.legFrontRight.y = 21.0F;
        this.legBackLeft.y = 21.0F;
        this.legBackRight.y = 21.0F;
        this.legFrontLeft.xRot = Mth.cos(swing * 0.9F) * 1.0F * speed;
        this.legFrontRight.xRot = Mth.cos(swing * 0.9F + (float) Math.PI) * 1.0F * speed;
        this.legBackLeft.xRot = this.legFrontRight.xRot;
        this.legBackRight.xRot = this.legFrontLeft.xRot;
    }
}
