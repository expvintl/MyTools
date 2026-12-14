package dev.mytools.client.ui.widget;

import dev.mytools.client.ui.theme.MaterialDraw;
import dev.mytools.client.ui.theme.MaterialTheme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

/** Material Design 2 button with filled / tonal / outlined / text / danger variants. */
public final class MaterialButton extends MaterialWidget {
	public enum Style { FILLED, TONAL, OUTLINED, TEXT, DANGER }

	private Component text;
	private final Style style;
	private final Runnable action;
	private boolean pressed;

	public MaterialButton(Component text, Style style, Runnable action) {
		this.text = MaterialDraw.ui(text);
		this.style = style;
		this.action = action;
	}

	public MaterialButton(String translationKey, Style style, Runnable action) {
		this(Component.translatable(translationKey), style, action);
	}

	public void setText(Component text) {
		this.text = MaterialDraw.ui(text);
	}

	@Override
	public void render(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		if (!visible) return;
		MaterialTheme t = MaterialTheme.current();
		Font font = Minecraft.getInstance().font;
		boolean hover = enabled && isHovered(mouseX, mouseY);
		int radius = Math.min(10, height / 2);

		int bg = switch (style) {
			case FILLED, DANGER -> style == Style.FILLED ? t.primary : t.error;
			case TONAL -> t.primaryContainer;
			case OUTLINED, TEXT -> 0;
		};
		int fg = switch (style) {
			case FILLED -> t.onPrimary;
			case DANGER -> t.onError;
			case TONAL -> t.onPrimaryContainer;
			case OUTLINED, TEXT -> t.primary;
		};
		if (!enabled) {
			bg = MaterialDraw.withAlpha(t.onSurface, 20);
			fg = MaterialDraw.withAlpha(t.onSurface, 90);
		}

		if (bg != 0) {
			MaterialDraw.softShadow(g, x, y, width, height, radius, 20);
			MaterialDraw.fillRoundedRect(g, x, y, width, height, radius, bg);
		} else if (style == Style.OUTLINED) {
			MaterialDraw.outlineRoundedRect(g, x, y, width, height, radius, MaterialDraw.withAlpha(t.outline, enabled ? 255 : 80), 1, t.surface);
		}

		if (hover || pressed) {
			MaterialDraw.fillRoundedRect(g, x, y, width, height, radius,
					MaterialDraw.withAlpha(fg, pressed ? 40 : 24));
		}

		int tw = font.width(text);
		int ty = y + (height - font.lineHeight) / 2;
		g.text(font, text, x + (width - tw) / 2, ty, fg, false);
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
