package despertar;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** 0 = iniciar a provação; 1 a 4 = magia; 10+ = caçar vilão; 20+ = sombra; 30 = roleta; 31+ = arma de missão. */
public record AcaoPayload(int acao) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<AcaoPayload> TYPE = new CustomPacketPayload.Type<>(Despertar.id("acao"));
	public static final StreamCodec<RegistryFriendlyByteBuf, AcaoPayload> CODEC =
			StreamCodec.composite(ByteBufCodecs.VAR_INT, AcaoPayload::acao, AcaoPayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
