package despertar.client;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;

import despertar.Despertar;

public class ChefeRenderer<T extends Mob> extends MobRenderer<T, LivingEntityRenderState, VilaoModel> {
	private final Identifier textura;

	public ChefeRenderer(EntityRendererProvider.Context ctx, ModelLayerLocation camada, String nome, float escala) {
		super(ctx, new VilaoModel(ctx.bakeLayer(camada)), 0.5F * escala);
		this.textura = Despertar.id("textures/entity/" + nome + ".png");
	}

	@Override
	public LivingEntityRenderState createRenderState() {
		return new LivingEntityRenderState();
	}

	@Override
	public Identifier getTextureLocation(LivingEntityRenderState state) {
		return textura;
	}
}
