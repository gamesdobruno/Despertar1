package despertar;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.Vec3;

public class Magias {
	private static final Map<UUID, long[]> RECARGAS = new HashMap<>();
	private static int contador = 0;

	public static void limpar() {
		RECARGAS.clear();
	}

	public static void regenerar(List<ServerPlayer> jogadores) {
		if (++contador % 20 != 0) return;
		for (ServerPlayer p : jogadores) {
			int max = Dados.manaMax(p);
			int atual = Dados.mana(p);
			if (atual < max) p.setAttached(Dados.MANA, Math.min(max, atual + 5));
		}
	}

	public static void lancar(ServerPlayer p, int indice) {
		if (indice < 0 || indice >= Magia.values().length || !p.isAlive() || p.isSpectator()) return;
		Magia magia = Magia.values()[indice];
		if (Dados.rank(p) < magia.rankMinimo) {
			aviso(p, "§c[Sistema] " + magia.nome + " exige o rank " + Dados.RANKS[magia.rankMinimo] + ".");
			return;
		}
		ServerLevel level = p.level();
		long agora = level.getGameTime();
		long[] recarga = RECARGAS.computeIfAbsent(p.getUUID(), k -> new long[Magia.values().length]);
		long falta = recarga[indice] - agora;
		// um valor absurdo significa que o relógio é de outro mundo
		if (falta > 0 && falta <= magia.recarga * 20L) {
			aviso(p, "§7[Sistema] " + magia.nome + " recarrega em " + (falta / 20 + 1) + "s.");
			return;
		}
		if (Dados.mana(p) < magia.custo) {
			aviso(p, "§9[Sistema] Mana insuficiente.");
			return;
		}
		p.setAttached(Dados.MANA, Dados.mana(p) - magia.custo);
		recarga[indice] = agora + magia.recarga * 20L;

		switch (magia) {
			case PASSO -> passo(p, level);
			case CHAMA -> {
				for (LivingEntity alvo : inimigos(p, level, 5)) {
					alvo.hurtServer(level, level.damageSources().indirectMagic(p, p), 6.0F * Dados.poder(p));
					particulas(level, alvo, 30);
				}
				level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.getX(), p.getY() + 1, p.getZ(), 120, 2.5, 0.5, 2.5, 0.05);
				som(p, level, SoundEvents.EVOKER_CAST_SPELL);
			}
			case BENCAO -> {
				p.heal(8.0F + 2.0F * Dados.rank(p));
				level.sendParticles(ParticleTypes.HAPPY_VILLAGER, p.getX(), p.getY() + 1, p.getZ(), 40, 0.6, 0.8, 0.6, 0.0);
				som(p, level, SoundEvents.PLAYER_LEVELUP);
			}
			case JULGAMENTO -> {
				for (LivingEntity alvo : inimigos(p, level, 10)) {
					alvo.hurtServer(level, level.damageSources().indirectMagic(p, p), 14.0F * Dados.poder(p));
					level.sendParticles(ParticleTypes.END_ROD, alvo.getX(), alvo.getY() + 3, alvo.getZ(), 80, 0.2, 2.0, 0.2, 0.02);
				}
				som(p, level, SoundEvents.EVOKER_CAST_SPELL);
			}
		}
	}

	private static void passo(ServerPlayer p, ServerLevel level) {
		Vec3 olhar = p.getLookAngle();
		Vec3 direcao = new Vec3(olhar.x, 0, olhar.z);
		if (direcao.lengthSqr() < 0.01) return;
		direcao = direcao.normalize();
		double alcance = 0;
		for (double d = 0.5; d <= 8.0; d += 0.5) {
			if (!level.noCollision(p, p.getBoundingBox().move(direcao.scale(d)))) break;
			alcance = d;
		}
		level.sendParticles(ParticleTypes.PORTAL, p.getX(), p.getY() + 1, p.getZ(), 50, 0.3, 0.8, 0.3, 0.1);
		p.teleportTo(p.getX() + direcao.x * alcance, p.getY(), p.getZ() + direcao.z * alcance);
		som(p, level, SoundEvents.ENDERMAN_TELEPORT);
	}

	private static List<LivingEntity> inimigos(ServerPlayer p, ServerLevel level, double raio) {
		return level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(raio),
				e -> e instanceof Enemy && e.isAlive());
	}

	private static void particulas(ServerLevel level, LivingEntity alvo, int n) {
		level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, alvo.getX(), alvo.getY() + 1, alvo.getZ(), n, 0.3, 0.6, 0.3, 0.02);
	}

	private static void som(ServerPlayer p, ServerLevel level, net.minecraft.sounds.SoundEvent som) {
		level.playSound(null, p.getX(), p.getY(), p.getZ(), som, SoundSource.PLAYERS, 1.0F, 1.0F);
	}

	private static void aviso(ServerPlayer p, String texto) {
		p.sendSystemMessage(Component.literal(texto));
	}
}
