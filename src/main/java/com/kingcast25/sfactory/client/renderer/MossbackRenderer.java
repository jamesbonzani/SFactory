package com.kingcast25.sfactory.client.renderer;

import com.kingcast25.sfactory.SFactory;
import com.kingcast25.sfactory.entity.Mossback;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/** The texture is drawn by {@code mossback()} in generate_item_textures.py, which has to know the same boxes. */
public class MossbackRenderer extends MobRenderer<Mossback, LivingEntityRenderState, MossbackRenderer.Model> {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath(SFactory.MODID, "mossback"), "main");
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(SFactory.MODID, "textures/entity/mossback.png");

    public MossbackRenderer(EntityRendererProvider.Context context) { super(context, new Model(context.bakeLayer(LAYER)), 0.7f); }

    @Override
    public LivingEntityRenderState createRenderState() { return new LivingEntityRenderState(); }

    @Override
    public Identifier getTextureLocation(LivingEntityRenderState state) { return TEXTURE; }

    /** Young ones look the same, only smaller. */
    @Override
    protected void scale(LivingEntityRenderState state, PoseStack pose) { pose.scale(state.ageScale, state.ageScale, state.ageScale); }

    public static class Model extends EntityModel<LivingEntityRenderState> {

        private final ModelPart head, tail, leftFeeler, rightFeeler;
        /** Front to back, left before right. */
        private final ModelPart[] legs = new ModelPart[6];

        Model(ModelPart root) {
            super(root);
            head = root.getChild("head");
            tail = root.getChild("tail");
            leftFeeler = head.getChild("left_feeler");
            rightFeeler = head.getChild("right_feeler");
            for (int i = 0; i < 6; i++) legs[i] = root.getChild("leg" + i);
        }

        public static LayerDefinition create() {
            MeshDefinition mesh = new MeshDefinition();
            PartDefinition root = mesh.getRoot();
            root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-8, 5, -10, 16, 10, 20).texOffs(72, 0).addBox(-6, 0, -7, 12, 5, 14), PartPose.ZERO);
            PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 30).addBox(-4.5f, -4, -8, 9, 8, 8).texOffs(34, 30).addBox(-3.5f, 0, -11, 7, 4, 3), PartPose.offset(0, 9, -10));
            CubeListBuilder feeler = CubeListBuilder.create().texOffs(94, 30).addBox(-0.5f, -5, -0.5f, 1, 5, 1).texOffs(98, 30).addBox(-1, -7, -1, 2, 2, 2);
            head.addOrReplaceChild("left_feeler", feeler, PartPose.offset(3, -4, -5));
            head.addOrReplaceChild("right_feeler", feeler, PartPose.offset(-3, -4, -5));
            for (int i = 0; i < 6; i++) root.addOrReplaceChild("leg" + i, CubeListBuilder.create().texOffs(54, 30).addBox(-2, 0, -2, 4, 9, 4), PartPose.offset(i % 2 == 0 ? 5.5f : -5.5f, 15, -7 + 7 * (i / 2)));
            root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(70, 30).addBox(-1.5f, -1.5f, 0, 3, 3, 9), PartPose.offsetAndRotation(0, 8, 10, -0.4f, 0, 0));
            return LayerDefinition.create(mesh, 128, 64);
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            head.xRot = state.xRot * Mth.DEG_TO_RAD;
            head.yRot = state.yRot * Mth.DEG_TO_RAD;
            // three legs at a time, as insects walk
            for (int i = 0; i < 6; i++) legs[i].xRot = Mth.cos(state.walkAnimationPos * 0.8f + (i % 2 == i / 2 % 2 ? 0 : Mth.PI)) * state.walkAnimationSpeed;
            tail.yRot = Mth.cos(state.ageInTicks * 0.08f) * 0.3f;
            leftFeeler.zRot = 0.3f + Mth.cos(state.ageInTicks * 0.1f) * 0.12f;
            rightFeeler.zRot = -0.3f + Mth.sin(state.ageInTicks * 0.09f) * 0.12f;
        }
    }
}
