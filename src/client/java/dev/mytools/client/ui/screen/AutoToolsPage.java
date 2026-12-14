package dev.mytools.client.ui.screen;

import dev.mytools.client.ui.widget.MaterialButton;
import dev.mytools.client.ui.widget.MaterialLabel;
import dev.mytools.client.ui.widget.MaterialSegmentedControl;
import dev.mytools.client.ui.widget.MaterialSlider;
import dev.mytools.client.ui.widget.MaterialSwitch;
import dev.mytools.config.AutoToolsSettings;
import dev.mytools.config.ModConfig;
import net.minecraft.network.chat.Component;

import java.util.List;

/** The Auto Tools configuration page. */
public final class AutoToolsPage extends MenuPage {
	private static final int ROW = 28;
	private static final int SLIDER = 44;

	public AutoToolsPage(MyToolsScreen screen) {
		super(screen);
	}

	@Override
	public Component title() {
		return Component.translatable("mytools.autotools.title");
	}

	@Override
	public Component subtitle() {
		return Component.translatable("mytools.autotools.subtitle");
	}

	@Override
	protected void build() {
		AutoToolsSettings s = ModConfig.get().autoTools;
		int x = originX;
		int w = contentWidth;
		int y = originY;

		y = section(y, "mytools.autotools.section.general");
		y = switchRow(y, new MaterialSwitch(Component.translatable("mytools.autotools.enabled"), s.enabled, v -> {
			s.enabled = v;
			ModConfig.save();
		}));

		y = caption(y, "mytools.autotools.prefer");
		y = segmented(y, new MaterialSegmentedControl<>(
				List.of(AutoToolsSettings.EnchantPreference.values()),
				List.of(Component.translatable("mytools.autotools.prefer.none"),
						Component.translatable("mytools.autotools.prefer.fortune"),
						Component.translatable("mytools.autotools.prefer.silk_touch")),
				s.prefer,
				v -> { s.prefer = v; ModConfig.save(); }
		), 30);

		y = switchRow(y, new MaterialSwitch(Component.translatable("mytools.autotools.silk_ender_chest"), s.silkTouchForEnderChest, v -> {
			s.silkTouchForEnderChest = v;
			ModConfig.save();
		}));
		y = switchRow(y, new MaterialSwitch(Component.translatable("mytools.autotools.fortune_ores"), s.fortuneForOresCrops, v -> {
			s.fortuneForOresCrops = v;
			ModConfig.save();
		}));

		y = section(y, "mytools.autotools.section.attack");
		y = switchRow(y, new MaterialSwitch(Component.translatable("mytools.autotools.attack_enabled"), s.attackEnabled, v -> {
			s.attackEnabled = v;
			ModConfig.save();
		}));
		y = switchRow(y, new MaterialSwitch(Component.translatable("mytools.autotools.attack_include_axes"), s.attackIncludeAxes, v -> {
			s.attackIncludeAxes = v;
			ModConfig.save();
		}));
		y = caption(y, "mytools.autotools.attack.help");

		y = section(y, "mytools.autotools.section.scoring");
		y = caption(y, "mytools.autotools.scoring.help");
		y = slider(y, new MaterialSlider(Component.translatable("mytools.autotools.durability_weight"), 0, 100, 5, s.durabilityWeight, "%", v -> {
			s.durabilityWeight = (int) Math.round(v);
			ModConfig.save();
		}));
		y = slider(y, new MaterialSlider(Component.translatable("mytools.autotools.enchantment_weight"), 0, 100, 5, s.enchantmentWeight, "%", v -> {
			s.enchantmentWeight = (int) Math.round(v);
			ModConfig.save();
		}));

		y = section(y, "mytools.autotools.section.durability");
		y = switchRow(y, new MaterialSwitch(Component.translatable("mytools.autotools.anti_break"), s.antiBreak, v -> {
			s.antiBreak = v;
			ModConfig.save();
		}));
		y = slider(y, new MaterialSlider(Component.translatable("mytools.autotools.break_durability"), 1, 100, 1, s.breakDurability, "%", v -> {
			s.breakDurability = (int) Math.round(v);
			ModConfig.save();
		}));

		y = section(y, "mytools.autotools.section.switching");
		y = switchRow(y, new MaterialSwitch(Component.translatable("mytools.autotools.switch_back"), s.switchBack, v -> {
			s.switchBack = v;
			ModConfig.save();
		}));
		y = slider(y, new MaterialSlider(Component.translatable("mytools.autotools.switch_delay"), 0, 20, 1, s.switchDelay, v -> MaterialSlider.seconds(v), v -> {
			s.switchDelay = (int) Math.round(v);
			ModConfig.save();
		}));

		y += 16;
		MaterialButton reset = new MaterialButton("mytools.autotools.reset", MaterialButton.Style.OUTLINED, () -> {
			s.resetToDefaults();
			ModConfig.save();
			screen.rebuildPageWidgets();
		});
		reset.bounds(x, y, 150, 28);
		widgets.add(reset);
		y += 36;

		MaterialLabel autosave = new MaterialLabel("mytools.autotools.autosave", MaterialLabel.Kind.CAPTION);
		autosave.bounds(x, y, w, 24);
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

	private int segmented(int y, MaterialSegmentedControl<?> control, int height) {
		control.bounds(originX, y, contentWidth, height);
		widgets.add(control);
		return y + height + 12;
	}

}
