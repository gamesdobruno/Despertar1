package despertar;

import net.minecraft.world.entity.player.Player;

public enum MissaoArma {
	S(5, 0, 50, Chefe.DEMONIO, 1),
	SS(6, 1, 150, Chefe.REI, 1),
	SSS(7, 2, 300, Chefe.REI, 3);

	public final int tier;
	public final int tipo;
	public final int abates;
	public final Chefe chefe;
	public final int vitorias;

	MissaoArma(int tier, int tipo, int abates, Chefe chefe, int vitorias) {
		this.tier = tier;
		this.tipo = tipo;
		this.abates = abates;
		this.chefe = chefe;
		this.vitorias = vitorias;
	}

	public boolean completa(Player p) {
		return Dados.valor(p, Dados.ABATES) >= abates && Dados.valor(p, Dados.VITORIAS.get(chefe.ordinal())) >= vitorias;
	}
}
