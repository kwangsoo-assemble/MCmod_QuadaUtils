/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package kr.asmbl.quadautils.config;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import kr.asmbl.quadautils.QuadaUtils;
import kr.asmbl.quadautils.keyfilter.gui.KeyFilterScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.tabs.GridLayoutTab;
import net.minecraft.client.gui.components.tabs.MenuTabBar;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

/**
 * 설정 화면 — 갈래마다 탭 하나(팩 · 화면 · 조작 · Axiom) · 바닐라 위젯만 쓴다(YACL · Cloth 의존 없음).
 * 새 기능의 단추는 그 갈래 탭에 더한다.
 * 고친 값은 화면 칸에만 두고 «완료» 에서 한 번에 저장한다 · 창 크기가 바뀌어 다시 그려도 고친 값과 보던 탭은 남는다.
 */
public final class QuConfigScreen extends Screen {
	private static final int GAP = 4;
	private static final int ROW = 20;
	private static final int HINT_COLOR = 0xA0A0A0;
	/** 탭 막대(24) 아래 첫 줄. */
	private static final int TOP = 34;
	private static final int FOOTER = 32;

	private final Screen parent;
	private MenuTabBar tabBar;
	private int page;
	private boolean resourceNested;
	private boolean shaderNested;
	private boolean hideWarning;
	private boolean keepScroll;
	private boolean titleEnabled;
	private boolean hideHelp;
	private boolean hudTitleEnabled;
	private boolean controlProfiles;
	private boolean keyFilter;
	private boolean axiomKeys;
	private boolean axiomPhantomKey;
	private String hudTitleScale;
	private String titleFormat;
	private String resourceIgnore;
	private String shaderIgnore;

	public QuConfigScreen(Screen parent) {
		super(Component.translatable("quadautils.config.title"));
		this.parent = parent;
		load(QuadaUtils.config());
	}

	private void load(QuConfig c) {
		resourceNested = c.resourcePacks.nested;
		shaderNested = c.shaderPacks.nested;
		hideWarning = c.dialog.hideWarning;
		keepScroll = c.dialog.keepScroll;
		titleEnabled = c.windowTitle.enabled;
		hideHelp = c.debug.hideHelp;
		hudTitleEnabled = c.hudTitle.enabled;
		controlProfiles = c.controlProfiles.enabled;
		keyFilter = c.keyFilter.enabled;
		axiomKeys = c.axiomKeys.enabled;
		axiomPhantomKey = c.axiomPhantomKey.enabled;
		hudTitleScale = Integer.toString(c.hudTitle.scale);
		titleFormat = c.windowTitle.format;
		resourceIgnore = String.join("\n", c.resourcePacks.ignore);
		shaderIgnore = String.join("\n", c.shaderPacks.ignore);
	}

	@Override
	protected void init() {
		int w = Math.min(this.width - 20, 420);
		int left = (this.width - w) / 2;
		int col = (w - GAP) / 2;
		int right = left + col + GAP;

		List<Page> pages = List.of(packs(left, right, col, w), display(left, right, col), controls(left, right, col), axiom(left, right, col, w));
		TabManager tabs = new TabManager(this::addRenderableWidget, this::removeWidget, t -> page = pages.indexOf(t), t -> {
		});
		tabBar = MenuTabBar.builder(tabs, this.width)
				.addTab(Component.translatable("quadautils.config.tab.packs"), pages.get(0))
				.addTab(Component.translatable("quadautils.config.tab.display"), pages.get(1))
				.addTab(Component.translatable("quadautils.config.tab.controls"), pages.get(2))
				.addTab(Component.translatable("quadautils.config.tab.axiom"), pages.get(3))
				.build();
		addRenderableWidget(tabBar);
		tabBar.arrangeElements(this.width);
		tabBar.selectTab(page, false);

		int b = (w - 2 * GAP) / 3;
		int y = this.height - FOOTER + (FOOTER - ROW) / 2;
		addRenderableWidget(Button.builder(Component.translatable("quadautils.config.defaults"), btn -> {
			load(new QuConfig());
			rebuildWidgets();
		}).bounds(left, y, b, ROW).build());
		addRenderableWidget(Button.builder(Component.translatable("gui.cancel"), btn -> back()).bounds(left + b + GAP, y, b, ROW).build());
		addRenderableWidget(Button.builder(Component.translatable("gui.done"), btn -> {
			save();
			back();
		}).bounds(left + 2 * (b + GAP), y, b, ROW).build());
	}

	private Page packs(int left, int right, int col, int w) {
		Page p = new Page();
		int y = TOP;
		p.add(toggle(left, y, col, "resource_nested", resourceNested, v -> resourceNested = v));
		p.add(toggle(right, y, col, "shader_nested", shaderNested, v -> shaderNested = v));
		y += ROW + GAP;
		p.add(label(left, y, col, Component.translatable("quadautils.config.resource_ignore")));
		p.add(label(right, y, col, Component.translatable("quadautils.config.shader_ignore")));
		y += 12;
		int boxH = Math.max(28, this.height - FOOTER - y - 16);
		p.add(ignoreBox(left, y, col, boxH, "resource_ignore", resourceIgnore, s -> resourceIgnore = s));
		p.add(ignoreBox(right, y, col, boxH, "shader_ignore", shaderIgnore, s -> shaderIgnore = s));
		p.add(hint(left, y + boxH + 3, w, Component.translatable("quadautils.config.ignore_hint")));
		return p;
	}

	private Page display(int left, int right, int col) {
		Page p = new Page();
		int y = TOP;
		p.add(toggle(left, y, col, "hide_warning", hideWarning, v -> hideWarning = v));
		p.add(toggle(right, y, col, "hide_help", hideHelp, v -> hideHelp = v));
		y += ROW + GAP;
		p.add(toggle(left, y, col, "keep_scroll", keepScroll, v -> keepScroll = v));
		y += ROW + 2 * GAP;
		p.add(toggle(left, y, col, "window_title", titleEnabled, v -> titleEnabled = v));
		p.add(field(right, y, col, 256, "title_format", titleFormat, s -> titleFormat = s));
		p.add(hint(right, y + ROW + 2, col, Component.translatable("quadautils.config.title_hint")));
		y += ROW + 12 + 2 * GAP;
		p.add(toggle(left, y, col, "hud_title", hudTitleEnabled, v -> hudTitleEnabled = v));
		p.add(field(right, y, col, 3, "hud_title_scale", hudTitleScale, s -> hudTitleScale = s));
		p.add(hint(right, y + ROW + 2, col, Component.translatable("quadautils.config.hud_title_hint")));
		return p;
	}

	private Page controls(int left, int right, int col) {
		Page p = new Page();
		int y = TOP;
		p.add(toggle(left, y, col, "control_profiles", controlProfiles, v -> controlProfiles = v));
		p.add(toggle(right, y, col, "key_filter", keyFilter, v -> keyFilter = v));
		y += ROW + GAP;
		p.add(Button.builder(Component.translatable("quadautils.config.key_filter_screen"), btn ->
				this.minecraft.gui.setScreen(new KeyFilterScreen(this))).bounds(right, y, col, ROW).build());
		return p;
	}

	private Page axiom(int left, int right, int col, int w) {
		Page p = new Page();
		int y = TOP;
		p.add(toggle(left, y, col, "axiom_keys", axiomKeys, v -> axiomKeys = v));
		p.add(toggle(right, y, col, "axiom_phantom_key", axiomPhantomKey, v -> axiomPhantomKey = v));
		p.add(hint(left, y + ROW + 4, w, Component.translatable("quadautils.config.axiom_hint")));
		return p;
	}

	/** Ctrl+Tab · Ctrl+숫자로 탭 옮기기(바닐라 탭 화면과 같다). */
	@Override
	public boolean keyPressed(KeyEvent event) {
		return tabBar != null && tabBar.keyPressed(event) || super.keyPressed(event);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g) {
		super.extractRenderState(g);
		g.blit(GuiPipeline.TEXTURED, Screen.FOOTER_SEPARATOR, 0, this.height - FOOTER - 2, 0f, 0f, this.width, 2, 32, 2);
	}

	/** 탭 하나 — 위젯 자리는 만들 때 이미 정했다. 화면 크기가 바뀌면 {@code init} 이 통째로 다시 만든다. */
	private static final class Page extends GridLayoutTab {
		private final List<AbstractWidget> widgets = new ArrayList<>();

		void add(AbstractWidget widget) {
			widgets.add(widget);
		}

		@Override
		public void visitChildren(Consumer<AbstractWidget> visitor) {
			widgets.forEach(visitor);
		}

		@Override
		public void doLayout(ScreenRectangle area) {
		}
	}

	private EditBox field(int x, int y, int w, int max, String key, String value, Consumer<String> set) {
		EditBox box = new EditBox(font, x, y, w, ROW, Component.translatable("quadautils.config." + key));
		box.setMaxLength(max);
		box.setValue(value);
		box.setResponder(set);
		return box;
	}

	private MultiLineEditBox ignoreBox(int x, int y, int w, int h, String key, String value, Consumer<String> set) {
		MultiLineEditBox box = MultiLineEditBox.builder().setX(x).setY(y).build(font, w, h, Component.translatable("quadautils.config." + key));
		box.setValue(value);
		box.setValueListener(set);
		return box;
	}

	private CycleButton<Boolean> toggle(int x, int y, int w, String key, boolean value, Consumer<Boolean> set) {
		return CycleButton.onOffBuilder(value).create(x, y, w, ROW, Component.translatable("quadautils.config." + key), (btn, v) -> set.accept(v));
	}

	private StringWidget label(int x, int y, int w, Component text) {
		return new StringWidget(x, y, w, 10, text, font);
	}

	private StringWidget hint(int x, int y, int w, Component text) {
		return new StringWidget(x, y, w, 10, text.copy().withColor(HINT_COLOR), font);
	}

	private void save() {
		QuConfig c = new QuConfig();
		c.resourcePacks.nested = resourceNested;
		c.resourcePacks.ignore = lines(resourceIgnore);
		c.shaderPacks.nested = shaderNested;
		c.shaderPacks.ignore = lines(shaderIgnore);
		c.dialog.hideWarning = hideWarning;
		c.dialog.keepScroll = keepScroll;
		c.windowTitle.enabled = titleEnabled;
		c.windowTitle.format = titleFormat;
		c.debug.hideHelp = hideHelp;
		c.hudTitle.enabled = hudTitleEnabled;
		c.hudTitle.scale = parseScale(hudTitleScale, c.hudTitle.scale);
		c.controlProfiles.enabled = controlProfiles;
		c.keyFilter.enabled = keyFilter;
		c.axiomKeys.enabled = axiomKeys;
		c.axiomPhantomKey.enabled = axiomPhantomKey;
		try {
			c.save(QuadaUtils.configFile());
		} catch (IOException e) {
			QuadaUtils.LOGGER.warn("설정을 저장하지 못했다. 이번 실행에만 쓴다", e);
		}
		QuadaUtils.apply(c);
		// 창 제목은 그 자리에서 · 팩 목록은 다음에 팩 화면을 열 때(바닐라 · Iris 가 그때 다시 찾는다)
		this.minecraft.updateTitle();
	}

	/** 빈 칸 · 숫자 아님은 기본값 · 범위 밖은 끝값으로. */
	static int parseScale(String text, int fallback) {
		try {
			return Math.clamp(Integer.parseInt(text.strip()), QuConfig.HudTitle.MIN, QuConfig.HudTitle.MAX);
		} catch (NumberFormatException e) {
			return fallback;
		}
	}

	/** 빈 줄만 버린다 — 주석 줄({@code #})은 🙋 가 쓴 그대로 남긴다. */
	static List<String> lines(String text) {
		List<String> out = new ArrayList<>();
		for (String s : text.split("\\R")) {
			if (!s.isBlank()) out.add(s.strip());
		}
		return out;
	}

	private void back() {
		this.minecraft.gui.setScreen(parent);
	}

	@Override
	public void onClose() {
		back();
	}
}
