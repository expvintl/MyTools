package dev.mytools.client.mixin;

import dev.mytools.client.feature.FallPredictionEngine;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * When Fall Prediction decides that continuing the current movement would be dangerous,
 * zero the local movement input for this tick. No position or velocity is modified, so
 * the server still receives normal player movement input and computes movement itself.
 */
@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
	@Inject(method = "applyInput", at = @At("HEAD"), cancellable = true)
	private void mytools$suppressMovementInput(CallbackInfo ci) {
		if (!FallPredictionEngine.shouldSuppressMovement()) return;

		LocalPlayer self = (LocalPlayer) (Object) this;
		self.xxa = 0.0F;
		self.zza = 0.0F;
		self.setJumping(false);
		ci.cancel();
	}
}
