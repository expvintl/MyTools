package dev.mytools.client.ui.widget;

import dev.mytools.client.ui.theme.MaterialDraw;
import dev.mytools.client.ui.theme.MaterialTheme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Read-only palette preview used by the Appearance page. */
public final class MaterialColorTokens extends MaterialWidget {
	public record Token(String name, int color) {
	}

	private final List<Token> tokens;

	public MaterialColorTokens(List<Token> tokens) {
		this.tokens = tokens;
	}

	@Override
	public void render(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		if (!visible) return;
		Font font = Minecraft.getInstance().font;
		MaterialTheme theme = MaterialTheme.current();
		int columns = 3;
		int cellW = width / columns;
		int cellH = 40;

		for (int i = 0; i < tokens.size(); i++) {
			Token token = tokens.get(i);
			int cx = x + (i % columns) * cellW;
			int cy = y + (i / columns) * cellH;

			MaterialDraw.fillRoundedRect(g, cx, cy, 24, 24, 6, token.color());
			MaterialDraw.outlineRoundedRect(g, cx, cy, 24, 24, 6, MaterialDraw.withAlpha(0x000000, 40), 1, token.color());
			g.text(font, MaterialDraw.ui(token.name()), cx + 30, cy + 1, theme.onSurface, false);
			String hex = String.format("#%06X", token.color() & 0xFFFFFF);
			g.text(font, MaterialDraw.ui(hex), cx + 30, cy + 12, theme.onSurfaceVariant, false);
		}
	}
}
