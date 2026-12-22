package despertar.client;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRenderers;

import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;

import despertar.Chefe;
import despertar.Despertar;
import despertar.Entidades;

/** Liga cada vilão e sombra ao seu modelo e textura. */
public class Aspeto {
	public static void registar() {
		for (Chefe c : Chefe.values()) {
			ModelLayerLocation camada = new ModelLayerLocation(Despertar.id(c.id), "main");
			ModelLayerRegistry.registerModelLayer(camada, () -> VilaoModel.criar(c));
			EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, Entidades.VILOES.get(c.ordinal()),
					ctx -> new ChefeRenderer<>(ctx, camada, c.id, (float) c.escala));
			EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, Entidades.SOMBRAS.get(c.ordinal()),
					ctx -> new ChefeRenderer<>(ctx, camada, "sombra_" + c.id, (float) c.escala));
		}
	}
}
