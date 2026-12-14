package dev.mytools.client.ui.widget;

import dev.mytools.client.ui.theme.MaterialDraw;
import dev.mytools.client.ui.theme.MaterialTheme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

/** An item in the left navigation rail. */
public final class MaterialNavItem extends MaterialWidget {
	private final Component label;
	private boolean selected;
	private final Runnable action;

	public MaterialNavItem(Component label, boolean selected, Runnable action) {
		this.label = MaterialDraw.ui(label);
		this.selected = selected;
		this.action = action;
	}

	public void setSelected(boolean selected) { this.selected = selected; }
	public boolean selected() { return selected; }

	@Override
	public void render(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		if (!visible) return;
		MaterialTheme t = MaterialTheme.current();
		Font font = Minecraft.getInstance().font;
		boolean hover = isHovered(mouseX, mouseY);

		if (selected) {
			g.fill(x, y, x + width, y + height, t.primaryContainer);
			g.fill(x, y, x + 4, y + height, t.primary);
		} else if (hover) {
			g.fill(x, y, x + width, y + height, MaterialDraw.withAlpha(t.onSurface, 16));
		}

		int textColor = selected ? t.onPrimaryContainer : t.onSurfaceVariant;
		g.text(font, label, x + 20, y + (height - font.lineHeight) / 2, textColor, false);
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (!visible || !enabled || (button != 0 && button != 1) || !isHovered((int) mouseX, (int) mouseY)) return false;
		if (action != null) action.run();
		return true;
	}
}
