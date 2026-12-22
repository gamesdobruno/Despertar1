package despertar.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class BotaoNeon extends AbstractWidget {
	private final Runnable acao;
	private final boolean selecionado;

	public BotaoNeon(int x, int y, int w, int h, String texto, boolean selecionado, Runnable acao) {
		super(x, y, w, h, Component.literal(texto));
		this.selecionado = selecionado;
		this.acao = acao;
	}

	@Override
	public void onClick(MouseButtonEvent event, boolean doubleClick) {
		acao.run();
	}

	@Override
	protected void extractWidgetRenderState(GuiGraphicsExtractor g) {
		boolean aceso = selecionado || isHovered();
		int x = getX(), y = getY();
		// sombra: dá volume ao botão
		g.fill(x + 3, y + 3, x + width + 3, y + height + 3, 0x90000510);
		g.fillGradient(x, y, x + width, y + height, aceso ? 0xF01C6FA8 : 0xF00E2745, aceso ? 0xF00B3560 : 0xF0071226);
		g.outline(x, y, width, height, aceso ? 0xFF8FF3FF : 0xFF2A6C99);
		var fonte = Minecraft.getInstance().font;
		g.text(fonte, getMessage(), x + (width - fonte.width(getMessage())) / 2, y + (height - 8) / 2,
				aceso ? 0xFFFFFFFF : 0xFFA9D8F0, true);
	}

	@Override
	protected void updateWidgetNarration(NarrationElementOutput output) {
	}
}
