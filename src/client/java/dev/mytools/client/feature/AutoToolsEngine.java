package dev.mytools.client.feature;

import dev.mytools.config.AutoToolsSettings;
import dev.mytools.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Client-side tick loop for the Auto Tools module. Every client tick starts by looking at
 * the block the player is targeting; when a better hotbar tool exists the selected slot
 * is switched before the vanilla mining logic runs for that tick.
 */
public final class AutoToolsEngine {
	private static int originalSlot = -1;
	private static int switchedSlot = -1;
	private static boolean wasAttackDown;
	private static int pendingDelay = -1;
	private static int pendingSlot = -1;

	private AutoToolsEngine() {
	}

	public static void onStartTick(Minecraft client) {
		AutoToolsSettings settings = ModConfig.get().autoTools;
		LocalPlayer player = client.player;

		if (player == null || client.level == null || client.gameMode == null) {
			reset();
			return;
		}
		if (client.gui.screen() != null) return;

		if (!settings.enabled) {
			restoreOriginal(player, settings);
			reset();
			return;
		}

		int currentSlot = player.getInventory().getSelectedSlot();
		if (switchedSlot != -1 && currentSlot != switchedSlot) {
			// The player picked a slot by hand - stop tracking our old switch.
			switchedSlot = -1;
			originalSlot = -1;
			pendingDelay = -1;
			pendingSlot = -1;
		}

		boolean attackDown = client.options.keyAttack.isDown();

		if (settings.switchBack && wasAttackDown && !attackDown && originalSlot != -1) {
			setSelectedSlot(player, originalSlot);
			originalSlot = -1;
			switchedSlot = -1;
			pendingDelay = -1;
			pendingSlot = -1;
			wasAttackDown = false;
			return;
		}
		wasAttackDown = attackDown;

		if (!attackDown && !client.gameMode.isDestroying()) {
			pendingDelay = -1;
			pendingSlot = -1;
			return;
		}

		BlockState state = targetState(client);
		if (state == null) return;

		int bestSlot = ToolSelector.findBestSlot(player, state, settings);
		if (bestSlot == -1 || bestSlot == currentSlot) {
			pendingDelay = -1;
			pendingSlot = -1;
			ItemStack current = player.getInventory().getSelectedItem();
			if (settings.antiBreak && ToolSelector.isBelowDurabilityThreshold(current, settings.breakDurability)) {
				client.options.keyAttack.setDown(false);
			}
			return;
		}

		if (settings.switchDelay <= 0) {
			switchTo(player, bestSlot, settings);
			return;
		}

		if (pendingSlot == bestSlot) {
			pendingDelay--;
		} else {
			pendingSlot = bestSlot;
			pendingDelay = settings.switchDelay;
		}
		if (pendingDelay <= 0) {
			switchTo(player, bestSlot, settings);
			pendingDelay = -1;
			pendingSlot = -1;
		}
	}

	private static void switchTo(LocalPlayer player, int slot, AutoToolsSettings settings) {
		int currentSlot = player.getInventory().getSelectedSlot();
		if (settings.switchBack && originalSlot == -1) originalSlot = currentSlot;

		setSelectedSlot(player, slot);
		switchedSlot = slot;
	}

	/**
	 * Called from Fabric's ClientPreAttackCallback immediately before a left-click attack
	 * is handled. Switches to the highest scoring sword (or axe) for the targeted entity.
	 */
	public static void onPreAttack(Minecraft client, LocalPlayer player) {
		AutoToolsSettings settings = ModConfig.get().autoTools;
		if (player == null || client.level == null || client.gui.screen() != null) return;
		if (!settings.enabled || !settings.attackEnabled) return;
		if (!(client.hitResult instanceof EntityHitResult hit)) return;

		Entity target = hit.getEntity();
		if (target == null) return;

		int bestSlot = ToolSelector.findBestWeaponSlot(player, target, settings);
		if (bestSlot == -1 || bestSlot == player.getInventory().getSelectedSlot()) return;

		switchTo(player, bestSlot, settings);
		wasAttackDown = true;
	}

	private static void restoreOriginal(LocalPlayer player, AutoToolsSettings settings) {
		if (settings.switchBack && originalSlot != -1) {
			setSelectedSlot(player, originalSlot);
		}
	}

	/** Same path as a vanilla hotbar slot press, plus the carried-item packet vanilla sends. */
	private static void setSelectedSlot(LocalPlayer player, int slot) {
		player.getInventory().setSelectedSlot(slot);
		if (player.connection != null) {
			player.connection.send(new ServerboundSetCarriedItemPacket(slot));
		}
	}

	public static BlockState targetState(Minecraft client) {
		if (client.hitResult == null || client.hitResult.getType() != HitResult.Type.BLOCK) return null;
		if (!(client.hitResult instanceof BlockHitResult hit)) return null;
		BlockState state = client.level.getBlockState(hit.getBlockPos());
		return state.isAir() ? null : state;
	}

	public static void reset() {
		originalSlot = -1;
		switchedSlot = -1;
		wasAttackDown = false;
		pendingDelay = -1;
		pendingSlot = -1;
	}
}
