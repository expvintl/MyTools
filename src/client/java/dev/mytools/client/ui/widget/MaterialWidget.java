package dev.mytools.client.ui.widget;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Base class for all Material v2 widgets rendered by our own screen. */
public abstract class MaterialWidget {
	protected int x;
	protected int y;
	protected int width;
	protected int height;
	protected boolean visible = true;
	protected boolean enabled = true;

	@SuppressWarnings("unchecked")
	public <T extends MaterialWidget> T bounds(int x, int y, int width, int height) {
		this.x = x;
		this.y = y;
		this.width = width;
		this.height = height;
		return (T) this;
	}

	public int x() { return x; }
	public int y() { return y; }
	public int width() { return width; }
	public int height() { return height; }
	public boolean visible() { return visible; }

	public void setVisible(boolean visible) { this.visible = visible; }
	public void setEnabled(boolean enabled) { this.enabled = enabled; }

	public abstract void render(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta);

	public boolean mouseClicked(double mouseX, double mouseY, int button) { return false; }
	public boolean mouseReleased(double mouseX, double mouseY, int button) { return false; }
	public boolean mouseDragged(double mouseX, double mouseY, int button) { return false; }
	public boolean mouseScrolled(double mouseX, double mouseY, double amount) { return false; }
	public boolean keyPressed(int keyCode, int modifiers) { return false; }
	public boolean charTyped(char character) { return false; }

	public boolean isOverlayOpen() { return false; }
	public boolean mouseClickedOverlay(double mouseX, double mouseY, int button) { return false; }
	public void closeOverlay() { }
	public void renderOverlay(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) { }

	public boolean isHovered(int mouseX, int mouseY) {
		return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
	}
}
