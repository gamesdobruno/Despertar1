package despertar;

import java.util.Arrays;
import java.util.List;

import com.mojang.serialization.Codec;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.entity.player.Player;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;

/** Dados do caçador, guardados no jogador e enviados ao cliente. */
public class Dados {
	public static final String[] RANKS = {"E", "D", "C", "B", "A", "S", "SS", "SSS", "SSS+"};

	public static final AttachmentType<Integer> RANK = guardado("rank");
	public static final AttachmentType<Integer> ABATES = guardado("abates");
	public static final AttachmentType<Integer> MANA = guardado("mana");
	public static final AttachmentType<Integer> ONDA = temporario("onda");

	public static final AttachmentType<Integer> ATIVA = temporario("sombra_ativa");
	public static final List<AttachmentType<Integer>> SOMBRA_XP =
			Arrays.stream(Chefe.values()).map(c -> guardado("sombra_xp_" + c.id)).toList();

	/** -1 significa que ainda não tens essa sombra. */
	public static int xpSombra(Player p, Chefe c) {
		return p.getAttachedOrElse(SOMBRA_XP.get(c.ordinal()), -1);
	}

	private static AttachmentType<Integer> guardado(String nome) {
		return AttachmentRegistry.create(Despertar.id(nome), b -> b
				.persistent(Codec.INT)
				.copyOnDeath()
				.syncWith(ByteBufCodecs.INT, AttachmentSyncPredicate.all()));
	}

	private static AttachmentType<Integer> temporario(String nome) {
		return AttachmentRegistry.create(Despertar.id(nome), b -> b
				.syncWith(ByteBufCodecs.INT, AttachmentSyncPredicate.all()));
	}

	public static void init() {
	}

	/** -1 significa que o Sistema ainda está bloqueado. */
	public static int rank(Player p) {
		return p.getAttachedOrElse(RANK, -1);
	}

	public static int mana(Player p) {
		return p.getAttachedOrElse(MANA, 100);
	}

	public static int manaMax(Player p) {
		return 100 + 25 * Math.max(0, rank(p));
	}

	public static float poder(Player p) {
		return 1.0F + 0.25F * Math.max(0, rank(p));
	}
}
