package despertar.client;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import despertar.AcaoPayload;
import despertar.Despertar;

public class DespertarClient implements ClientModInitializer {
	static KeyMapping teclaMenu;

	@Override
	public void onInitializeClient() {
		KeyMapping.Category categoria = KeyMapping.Category.register(Despertar.id("poderes"));
		KeyMapping menu = tecla("menu", InputConstants.KEY_M, categoria);
		teclaMenu = menu;
		Aspeto.registar();
		KeyMapping[] magias = {
				tecla("magia1", InputConstants.KEY_R, categoria),
				tecla("magia2", InputConstants.KEY_G, categoria),
				tecla("magia3", InputConstants.KEY_V, categoria),
				tecla("magia4", InputConstants.KEY_B, categoria)
		};

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (menu.consumeClick()) {
				if (client.player != null) client.gui.setScreen(new SistemaScreen());
			}
			for (int i = 0; i < magias.length; i++) {
				while (magias[i].consumeClick()) {
					if (client.player != null) ClientPlayNetworking.send(new AcaoPayload(i + 1));
				}
			}
		});
	}

	private static KeyMapping tecla(String nome, int codigo, KeyMapping.Category categoria) {
		return KeyMappingHelper.registerKeyMapping(
				new KeyMapping("key.despertar." + nome, InputConstants.Type.KEYBOARD, codigo, categoria));
	}
}
