package despertar;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;

public class Entidades {
	public static final List<EntityType<Vilao>> VILOES = new ArrayList<>();
	public static final List<EntityType<Sombra>> SOMBRAS = new ArrayList<>();

	public static void init() {
		for (Chefe c : Chefe.values()) {
			ResourceKey<EntityType<?>> v = chave(c.id);
			EntityType<Vilao> vilao = Registry.register(BuiltInRegistries.ENTITY_TYPE, v,
					EntityType.Builder.<Vilao>of((t, l) -> new Vilao(t, l, c), MobCategory.MONSTER)
							.sized(0.6F, 1.95F).fireImmune().build(v));
			FabricDefaultAttributeRegistry.register(vilao, Vilao.atributos(c));
			VILOES.add(vilao);

			ResourceKey<EntityType<?>> s = chave("sombra_" + c.id);
			EntityType<Sombra> sombra = Registry.register(BuiltInRegistries.ENTITY_TYPE, s,
					EntityType.Builder.<Sombra>of((t, l) -> new Sombra(t, l, c), MobCategory.MISC)
							.sized(0.6F, 1.95F).fireImmune().build(s));
			FabricDefaultAttributeRegistry.register(sombra, Sombra.atributos(c));
			SOMBRAS.add(sombra);
		}
	}

	private static ResourceKey<EntityType<?>> chave(String nome) {
		return ResourceKey.create(Registries.ENTITY_TYPE, Despertar.id(nome));
	}
}
