package despertar;

public enum Magia {
	PASSO("Passo Sombrio", "Avança num instante", 0, 20, 3),
	CHAMA("Chama da Alma", "Queima inimigos à volta", 2, 35, 6),
	BENCAO("Bênção Vital", "Recupera vida", 3, 50, 15),
	JULGAMENTO("Julgamento Astral", "Golpe devastador em área", 5, 80, 25);

	public final String nome;
	public final String descricao;
	public final int rankMinimo;
	public final int custo;
	public final int recarga; // segundos

	Magia(String nome, String descricao, int rankMinimo, int custo, int recarga) {
		this.nome = nome;
		this.descricao = descricao;
		this.rankMinimo = rankMinimo;
		this.custo = custo;
		this.recarga = recarga;
	}
}
