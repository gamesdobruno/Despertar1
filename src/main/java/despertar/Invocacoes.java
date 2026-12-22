package despertar;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;

public class Invocacoes {
	private static final Map<UUID, Sombra> ATIVAS = new HashMap<>();
	private static final Map<UUID, Vilao> CACADAS = new HashMap<>();

	public static void cacar(ServerPlayer p, int i) {
		if (i < 0 || i >= Chefe.values().length || !p.isAlive() || p.isSpectator()) return;
		Chefe c = Chefe.values()[i];
		ServerLevel level = p.level();
		if (Dados.rank(p) < c.rankMinimo) return;
		if (level.getDifficulty() == Difficulty.PEACEFUL) {
			aviso(p, "§c[Sistema] Muda a dificuldade para Fácil ou mais.");
			return;
		}
		Vilao antigo = CACADAS.get(p.getUUID());
		if (antigo != null && antigo.isAlive()) antigo.discard();

		double angulo = Math.toRadians(p.getYRot());
		BlockPos base = p.blockPosition().offset((int) Math.round(-Math.sin(angulo) * 8), 0, (int) Math.round(Math.cos(angulo) * 8));
		BlockPos pos = p.blockPosition();
		for (int dy = 4; dy >= -4; dy--) {
			BlockPos b = base.above(dy);
			if (level.getBlockState(b).isAir() && level.getBlockState(b.above()).isAir() && level.getBlockState(b.above(2)).isAir()
					&& !level.getBlockState(b.below()).isAir()) {
				pos = b;
				break;
			}
		}
		Vilao v = Entidades.VILOES.get(i).spawn(level, pos, EntitySpawnReason.TRIGGERED);
		if (v == null) return;
		v.setCustomName(Component.literal("§c§l" + c.nome));
		v.setPersistenceRequired();
		v.setTarget(p);
		CACADAS.put(p.getUUID(), v);
		level.sendParticles(ParticleTypes.PORTAL, v.getX(), v.getY() + 1, v.getZ(), 150, 0.5, 1.0, 0.5, 0.2);
		aviso(p, "§c[Sistema] " + c.nome + " apareceu!");
	}

	public static void alternar(ServerPlayer p, int i) {
		if (i < 0 || i >= Chefe.values().length || !p.isAlive() || p.isSpectator()) return;
		Chefe c = Chefe.values()[i];
		if (Dados.xpSombra(p, c) < 0) return;
		Sombra atual = ATIVAS.get(p.getUUID());
		boolean recolher = atual != null && atual.isAlive() && atual.chefe == c;
		if (!recolher && Dados.mana(p) < c.custoInvocar()) {
			aviso(p, "§9[Sistema] Precisas de " + c.custoInvocar() + " de mana.");
			return;
		}
		recolher(p);
		if (recolher) return;
		ServerLevel level = p.level();
		Sombra s = Entidades.SOMBRAS.get(i).spawn(level, p.blockPosition(), EntitySpawnReason.TRIGGERED);
		if (s == null) return;
		p.setAttached(Dados.MANA, Dados.mana(p) - c.custoInvocar());
		s.preparar(p, Chefe.nivel(Dados.xpSombra(p, c)));
		ATIVAS.put(p.getUUID(), s);
		p.setAttached(Dados.ATIVA, i);
		level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, s.getX(), s.getY() + 1, s.getZ(), 80, 0.4, 0.8, 0.4, 0.05);
		aviso(p, "§b[Sistema] Ergue-te, " + c.nome + "!");
	}

	public static void recolher(ServerPlayer p) {
		Sombra s = ATIVAS.remove(p.getUUID());
		if (s != null) s.discard();
		p.setAttached(Dados.ATIVA, -1);
	}

	/** Chamado em cada morte: dá sombras e XP. */
	public static void morte(LivingEntity vitima, DamageSource fonte) {
		Entity autor = fonte.getEntity();
		ServerPlayer p = null;
		if (autor instanceof ServerPlayer jogador) p = jogador;
		else if (autor instanceof Sombra s) p = s.dono();

		if (vitima instanceof Sombra s && s.dono() != null) {
			ATIVAS.remove(s.dono().getUUID());
			s.dono().setAttached(Dados.ATIVA, -1);
			return;
		}
		if (p == null || !(vitima instanceof Enemy)) return;
		Dados.somar(p, Dados.ABATES, 1);
		Dados.somar(p, Dados.CRISTAIS, 1);
		if (Dados.rank(p) < 0) return;

		if (vitima instanceof Vilao v) {
			Dados.somar(p, Dados.VITORIAS.get(v.chefe.ordinal()), 1);
			Dados.somar(p, Dados.CRISTAIS, 20 * (v.chefe.ordinal() + 1));
			int xp = Dados.xpSombra(p, v.chefe);
			if (xp < 0) {
				darXp(p, v.chefe, 0);
				aviso(p, "§5§l[Sistema] A sombra de " + v.chefe.nome + " agora obedece-te!");
			} else {
				darXp(p, v.chefe, xp + 150 * (v.chefe.ordinal() + 1));
			}
		}
		Sombra ativa = ATIVAS.get(p.getUUID());
		if (ativa != null && ativa.isAlive()) {
			int antes = Chefe.nivel(Dados.xpSombra(p, ativa.chefe));
			darXp(p, ativa.chefe, Dados.xpSombra(p, ativa.chefe) + (int) vitima.getMaxHealth());
			int depois = Chefe.nivel(Dados.xpSombra(p, ativa.chefe));
			if (depois > antes) {
				ativa.atualizar(depois);
				ativa.heal(ativa.getMaxHealth());
				aviso(p, "§b[Sistema] " + ativa.chefe.nome + " subiu para o nível " + depois + "!");
			}
		}
	}

	private static void darXp(ServerPlayer p, Chefe c, int total) {
		p.setAttached(Dados.SOMBRA_XP.get(c.ordinal()), Math.min(total, 5 * 100 * 99));
	}

	public static void limpar() {
		ATIVAS.clear();
		CACADAS.clear();
	}

	private static void aviso(ServerPlayer p, String texto) {
		p.sendSystemMessage(Component.literal(texto));
	}
}
