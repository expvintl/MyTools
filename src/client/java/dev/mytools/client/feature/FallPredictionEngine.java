package dev.mytools.client.feature;

import dev.mytools.client.mixin.ServerboundMovePlayerPacketAccessor;
import dev.mytools.config.FallPredictionSettings;
import dev.mytools.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Fall Prediction: uses the player's movement input to look roughly one block ahead,
 * finds the first landing surface below that column and predicts the real fall damage
 * (including feather falling / protection enchantments and resistance, but respecting
 * that vanilla fall damage bypasses armor points).
 */
public final class FallPredictionEngine {
	private static boolean forcedSneak;
	private static int releaseGraceTicks;
	private static boolean suppressMovement;
	private static boolean guardArmed;
	private static double guardDirX;
	private static double guardDirZ;

	private FallPredictionEngine() {
	}

	public static void onStartTick(Minecraft client) {
		FallPredictionSettings settings = ModConfig.get().fallPrediction;
		LocalPlayer player = client.player;

		if (player == null || client.level == null || client.gameMode == null) {
			stopForcedSneak(client);
			return;
		}
		if (!settings.enabled || player.isCreative() || player.isSpectator() || player.isFallFlying()) {
			stopForcedSneak(client);
			return;
		}
		if (settings.mode == FallPredictionSettings.AntiFallMode.NO_FALL_PACKET) {
			stopForcedSneak(client);
			return;
		}
		if (client.gui.screen() != null) return;

		if (!player.onGround() || player.hasEffect(MobEffects.SLOW_FALLING) || player.hasEffect(MobEffects.LEVITATION)) {
			stopForcedSneak(client);
			return;
		}

		double[] direction = inputDirection(player);
		if (direction == null) {
			stopForcedSneak(client);
			return;
		}

		if (guardArmed && direction[0] * guardDirX + direction[1] * guardDirZ < 0.35) {
			guardArmed = false;
		}

		boolean dangerous = guardArmed;
		if (!dangerous && isSteppingOffEdge(client, player, direction[0], direction[1])) {
			Prediction straight = predictLookahead(client, player, direction[0], direction[1], settings.lookahead);
			Prediction ballistic = settings.trajectoryPrediction ? predictTrajectory(client, player) : null;
			dangerous = isDangerous(straight, settings) || isDangerous(ballistic, settings);
			if (dangerous) {
				guardArmed = true;
				guardDirX = direction[0];
				guardDirZ = direction[1];
			}
		}

		if (dangerous) {
			releaseGraceTicks = 8;
			if (!client.options.keyShift.isDown()) {
				client.options.keyShift.setDown(true);
				forcedSneak = true;
			}
		} else if (forcedSneak) {
			if (releaseGraceTicks > 0) {
				releaseGraceTicks--;
			} else {
				client.options.keyShift.setDown(false);
				forcedSneak = false;
			}
		} else {
			releaseGraceTicks = 0;
			guardArmed = false;
		}

		// Suppress movement through LocalPlayer.applyInput() instead of touching the
		// player position. The server still receives a normal, legal movement input.
		suppressMovement = dangerous || forcedSneak;
	}

	public static boolean shouldSuppressMovement() {
		return suppressMovement;
	}

	/**
	 * NoFall packet mode, based on Meteor Client's NoFall (Packet mode):
	 * while falling fast, mark the outgoing movement packet as onGround so the server
	 * resets fall distance. No position is modified.
	 */
	public static void onOutgoingPacket(Packet<?> packet) {
		if (!(packet instanceof ServerboundMovePlayerPacket move)) return;

		FallPredictionSettings settings = ModConfig.get().fallPrediction;
		if (!settings.enabled || settings.mode != FallPredictionSettings.AntiFallMode.NO_FALL_PACKET) return;

		Minecraft client = Minecraft.getInstance();
		LocalPlayer player = client.player;
		if (player == null) return;
		if (player.isCreative() || player.isSpectator() || player.isFallFlying()) return;
		if (player.getMainHandItem().getItem() instanceof MaceItem) return;
		if (player.getDeltaMovement().y > -0.5) return;

		((ServerboundMovePlayerPacketAccessor) move).mytools$setOnGround(true);
	}

	private static boolean isDangerous(Prediction prediction, FallPredictionSettings settings) {
		return prediction != null && (prediction.lethal() || prediction.damage() >= settings.damageThreshold);
	}

	/** Converts ClientInput's local (left, forward) vector to a normalised world-space (x, z) direction. */
	private static double[] inputDirection(LocalPlayer player) {
		Vec2 move = player.input.getMoveVector();
		if (move.lengthSquared() < 1.0E-6F) return null;

		double sin = Math.sin(Math.toRadians(player.getYRot()));
		double cos = Math.cos(Math.toRadians(player.getYRot()));
		double dx = move.x * cos - move.y * sin;
		double dz = move.y * cos + move.x * sin;

		double length = Math.sqrt(dx * dx + dz * dz);
		if (length < 1.0E-6) return null;
		return new double[]{dx / length, dz / length};
	}

	/**
	 * True only at the moment the player's next movement step would leave ground support.
	 * This delays the sneak/movement suppression until the edge instead of acting blocks early.
	 */
	private static boolean isSteppingOffEdge(Minecraft client, LocalPlayer player, double dx, double dz) {
		double speed = Math.hypot(player.getDeltaMovement().x, player.getDeltaMovement().z);
		// Account for the short braking distance after the input is released. Keep the
		// normal walking trigger tight and give sprinting extra anticipation.
		double step = Math.max(0.12, speed);
		if (player.isSprinting()) step = Math.max(step, speed * 2.5 + 0.15);
		step = Math.min(1.2, step);
		double nx = player.getX() + dx * step;
		double nz = player.getZ() + dz * step;
		return !collides(client, player, nx, player.getY() - 0.05, nz, player.getBbWidth() / 2.0, player.getBbHeight());
	}

	private static Prediction predictLookahead(Minecraft client, LocalPlayer player, double dx, double dz, double lookahead) {
		double targetX = player.getX() + dx * lookahead;
		double targetZ = player.getZ() + dz * lookahead;

		BlockPos start = BlockPos.containing(targetX, player.getY() - 0.01, targetZ);
		int bx = start.getX();
		int bz = start.getZ();

		for (int y = start.getY(); y >= client.level.getMinY(); y--) {
			BlockPos pos = new BlockPos(bx, y, bz);
			BlockState state = client.level.getBlockState(pos);

			if (state.getFluidState().getType() == Fluids.WATER) return null;

			VoxelShape shape = state.getCollisionShape(client.level, pos);
			if (shape.isEmpty()) continue;

			double landingY = y + shape.max(Direction.Axis.Y);
			double fallDistance = player.getY() - landingY;
			if (fallDistance <= 0.0) return null;

			float damage = calculateFallDamage(player, fallDistance);
			double remaining = player.getHealth() + player.getAbsorptionAmount() - damage;
			return new Prediction(fallDistance, damage, remaining, remaining <= 0.0);
		}

		// No floor at all (void): always treat as lethal.
		return new Prediction(player.getY() - client.level.getMinY(), Float.POSITIVE_INFINITY, 0.0, true);
	}

	/**
	 * Parabolic simulation of the player's current velocity using Minecraft's gravity and
	 * air drag, with a small look-ahead budget so it triggers shortly before the edge.
	 */
	private static Prediction predictTrajectory(Minecraft client, LocalPlayer player) {
		Vec3 movement = player.getDeltaMovement();
		double x = player.getX();
		double y = player.getY();
		double z = player.getZ();
		double vx = movement.x;
		double vy = movement.y;
		double vz = movement.z;

		if (Math.abs(vx) + Math.abs(vz) < 1.0E-4) return null;

		double halfWidth = player.getBbWidth() / 2.0;
		double height = player.getBbHeight();
		double gravity = player.getAttributeValue(Attributes.GRAVITY);
		float airModifier = (float) player.getAttributeValue(Attributes.AIR_DRAG_MODIFIER);
		double airDrag = clamp(1.0 - (1.0 - 0.91) * airModifier, 0.0, 1.0);
		double verticalDrag = clamp(1.0 - (1.0 - 0.98) * airModifier, 0.0, 1.0);

		boolean falling = false;
		double fallStartY = 0.0;
		double startX = x;
		double startZ = z;

		// Enough to stop the player before a nearby edge, not to predict the whole world.
		for (int tick = 0; tick < 40; tick++) {
			double nx = x + vx;
			if (!collides(client, player, nx, y, z, halfWidth, height)) x = nx;
			else vx = 0.0;

			double nz = z + vz;
			if (!collides(client, player, x, y, nz, halfWidth, height)) z = nz;
			else vz = 0.0;

			if (isWaterAt(client, x, y + 0.1, z)) return null;

			if (!falling) {
				// A tiny downward probe tells us whether any floor is still under the player.
				boolean supported = collides(client, player, x, y - 0.05, z, halfWidth, height);
				if (!supported) {
					falling = true;
					fallStartY = y;
				} else {
					vy = 0.0;
					continue;
				}
			}

			double nextY = y + vy;
			if (vy < 0.0) {
				int steps = Math.max(1, (int) Math.ceil(-vy / 0.2));
				double step = (nextY - y) / steps;
				boolean landed = false;
				for (int i = 0; i < steps; i++) {
					double candidate = y + step;
					if (collides(client, player, x, candidate, z, halfWidth, height)) {
						double contact = findContact(client, player, x, y, candidate, z, halfWidth, height);
						double fallDistance = fallStartY - contact;
						y = contact;
						landed = true;
						if (fallDistance <= 0.0) return null;
						float damage = calculateFallDamage(player, fallDistance);
						double remaining = player.getHealth() + player.getAbsorptionAmount() - damage;
						return new Prediction(fallDistance, damage, remaining, remaining <= 0.0);
					}
					y = candidate;
					if (isWaterAt(client, x, y, z)) return null;
				}
				if (!landed) {
					vy = (vy - gravity) * verticalDrag;
					vx *= airDrag;
					vz *= airDrag;
				}
			} else {
				if (!collides(client, player, x, nextY, z, halfWidth, height)) y = nextY;
				else vy = 0.0;
				vy = (vy - gravity) * verticalDrag;
				vx *= airDrag;
				vz *= airDrag;
			}

			if (y < client.level.getMinY() - 1) {
				return new Prediction(fallStartY - client.level.getMinY(), Float.POSITIVE_INFINITY, 0.0, true);
			}
			if (Math.abs(x - startX) + Math.abs(z - startZ) > 4.0) return null;
		}
		return null;
	}

	private static boolean collides(Minecraft client, LocalPlayer player, double x, double y, double z, double halfWidth, double height) {
		AABB box = new AABB(
				x - halfWidth + 1.0E-7, y, z - halfWidth + 1.0E-7,
				x + halfWidth - 1.0E-7, y + height, z + halfWidth - 1.0E-7
		);
		return !client.level.noCollision(player, box);
	}

	private static double findContact(Minecraft client, LocalPlayer player, double x, double freeY, double blockedY, double z, double halfWidth, double height) {
		double lo = blockedY;
		double hi = freeY;
		for (int i = 0; i < 8; i++) {
			double mid = (lo + hi) * 0.5;
			if (collides(client, player, x, mid, z, halfWidth, height)) lo = mid;
			else hi = mid;
		}
		return hi;
	}

	private static boolean isWaterAt(Minecraft client, double x, double y, double z) {
		BlockPos pos = BlockPos.containing(x, y, z);
		return client.level.getBlockState(pos).getFluidState().getType() == Fluids.WATER;
	}

	private static double clamp(double value, double min, double max) {
		return Math.max(min, Math.min(max, value));
	}

	/**
	 * Mirrors LivingEntity.calculateFallDamage + getDamageAfterMagicAbsorb for the FALL
	 * damage type: armor points do NOT apply (minecraft:fall is in bypasses_armor), but
	 * Protection / Feather Falling enchantment points and Resistance do.
	 */
	public static float calculateFallDamage(LocalPlayer player, double fallDistance) {
		double safeFallDistance = player.getAttributeValue(Attributes.SAFE_FALL_DISTANCE);
		double fallDamageMultiplier = player.getAttributeValue(Attributes.FALL_DAMAGE_MULTIPLIER);
		double power = fallDistance + 1.0E-6 - safeFallDistance;
		if (power <= 0.0) return 0.0F;

		int raw = (int) Math.floor(power * fallDamageMultiplier);
		if (raw <= 0) return 0.0F;

		float damage = raw;

		MobEffectInstance resistance = player.getEffect(MobEffects.RESISTANCE);
		if (resistance != null) {
			int reduction = (resistance.getAmplifier() + 1) * 5;
			damage = Math.max(0.0F, damage * (25 - reduction) / 25.0F);
		}
		if (damage <= 0.0F) return 0.0F;

		float enchantProtection = getEnchantmentProtection(player);
		if (enchantProtection > 0.0F) {
			damage = net.minecraft.world.damagesource.CombatRules.getDamageAfterMagicAbsorb(damage, enchantProtection);
		}
		return damage;
	}

	/** Vanilla protection points: Protection 1/level, Feather Falling 3/level, capped at 20. */
	private static float getEnchantmentProtection(LocalPlayer player) {
		float total = 0.0F;
		for (EquipmentSlot slot : EquipmentSlot.values()) {
			ItemStack stack = player.getItemBySlot(slot);
			if (stack.isEmpty()) continue;
			total += enchantLevel(stack, Enchantments.PROTECTION);
			total += enchantLevel(stack, Enchantments.FEATHER_FALLING) * 3.0F;
		}
		return Math.min(20.0F, total);
	}

	private static int enchantLevel(ItemStack stack, net.minecraft.resources.ResourceKey<Enchantment> enchantment) {
		for (var entry : stack.getEnchantments().entrySet()) {
			if (entry.getKey().is(enchantment)) return entry.getIntValue();
		}
		return 0;
	}

	private static void stopForcedSneak(Minecraft client) {
		if (forcedSneak) {
			client.options.keyShift.setDown(false);
			forcedSneak = false;
		}
		releaseGraceTicks = 0;
		suppressMovement = false;
		guardArmed = false;
	}

	public static void reset() {
		forcedSneak = false;
		releaseGraceTicks = 0;
		suppressMovement = false;
		guardArmed = false;
	}

	private record Prediction(double fallDistance, float damage, double remainingHealth, boolean lethal) {
	}
}
