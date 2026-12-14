package dev.mytools.client.ui.screen;

import dev.mytools.client.ui.widget.MaterialButton;
import dev.mytools.client.ui.widget.MaterialLabel;
import dev.mytools.client.ui.widget.MaterialSlider;
import dev.mytools.client.ui.widget.MaterialSwitch;
import dev.mytools.config.AutoFishSettings;
import dev.mytools.config.ModConfig;
import net.minecraft.network.chat.Component;

/** The Auto Fish configuration page. */
public final class AutoFishPage extends MenuPage {
	private static final int ROW = 28;
	private static final int SLIDER = 44;

	public AutoFishPage(MyToolsScreen screen) {
		super(screen);
	}

	@Override
	public Component title() {
		return Component.translatable("mytools.autofish.title");
	}

	@Override
	public Component subtitle() {
		return Component.translatable("mytools.autofish.subtitle");
	}

	@Override
	protected void build() {
		AutoFishSettings s = ModConfig.get().autoFish;
		int y = originY;

		y = section(y, "mytools.autofish.section.general");
		y = switchRow(y, new MaterialSwitch(Component.translatable("mytools.autofish.enabled"), s.enabled, v -> {
			s.enabled = v;
			ModConfig.save();
		}));

		y = section(y, "mytools.autofish.section.options");
		y = switchRow(y, new MaterialSwitch(Component.translatable("mytools.autofish.anti_break"), s.antiBreak, v -> {
			s.antiBreak = v;
			ModConfig.save();
		}));

		y = section(y, "mytools.autofish.section.timing");
		y = caption(y, "mytools.autofish.help");
		y = slider(y, new MaterialSlider(Component.translatable("mytools.autofish.cast_delay"), 1, 60, 1, s.castDelay, v -> MaterialSlider.seconds(v), v -> {
			s.castDelay = (int) Math.round(v);
			ModConfig.save();
		}));
		y = slider(y, new MaterialSlider(Component.translatable("mytools.autofish.cast_delay_variance"), 0, 30, 1, s.castDelayVariance, v -> MaterialSlider.seconds(v), v -> {
			s.castDelayVariance = (int) Math.round(v);
			ModConfig.save();
		}));
		y = slider(y, new MaterialSlider(Component.translatable("mytools.autofish.catch_delay"), 1, 20, 1, s.catchDelay, v -> MaterialSlider.seconds(v), v -> {
			s.catchDelay = (int) Math.round(v);
			ModConfig.save();
		}));
		y = slider(y, new MaterialSlider(Component.translatable("mytools.autofish.catch_delay_variance"), 0, 10, 1, s.catchDelayVariance, v -> MaterialSlider.seconds(v), v -> {
			s.catchDelayVariance = (int) Math.round(v);
			ModConfig.save();
		}));

		y += 10;
		MaterialButton reset = new MaterialButton("mytools.autofish.reset", MaterialButton.Style.OUTLINED, () -> {
			s.resetToDefaults();
			ModConfig.save();
			screen.rebuildPageWidgets();
		});
		reset.bounds(originX, y, 150, 28);
		widgets.add(reset);
		y += 34;

		MaterialLabel autosave = new MaterialLabel("mytools.autofish.autosave", MaterialLabel.Kind.CAPTION);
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
