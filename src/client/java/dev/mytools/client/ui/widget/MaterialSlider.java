package dev.mytools.client.ui.widget;

import dev.mytools.client.ui.theme.MaterialDraw;
import dev.mytools.client.ui.theme.MaterialTheme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

import java.util.function.DoubleConsumer;
import java.util.function.Function;

/** Material Design 2 slider row with a label, value readout and draggable track. */
public final class MaterialSlider extends MaterialWidget {
	private final Component label;
	private final double min;
	private final double max;
	private final double step;
	private final Function<Double, String> formatter;
	private final DoubleConsumer onChange;
	private double value;
	private boolean dragging;

	public MaterialSlider(Component label, double min, double max, double step, double value, String suffix, DoubleConsumer onChange) {
		this(label, min, max, step, value, (Double v) -> (int) Math.round(v) + suffix, onChange);
	}

	public MaterialSlider(Component label, double min, double max, double step, double value, Function<Double, String> formatter, DoubleConsumer onChange) {
		this.label = MaterialDraw.ui(label);
		this.min = min;
		this.max = max;
		this.step = step;
		this.value = snap(value);
		this.formatter = formatter;
		this.onChange = onChange;
	}

	public static String seconds(double ticks) {
		return String.format(java.util.Locale.ROOT, "%.2f s", ticks / 20.0);
	}

	public double value() { return value; }

	public void setValue(double value) {
		this.value = snap(value);
	}

	@Override
	public void render(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		if (!visible) return;
		MaterialTheme t = MaterialTheme.current();
		Font font = Minecraft.getInstance().font;
		boolean hover = enabled && (isHovered(mouseX, mouseY) || dragging);

		g.text(font, label, x + 8, y + 2, enabled ? t.onSurface : MaterialDraw.withAlpha(t.onSurface, 90), false);
		Component valueText = MaterialDraw.ui(formatter.apply(value));
		g.text(font, valueText, x + width - 8 - font.width(valueText), y + 2, enabled ? t.primary : t.onSurfaceVariant, false);

		int trackX = x + 8;
		int trackW = width - 16;
		int trackY = y + 30;
		MaterialDraw.fillRoundedRect(g, trackX, trackY - 2, trackW, 4, 2, t.surfaceVariant);

		double ratio = (value - min) / (max - min);
		int activeW = Math.max(4, (int) Math.round(trackW * ratio));
		MaterialDraw.fillRoundedRect(g, trackX, trackY - 2, activeW, 4, 2, enabled ? t.primary : t.outline);

		int knobX = trackX + (int) Math.round(trackW * ratio);
		int knobColor = enabled ? t.primary : t.outline;
		int knobRadius = hover ? 6 : 5;
		MaterialDraw.fillCircle(g, knobX, trackY, knobRadius, knobColor);
		if (hover) MaterialDraw.fillCircle(g, knobX, trackY, knobRadius - 2, t.onPrimary);
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (!visible || !enabled || (button != 0 && button != 1) || !isHovered((int) mouseX, (int) mouseY)) return false;
		dragging = true;
		apply(mouseX);
		return true;
	}

	@Override
	public boolean mouseDragged(double mouseX, double mouseY, int button) {
		if (!dragging) return false;
		apply(mouseX);
		return true;
	}

	@Override
	public boolean mouseReleased(double mouseX, double mouseY, int button) {
		if (!dragging) return false;
		dragging = false;
		return true;
	}

	private void apply(double mouseX) {
		int trackX = x + 8;
		int trackW = width - 16;
		double ratio = Math.max(0, Math.min(1, (mouseX - trackX) / trackW));
		double newValue = snap(min + ratio * (max - min));
		if (newValue != value) {
			value = newValue;
			if (onChange != null) onChange.accept(value);
		}
	}

	private double snap(double raw) {
		double clamped = Math.max(min, Math.min(max, raw));
		if (step <= 0) return clamped;
		return min + Math.round((clamped - min) / step) * step;
	}
}
