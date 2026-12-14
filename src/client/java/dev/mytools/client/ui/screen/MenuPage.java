package dev.mytools.client.ui.screen;

import dev.mytools.client.ui.widget.MaterialWidget;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** A page inside the MyTools content area. */
public abstract class MenuPage {
	protected final MyToolsScreen screen;
	protected final List<MaterialWidget> widgets = new ArrayList<>();
	protected int originX;
	protected int originY;
	protected int contentWidth;
	protected int contentHeight;

	protected MenuPage(MyToolsScreen screen) {
		this.screen = screen;
	}

	public abstract Component title();

	public abstract Component subtitle();

	public boolean showHeader() { return true; }

	protected abstract void build();

	public void rebuild(int x, int y, int width) {
		originX = x;
		originY = y;
		contentWidth = width;
		widgets.clear();
		build();

		int bottom = originY;
		for (MaterialWidget widget : widgets) {
			bottom = Math.max(bottom, widget.y() + widget.height());
		}
		contentHeight = bottom - originY;
	}

	public List<MaterialWidget> widgets() {
		return widgets;
	}

	public int contentHeight() {
		return contentHeight;
	}

	public void render(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		for (MaterialWidget widget : widgets) {
			if (widget.visible()) widget.render(g, mouseX, mouseY, delta);
		}
		for (MaterialWidget widget : widgets) {
			if (widget.visible() && widget.isOverlayOpen()) widget.renderOverlay(g, mouseX, mouseY, delta);
		}
	}

	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		for (MaterialWidget widget : widgets) {
			if (!widget.isOverlayOpen()) continue;
			if (widget.mouseClickedOverlay(mouseX, mouseY, button)) return true;
			widget.closeOverlay();
		}

		for (int i = widgets.size() - 1; i >= 0; i--) {
			if (widgets.get(i).mouseClicked(mouseX, mouseY, button)) return true;
		}
		return false;
	}

	public boolean mouseReleased(double mouseX, double mouseY, int button) {
		boolean result = false;
		for (MaterialWidget widget : widgets) {
			result |= widget.mouseReleased(mouseX, mouseY, button);
		}
		return result;
	}

	public boolean mouseDragged(double mouseX, double mouseY, int button) {
		boolean result = false;
		for (MaterialWidget widget : widgets) {
			result |= widget.mouseDragged(mouseX, mouseY, button);
		}
		return result;
	}

	public boolean keyPressed(int keyCode, int modifiers) {
		for (MaterialWidget widget : widgets) {
			if (widget.keyPressed(keyCode, modifiers)) return true;
		}
		return false;
	}

	public boolean charTyped(char character) {
		for (MaterialWidget widget : widgets) {
			if (widget.charTyped(character)) return true;
		}
		return false;
	}

	public void refresh() {
		rebuild(originX, originY, contentWidth);
	}
}
