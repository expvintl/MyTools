package dev.mytools.client.ui.widget;

import dev.mytools.client.ui.theme.MaterialDraw;
import dev.mytools.client.ui.theme.MaterialTheme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.Consumer;

/** Material Design 2 segmented control for short mutually-exclusive choices. */
public final class MaterialSegmentedControl<T> extends MaterialWidget {
	private final List<T> values;
	private final List<Component> labels;
	private T selected;
	private final Consumer<T> onChange;

	public MaterialSegmentedControl(List<T> values, List<Component> labels, T selected, Consumer<T> onChange) {
		this.values = values;
		this.labels = labels.stream().map(MaterialDraw::ui).toList();
		this.selected = selected;
		this.onChange = onChange;
	}

	public T value() { return selected; }

	public void setValue(T value) { this.selected = value; }

	@Override
	public void render(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		if (!visible) return;
		MaterialTheme t = MaterialTheme.current();
		Font font = Minecraft.getInstance().font;

		MaterialDraw.fillRoundedRect(g, x, y, width, height, Math.min(8, height / 2), t.surfaceVariant);

		int count = values.size();
		int innerWidth = width - 4;
		int segmentWidth = innerWidth / count;
		for (int i = 0; i < count; i++) {
			int sx = x + 2 + i * segmentWidth;
			int sw = i == count - 1 ? x + width - 2 - sx : segmentWidth;
			boolean isSelected = values.get(i).equals(selected);
			boolean hover = enabled && isHovered(mouseX, mouseY) && mouseX >= sx && mouseX < sx + sw;

			if (isSelected) {
				MaterialDraw.fillRoundedRect(g, sx, y + 2, sw, height - 4, Math.min(6, (height - 4) / 2), t.primary);
			} else if (hover) {
				MaterialDraw.fillRoundedRect(g, sx, y + 2, sw, height - 4, Math.min(6, (height - 4) / 2), MaterialDraw.withAlpha(t.onSurface, 18));
			}

			int textWidth = font.width(labels.get(i));
			int textColor = isSelected ? t.onPrimary : t.onSurfaceVariant;
			g.text(font, labels.get(i), sx + (sw - textWidth) / 2, y + (height - font.lineHeight) / 2, textColor, false);
		}
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (!visible || !enabled || (button != 0 && button != 1) || !isHovered((int) mouseX, (int) mouseY)) return false;
		int count = values.size();
		int index = (int) ((mouseX - x - 2) / Math.max(1, (width - 4) / count));
		index = Math.max(0, Math.min(count - 1, index));
		if (!values.get(index).equals(selected)) {
			selected = values.get(index);
			if (onChange != null) onChange.accept(selected);
		}
		return true;
	}
}
