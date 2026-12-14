package dev.mytools.config;

/** User-facing settings for the Auto Fish module. */
public final class AutoFishSettings {
	public boolean enabled = true;
	public boolean antiBreak = true;

	public int castDelay = 14;
	public int castDelayVariance = 0;
	public int catchDelay = 6;
	public int catchDelayVariance = 0;

	public void resetToDefaults() {
		AutoFishSettings d = new AutoFishSettings();
		enabled = d.enabled;
		antiBreak = d.antiBreak;
		castDelay = d.castDelay;
		castDelayVariance = d.castDelayVariance;
		catchDelay = d.catchDelay;
		catchDelayVariance = d.catchDelayVariance;
	}

	public void sanitize() {
		castDelay = clamp(castDelay, 1, 60);
		castDelayVariance = clamp(castDelayVariance, 0, 30);
		catchDelay = clamp(catchDelay, 1, 20);
		catchDelayVariance = clamp(catchDelayVariance, 0, 10);
	}

	private static int clamp(int value, int min, int max) {
		return Math.max(min, Math.min(max, value));
	}
}
