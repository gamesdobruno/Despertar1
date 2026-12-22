package despertar.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;

import despertar.Chefe;

public class VilaoModel extends EntityModel<LivingEntityRenderState> {
	private final ModelPart head, rightArm, leftArm, rightLeg, leftLeg, rightWing, leftWing;

	public VilaoModel(ModelPart root) {
		super(root);
		head = root.getChild("head");
		rightArm = root.getChild("right_arm");
		leftArm = root.getChild("left_arm");
		rightLeg = root.getChild("right_leg");
		leftLeg = root.getChild("left_leg");
		rightWing = root.getChild("right_wing");
		leftWing = root.getChild("left_wing");
	}

	public static LayerDefinition criar(Chefe c) {
		MeshDefinition malha = new MeshDefinition();
		PartDefinition root = malha.getRoot();
		PartDefinition head = root.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(0, 0).addBox(-4, -8, -4, 8, 8, 8), PartPose.offset(0, 0, 0));
		root.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(16, 16).addBox(-4, 0, -2, 8, 12, 4), PartPose.offset(0, 0, 0));
		PartDefinition braco = root.addOrReplaceChild("right_arm",
				CubeListBuilder.create().texOffs(40, 16).addBox(-3, -2, -2, 4, 12, 4), PartPose.offset(-5, 2, 0));
		root.addOrReplaceChild("left_arm",
				CubeListBuilder.create().texOffs(40, 16).addBox(-1, -2, -2, 4, 12, 4), PartPose.offset(5, 2, 0));
		root.addOrReplaceChild("right_leg",
				CubeListBuilder.create().texOffs(0, 16).addBox(-2, 0, -2, 4, 12, 4), PartPose.offset(-2, 12, 0));
		root.addOrReplaceChild("left_leg",
				CubeListBuilder.create().texOffs(0, 16).addBox(-2, 0, -2, 4, 12, 4), PartPose.offset(2, 12, 0));

		// arma na mão direita: adaga curta ou espada longa
		int lamina = c == Chefe.GOBLIN ? 7 : 14;
		braco.addOrReplaceChild("arma",
				CubeListBuilder.create().texOffs(0, 32).addBox(-1.5F, 8, -lamina - 1, 1, 2, lamina), PartPose.offset(0, 0, 0));

		if (c == Chefe.GOBLIN) {
			head.addOrReplaceChild("orelha_d", CubeListBuilder.create().texOffs(32, 8).addBox(-8, -5, 0, 4, 3, 1), PartPose.offset(0, 0, 0));
			head.addOrReplaceChild("orelha_e", CubeListBuilder.create().texOffs(32, 8).addBox(4, -5, 0, 4, 3, 1), PartPose.offset(0, 0, 0));
		} else {
			head.addOrReplaceChild("corno_d", CubeListBuilder.create().texOffs(32, 0).addBox(-1, -5, -1, 2, 5, 2), PartPose.offsetAndRotation(-3.5F, -7, 0, 0, 0, -0.5F));
			head.addOrReplaceChild("corno_e", CubeListBuilder.create().texOffs(32, 0).addBox(-1, -5, -1, 2, 5, 2), PartPose.offsetAndRotation(3.5F, -7, 0, 0, 0, 0.5F));
		}
		if (c == Chefe.REI) {
			head.addOrReplaceChild("coroa", CubeListBuilder.create().texOffs(64, 32).addBox(-4.5F, -10.5F, -4.5F, 9, 3, 9), PartPose.offset(0, 0, 0));
		}
		boolean asas = c.ordinal() >= Chefe.DEMONIO.ordinal();
		root.addOrReplaceChild("right_wing",
				asas ? CubeListBuilder.create().texOffs(64, 0).addBox(-12, 0, 0, 12, 14, 1) : CubeListBuilder.create(),
				PartPose.offset(-1, 1, 2.5F));
		root.addOrReplaceChild("left_wing",
				asas ? CubeListBuilder.create().texOffs(64, 16).addBox(0, 0, 0, 12, 14, 1) : CubeListBuilder.create(),
				PartPose.offset(1, 1, 2.5F));
		return LayerDefinition.create(malha, 128, 64);
	}

	@Override
	public void setupAnim(LivingEntityRenderState s) {
		super.setupAnim(s);
		head.xRot = s.xRot * Mth.DEG_TO_RAD;
		head.yRot = s.yRot * Mth.DEG_TO_RAD;
		float passo = s.walkAnimationPos * 0.6662F;
		float força = s.walkAnimationSpeed;
		rightLeg.xRot = Mth.cos(passo) * 1.4F * força;
		leftLeg.xRot = Mth.cos(passo + Mth.PI) * 1.4F * força;
		rightArm.xRot = Mth.cos(passo + Mth.PI) * força - 0.3F;
		leftArm.xRot = Mth.cos(passo) * força;
		rightArm.zRot = 0.08F + Mth.sin(s.ageInTicks * 0.07F) * 0.05F;
		leftArm.zRot = -rightArm.zRot;
		float bater = 0.6F + Mth.sin(s.ageInTicks * 0.12F) * 0.3F;
		rightWing.yRot = bater;
		leftWing.yRot = -bater;
	}
}
