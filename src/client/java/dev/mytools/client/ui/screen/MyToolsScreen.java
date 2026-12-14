package dev.mytools.client.ui.screen;

import com.mojang.blaze3d.platform.InputConstants;
import dev.mytools.client.ui.theme.MaterialDraw;
import dev.mytools.client.ui.theme.MaterialTheme;
import dev.mytools.client.ui.widget.MaterialButton;
import dev.mytools.client.ui.widget.MaterialIconButton;
import dev.mytools.client.ui.widget.MaterialLabel;
import dev.mytools.client.ui.widget.MaterialNavItem;
import dev.mytools.client.ui.widget.MaterialTextField;
import dev.mytools.client.ui.widget.MaterialWidget;
import dev.mytools.config.ModConfig;
import dev.mytools.config.ThemeMode;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * The MyTools main screen: a Material v2 styled window with a top app bar,
 * left navigation rail and a scrollable content page.
 */
public final class MyToolsScreen extends Screen {
	private static final int TOP_BAR_HEIGHT = 52;
	private static final int PAGE_HEADER_HEIGHT = 44;

	private final Screen parent;
	private final List<MenuPage> pages = new ArrayList<>();
	private final List<MaterialNavItem> navItems = new ArrayList<>();

	private int pageIndex;
	private double scrollTarget;
	private double scrollDisplay;
	private long lastScrollFrameNanos;
	private int maxScroll;
	private int panelX;
	private int panelY;
	private int panelW;
	private int panelH;
	private int navWidth;
	private int contentX;
	private int contentTop;
	private int contentBottom;
	private int contentWidth;

	private MaterialIconButton themeToggle;
	private MaterialButton closeButton;
	private MaterialTextField focusedField;

	public MyToolsScreen(Screen parent) {
		super(Component.translatable("mytools.title"));
		this.parent = parent;
		this.pages.add(new AutoToolsPage(this));
		this.pages.add(new AutoFishPage(this));
		this.pages.add(new FallPredictionPage(this));
		this.pages.add(new AppearancePage(this));
		this.pages.add(new AboutPage(this));
	}

	@Override
	protected void init() {
		super.init();
		focusedField = null;
		computeLayout();
		buildTopBar();
		buildNav();
		rebuildPageWidgets();
	}

	private void computeLayout() {
		int margin = Math.max(8, Math.min(24, Math.min(width, height) / 20));
		panelW = Math.min(760, width - margin * 2);
		panelH = Math.min(540, height - margin * 2);
		panelX = (width - panelW) / 2;
		panelY = (height - panelH) / 2;

		navWidth = Math.max(88, Math.min(140, panelW * 22 / 100));
		contentX = panelX + navWidth + 18;
		contentWidth = panelX + panelW - contentX - 16;
		contentTop = panelY + TOP_BAR_HEIGHT + 10;
		contentBottom = panelY + panelH - 14;
	}

	private void buildTopBar() {
		themeToggle = new MaterialIconButton(themeIcon(), this::toggleTheme);
		themeToggle.bounds(panelX + panelW - 16 - 28 - 8 - 28, panelY + (TOP_BAR_HEIGHT - 28) / 2, 28, 28);
		closeButton = new MaterialButton(Component.literal("×"), MaterialButton.Style.TEXT, this::onClose);
		closeButton.bounds(panelX + panelW - 16 - 28, panelY + (TOP_BAR_HEIGHT - 28) / 2, 28, 28);
	}

	private void buildNav() {
		navItems.clear();
		int x = panelX;
		int w = navWidth;
		int y = panelY + TOP_BAR_HEIGHT + 18;

		navItems.add(new MaterialNavItem(Component.translatable("mytools.nav.auto_tools"), pageIndex == 0,
				() -> selectPage(0)).bounds(x, y, w, 30));
		y += 38;
		navItems.add(new MaterialNavItem(Component.translatable("mytools.nav.auto_fish"), pageIndex == 1,
				() -> selectPage(1)).bounds(x, y, w, 30));
		y += 34;
		navItems.add(new MaterialNavItem(Component.translatable("mytools.nav.fall_prediction"), pageIndex == 2,
				() -> selectPage(2)).bounds(x, y, w, 30));
		y += 34;
		navItems.add(new MaterialNavItem(Component.translatable("mytools.nav.appearance"), pageIndex == 3,
				() -> selectPage(3)).bounds(x, y, w, 30));
		y += 34;
		navItems.add(new MaterialNavItem(Component.translatable("mytools.nav.about"), pageIndex == 4,
				() -> selectPage(4)).bounds(x, y, w, 30));
	}

	private MaterialIconButton.Icon themeIcon() {
		return ModConfig.get().theme == ThemeMode.DARK ? MaterialIconButton.Icon.MOON : MaterialIconButton.Icon.SUN;
	}

	public void toggleTheme() {
		setTheme(ModConfig.get().theme.toggled());
	}

	public void setTheme(ThemeMode mode) {
		ModConfig.get().theme = mode;
		ModConfig.save();
		if (themeToggle != null) themeToggle.setIcon(themeIcon());
		rebuildPageWidgets();
	}

	private void selectPage(int index) {
		if (index == pageIndex) return;
		pageIndex = index;
		scrollTarget = 0;
		scrollDisplay = 0;
		lastScrollFrameNanos = 0;
		for (int i = 0; i < navItems.size(); i++) navItems.get(i).setSelected(i == pageIndex);
		rebuildPageWidgets();
	}

	public void rebuildPageWidgets() {
		if (pages.isEmpty()) return;
		MenuPage page = pages.get(pageIndex);
		page.rebuild(contentX, pageTop(), contentWidth);
		int viewport = contentBottom - pageTop();
		maxScroll = Math.max(0, page.contentHeight() - viewport);
		scrollTarget = Math.max(0, Math.min(scrollTarget, maxScroll));
		scrollDisplay = Math.max(0, Math.min(scrollDisplay, maxScroll));
		focusedField = null;
	}

	private int pageTop() {
		return contentTop + (pages.get(pageIndex).showHeader() ? PAGE_HEADER_HEIGHT : 0);
	}

	public int pageViewportHeight() {
		return contentBottom - pageTop();
	}

	private void updateScrollAnimation() {
		long now = System.nanoTime();
		if (lastScrollFrameNanos == 0) {
			lastScrollFrameNanos = now;
			return;
		}

		double dt = Math.min(0.05, (now - lastScrollFrameNanos) / 1_000_000_000.0);
		lastScrollFrameNanos = now;

		if (Math.abs(scrollTarget - scrollDisplay) < 0.01) {
			scrollDisplay = scrollTarget;
			return;
		}

		// Exponential smoothing (~70 ms settle time), independent of frame rate.
		double factor = 1.0 - Math.exp(-dt / 0.07);
		scrollDisplay += (scrollTarget - scrollDisplay) * factor;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g) {
		g.fill(0, 0, width, height, MaterialDraw.withAlpha(MaterialTheme.current().scrim, 150));
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g) {
		int mouseX = g.mouseX();
		int mouseY = g.mouseY();
		float delta = g.partialTicks();
		updateScrollAnimation();
		MaterialTheme t = MaterialTheme.current();
		drawPanel(g, t);
		drawTopBar(g, t, mouseX, mouseY);
		drawNav(g, t, mouseX, mouseY);
		drawPageHeader(g, t);
		drawPage(g, t, mouseX, mouseY, delta);
		drawScrollbar(g, t);
	}

	private void drawPanel(GuiGraphicsExtractor g, MaterialTheme t) {
		MaterialDraw.softShadow(g, panelX, panelY, panelW, panelH, 18, 90);
		MaterialDraw.fillRoundedRect(g, panelX, panelY, panelW, panelH, 16, t.surface);
		MaterialDraw.outlineRoundedRect(g, panelX, panelY, panelW, panelH, 16, t.outlineVariant, 1, t.surface);
		MaterialDraw.hLine(g, panelX + 1, panelY + TOP_BAR_HEIGHT - 1, panelW - 2, t.outlineVariant);
		MaterialDraw.vLine(g, panelX + navWidth, panelY + TOP_BAR_HEIGHT, panelH - TOP_BAR_HEIGHT, t.outlineVariant);
	}

	private void drawTopBar(GuiGraphicsExtractor g, MaterialTheme t, int mouseX, int mouseY) {
		int iconX = panelX + 16;
		int iconY = panelY + (TOP_BAR_HEIGHT - 28) / 2;
		MaterialDraw.fillRoundedRect(g, iconX, iconY, 28, 28, 8, t.primary);
		Component logo = MaterialDraw.ui("M");
		g.text(font, logo, iconX + 14 - font.width(logo) / 2, iconY + 10, t.onPrimary, false);

		g.text(font, MaterialDraw.ui(Component.translatable("mytools.title")), iconX + 38, panelY + 10, t.onSurface, false);
		g.text(font, MaterialDraw.ui(Component.translatable("mytools.subtitle")), iconX + 38, panelY + 25, t.onSurfaceVariant, false);

		themeToggle.render(g, mouseX, mouseY, 0);
		closeButton.render(g, mouseX, mouseY, 0);
	}

	private void drawNav(GuiGraphicsExtractor g, MaterialTheme t, int mouseX, int mouseY) {
		for (MaterialNavItem item : navItems) item.render(g, mouseX, mouseY, 0);

		Component hint = MaterialDraw.ui(Component.translatable("mytools.nav.hint"));
		int hy = panelY + panelH - 24;
		if (hy > panelY + TOP_BAR_HEIGHT + 150) {
			g.text(font, hint, panelX + navWidth / 2 - font.width(hint) / 2, hy, t.onSurfaceVariant, false);
		}
	}

	private void drawPageHeader(GuiGraphicsExtractor g, MaterialTheme t) {
		MenuPage page = pages.get(pageIndex);
		if (!page.showHeader()) return;
		g.pose().pushMatrix();
		g.pose().translate(contentX, contentTop + 6);
		g.pose().scale(1.5f, 1.5f);
		g.text(font, MaterialDraw.ui(page.title()), 0, 0, t.onSurface, false);
		g.pose().popMatrix();
		g.text(font, MaterialDraw.ui(page.subtitle()), contentX, contentTop + 25, t.onSurfaceVariant, false);
		MaterialDraw.hLine(g, contentX, contentTop + PAGE_HEADER_HEIGHT - 6, contentWidth, t.outlineVariant);
	}

	private void drawPage(GuiGraphicsExtractor g, MaterialTheme t, int mouseX, int mouseY, float delta) {
		int viewTop = pageTop();
		int viewBottom = contentBottom;
		g.enableScissor(contentX - 2, viewTop, contentX + contentWidth + 2, viewBottom);
		g.pose().pushMatrix();
		g.pose().translate(0, (float) -scrollDisplay);
		pages.get(pageIndex).render(g, mouseX, mouseY + (int) Math.round(scrollDisplay), delta);
		g.pose().popMatrix();
		g.disableScissor();
	}

	private void drawScrollbar(GuiGraphicsExtractor g, MaterialTheme t) {
		if (maxScroll <= 0) return;
		int viewTop = pageTop();
		int viewH = contentBottom - viewTop;
		int thumbH = Math.max(24, (int) ((long) viewH * viewH / Math.max(1, pages.get(pageIndex).contentHeight())));
		int travel = viewH - thumbH;
		int thumbY = viewTop + (maxScroll == 0 ? 0 : (int) Math.round(travel * scrollDisplay / maxScroll));
		int sx = panelX + panelW - 8;
		MaterialDraw.fillRoundedRect(g, sx, viewTop, 3, viewH, 2, MaterialDraw.withAlpha(t.outlineVariant, 120));
		MaterialDraw.fillRoundedRect(g, sx, thumbY, 3, thumbH, 2, t.primary);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		int mx = (int) event.x();
		int my = (int) event.y();
		int button = event.isLeftMouse() ? 0 : event.button();

		if (closeButton.mouseClicked(mx, my, button)) return true;
		if (themeToggle.mouseClicked(mx, my, button)) return true;
		for (MaterialNavItem item : navItems) {
			if (item.mouseClicked(mx, my, button)) return true;
		}

		int scroll = (int) Math.round(scrollDisplay);
		if (focusedField != null && !focusedField.isHovered(mx, my + scroll)) {
			focusedField.setFocused(false);
			focusedField = null;
		}

		if (mx >= contentX && mx < contentX + contentWidth && my >= pageTop() && my < contentBottom) {
			if (pages.get(pageIndex).mouseClicked(mx, my + scroll, button)) {
				for (MaterialWidget widget : pages.get(pageIndex).widgets()) {
					if (widget instanceof MaterialTextField field && field.focused()) {
						focusedField = field;
						break;
					}
				}
				return true;
			}
		}

		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		int button = event.isLeftMouse() ? 0 : event.button();
		pages.get(pageIndex).mouseReleased(event.x(), event.y() + Math.round(scrollDisplay), button);
		return super.mouseReleased(event);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
		int button = event.isLeftMouse() ? 0 : event.button();
		if (pages.get(pageIndex).mouseDragged(event.x(), event.y() + Math.round(scrollDisplay), button)) return true;
		return super.mouseDragged(event, dragX, dragY);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontalScroll, double verticalScroll) {
		if (maxScroll > 0 && mouseX >= contentX && mouseX <= contentX + contentWidth
				&& mouseY >= pageTop() && mouseY <= contentBottom) {
			scrollTarget = Math.max(0, Math.min(maxScroll, scrollTarget - verticalScroll * 36));
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, horizontalScroll, verticalScroll);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (event.key() == InputConstants.KEY_RSHIFT) {
			onClose();
			return true;
		}
		if (focusedField != null) {
			if (event.key() == InputConstants.KEY_ESCAPE) {
				focusedField.setFocused(false);
				focusedField = null;
				return true;
			}
			if (focusedField.keyPressed(event.key(), event.modifiers())) return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean charTyped(CharacterEvent event) {
		if (focusedField != null && focusedField.charTyped((char) event.codepoint())) return true;
		return super.charTyped(event);
	}

	@Override
	public void onClose() {
		ModConfig.save();
		this.minecraft.gui.setScreen(parent);
	}
}
