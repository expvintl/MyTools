package dev.mytools.client.ui.widget;

import dev.mytools.MyTools;
import dev.mytools.client.ui.theme.MaterialDraw;
import dev.mytools.client.ui.theme.MaterialTheme;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;

/** Standard app-style icon button used for the light/dark theme switch. */
public final class MaterialIconButton extends MaterialWidget {
	public enum Icon { SUN, MOON }

	private static final Identifier SUN_TEXTURE = MyTools.id("textures/gui/icon_sun.png");
	private static final Identifier MOON_TEXTURE = MyTools.id("textures/gui/icon_moon.png");
	private static final int ICON_TEXTURE_SIZE = 64;
	private static final int ICON_SIZE = 16;

	private Icon icon;
	private final Runnable action;
	private boolean pressed;

	public MaterialIconButton(Icon icon, Runnable action) {
		this.icon = icon;
		this.action = action;
	}

	public void setIcon(Icon icon) { this.icon = icon; }

	@Override
	public void render(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		if (!visible) return;
		MaterialTheme t = MaterialTheme.current();
		boolean hover = enabled && isHovered(mouseX, mouseY);
		int cx = x + width / 2;
		int cy = y + height / 2;

		if (hover || pressed) {
			MaterialDraw.fillCircle(g, cx, cy, Math.min(width, height) / 2, MaterialDraw.withAlpha(t.onSurface, pressed ? 28 : 16));
		}

		int color = hover ? t.primary : t.onSurfaceVariant;
		Identifier texture = icon == Icon.SUN ? SUN_TEXTURE : MOON_TEXTURE;
		g.blit(GuiPipeline.TEXTURED, texture, cx - ICON_SIZE / 2, cy - ICON_SIZE / 2,
				0f, 0f, ICON_SIZE, ICON_SIZE, ICON_TEXTURE_SIZE, ICON_TEXTURE_SIZE, ICON_TEXTURE_SIZE, ICON_TEXTURE_SIZE, color);
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (!visible || !enabled || (button != 0 && button != 1) || !isHovered((int) mouseX, (int) mouseY)) return false;
		pressed = true;
		if (action != null) action.run();
		return true;
	}

	@Override
	public boolean mouseReleased(double mouseX, double mouseY, int button) {
		pressed = false;
		return super.mouseReleased(mouseX, mouseY, button);
	}
}
