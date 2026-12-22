package despertar;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;

/** Vilão derrotado que passa a lutar pelo jogador. */
public class Sombra extends PathfinderMob {
	public final Chefe chefe;
	private ServerPlayer dono;

	public Sombra(EntityType<? extends Sombra> tipo, Level level, Chefe chefe) {
		super(tipo, level);
		this.chefe = chefe;
	}

	public static AttributeSupplier.Builder atributos(Chefe c) {
		return PathfinderMob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, c.vida * 0.5)
				.add(Attributes.ATTACK_DAMAGE, c.dano * 0.6)
				.add(Attributes.MOVEMENT_SPEED, c.velocidade + 0.04)
				.add(Attributes.FOLLOW_RANGE, 32)
				.add(Attributes.SCALE, c.escala);
	}

	public void preparar(ServerPlayer jogador, int nivel) {
		this.dono = jogador;
		atualizar(nivel);
		setHealth(getMaxHealth());
	}

	public void atualizar(int nivel) {
		getAttribute(Attributes.MAX_HEALTH).setBaseValue(chefe.vida * 0.5 * (1 + nivel / 25.0));
		getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(chefe.dano * 0.6 * (1 + nivel / 33.0));
		setCustomName(Component.literal("§b" + chefe.nome + " §7Nv." + nivel));
	}

	public ServerPlayer dono() {
		return dono;
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.15, true));
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (dono == null || !dono.isAlive() || dono.hasDisconnected() || dono.level() != level) {
			discard();
			return;
		}
		if (tickCount % 5 == 0) {
			level.sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY() + 0.6, getZ(), 4, 0.3, 0.5, 0.3, 0.01);
		}
		if (distanceToSqr(dono) > 400) {
			setTarget(null);
			teleportTo(dono.getX(), dono.getY(), dono.getZ());
		}
		if (tickCount % 10 != 0) return;
		LivingEntity alvo = getTarget();
		if (alvo == null || !alvo.isAlive()) {
			alvo = valido(dono.getLastHurtMob()) ? dono.getLastHurtMob() : null;
			if (alvo == null) {
				for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, dono.getBoundingBox().inflate(12),
						x -> x instanceof Enemy && x.isAlive())) {
					alvo = e;
					break;
				}
			}
			setTarget(alvo);
		}
		if (alvo == null && distanceToSqr(dono) > 16) getNavigation().moveTo(dono, 1.2);
	}

	private boolean valido(LivingEntity e) {
		return e != null && e != this && e != dono && e.isAlive() && e instanceof Enemy && distanceToSqr(e) < 400;
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource fonte, float dano) {
		if (dono != null && fonte.getEntity() == dono) return false;
		return super.hurtServer(level, fonte, dano);
	}

	@Override
	public boolean shouldBeSaved() {
		return false;
	}
}
