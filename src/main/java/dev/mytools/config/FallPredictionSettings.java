package dev.mytools.config;

/** User-facing settings for the Fall Prediction module. */
public final class FallPredictionSettings {
	public boolean enabled = true;
	public AntiFallMode mode = AntiFallMode.EDGE_GUARD;

	/** Trigger when the predicted (post-protection) fall damage is at least this many health points. */
	public double damageThreshold = 4.0;

	/** How far ahead (in blocks) to look for a hole in the movement direction. */
	public double lookahead = 1.0;

	public boolean trajectoryPrediction = true;

	public void resetToDefaults() {
		FallPredictionSettings d = new FallPredictionSettings();
		enabled = d.enabled;
		mode = d.mode;
		damageThreshold = d.damageThreshold;
		lookahead = d.lookahead;
		trajectoryPrediction = d.trajectoryPrediction;
	}

	public void sanitize() {
		damageThreshold = Math.max(0.0, Math.min(20.0, damageThreshold));
		lookahead = Math.max(0.5, Math.min(4.0, lookahead));
		if (mode == null) mode = AntiFallMode.EDGE_GUARD;
	}

	public enum AntiFallMode {
		EDGE_GUARD,
		NO_FALL_PACKET
	}
}
