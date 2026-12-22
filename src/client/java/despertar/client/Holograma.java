package despertar.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** 3D desenhado por nós: pontos rodados e projetados em perspetiva. */
public class Holograma {
	private static final float[][] VERTICES = {{0, -1.45F, 0}, {1, 0, 0}, {0, 0, 1}, {-1, 0, 0}, {0, 0, -1}, {0, 1.45F, 0}};
	private static final int[][] ARESTAS = {{0, 1}, {0, 2}, {0, 3}, {0, 4}, {5, 1}, {5, 2}, {5, 3}, {5, 4}, {1, 2}, {2, 3}, {3, 4}, {4, 1}};

	public static void cristal(GuiGraphicsExtractor g, int cx, int cy, float raio, float t, int cor) {
		desenhar(g, cx, cy, raio, t, cor);
		desenhar(g, cx, cy, raio * 0.5F, -t * 1.8F, 0xFFFFFFFF);
	}

	private static void desenhar(GuiGraphicsExtractor g, int cx, int cy, float raio, float angulo, int cor) {
		int[][] p = new int[VERTICES.length][2];
		float[] z = new float[VERTICES.length];
		float cos = (float) Math.cos(angulo), sin = (float) Math.sin(angulo);
		for (int i = 0; i < VERTICES.length; i++) {
			float x = VERTICES[i][0] * cos - VERTICES[i][2] * sin;
			float prof = VERTICES[i][0] * sin + VERTICES[i][2] * cos;
			float y = VERTICES[i][1] + prof * 0.25F;
			float escala = raio * 3.5F / (3.5F + prof);
			p[i][0] = cx + Math.round(x * escala);
			p[i][1] = cy + Math.round(y * escala);
			z[i] = prof;
		}
		for (int[] a : ARESTAS) {
			boolean atras = z[a[0]] + z[a[1]] > 0.1F;
			linha(g, p[a[0]][0], p[a[0]][1], p[a[1]][0], p[a[1]][1], atras ? (cor & 0x00FFFFFF) | 0x55000000 : cor);
		}
	}

	/** Chão em grelha que foge para o horizonte. */
	public static void grelha(GuiGraphicsExtractor g, int cx, int topo, int meia, int altura, float t) {
		for (int i = -4; i <= 4; i++) {
			linha(g, cx + i * meia / 10, topo, cx + i * meia / 4, topo + altura, 0x7033BBEE);
		}
		for (int i = 0; i < 5; i++) {
			float f = ((i + (t * 0.5F) % 1.0F) / 5.0F);
			float q = f * f;
			int y = topo + Math.round(q * altura);
			int larg = Math.round(meia * (0.4F + 0.6F * q));
			g.fill(cx - larg, y, cx + larg, y + 1, 0x6033BBEE);
		}
	}

	public static void linha(GuiGraphicsExtractor g, int x0, int y0, int x1, int y1, int cor) {
		int passos = Math.max(1, Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0)));
		for (int i = 0; i <= passos; i++) {
			int x = x0 + (x1 - x0) * i / passos;
			int y = y0 + (y1 - y0) * i / passos;
			g.fill(x, y, x + 1, y + 1, cor);
		}
	}
}
