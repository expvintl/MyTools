package dev.mytools.client.feature;

import dev.mytools.client.mixin.FishingHookAccessor;
import dev.mytools.config.AutoFishSettings;
import dev.mytools.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Auto Fish reels in a bite and recasts afterwards. It never starts fishing by
 * itself: the player must cast the rod once, and only the rod currently held
 * (main hand, then off hand) is used.
 */
public final class AutoFishEngine {
	private enum State { IDLE, WAITING_FOR_BITE, WAITING_TO_REEL, WAITING_TO_RECAST, WAITING_FOR_BOBBER }

	private static State state = State.IDLE;
	private static double castDelayLeft;
	private static double catchDelayLeft;

	private AutoFishEngine() {
	}

	public static void onStartTick(Minecraft client) {
		AutoFishSettings settings = ModConfig.get().autoFish;
		LocalPlayer player = client.player;

		if (player == null || client.level == null || client.gameMode == null) {
			reset();
			return;
		}
		if (client.gui.screen() != null) return;

		if (!settings.enabled) {
			reset();
			return;
		}

		if (player.fishing != null) {
			handleBobber(client, player, settings);
		} else {
			handleNoBobber(client, player, settings);
		}
	}

	private static void handleBobber(Minecraft client, LocalPlayer player, AutoFishSettings settings) {
		if (state == State.WAITING_TO_RECAST) return;
		if (state == State.WAITING_FOR_BOBBER) state = State.WAITING_FOR_BITE;
		if (state == State.IDLE) state = State.WAITING_FOR_BITE;

		switch (state) {
			case WAITING_FOR_BITE -> {
				if (player.fishing.getHookedIn() != null) {
					reel(client, player, settings);
					return;
				}
				if (((FishingHookAccessor) player.fishing).mytools$hasCaughtFish()) {
					catchDelayLeft = randomizeDelay(settings.catchDelay, settings.catchDelayVariance);
					state = State.WAITING_TO_REEL;
				}
			}
			case WAITING_TO_REEL -> {
				if (player.fishing.getHookedIn() != null) {
					reel(client, player, settings);
					return;
				}
				if (catchDelayLeft > 0) {
					catchDelayLeft--;
					return;
				}
				reel(client, player, settings);
			}
			default -> {
			}
		}
	}

	private static void handleNoBobber(Minecraft client, LocalPlayer player, AutoFishSettings settings) {
		if (state == State.WAITING_TO_RECAST) {
			if (!hasUsableHeldRod(player, settings)) {
				reset();
				return;
			}
			if (castDelayLeft > 0) {
				castDelayLeft--;
				return;
			}

			if (useHeldRod(client, player, settings)) {
				state = State.WAITING_FOR_BOBBER;
			} else {
				reset();
			}
			return;
		}

		if (state == State.WAITING_FOR_BOBBER) {
			if (!hasUsableHeldRod(player, settings)) reset();
			return;
		}

		reset();
	}

	private static void reel(Minecraft client, LocalPlayer player, AutoFishSettings settings) {
		if (useHeldRod(client, player, settings)) {
			castDelayLeft = randomizeDelay(settings.castDelay, settings.castDelayVariance);
			state = State.WAITING_TO_RECAST;
		} else {
			reset();
		}
	}

	private static boolean useHeldRod(Minecraft client, LocalPlayer player, AutoFishSettings settings) {
		if (isUsableRod(player.getMainHandItem(), settings)) {
			client.gameMode.useItem(player, InteractionHand.MAIN_HAND);
			return true;
		}
		if (isUsableRod(player.getOffhandItem(), settings)) {
			client.gameMode.useItem(player, InteractionHand.OFF_HAND);
			return true;
		}
		return false;
	}

	private static boolean hasUsableHeldRod(LocalPlayer player, AutoFishSettings settings) {
		return isUsableRod(player.getMainHandItem(), settings) || isUsableRod(player.getOffhandItem(), settings);
	}

	private static boolean isUsableRod(ItemStack stack, AutoFishSettings settings) {
		if (!(stack.getItem() instanceof FishingRodItem)) return false;
		return !settings.antiBreak || stack.getDamageValue() != stack.getMaxDamage() - 1;
	}

	private static double randomizeDelay(int delay, int variance) {
		if (variance <= 0) return delay;
		double normal = Math.max(-3.0, Math.min(3.0, ThreadLocalRandom.current().nextGaussian()));
		return Math.max(1, delay + (int) Math.round(normal / 3.0 * variance));
	}

	public static void reset() {
		state = State.IDLE;
		castDelayLeft = 0;
		catchDelayLeft = 0;
	}
}
