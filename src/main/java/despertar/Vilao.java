package despertar;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class Vilao extends Monster {
	public final Chefe chefe;

	public Vilao(EntityType<? extends Vilao> tipo, Level level, Chefe chefe) {
		super(tipo, level);
		this.chefe = chefe;
		this.xpReward = 15 * (chefe.ordinal() + 1);
	}

	public static AttributeSupplier.Builder atributos(Chefe c) {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, c.vida)
				.add(Attributes.ATTACK_DAMAGE, c.dano)
				.add(Attributes.MOVEMENT_SPEED, c.velocidade)
				.add(Attributes.FOLLOW_RANGE, 40)
				.add(Attributes.KNOCKBACK_RESISTANCE, c.ordinal() * 0.3)
				.add(Attributes.SCALE, c.escala);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0, true));
		this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.8));
		this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 12));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
		this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Sombra.class, true));
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		// o Demónio e o Rei têm um pulso de fogo
		if (chefe.ordinal() < 2 || tickCount % 100 != 0 || getTarget() == null) return;
		double raio = chefe == Chefe.REI ? 7 : 4;
		level.sendParticles(ParticleTypes.FLAME, getX(), getY() + 0.5, getZ(), 200, raio / 2, 0.3, raio / 2, 0.05);
		for (Player p : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(raio))) {
			p.hurtServer(level, level.damageSources().magic(), chefe == Chefe.REI ? 8.0F : 5.0F);
		}
	}
}
