package dev.mytools.client.ui.widget;

import dev.mytools.client.ui.theme.MaterialDraw;
import dev.mytools.client.ui.theme.MaterialTheme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.Consumer;

/** Material Design 2 dropdown / select control with an anchored option list. */
public final class MaterialDropdown<T> extends MaterialWidget {
	private static final int ROW_HEIGHT = 30;
	private static final int POPUP_PADDING = 4;

	private final List<T> values;
	private final List<Component> labels;
	private T selected;
	private final Consumer<T> onChange;
	private boolean open;

	public MaterialDropdown(List<T> values, List<Component> labels, T selected, Consumer<T> onChange) {
		this.values = values;
		this.labels = labels.stream().map(MaterialDraw::ui).toList();
		this.selected = selected;
		this.onChange = onChange;
	}

	public T value() { return selected; }

	@Override
	public void render(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		if (!visible) return;
		MaterialTheme t = MaterialTheme.current();
		Font font = Minecraft.getInstance().font;
		boolean hover = enabled && isHovered(mouseX, mouseY);

		// Bootstrap/standard app select style: white field, thin gray border, small radius.
		MaterialDraw.fillRoundedRect(g, x, y, width, height, 4, t.surface);
		int border = open ? t.primary : (hover ? t.outline : t.outlineVariant);
		MaterialDraw.outlineRoundedRect(g, x, y, width, height, 4, border, 1, t.surface);

		int index = Math.max(0, values.indexOf(selected));
		Component label = labels.get(index);
		g.text(font, label, x + 10, y + (height - font.lineHeight) / 2, enabled ? t.onSurface : MaterialDraw.withAlpha(t.onSurface, 90), false);
		drawChevron(g, x + width - 16, y + height / 2, open ? t.primary : t.onSurfaceVariant, open);
	}

	private static void drawChevron(GuiGraphicsExtractor g, int x, int y, int color, boolean up) {
		for (int i = 0; i < 5; i++) {
			g.fill(x + i, y + (up ? -i : i), x + i + 1, y + (up ? -i : i) + 1, color);
			g.fill(x + 9 - i, y + (up ? -i : i), x + 10 - i, y + (up ? -i : i) + 1, color);
		}
	}

	@Override
	public void renderOverlay(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		if (!open || !visible) return;
		MaterialTheme t = MaterialTheme.current();
		Font font = Minecraft.getInstance().font;
		int popupY = y + height + 4;
		int popupH = POPUP_PADDING * 2 + values.size() * ROW_HEIGHT;

		MaterialDraw.softShadow(g, x, popupY, width, popupH, 4, 28);
		MaterialDraw.fillRoundedRect(g, x, popupY, width, popupH, 4, t.surface);
		MaterialDraw.outlineRoundedRect(g, x, popupY, width, popupH, 4, t.outlineVariant, 1, t.surface);

		for (int i = 0; i < values.size(); i++) {
			int rowY = popupY + POPUP_PADDING + i * ROW_HEIGHT;
			boolean isSelected = values.get(i).equals(selected);
			boolean hover = mouseX >= x && mouseX < x + width && mouseY >= rowY && mouseY < rowY + ROW_HEIGHT;
			if (isSelected) {
				g.fill(x + 1, rowY, x + width - 1, rowY + ROW_HEIGHT, t.surfaceVariant);
			} else if (hover) {
				g.fill(x + 1, rowY, x + width - 1, rowY + ROW_HEIGHT, t.surfaceVariant);
			}
			int color = isSelected ? t.onPrimaryContainer : t.onSurface;
			g.text(font, labels.get(i), x + 14, rowY + (ROW_HEIGHT - font.lineHeight) / 2, color, false);
		}
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (!visible || !enabled || (button != 0 && button != 1) || !isHovered((int) mouseX, (int) mouseY)) return false;
		open = !open;
		return true;
	}

	@Override
	public boolean isOverlayOpen() {
		return open;
	}

	@Override
	public boolean mouseClickedOverlay(double mouseX, double mouseY, int button) {
		if (!open || (button != 0 && button != 1)) return false;

		int popupY = y + height + 4;
		int popupH = POPUP_PADDING * 2 + values.size() * ROW_HEIGHT;
		if (mouseX >= x && mouseX < x + width && mouseY >= popupY && mouseY < popupY + popupH) {
			int index = (int) ((mouseY - popupY - POPUP_PADDING) / ROW_HEIGHT);
			index = Math.max(0, Math.min(values.size() - 1, index));
			T value = values.get(index);
			open = false;
			if (!value.equals(selected)) {
				selected = value;
				if (onChange != null) onChange.accept(value);
			}
			return true;
		}

		if (isHovered((int) mouseX, (int) mouseY)) {
			open = false;
			return true;
		}
		return false;
	}

	@Override
	public void closeOverlay() {
		open = false;
	}
}
