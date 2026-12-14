package dev.mytools.client.ui.widget;

import dev.mytools.client.ui.theme.MaterialTheme;
import dev.mytools.client.ui.theme.MaterialDraw;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

/** Non-interactive text used to compose page sections. */
public final class MaterialLabel extends MaterialWidget {
	public enum Kind { TITLE, SUBTITLE, SECTION, BODY, CAPTION }

	private Component text;
	private final Kind kind;

	public MaterialLabel(Component text, Kind kind) {
		this.text = MaterialDraw.ui(text);
		this.kind = kind;
	}

	public MaterialLabel(String translationKey, Kind kind) {
		this(Component.translatable(translationKey), kind);
	}

	public void setText(Component text) { this.text = MaterialDraw.ui(text); }

	@Override
	public void render(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		if (!visible) return;
		MaterialTheme t = MaterialTheme.current();
		Font font = Minecraft.getInstance().font;
		int color = switch (kind) {
			case TITLE -> t.onSurface;
			case SUBTITLE -> t.onSurfaceVariant;
			case SECTION -> t.primary;
			case BODY -> t.onSurface;
			case CAPTION -> t.onSurfaceVariant;
		};
		if (kind == Kind.BODY || kind == Kind.CAPTION) {
			var lines = font.split(text, Math.max(1, width));
			for (int i = 0; i < lines.size(); i++) {
				g.text(font, lines.get(i), x, y + i * font.lineHeight, color, false);
			}
			return;
		}
		int textY = kind == Kind.TITLE ? y : y + Math.max(0, (height - font.lineHeight) / 2);
		if (kind == Kind.TITLE) {
			g.text(font, text, x, textY, color, false);
		} else {
			g.text(font, text, x, textY, color, false);
		}
	}
}
