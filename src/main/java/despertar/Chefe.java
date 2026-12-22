package despertar;

public enum Chefe {
	GOBLIN("goblin", "Goblin das Sombras", 0, 40, 4, 0.34, 0.75),
	CAVALEIRO("cavaleiro", "Cavaleiro Amaldiçoado", 2, 100, 8, 0.27, 1.15),
	DEMONIO("demonio", "Demónio Carmesim", 4, 220, 12, 0.30, 1.4),
	REI("rei_do_inferno", "Rei do Inferno", 6, 500, 18, 0.30, 1.9);

	public final String id;
	public final String nome;
	public final int rankMinimo;
	public final double vida;
	public final double dano;
	public final double velocidade;
	public final double escala;

	Chefe(String id, String nome, int rankMinimo, double vida, double dano, double velocidade, double escala) {
		this.id = id;
		this.nome = nome;
		this.rankMinimo = rankMinimo;
		this.vida = vida;
		this.dano = dano;
		this.velocidade = velocidade;
		this.escala = escala;
	}

	public int custoInvocar() {
		return 20 + 15 * ordinal();
	}

	/** Nível 1 a 100. Para o nível L são precisos 5 * L * (L - 1) pontos de XP. */
	public static int nivel(int xp) {
		return Math.min(100, (int) ((1 + Math.sqrt(1 + 4 * xp / 5.0)) / 2));
	}
}
