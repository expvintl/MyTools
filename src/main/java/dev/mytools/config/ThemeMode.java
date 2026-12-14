package dev.mytools.config;

public enum ThemeMode {
	LIGHT,
	DARK;

	public ThemeMode toggled() {
		return this == LIGHT ? DARK : LIGHT;
	}
}
