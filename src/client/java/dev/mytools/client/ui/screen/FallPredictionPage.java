package dev.mytools.client.ui.screen;

import dev.mytools.client.ui.widget.MaterialButton;
import dev.mytools.client.ui.widget.MaterialLabel;
import dev.mytools.client.ui.widget.MaterialDropdown;
import dev.mytools.client.ui.widget.MaterialSlider;
import dev.mytools.client.ui.widget.MaterialSwitch;
import dev.mytools.config.FallPredictionSettings;
import dev.mytools.config.ModConfig;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Locale;

/** The Drop / anti-fall configuration page: auto edge guard and NoFall packet mode. */
public final class FallPredictionPage extends MenuPage {
	private static final int ROW = 28;
	private static final int SLIDER = 44;

	public FallPredictionPage(MyToolsScreen screen) {
		super(screen);
	}

	@Override
	public Component title() {
		return Component.translatable("mytools.fallprediction.title");
	}

	@Override
	public Component subtitle() {
		return Component.translatable("mytools.fallprediction.subtitle");
	}

	@Override
	protected void build() {
		FallPredictionSettings s = ModConfig.get().fallPrediction;
		int y = originY;

		y = section(y, "mytools.fallprediction.section.general");
		y = switchRow(y, new MaterialSwitch(Component.translatable("mytools.fallprediction.enabled"), s.enabled, v -> {
			s.enabled = v;
			ModConfig.save();
		}));

		y = caption(y, "mytools.fallprediction.mode");
		MaterialDropdown<FallPredictionSettings.AntiFallMode> modes = new MaterialDropdown<>(
				List.of(FallPredictionSettings.AntiFallMode.values()),
				List.of(Component.translatable("mytools.fallprediction.mode.edge"),
						Component.translatable("mytools.fallprediction.mode.packet")),
				s.mode,
				v -> {
					s.mode = v;
					ModConfig.save();
					screen.rebuildPageWidgets();
				}
		);
		modes.bounds(originX, y, contentWidth, 30);
		widgets.add(modes);
		y += 40;

		if (s.mode == FallPredictionSettings.AntiFallMode.EDGE_GUARD) {
			y = switchRow(y, new MaterialSwitch(Component.translatable("mytools.fallprediction.trajectory"), s.trajectoryPrediction, v -> {
				s.trajectoryPrediction = v;
				ModConfig.save();
			}));
			y = caption(y, "mytools.fallprediction.help");

			y = slider(y, new MaterialSlider(Component.translatable("mytools.fallprediction.damage_threshold"), 0, 20, 0.5,
					s.damageThreshold, v -> String.format(Locale.ROOT, "%.1f", v), v -> {
				s.damageThreshold = v;
				ModConfig.save();
			}));
			y = slider(y, new MaterialSlider(Component.translatable("mytools.fallprediction.lookahead"), 0.5, 4, 0.25,
					s.lookahead, v -> String.format(Locale.ROOT, "%.2f", v), v -> {
				s.lookahead = v;
				ModConfig.save();
			}));
		} else {
			y = caption(y, "mytools.fallprediction.packet_help");
		}

		y += 16;
		MaterialButton reset = new MaterialButton("mytools.fallprediction.reset", MaterialButton.Style.OUTLINED, () -> {
			s.resetToDefaults();
			ModConfig.save();
			screen.rebuildPageWidgets();
		});
		reset.bounds(originX, y, 150, 28);
		widgets.add(reset);
		y += 36;

		MaterialLabel autosave = new MaterialLabel("mytools.fallprediction.autosave", MaterialLabel.Kind.CAPTION);
		autosave.bounds(originX, y, contentWidth, 24);
		widgets.add(autosave);
	}

	private int section(int y, String key) {
		MaterialLabel label = new MaterialLabel(key, MaterialLabel.Kind.SECTION);
		label.bounds(originX, y, contentWidth, 14);
		widgets.add(label);
		return y + 24;
	}

	private int caption(int y, String key) {
		MaterialLabel label = new MaterialLabel(key, MaterialLabel.Kind.CAPTION);
		label.bounds(originX, y, contentWidth, 24);
		widgets.add(label);
		return y + 32;
	}

	private int switchRow(int y, MaterialSwitch row) {
		row.bounds(originX, y, contentWidth, ROW);
		widgets.add(row);
		return y + ROW + 8;
	}

	private int slider(int y, MaterialSlider slider) {
		slider.bounds(originX, y, contentWidth, SLIDER);
		widgets.add(slider);
		return y + SLIDER + 12;
	}
}
