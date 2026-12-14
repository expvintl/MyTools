package dev.mytools.client.mixin;

import dev.mytools.client.feature.FallPredictionEngine;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.network.protocol.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hook every outgoing packet to apply NoFall packet mode before it is sent. */
@Mixin(ClientCommonPacketListenerImpl.class)
public abstract class ClientCommonPacketListenerMixin {
	@Inject(method = "send(Lnet/minecraft/network/protocol/Packet;)V", at = @At("HEAD"))
	private void mytools$onSendPacket(Packet<?> packet, CallbackInfo ci) {
		FallPredictionEngine.onOutgoingPacket(packet);
	}
}
