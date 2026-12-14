package dev.mytools.client.ui.theme;

import dev.mytools.config.ModConfig;
import dev.mytools.config.ThemeMode;

/**
 * Material Design 2 (Material v2) colour tokens. Two immutable palettes are provided:
 * {@link #light()} and {@link #dark()}. Components must read colours from here instead
 * of hard-coding values so the whole menu follows the light/dark switch instantly.
 */
public final class MaterialTheme {
	private static final MaterialTheme LIGHT = new MaterialTheme(
			false,
			0xFF6200EE, 0xFFFFFFFF, 0xFFE8DEF8, 0xFF1D192B,
			0xFF03DAC6, 0xFF000000, 0xFFE0F2F1, 0xFF00332F,
			0xFFFFFFFF, 0xFF1C1B1F, 0xFFFFFFFF, 0xFF1C1B1F,
			0xFFF3EDF7, 0xFF49454F, 0xFF79747E, 0xFFCAC4D0,
			0xFFB00020, 0xFFFFFFFF, 0xFF000000
	);
	private static final MaterialTheme DARK = new MaterialTheme(
			true,
			0xFFBB86FC, 0xFF000000, 0xFF4F378B, 0xFFEADDFF,
			0xFF03DAC6, 0xFF000000, 0xFF004D40, 0xFFA7F3EC,
			0xFF121212, 0xFFE6E1E5, 0xFF1E1E1E, 0xFFE6E1E5,
			0xFF2B2930, 0xFFCAC4D0, 0xFF938F99, 0xFF49454F,
			0xFFCF6679, 0xFF000000, 0xFF000000
	);

	public final boolean dark;
	public final int primary;
	public final int onPrimary;
	public final int primaryContainer;
	public final int onPrimaryContainer;
	public final int secondary;
	public final int onSecondary;
	public final int secondaryContainer;
	public final int onSecondaryContainer;
	public final int background;
	public final int onBackground;
	public final int surface;
	public final int onSurface;
	public final int surfaceVariant;
	public final int onSurfaceVariant;
	public final int outline;
	public final int outlineVariant;
	public final int error;
	public final int onError;
	public final int scrim;

	private MaterialTheme(
			boolean dark,
			int primary, int onPrimary, int primaryContainer, int onPrimaryContainer,
			int secondary, int onSecondary, int secondaryContainer, int onSecondaryContainer,
			int background, int onBackground, int surface, int onSurface,
			int surfaceVariant, int onSurfaceVariant, int outline, int outlineVariant,
			int error, int onError, int scrim
	) {
		this.dark = dark;
		this.primary = primary;
		this.onPrimary = onPrimary;
		this.primaryContainer = primaryContainer;
		this.onPrimaryContainer = onPrimaryContainer;
		this.secondary = secondary;
		this.onSecondary = onSecondary;
		this.secondaryContainer = secondaryContainer;
		this.onSecondaryContainer = onSecondaryContainer;
		this.background = background;
		this.onBackground = onBackground;
		this.surface = surface;
		this.onSurface = onSurface;
		this.surfaceVariant = surfaceVariant;
		this.onSurfaceVariant = onSurfaceVariant;
		this.outline = outline;
		this.outlineVariant = outlineVariant;
		this.error = error;
		this.onError = onError;
		this.scrim = scrim;
	}

	public static MaterialTheme light() {
		return LIGHT;
	}

	public static MaterialTheme dark() {
		return DARK;
	}

	public static MaterialTheme of(ThemeMode mode) {
		return mode == ThemeMode.DARK ? DARK : LIGHT;
	}

	public static MaterialTheme current() {
		return of(ModConfig.get().theme);
	}
}
