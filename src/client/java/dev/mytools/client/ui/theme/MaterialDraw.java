package dev.mytools.client.ui.theme;

import dev.mytools.MyTools;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;

/** Low-level shape helpers used by the Material v2 widgets. */
public final class MaterialDraw {
	/** Resource id of assets/mytools/font/ui.json (smooth UI font). */
	public static final FontDescription UI_FONT = new FontDescription.Resource(MyTools.id("ui"));
	private static final Identifier CORNER_TL = MyTools.id("textures/gui/round_tl.png");
	private static final Identifier CORNER_TR = MyTools.id("textures/gui/round_tr.png");
	private static final Identifier CORNER_BL = MyTools.id("textures/gui/round_bl.png");
	private static final Identifier CORNER_BR = MyTools.id("textures/gui/round_br.png");
	private static final int CORNER_TEX_SIZE = 64;

	private MaterialDraw() {
	}

	public static Component ui(Component text) {
		return text.copy().withStyle(style -> style.withFont(UI_FONT));
	}

	public static Component ui(String text) {
		return Component.literal(text).withStyle(style -> style.withFont(UI_FONT));
	}

	public static int withAlpha(int color, int alpha) {
		return (color & 0x00FFFFFF) | (Math.max(0, Math.min(255, alpha)) << 24);
	}

	public static int mix(int from, int to, float t) {
		if (t <= 0) return from;
		if (t >= 1) return to;
		int a = Math.round(((from >>> 24) & 0xFF) * (1 - t) + ((to >>> 24) & 0xFF) * t);
		int r = Math.round(((from >> 16) & 0xFF) * (1 - t) + ((to >> 16) & 0xFF) * t);
		int g = Math.round(((from >> 8) & 0xFF) * (1 - t) + ((to >> 8) & 0xFF) * t);
		int b = Math.round((from & 0xFF) * (1 - t) + (to & 0xFF) * t);
		return (a << 24) | (r << 16) | (g << 8) | b;
	}

	/**
	 * Fills an axis-aligned rounded rectangle with anti-aliased edges using a
	 * scanline (one fill per row span instead of one fill per corner pixel).
	 */
	public static void fillRoundedRect(GuiGraphicsExtractor g, int x, int y, int w, int h, int radius, int color) {
		if (w <= 0 || h <= 0) return;
		int r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));
		if (r == 0) {
			g.fill(x, y, x + w, y + h, color);
			return;
		}
		if (r >= 4) {
			fillTexturedRoundedRect(g, x, y, w, h, r, color);
			return;
		}

		// Solid middle band between the two rounded caps.
		g.fill(x, y + r, x + w, y + h - r, color);

		for (int i = 0; i < r; i++) {
			double dy = i + 0.5 - r;
			double half = Math.sqrt(Math.max(0, (double) r * r - dy * dy));
			double left = x + r - half;
			double right = x + w - r + half;
			fillSpanAA(g, y + i, left, right, color);
			fillSpanAA(g, y + h - i - 1, left, right, color);
		}
	}

	/** High-resolution 4x-supersampled corner masks; one blit per corner instead of many fills. */
	private static void fillTexturedRoundedRect(GuiGraphicsExtractor g, int x, int y, int w, int h, int r, int color) {
		g.blit(GuiPipeline.TEXTURED, CORNER_TL, x, y, 0f, 0f, r, r, CORNER_TEX_SIZE, CORNER_TEX_SIZE, CORNER_TEX_SIZE, CORNER_TEX_SIZE, color);
		g.blit(GuiPipeline.TEXTURED, CORNER_TR, x + w - r, y, 0f, 0f, r, r, CORNER_TEX_SIZE, CORNER_TEX_SIZE, CORNER_TEX_SIZE, CORNER_TEX_SIZE, color);
		g.blit(GuiPipeline.TEXTURED, CORNER_BL, x, y + h - r, 0f, 0f, r, r, CORNER_TEX_SIZE, CORNER_TEX_SIZE, CORNER_TEX_SIZE, CORNER_TEX_SIZE, color);
		g.blit(GuiPipeline.TEXTURED, CORNER_BR, x + w - r, y + h - r, 0f, 0f, r, r, CORNER_TEX_SIZE, CORNER_TEX_SIZE, CORNER_TEX_SIZE, CORNER_TEX_SIZE, color);

		g.fill(x + r, y, x + w - r, y + h, color);
		g.fill(x, y + r, x + r, y + h - r, color);
		g.fill(x + w - r, y + r, x + w, y + h - r, color);
	}

	/** Fills one horizontal scanline with fractional coverage on both edge pixels. */
	private static void fillSpanAA(GuiGraphicsExtractor g, int rowY, double left, double right, int color) {
		if (right <= left) return;

		int l = (int) Math.floor(left);
		int rr = (int) Math.ceil(right);
		int alpha = (color >>> 24) & 0xFF;

		if (rr - l == 1) {
			int a = (int) Math.round(alpha * Math.min(1.0, right - left));
			if (a > 0) g.fill(l, rowY, l + 1, rowY + 1, (color & 0x00FFFFFF) | (a << 24));
			return;
		}

		double covL = Math.min(1.0, Math.max(0.0, l + 1 - left));
		double covR = Math.min(1.0, Math.max(0.0, right - (rr - 1)));
		int aL = (int) Math.round(alpha * covL);
		int aR = (int) Math.round(alpha * covR);
		if (aL > 0) g.fill(l, rowY, l + 1, rowY + 1, (color & 0x00FFFFFF) | (aL << 24));
		if (rr - 1 > l + 1) g.fill(l + 1, rowY, rr - 1, rowY + 1, color);
		if (aR > 0) g.fill(rr - 1, rowY, rr, rowY + 1, (color & 0x00FFFFFF) | (aR << 24));
	}

	public static void fillCircle(GuiGraphicsExtractor g, int centerX, int centerY, int radius, int color) {
		if (radius <= 0) return;
		fillRoundedRect(g, centerX - radius, centerY - radius, radius * 2, radius * 2, radius, color);
	}

	/** Draws the outer shape in {@code borderColor}, then the inset shape in {@code innerColor}. */
	public static void outlineRoundedRect(GuiGraphicsExtractor g, int x, int y, int w, int h, int radius, int border, int borderWidth, int inner) {
		fillRoundedRect(g, x, y, w, h, radius, border);
		fillRoundedRect(g, x + borderWidth, y + borderWidth, w - borderWidth * 2, h - borderWidth * 2,
				Math.max(0, radius - borderWidth), inner);
	}

	/** Soft 3-layer elevation shadow underneath a rounded rectangle. */
	public static void softShadow(GuiGraphicsExtractor g, int x, int y, int w, int h, int radius, int strength) {
		for (int i = 3; i >= 1; i--) {
			int alpha = Math.max(0, strength / (i + 2));
			fillRoundedRect(g, x - i, y - i + 2, w + i * 2, h + i * 2, radius + i, withAlpha(0x000000, alpha));
		}
	}

	public static void verticalGradient(GuiGraphicsExtractor g, int x, int y, int w, int h, int top, int bottom) {
		g.fillGradient(x, y, x + w, y + h, top, bottom);
	}

	public static void hLine(GuiGraphicsExtractor g, int x, int y, int w, int color) {
		g.fill(x, y, x + w, y + 1, color);
	}

	public static void vLine(GuiGraphicsExtractor g, int x, int y, int h, int color) {
		g.fill(x, y, x + 1, y + h, color);
	}
}
