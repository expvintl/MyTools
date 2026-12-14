package dev.mytools.client.ui.screen;

import dev.mytools.MyTools;
import dev.mytools.client.ui.theme.MaterialDraw;
import dev.mytools.client.ui.theme.MaterialTheme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** Minimal About page: a centered app icon, the app name and a one-line description. */
public final class AboutPage extends MenuPage {
	private static final Identifier APP_ICON = MyTools.id("textures/gui/app_icon.png");
	private static final int ICON_SIZE = 96;
	private static final int ICON_TEXTURE_SIZE = 128;

	public AboutPage(MyToolsScreen screen) {
		super(screen);
	}

	@Override
	public Component title() {
		return Component.translatable("mytools.about.title");
	}

	@Override
	public Component subtitle() {
		return Component.translatable("mytools.about.subtitle");
	}

	@Override
	public boolean showHeader() {
		return false;
	}

	@Override
	protected void build() {
	}

	@Override
	public void render(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		MaterialTheme t = MaterialTheme.current();
		var font = Minecraft.getInstance().font;
		int centerX = originX + contentWidth / 2;

		int nameHeight = 20;
		int descHeight = 10;
		int blockHeight = ICON_SIZE + 16 + nameHeight + 6 + descHeight;
		int top = originY + Math.max(0, (screen.pageViewportHeight() - blockHeight) / 2);

		g.blit(GuiPipeline.TEXTURED, APP_ICON, centerX - ICON_SIZE / 2, top, 0f, 0f,
				ICON_SIZE, ICON_SIZE, ICON_TEXTURE_SIZE, ICON_TEXTURE_SIZE, ICON_TEXTURE_SIZE, ICON_TEXTURE_SIZE, -1);

		Component name = MaterialDraw.ui(Component.literal("MyTools"));
		g.pose().pushMatrix();
		g.pose().translate(centerX, top + ICON_SIZE + 16);
		g.pose().scale(2f, 2f);
		g.text(font, name, -font.width(name) / 2, 0, t.onSurface, false);
		g.pose().popMatrix();

		Component description = MaterialDraw.ui(subtitle());
		g.text(font, description, centerX - font.width(description) / 2, top + ICON_SIZE + 16 + nameHeight + 6,
				t.onSurfaceVariant, false);
	}
}
