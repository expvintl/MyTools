package dev.mytools.client.feature;

import dev.mytools.config.AutoToolsSettings;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.BambooSaplingBlock;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Scores the tools in a player's hotbar for a block, following the idea of Meteor Client's
 * Auto Tool module: the block's own destroy speed dominates (x1000), enchantment levels add
 * a small tie-break bonus, and the remaining durability can add a configurable bonus.
 */
public final class ToolSelector {
	private ToolSelector() {
	}

	/** Returns the candidate's score, or -1 when the stack should not be used for this block. */
	public static double score(ItemStack stack, BlockState state, AutoToolsSettings settings) {
		if (stack.isEmpty() || !isTool(stack)) return -1;

		boolean swordOnBamboo = stack.is(ItemTags.SWORDS)
				&& (state.getBlock() instanceof BambooStalkBlock || state.getBlock() instanceof BambooSaplingBlock);
		boolean shearsOnLeaves = stack.getItem() instanceof ShearsItem
				&& (state.getBlock() instanceof LeavesBlock || state.is(BlockTags.WOOL));

		if (!stack.isCorrectToolForDrops(state) && !swordOnBamboo && !shearsOnLeaves) return -1;

		if (settings.silkTouchForEnderChest
				&& state.getBlock() == Blocks.ENDER_CHEST
				&& enchantLevel(stack, Enchantments.SILK_TOUCH) <= 0) {
			return -1;
		}

		if (settings.fortuneForOresCrops
				&& isFortunable(state.getBlock())
				&& enchantLevel(stack, Enchantments.FORTUNE) <= 0) {
			return -1;
		}

		if (settings.antiBreak && isBelowDurabilityThreshold(stack, settings.breakDurability)) return -1;

		double score = stack.getDestroySpeed(state) * 1000.0;
		double enchantMultiplier = settings.enchantmentWeight / 100.0;
		score += enchantMultiplier * (
				enchantLevel(stack, Enchantments.EFFICIENCY)
						+ enchantLevel(stack, Enchantments.UNBREAKING)
						+ enchantLevel(stack, Enchantments.MENDING)
		);

		if (settings.prefer == AutoToolsSettings.EnchantPreference.FORTUNE) {
			score += enchantMultiplier * enchantLevel(stack, Enchantments.FORTUNE);
		} else if (settings.prefer == AutoToolsSettings.EnchantPreference.SILK_TOUCH) {
			score += enchantMultiplier * enchantLevel(stack, Enchantments.SILK_TOUCH);
		}

		double remainingRatio = remainingDurabilityRatio(stack);
		score += settings.durabilityWeight * remainingRatio;

		if (swordOnBamboo) score += 9000.0;
		return score;
	}

	public static int findBestSlot(net.minecraft.world.entity.player.Player player, BlockState state, AutoToolsSettings settings) {
		int bestSlot = -1;
		double bestScore = -1;

		for (int i = 0; i < 9; i++) {
			ItemStack stack = player.getInventory().getItem(i);
			if (stack.isEmpty()) continue;

			double score = score(stack, state, settings);
			if (score > bestScore) {
				bestScore = score;
				bestSlot = i;
			}
		}
		return bestSlot;
	}

	/** Returns a weapon score for attacking {@code target}, or -1 when the stack is not a weapon. */
	public static double weaponScore(ItemStack stack, Entity target, AutoToolsSettings settings) {
		if (stack.isEmpty() || !isWeapon(stack, settings)) return -1;
		if (settings.antiBreak && isBelowDurabilityThreshold(stack, settings.breakDurability)) return -1;

		ItemAttributeModifiers modifiers = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
		double damage = modifiers.compute(Attributes.ATTACK_DAMAGE, 1.0, EquipmentSlot.MAINHAND);

		int sharpness = enchantLevel(stack, Enchantments.SHARPNESS);
		if (sharpness > 0) damage += 0.5 * sharpness + 0.5;

		if (target != null) {
			if (BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(target.getType()).is(EntityTypeTags.SENSITIVE_TO_SMITE)) {
				damage += 2.5 * enchantLevel(stack, Enchantments.SMITE);
			}
			if (BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(target.getType()).is(EntityTypeTags.SENSITIVE_TO_BANE_OF_ARTHROPODS)) {
				damage += 2.5 * enchantLevel(stack, Enchantments.BANE_OF_ARTHROPODS);
			}
		}

		double score = damage * 1000.0;
		double enchantMultiplier = settings.enchantmentWeight / 100.0;
		score += enchantMultiplier * (
				enchantLevel(stack, Enchantments.UNBREAKING)
						+ enchantLevel(stack, Enchantments.MENDING)
						+ enchantLevel(stack, Enchantments.KNOCKBACK)
						+ enchantLevel(stack, Enchantments.FIRE_ASPECT)
						+ enchantLevel(stack, Enchantments.LOOTING)
						+ enchantLevel(stack, Enchantments.SWEEPING_EDGE)
		);
		score += settings.durabilityWeight * remainingDurabilityRatio(stack);
		return score;
	}

	public static int findBestWeaponSlot(net.minecraft.world.entity.player.Player player, Entity target, AutoToolsSettings settings) {
		int bestSlot = -1;
		double bestScore = -1;

		for (int i = 0; i < 9; i++) {
			ItemStack stack = player.getInventory().getItem(i);
			if (stack.isEmpty()) continue;

			double score = weaponScore(stack, target, settings);
			if (score > bestScore) {
				bestScore = score;
				bestSlot = i;
			}
		}
		return bestSlot;
	}

	public static boolean isTool(ItemStack stack) {
		return stack.is(ItemTags.AXES) || stack.is(ItemTags.HOES) || stack.is(ItemTags.PICKAXES)
				|| stack.is(ItemTags.SHOVELS) || stack.getItem() instanceof ShearsItem;
	}

	public static boolean isWeapon(ItemStack stack, AutoToolsSettings settings) {
		return stack.is(ItemTags.SWORDS) || (settings.attackIncludeAxes && stack.is(ItemTags.AXES));
	}

	public static boolean isBelowDurabilityThreshold(ItemStack stack, int percent) {
		if (!stack.isDamageableItem() || stack.getMaxDamage() <= 0) return false;
		return (stack.getMaxDamage() - stack.getDamageValue()) * 100 < stack.getMaxDamage() * percent;
	}

	public static double remainingDurabilityRatio(ItemStack stack) {
		if (!stack.isDamageableItem() || stack.getMaxDamage() <= 0) return 1.0;
		return (double) (stack.getMaxDamage() - stack.getDamageValue()) / stack.getMaxDamage();
	}

	private static int enchantLevel(ItemStack stack, net.minecraft.resources.ResourceKey<net.minecraft.world.item.enchantment.Enchantment> enchantment) {
		for (var entry : stack.getEnchantments().entrySet()) {
			if (entry.getKey().is(enchantment)) return entry.getIntValue();
		}
		return 0;
	}

	private static boolean isFortunable(Block block) {
		if (block == Blocks.ANCIENT_DEBRIS) return false;
		if (block instanceof CropBlock) return true;
		var id = BuiltInRegistries.BLOCK.getKey(block);
		return id != null && id.getPath().contains("ore");
	}
}
