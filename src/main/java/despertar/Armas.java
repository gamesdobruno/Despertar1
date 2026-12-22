package despertar;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;

/** 3 tipos x 8 tiers. A roleta dá E a A; S, SS e SSS vêm de missões. */
public class Armas {
	public static final String[] TIERS = {"E", "D", "C", "B", "A", "S", "SS", "SSS"};
	public static final String[] TIPOS = {"adaga", "espada", "foice"};
	public static final String[] NOMES = {"Adaga", "Espada", "Foice"};
	public static final int CUSTO_GIRO = 30;
	public static final int CUSTO_RECUPERAR = 150;
	private static final float[] DANO = {2, 3, 4, 5, 7, 10, 14, 20};
	private static final int[] CHANCES = {40, 28, 18, 10, 4};

	private static final List<Item> ITENS = new ArrayList<>();

	public static void init() {
		for (int tier = 0; tier < TIERS.length; tier++) {
			for (int tipo = 0; tipo < TIPOS.length; tipo++) {
				ResourceKey<Item> chave = ResourceKey.create(Registries.ITEM,
						Despertar.id(TIPOS[tipo] + "_" + TIERS[tier].toLowerCase()));
				float dano = tipo == 0 ? DANO[tier] * 0.7F : tipo == 1 ? DANO[tier] : DANO[tier] * 1.35F;
				float velocidade = tipo == 0 ? -1.4F : tipo == 1 ? -2.4F : -3.0F;
				Item.Properties prop = new Item.Properties()
						.sword(ToolMaterial.IRON, dano, velocidade)
						.durability(400 + 300 * tier)
						.setId(chave);
				ITENS.add(Registry.register(BuiltInRegistries.ITEM, chave, new Item(prop)));
			}
		}
	}

	private static void dar(ServerPlayer p, int tier, int tipo) {
		ItemStack arma = new ItemStack(ITENS.get(tier * TIPOS.length + tipo));
		if (!p.getInventory().add(arma)) p.drop(arma, false, net.minecraft.util.Prediction.SERVER_ONLY);
		aviso(p, "§e[Sistema] Recebeste: " + NOMES[tipo] + " de tier " + TIERS[tier] + "!");
	}

	public static void girar(ServerPlayer p) {
		if (Dados.rank(p) < 0 || !p.isAlive() || p.isSpectator()) return;
		if (Dados.valor(p, Dados.CRISTAIS) < CUSTO_GIRO) {
			aviso(p, "§c[Sistema] Precisas de " + CUSTO_GIRO + " cristais.");
			return;
		}
		Dados.somar(p, Dados.CRISTAIS, -CUSTO_GIRO);
		int sorte = p.getRandom().nextInt(100);
		int tier = 0;
		while (sorte >= CHANCES[tier]) sorte -= CHANCES[tier++];
		int tipo = p.getRandom().nextInt(TIPOS.length);
		dar(p, tier, tipo);
		p.setAttached(Dados.ULTIMA_ARMA, tier * TIPOS.length + tipo);
		Dados.somar(p, Dados.GIROS, 1);
		p.level().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.0F, 1.4F);
		p.level().sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1, p.getZ(), 10 + tier * 20, 0.5, 0.8, 0.5, 0.05);
	}

	/** Missão i (0 = S, 1 = SS, 2 = SSS). A primeira entrega é grátis; repetir custa cristais. */
	public static void receber(ServerPlayer p, int i) {
		if (i < 0 || i > 2 || !p.isAlive() || p.isSpectator() || !MissaoArma.values()[i].completa(p)) return;
		int recebidas = Dados.valor(p, Dados.RECEBIDAS);
		if ((recebidas & (1 << i)) != 0) {
			if (Dados.valor(p, Dados.CRISTAIS) < CUSTO_RECUPERAR) {
				aviso(p, "§c[Sistema] Recuperar custa " + CUSTO_RECUPERAR + " cristais.");
				return;
			}
			Dados.somar(p, Dados.CRISTAIS, -CUSTO_RECUPERAR);
		}
		p.setAttached(Dados.RECEBIDAS, recebidas | (1 << i));
		MissaoArma m = MissaoArma.values()[i];
		dar(p, m.tier, m.tipo);
	}

	private static void aviso(ServerPlayer p, String texto) {
		p.sendSystemMessage(Component.literal(texto));
	}
}
