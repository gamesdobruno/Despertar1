package despertar.client;

import org.joml.Matrix3x2fStack;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import despertar.AcaoPayload;
import despertar.Armas;
import despertar.MissaoArma;
import despertar.Chefe;
import despertar.Dados;
import despertar.Magia;

public class SistemaScreen extends Screen {
	private static final String[] ABAS = {"STATUS", "MAGIAS", "MISSÕES", "CAÇADA", "INVOCAR", "ARMAS"};
	private static int aba = 0;
	private final long aberto = Util.getMillis();
	private int px, py, pw, ph;
	private String estado;
	private int girosVistos = -1;
	private long inicioGiro = -10000;

	public SistemaScreen() {
		super(Component.literal("Sistema"));
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (DespertarClient.teclaMenu.matches(event)) {
			onClose();
			return true;
		}
		return super.keyPressed(event);
	}

	/** Muda quando é preciso refazer os botões. */
	private String estadoAtual() {
		LocalPlayer p = minecraft.player;
		StringBuilder s = new StringBuilder().append(Dados.rank(p)).append(',').append(p.getAttachedOrElse(Dados.ATIVA, -1));
		for (Chefe c : Chefe.values()) s.append(Dados.xpSombra(p, c) >= 0 ? '1' : '0');
		s.append(',').append(Dados.valor(p, Dados.RECEBIDAS));
		for (MissaoArma m : MissaoArma.values()) s.append(m.completa(p) ? '1' : '0');
		return s.toString();
	}

	@Override
	protected void init() {
		pw = Math.min(360, width - 16);
		ph = Math.min(210, height - 16);
		px = (width - pw) / 2;
		py = (height - ph) / 2;
		LocalPlayer p = minecraft.player;
		estado = estadoAtual();
		int rank = Dados.rank(p);
		boolean emProva = p.getAttachedOrElse(Dados.ONDA, 0) > 0;

		if (rank < 0) {
			if (!emProva) addRenderableWidget(new BotaoNeon(px + pw / 2 - 75, py + ph - 36, 150, 20, "ACEITAR PROVAÇÃO", false, this::provar));
			return;
		}
		int larg = (pw - 18) / ABAS.length;
		for (int i = 0; i < ABAS.length; i++) {
			int n = i;
			addRenderableWidget(new BotaoNeon(px + 12 + i * larg, py + 26, larg - 4, 18, ABAS[i], aba == i, () -> {
				aba = n;
				rebuildWidgets();
			}));
		}
		if (aba == 3 || aba == 4) botoesChefes(p, rank);
		if (aba == 5) botoesArmas(p);
		if (aba == 2 && !emProva && rank < 8) {
			addRenderableWidget(new BotaoNeon(px + pw - 162, py + ph - 30, 150, 20, "REPETIR PROVAÇÃO", false, this::provar));
		}
	}

	private void botoesChefes(LocalPlayer p, int rank) {
		for (Chefe c : Chefe.values()) {
			int y = py + 58 + c.ordinal() * 37;
			if (aba == 3 && rank >= c.rankMinimo) {
				addRenderableWidget(new BotaoNeon(px + pw - 90, y, 70, 20, "CAÇAR", false, () -> {
					ClientPlayNetworking.send(new AcaoPayload(10 + c.ordinal()));
					onClose();
				}));
			}
			if (aba == 4 && Dados.xpSombra(p, c) >= 0) {
				boolean ativa = p.getAttachedOrElse(Dados.ATIVA, -1) == c.ordinal();
				addRenderableWidget(new BotaoNeon(px + pw - 90, y, 70, 20, ativa ? "RECOLHER" : "INVOCAR", ativa,
						() -> ClientPlayNetworking.send(new AcaoPayload(20 + c.ordinal()))));
			}
		}
	}

	private void botoesArmas(LocalPlayer p) {
		addRenderableWidget(new BotaoNeon(px + pw - 110, py + 68, 90, 20, "GIRAR (" + Armas.CUSTO_GIRO + ")", false,
				() -> ClientPlayNetworking.send(new AcaoPayload(30))));
		for (MissaoArma m : MissaoArma.values()) {
			if (!m.completa(p)) continue;
			boolean ja = (Dados.valor(p, Dados.RECEBIDAS) & (1 << m.ordinal())) != 0;
			addRenderableWidget(new BotaoNeon(px + pw - 100, py + 111 + m.ordinal() * 32, 80, 20,
					ja ? "REPOR (" + Armas.CUSTO_RECUPERAR + ")" : "RECEBER", false,
					() -> ClientPlayNetworking.send(new AcaoPayload(31 + m.ordinal()))));
		}
	}

	private void armas(GuiGraphicsExtractor g, LocalPlayer p) {
		int giros = Dados.valor(p, Dados.GIROS);
		if (girosVistos >= 0 && giros > girosVistos) inicioGiro = Util.getMillis();
		girosVistos = giros;

		texto(g, "ROLETA  •  Cristais: " + Dados.valor(p, Dados.CRISTAIS), px + 18, py + 50, 0xFFFFE27A);
		long passou = Util.getMillis() - inicioGiro;
		boolean aGirar = passou < 2000;
		// a roleta abranda até parar
		double volta = aGirar ? 30 * (1 - Math.pow(1 - passou / 2000.0, 3)) : 0;
		int ultima = p.getAttachedOrElse(Dados.ULTIMA_ARMA, -1);
		int centro = ultima < 0 ? 0 : ultima / 3;
		int desvio = aGirar ? 30 - (int) volta : 0;
		for (int k = -2; k <= 2; k++) {
			int tier = Math.floorMod(centro + k - desvio, 5);
			int x = px + 18 + (k + 2) * 30;
			g.fill(x, py + 64, x + 27, py + 92, k == 0 ? 0xFF15588A : 0xFF101B2C);
			g.outline(x, py + 64, 27, 28, k == 0 ? 0xFFFFE27A : 0xFF34445A);
			grande(g, Armas.TIERS[tier], x + 14, py + 71, 2.0F, corDoRank(tier));
		}
		String resultado = aGirar ? "A girar..." : ultima < 0 ? "Tiers E a A. Ganha cristais a derrotar inimigos."
				: "Saiu: " + Armas.NOMES[ultima % 3] + " " + Armas.TIERS[ultima / 3];
		texto(g, resultado, px + 18, py + 96, 0xFFCDEBFF);

		for (MissaoArma m : MissaoArma.values()) {
			int y = py + 108 + m.ordinal() * 32;
			g.fillGradient(px + 12, y, px + pw - 12, y + 28, 0xE0123A62, 0xE0081222);
			g.outline(px + 12, y, pw - 24, 28, m.completa(p) ? 0xFFFFE27A : 0xFF45505E);
			texto(g, Armas.NOMES[m.tipo] + " " + Armas.TIERS[m.tier], px + 18, y + 4, corDoRank(m.tier));
			int a = Math.min(m.abates, Dados.valor(p, Dados.ABATES));
			int v = Math.min(m.vitorias, Dados.valor(p, Dados.VITORIAS.get(m.chefe.ordinal())));
			String chefe = m.chefe == Chefe.REI ? "Rei" : "Demónio";
			texto(g, "Inimigos " + a + "/" + m.abates + "  " + chefe + " " + v + "/" + m.vitorias, px + 18, y + 16, 0xFF8FB8D0);
		}
	}

	private void provar() {
		ClientPlayNetworking.send(new AcaoPayload(0));
		onClose();
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g) {
		LocalPlayer p = minecraft.player;
		int rank = Dados.rank(p);
		if (!estadoAtual().equals(estado)) rebuildWidgets();
		float t = (Util.getMillis() - aberto) / 1000.0F;
		painel(g, t);
		centrado(g, "◆  S I S T E M A  ◆", px + pw / 2, py + 10, 0xFF9FF6FF);
		if (rank < 0) bloqueado(g, t);
		else if (aba == 0) status(g, p, rank, t);
		else if (aba == 1) magias(g, rank);
		else if (aba == 2) missoes(g, p, rank);
		else if (aba == 5) armas(g, p);
		else chefes(g, p, rank);
		super.extractRenderState(g);
	}

	private void painel(GuiGraphicsExtractor g, float t) {
		float abrir = Math.min(1.0F, t * 4.0F);
		g.fillGradient(0, 0, width, height, 0x80000814, 0xB0001030);
		// camadas deslocadas criam a espessura do painel
		for (int i = 7; i >= 1; i--) {
			g.fill(px + i, py + i, px + pw + i, py + ph + i, 0xFF000000 | (0x04 << 16) | ((0x30 - i * 5) << 8) | (0x60 - i * 9));
		}
		g.fillGradient(px, py, px + pw, py + ph, 0xF50A1C38, 0xF5030813);
		int brilho = 140 + (int) (100 * Math.sin(t * 3));
		g.outline(px - 1, py - 1, pw + 2, ph + 2, (brilho << 24) | 0x49D6FF);
		g.outline(px + 3, py + 3, pw - 6, ph - 6, 0x40358FC0);
		int c = 14;
		for (int[] k : new int[][] {{px - 4, py - 4, 1, 1}, {px + pw + 3, py - 4, -1, 1}, {px - 4, py + ph + 3, 1, -1}, {px + pw + 3, py + ph + 3, -1, -1}}) {
			g.fill(Math.min(k[0], k[0] + c * k[2]), k[1], Math.max(k[0], k[0] + c * k[2]), k[1] + 1, 0xFFB8FAFF);
			g.fill(k[0], Math.min(k[1], k[1] + c * k[3]), k[0] + 1, Math.max(k[1], k[1] + c * k[3]), 0xFFB8FAFF);
		}
		// linha de varrimento e partículas a subir
		int scan = py + 4 + (int) ((t * 45) % (ph - 8));
		g.fill(px + 4, scan, px + pw - 4, scan + 1, 0x2866E0FF);
		for (int i = 0; i < 28; i++) {
			int x = px + 6 + (i * 73) % (pw - 12);
			int y = py + ph - 6 - (int) ((t * (8 + i % 7 * 3) + i * 37) % (ph - 12));
			g.fill(x, y, x + 1, y + 2, 0x705FD8FF);
		}
		if (abrir < 1.0F) {
			int meio = py + ph / 2;
			int abertura = (int) (ph / 2 * abrir);
			g.fill(px, py, px + pw, meio - abertura, 0xFF020611);
			g.fill(px, meio + abertura, px + pw, py + ph, 0xFF020611);
		}
	}

	private void bloqueado(GuiGraphicsExtractor g, float t) {
		int cx = px + pw / 2;
		Holograma.grelha(g, cx, py + 108, pw / 3, 44, t);
		Holograma.cristal(g, cx, py + 72 + (int) (Math.sin(t * 2) * 3), 30, t, 0xFFFF5577);
		centrado(g, "SISTEMA BLOQUEADO", cx, py + 26, 0xFFFF6680);
		centrado(g, "Vence 9 ondas. Cada onda vale um rank: E até SSS+.", cx, py + ph - 52, 0xFFCDEBFF);
	}

	private void status(GuiGraphicsExtractor g, LocalPlayer p, int rank, float t) {
		int cx = px + 65;
		Holograma.grelha(g, cx, py + 130, 50, 36, t);
		Holograma.cristal(g, cx, py + 90 + (int) (Math.sin(t * 2) * 3), 26, t, corDoRank(rank));
		grande(g, Dados.RANKS[rank], cx, py + ph - 38, 3.0F, corDoRank(rank));

		int x = px + 135, w = pw - 150;
		texto(g, p.getName().getString(), x, py + 56, 0xFFFFFFFF);
		texto(g, "Caçador de rank " + Dados.RANKS[rank], x, py + 68, corDoRank(rank));
		barra(g, "Vida", p.getHealth(), p.getMaxHealth(), x, py + 86, w, 0xFFE8455F);
		barra(g, "Mana", Dados.mana(p), Dados.manaMax(p), x, py + 110, w, 0xFF3FA8FF);
		texto(g, "Poder mágico: x" + String.format("%.2f", Dados.poder(p)), x, py + 140, 0xFFCDEBFF);
		texto(g, "Inimigos derrotados: " + p.getAttachedOrElse(Dados.ABATES, 0), x, py + 154, 0xFFCDEBFF);
		texto(g, "Armadura: " + p.getArmorValue(), x, py + 168, 0xFFCDEBFF);
	}

	private void magias(GuiGraphicsExtractor g, int rank) {
		String[] teclas = {"R", "G", "V", "B"};
		for (Magia m : Magia.values()) {
			int y = py + 52 + m.ordinal() * 37;
			boolean livre = rank >= m.rankMinimo;
			g.fill(px + 15, y + 3, px + pw - 9, y + 35, 0x80000510);
			g.fillGradient(px + 12, y, px + pw - 12, y + 32, livre ? 0xE0123A62 : 0xE0141A24, 0xE0081222);
			g.outline(px + 12, y, pw - 24, 32, livre ? 0xFF49D6FF : 0xFF45505E);
			grande(g, livre ? teclas[m.ordinal()] : "✖", px + 28, y + 8, 2.0F, livre ? 0xFFFFE27A : 0xFF777777);
			texto(g, m.nome, px + 46, y + 6, livre ? 0xFFFFFFFF : 0xFF888888);
			texto(g, livre ? m.descricao : "Desbloqueia no rank " + Dados.RANKS[m.rankMinimo], px + 46, y + 18, 0xFF8FB8D0);
			String custo = m.custo + " mana";
			texto(g, custo, px + pw - 18 - font.width(custo), y + 6, 0xFF6FC4FF);
		}
	}

	private void missoes(GuiGraphicsExtractor g, LocalPlayer p, int rank) {
		int x = px + 18;
		texto(g, "MISSÃO DE RANK", x, py + 56, 0xFF9FF6FF);
		int onda = p.getAttachedOrElse(Dados.ONDA, 0);
		texto(g, onda > 0 ? "Em curso: onda " + onda + " de 9" : "Vence mais ondas para subir de rank.", x, py + 70, 0xFFCDEBFF);
		int larg = (pw - 36) / Dados.RANKS.length;
		for (int i = 0; i < Dados.RANKS.length; i++) {
			int bx = x + i * larg;
			int sobe = i <= rank ? 4 : 0;
			g.fill(bx + 3, py + 93, bx + larg - 1, py + 119, 0x90000510);
			g.fill(bx, py + 90 - sobe, bx + larg - 4, py + 116 - sobe, i <= rank ? 0xFF15588A : 0xFF101B2C);
			g.outline(bx, py + 90 - sobe, larg - 4, 26, i <= rank ? corDoRank(i) : 0xFF34445A);
			centrado(g, Dados.RANKS[i], bx + (larg - 4) / 2, py + 99 - sobe, i <= rank ? 0xFFFFFFFF : 0xFF667788);
		}
		texto(g, "90 segundos por onda. Sem sair da arena.", x, py + 132, 0xFF8FB8D0);
		texto(g, "Para com 3 corações ou menos.", x, py + 144, 0xFF8FB8D0);
	}

	private void chefes(GuiGraphicsExtractor g, LocalPlayer p, int rank) {
		for (Chefe c : Chefe.values()) {
			int y = py + 52 + c.ordinal() * 37;
			int xp = Dados.xpSombra(p, c);
			boolean livre = aba == 3 ? rank >= c.rankMinimo : xp >= 0;
			g.fill(px + 15, y + 3, px + pw - 9, y + 35, 0x80000510);
			g.fillGradient(px + 12, y, px + pw - 12, y + 32, livre ? 0xE02A1A55 : 0xE0141A24, 0xE0081222);
			g.outline(px + 12, y, pw - 24, 32, livre ? (aba == 3 ? 0xFFFF5577 : 0xFFB27CFF) : 0xFF45505E);
			texto(g, c.nome, px + 20, y + 6, livre ? 0xFFFFFFFF : 0xFF888888);
			String info;
			if (aba == 3) {
				info = livre ? "Vida " + (int) c.vida + " • Dano " + (int) c.dano : "Exige rank " + Dados.RANKS[c.rankMinimo];
			} else if (xp < 0) {
				info = "Derrota-o para ganhar a sombra";
			} else {
				int n = Chefe.nivel(xp);
				info = "Nv. " + n + "/100 • " + c.custoInvocar() + " mana";
				if (n < 100) {
					int base = 5 * n * (n - 1);
					int w = pw - 130;
					g.fill(px + 20, y + 28, px + 20 + w, y + 30, 0xFF0A1424);
					g.fill(px + 20, y + 28, px + 20 + w * (xp - base) / (10 * n), y + 30, 0xFFB27CFF);
				}
			}
			texto(g, info, px + 20, y + 17, 0xFF8FB8D0);
		}
	}

	private void barra(GuiGraphicsExtractor g, String nome, float valor, float max, int x, int y, int w, int cor) {
		texto(g, nome + "  " + (int) Math.ceil(valor) + " / " + (int) max, x, y, 0xFFFFFFFF);
		g.fill(x, y + 11, x + w, y + 18, 0xFF0A1424);
		int cheio = (int) ((w - 2) * Math.min(1.0F, valor / max));
		g.fill(x + 1, y + 12, x + 1 + cheio, y + 17, cor);
		g.fill(x + 1, y + 12, x + 1 + cheio, y + 13, 0x60FFFFFF);
		g.outline(x, y + 11, w, 7, 0xFF2A6C99);
	}

	private static int corDoRank(int rank) {
		int[] cores = {0xFFB0B8C0, 0xFF6FE38A, 0xFF4FD6E8, 0xFF5A8CFF, 0xFFB270FF, 0xFFFFC64A, 0xFFFF8A3D, 0xFFFF4D5E, 0xFFFF66E0};
		return cores[rank];
	}

	private void texto(GuiGraphicsExtractor g, String s, int x, int y, int cor) {
		g.text(font, s, x, y, cor, true);
	}

	private void centrado(GuiGraphicsExtractor g, String s, int cx, int y, int cor) {
		texto(g, s, cx - font.width(s) / 2, y, cor);
	}

	private void grande(GuiGraphicsExtractor g, String s, int cx, int y, float escala, int cor) {
		Matrix3x2fStack m = g.pose();
		m.pushMatrix();
		m.translate(cx, y);
		m.scale(escala, escala);
		centrado(g, s, 0, 0, cor);
		m.popMatrix();
	}
}
