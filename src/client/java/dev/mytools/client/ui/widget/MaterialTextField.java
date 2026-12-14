package dev.mytools.client.ui.widget;

import com.mojang.blaze3d.platform.InputConstants;
import dev.mytools.client.ui.theme.MaterialDraw;
import dev.mytools.client.ui.theme.MaterialTheme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

/** A minimal single-line Material Design 2 text field. */
public final class MaterialTextField extends MaterialWidget {
	private String value;
	private final String placeholder;
	private final int maxLength;
	private final Consumer<String> onChange;
	private boolean focused;

	public MaterialTextField(String value, String placeholder, int maxLength, Consumer<String> onChange) {
		this.value = value == null ? "" : value;
		this.placeholder = placeholder;
		this.maxLength = maxLength;
		this.onChange = onChange;
	}

	public String value() { return value; }
	public boolean focused() { return focused; }
	public void setFocused(boolean focused) { this.focused = focused; }

	@Override
	public void render(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		if (!visible) return;
		MaterialTheme t = MaterialTheme.current();
		Font font = Minecraft.getInstance().font;

		MaterialDraw.fillRoundedRect(g, x, y, width, height, 8, t.surfaceVariant);
		MaterialDraw.outlineRoundedRect(g, x, y, width, height, 8,
				focused ? t.primary : MaterialDraw.withAlpha(t.outline, 180), focused ? 2 : 1, t.surfaceVariant);

		String shown = value.isEmpty() ? placeholder : value;
		int textColor = value.isEmpty() ? MaterialDraw.withAlpha(t.onSurfaceVariant, 170) : t.onSurface;
		int available = width - 16;

		if (font.width(MaterialDraw.ui(shown)) > available) {
			int start = 0;
			while (start < shown.length() && font.width(MaterialDraw.ui(shown.substring(start))) > available) start++;
			shown = shown.substring(start);
		}

		int ty = y + (height - font.lineHeight) / 2;
		g.text(font, MaterialDraw.ui(shown), x + 8, ty, textColor, false);

		if (focused && System.currentTimeMillis() / 500 % 2 == 0) {
			int caretX = x + 8 + font.width(MaterialDraw.ui(value));
			g.fill(caretX, ty - 1, caretX + 1, ty + font.lineHeight, t.primary);
		}
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (!visible || !enabled || (button != 0 && button != 1) || !isHovered((int) mouseX, (int) mouseY)) return false;
		focused = true;
		return true;
	}

	@Override
	public boolean keyPressed(int keyCode, int modifiers) {
		if (!focused) return false;
		if (keyCode == InputConstants.KEY_BACKSPACE && !value.isEmpty()) {
			value = value.substring(0, value.length() - 1);
			if (onChange != null) onChange.accept(value);
			return true;
		}
		return false;
	}

	@Override
	public boolean charTyped(char character) {
		if (!focused || character < 32 || value.length() >= maxLength) return false;
		value = value + character;
		if (onChange != null) onChange.accept(value);
		return true;
	}
}
