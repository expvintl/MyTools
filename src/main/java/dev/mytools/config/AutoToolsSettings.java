package dev.mytools.config;

/**
 * User-facing settings for the Auto Tools module. All fields are persisted as JSON
 * by {@link ModConfig} and are editable from the Auto Tools page of the menu.
 */
public final class AutoToolsSettings {
	public boolean enabled = true;

	/** Extra score (0-100) given in proportion to the remaining durability of a tool. */
	public int durabilityWeight = 30;

	/** Multiplier in percent for enchantment-level score contributions. */
	public int enchantmentWeight = 100;

	public EnchantPreference prefer = EnchantPreference.FORTUNE;
	public boolean silkTouchForEnderChest = true;
	public boolean fortuneForOresCrops = false;

	public boolean antiBreak = false;
	public int breakDurability = 10;

	public boolean switchBack = false;
	public int switchDelay = 0;

	public boolean attackEnabled = true;
	public boolean attackIncludeAxes = true;

	public static AutoToolsSettings defaults() {
		return new AutoToolsSettings();
	}

	public void resetToDefaults() {
		AutoToolsSettings d = defaults();
		enabled = d.enabled;
		durabilityWeight = d.durabilityWeight;
		enchantmentWeight = d.enchantmentWeight;
		prefer = d.prefer;
		silkTouchForEnderChest = d.silkTouchForEnderChest;
		fortuneForOresCrops = d.fortuneForOresCrops;
		antiBreak = d.antiBreak;
		breakDurability = d.breakDurability;
		switchBack = d.switchBack;
		switchDelay = d.switchDelay;
		attackEnabled = d.attackEnabled;
		attackIncludeAxes = d.attackIncludeAxes;
	}

	public void sanitize() {
		durabilityWeight = clamp(durabilityWeight, 0, 100);
		enchantmentWeight = clamp(enchantmentWeight, 0, 100);
		breakDurability = clamp(breakDurability, 0, 100);
		switchDelay = clamp(switchDelay, 0, 40);
		if (prefer == null) prefer = EnchantPreference.FORTUNE;
	}

	private static int clamp(int value, int min, int max) {
		return Math.max(min, Math.min(max, value));
	}

	public enum EnchantPreference {
		NONE,
		FORTUNE,
		SILK_TOUCH
	}
}
