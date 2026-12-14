package dev.mytools.client.ui.screen;

import dev.mytools.client.ui.theme.MaterialTheme;
import dev.mytools.client.ui.widget.MaterialButton;
import dev.mytools.client.ui.widget.MaterialColorTokens;
import dev.mytools.client.ui.widget.MaterialLabel;
import dev.mytools.client.ui.widget.MaterialSegmentedControl;
import dev.mytools.client.ui.widget.MaterialSlider;
import dev.mytools.client.ui.widget.MaterialSwitch;
import dev.mytools.config.ModConfig;
import dev.mytools.config.ThemeMode;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Appearance page: the light/dark theme switch and a preview of the Material v2 tokens. */
public final class AppearancePage extends MenuPage {
	public AppearancePage(MyToolsScreen screen) {
		super(screen);
	}

	@Override
	public Component title() {
		return Component.translatable("mytools.appearance.title");
	}

	@Override
	public Component subtitle() {
		return Component.translatable("mytools.appearance.subtitle");
	}

	@Override
	protected void build() {
		int x = originX;
		int y = originY;

		MaterialLabel themeSection = new MaterialLabel("mytools.appearance.section.theme", MaterialLabel.Kind.SECTION);
		themeSection.bounds(x, y, contentWidth, 14);
		widgets.add(themeSection);
		y += 18;

		MaterialLabel modeCaption = new MaterialLabel("mytools.appearance.theme_mode", MaterialLabel.Kind.CAPTION);
		modeCaption.bounds(x, y, contentWidth, 12);
		widgets.add(modeCaption);
		y += 14;

		MaterialSegmentedControl<ThemeMode> mode = new MaterialSegmentedControl<>(
				List.of(ThemeMode.LIGHT, ThemeMode.DARK),
				List.of(Component.translatable("mytools.theme.light"), Component.translatable("mytools.theme.dark")),
				ModConfig.get().theme,
				v -> screen.setTheme(v)
		);
		mode.bounds(x, y, contentWidth, 30);
		widgets.add(mode);
		y += 34;

		MaterialLabel themeHelp = new MaterialLabel("mytools.appearance.theme_help", MaterialLabel.Kind.CAPTION);
		themeHelp.bounds(x, y, contentWidth, 24);
		widgets.add(themeHelp);
		y += 28;

		MaterialLabel paletteSection = new MaterialLabel("mytools.appearance.section.palette", MaterialLabel.Kind.SECTION);
		paletteSection.bounds(x, y, contentWidth, 14);
		widgets.add(paletteSection);
		y += 20;

		MaterialTheme t = MaterialTheme.current();
		MaterialColorTokens palette = new MaterialColorTokens(List.of(
				new MaterialColorTokens.Token("primary", t.primary),
				new MaterialColorTokens.Token("onPrimary", t.onPrimary),
				new MaterialColorTokens.Token("primaryContainer", t.primaryContainer),
				new MaterialColorTokens.Token("secondary", t.secondary),
				new MaterialColorTokens.Token("surface", t.surface),
				new MaterialColorTokens.Token("surfaceVariant", t.surfaceVariant),
				new MaterialColorTokens.Token("onSurface", t.onSurface),
				new MaterialColorTokens.Token("outline", t.outline),
				new MaterialColorTokens.Token("error", t.error)
		));
		palette.bounds(x, y, contentWidth, 120);
		widgets.add(palette);
		y += 128;

		MaterialLabel controlsSection = new MaterialLabel("mytools.appearance.section.controls", MaterialLabel.Kind.SECTION);
		controlsSection.bounds(x, y, contentWidth, 14);
		widgets.add(controlsSection);
		y += 20;

		int gap = 8;
		int bw = (contentWidth - gap * 2) / 3;
		MaterialButton filled = new MaterialButton(Component.translatable("mytools.appearance.sample.filled"), MaterialButton.Style.FILLED, () -> { });
		filled.bounds(x, y, bw, 28);
		widgets.add(filled);
		MaterialButton tonal = new MaterialButton(Component.translatable("mytools.appearance.sample.tonal"), MaterialButton.Style.TONAL, () -> { });
		tonal.bounds(x + bw + gap, y, bw, 28);
		widgets.add(tonal);
		MaterialButton outlined = new MaterialButton(Component.translatable("mytools.appearance.sample.outlined"), MaterialButton.Style.OUTLINED, () -> { });
		outlined.bounds(x + (bw + gap) * 2, y, bw, 28);
		widgets.add(outlined);
		y += 36;

		MaterialSwitch sampleSwitch = new MaterialSwitch(Component.translatable("mytools.appearance.sample.switch"), true, v -> { });
		sampleSwitch.bounds(x, y, contentWidth, 28);
		widgets.add(sampleSwitch);
		y += 30;

		MaterialSlider sampleSlider = new MaterialSlider(Component.translatable("mytools.appearance.sample.slider"), 0, 100, 1, 62, "%", v -> { });
		sampleSlider.bounds(x, y, contentWidth, 44);
		widgets.add(sampleSlider);
	}
}
