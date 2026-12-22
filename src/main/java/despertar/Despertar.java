package despertar;

import net.minecraft.resources.Identifier;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public class Despertar implements ModInitializer {
	public static final String MODID = "despertar";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MODID, path);
	}

	@Override
	public void onInitialize() {
		Dados.init();
		Entidades.init();
		Armas.init();
		ServerLivingEntityEvents.AFTER_DEATH.register(Invocacoes::morte);
		PayloadTypeRegistry.serverboundPlay().register(AcaoPayload.TYPE, AcaoPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(AcaoPayload.TYPE, (payload, context) -> {
			int a = payload.acao();
			if (a == 0) Provacao.iniciar(context.player());
			else if (a == 30) Armas.girar(context.player());
			else if (a >= 31) Armas.receber(context.player(), a - 31);
			else if (a >= 20) Invocacoes.alternar(context.player(), a - 20);
			else if (a >= 10) Invocacoes.cacar(context.player(), a - 10);
			else Magias.lancar(context.player(), a - 1);
		});
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			Provacao.tick();
			Magias.regenerar(server.getPlayerList().getPlayers());
		});
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
			Provacao.cancelar(handler.getPlayer());
			Invocacoes.recolher(handler.getPlayer());
		});
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
			Provacao.limpar();
			Magias.limpar();
			Invocacoes.limpar();
		});
	}
}
