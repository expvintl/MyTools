package dev.mytools.client.ui.widget;

import dev.mytools.client.ui.theme.MaterialDraw;
import dev.mytools.client.ui.theme.MaterialTheme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

/** Material Design 2 switch row: label on the left, animated switch track on the right. */
public final class MaterialSwitch extends MaterialWidget {
	private final Component label;
	private boolean value;
	private final Consumer<Boolean> onChange;
	private float animation;

	public MaterialSwitch(Component label, boolean value, Consumer<Boolean> onChange) {
		this.label = MaterialDraw.ui(label);
		this.value = value;
		this.animation = value ? 1f : 0f;
		this.onChange = onChange;
	}

	public boolean value() { return value; }

	public void setValue(boolean value) {
		this.value = value;
		this.animation = value ? 1f : 0f;
	}

	@Override
	public void render(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		if (!visible) return;
		MaterialTheme t = MaterialTheme.current();
		Font font = Minecraft.getInstance().font;
		boolean hover = enabled && isHovered(mouseX, mouseY);
		if (hover) MaterialDraw.fillRoundedRect(g, x, y, width, height, 8, MaterialDraw.withAlpha(t.onSurface, 12));

		g.text(font, label, x + 8, y + (height - font.lineHeight) / 2, enabled ? t.onSurface : MaterialDraw.withAlpha(t.onSurface, 90), false);

		animation += ((value ? 1f : 0f) - animation) * Math.min(1f, delta * 14f);
		int trackW = 32;
		int trackH = 16;
		int trackX = x + width - trackW - 8;
		int trackY = y + (height - trackH) / 2;
		int trackColor = MaterialDraw.mix(MaterialDraw.withAlpha(t.surfaceVariant, 255), t.primary, animation);
		MaterialDraw.fillRoundedRect(g, trackX, trackY, trackW, trackH, 8, trackColor);
		if (animation < 0.5f) {
			MaterialDraw.outlineRoundedRect(g, trackX, trackY, trackW, trackH, 8, t.outline, 1,
					MaterialDraw.mix(t.surface, t.surfaceVariant, 1f));
		}
		int knobX = (int) (trackX + 8 + animation * 16);
		int knobColor = MaterialDraw.mix(t.outline, t.onPrimary, animation);
		MaterialDraw.fillCircle(g, knobX, trackY + trackH / 2, 5, knobColor);
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (!visible || !enabled || (button != 0 && button != 1) || !isHovered((int) mouseX, (int) mouseY)) return false;
		value = !value;
		if (onChange != null) onChange.accept(value);
		return true;
	}
}
