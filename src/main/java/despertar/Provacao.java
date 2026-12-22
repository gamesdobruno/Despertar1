package despertar;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Missão de rank: 9 ondas. Cada onda vencida vale um rank, de E a SSS+. */
public class Provacao {
	private static final int TEMPO_POR_ONDA = 20 * 90;
	private static final Map<UUID, Estado> ATIVAS = new HashMap<>();

	private static class Estado {
		ServerPlayer jogador;
		ServerLevel level;
		BlockPos centro;
		int onda = 0;
		int tempo = 0;
		final List<Mob> mobs = new ArrayList<>();
	}

	public static void iniciar(ServerPlayer p) {
		if (ATIVAS.containsKey(p.getUUID()) || !p.isAlive() || p.isSpectator()) return;
		ServerLevel level = p.level();
		if (level.getDifficulty() == Difficulty.PEACEFUL) {
			aviso(p, "§c[Sistema] Muda a dificuldade para Fácil ou mais.");
			return;
		}
		Estado e = new Estado();
		e.jogador = p;
		e.level = level;
		e.centro = p.blockPosition();
		ATIVAS.put(p.getUUID(), e);
		aviso(p, "§b§l[Sistema] A provação começou. Sobrevive e sobe de rank!");
		novaOnda(e);
	}

	private static void novaOnda(Estado e) {
		e.onda++;
		e.tempo = TEMPO_POR_ONDA;
		e.jogador.setAttached(Dados.ONDA, e.onda);
		List<EntityType<? extends Mob>> tipos = List.of(EntityTypes.ZOMBIE, EntityTypes.SKELETON, EntityTypes.SPIDER, EntityTypes.HUSK);
		int quantos = 2 + e.onda;
		for (int i = 0; i < quantos; i++) {
			double angulo = Math.PI * 2 * i / quantos;
			BlockPos pos = lugarLivre(e, (int) Math.round(Math.cos(angulo) * 6), (int) Math.round(Math.sin(angulo) * 6));
			int variedade = Math.min(tipos.size(), 1 + e.onda / 2);
			Mob mob = tipos.get(i % variedade).spawn(e.level, pos, EntitySpawnReason.TRIGGERED);
			if (mob == null) continue;
			mob.getAttribute(Attributes.MAX_HEALTH).setBaseValue(16 + 4 * e.onda);
			mob.setHealth(mob.getMaxHealth());
			mob.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
			mob.setCustomName(Component.literal("§5Sombra da Onda " + e.onda));
			mob.setPersistenceRequired();
			mob.setTarget(e.jogador);
			e.mobs.add(mob);
		}
		aviso(e.jogador, "§b[Sistema] Onda " + e.onda + "/9");
	}

	private static BlockPos lugarLivre(Estado e, int dx, int dz) {
		for (int dy = 0; dy <= 3; dy++) {
			for (int sinal : new int[] {1, -1}) {
				BlockPos p = e.centro.offset(dx, dy * sinal, dz);
				if (e.level.getBlockState(p).isAir() && e.level.getBlockState(p.above()).isAir()
						&& !e.level.getBlockState(p.below()).isAir()) return p;
			}
		}
		return e.centro;
	}

	public static void tick() {
		Iterator<Estado> it = ATIVAS.values().iterator();
		while (it.hasNext()) {
			Estado e = it.next();
			ServerPlayer p = e.jogador;
			String fim = null;
			if (!p.isAlive()) fim = "Caíste em combate.";
			else if (p.level() != e.level || !p.blockPosition().closerThan(e.centro, 48)) fim = "Saíste da arena.";
			else if (p.getHealth() <= 6.0F) fim = "Vida crítica: provação interrompida.";
			else if (--e.tempo <= 0) fim = "O tempo acabou.";

			if (fim == null) {
				int antes = e.mobs.size();
				e.mobs.removeIf(m -> !m.isAlive());
				int mortos = antes - e.mobs.size();
				if (mortos > 0) p.setAttached(Dados.ABATES, p.getAttachedOrElse(Dados.ABATES, 0) + mortos);
				if (!e.mobs.isEmpty()) continue;
				premiar(e);
				if (e.onda < 9) {
					novaOnda(e);
					continue;
				}
				fim = "Provação concluída. És uma lenda!";
			}
			terminar(e, fim);
			it.remove();
		}
	}

	private static void premiar(Estado e) {
		int novo = e.onda - 1;
		if (novo > Dados.rank(e.jogador)) {
			boolean primeiro = Dados.rank(e.jogador) < 0;
			e.jogador.setAttached(Dados.RANK, novo);
			e.jogador.setAttached(Dados.MANA, Dados.manaMax(e.jogador));
			aviso(e.jogador, "§e§l[Sistema] RANK " + Dados.RANKS[novo] + " alcançado!"
					+ (primeiro ? " O menu foi desbloqueado (tecla M)." : ""));
		}
	}

	private static void terminar(Estado e, String motivo) {
		e.mobs.forEach(Mob::discard);
		e.jogador.setAttached(Dados.ONDA, 0);
		aviso(e.jogador, "§b[Sistema] " + motivo);
	}

	public static void cancelar(ServerPlayer p) {
		Estado e = ATIVAS.remove(p.getUUID());
		if (e != null) terminar(e, "Provação cancelada.");
	}

	public static void limpar() {
		ATIVAS.clear();
	}

	private static void aviso(ServerPlayer p, String texto) {
		p.sendSystemMessage(Component.literal(texto));
	}
}
