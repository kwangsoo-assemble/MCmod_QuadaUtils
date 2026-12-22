/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package kr.asmbl.quadautils.config;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import kr.asmbl.quadautils.QuadaUtils;
import kr.asmbl.quadautils.keyfilter.gui.KeyFilterScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.screens.Screen;

/**
 * 설정 화면 — 바닐라 위젯만 쓴다(YACL · Cloth 의존 없음).
 * 고친 값은 화면 칸에만 두고 «완료» 에서 한 번에 저장한다 · 창 크기가 바뀌어 다시 그려도 고친 값은 남는다.
 */
public final class QuConfigScreen extends Screen {
	private static final int GAP = 4;
	private static final int ROW = 20;
	private static final int HINT_COLOR = 0xA0A0A0;

	private final Screen parent;
	private boolean resourceNested;
	private boolean shaderNested;
	private boolean hideWarning;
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
		int third = (w - 2 * GAP) / 3;
		int mid = left + third + GAP;
		int last = mid + third + GAP;
		int y = 6;

		Component head = this.title;
		addRenderableWidget(new StringWidget((this.width - font.width(head)) / 2, y, font.width(head), 10, head, font));
		y += 14;

		addRenderableWidget(toggle(left, y, third, "resource_nested", resourceNested, v -> resourceNested = v));
		addRenderableWidget(toggle(mid, y, third, "shader_nested", shaderNested, v -> shaderNested = v));
		addRenderableWidget(toggle(last, y, third, "hide_warning", hideWarning, v -> hideWarning = v));
		y += ROW + GAP;
		addRenderableWidget(toggle(left, y, third, "hide_help", hideHelp, v -> hideHelp = v));
		addRenderableWidget(toggle(mid, y, third, "control_profiles", controlProfiles, v -> controlProfiles = v));
		addRenderableWidget(toggle(last, y, third, "key_filter", keyFilter, v -> keyFilter = v));
		y += ROW + GAP;
		addRenderableWidget(toggle(left, y, col, "window_title", titleEnabled, v -> titleEnabled = v));
		EditBox format = new EditBox(font, right, y, col, ROW, Component.translatable("quadautils.config.title_format"));
		format.setMaxLength(256);
		format.setValue(titleFormat);
		format.setResponder(s -> titleFormat = s);
		addRenderableWidget(format);
		y += ROW + 2;
		addRenderableWidget(hint(right, y, col, Component.translatable("quadautils.config.title_hint")));
		y += 12;
		addRenderableWidget(toggle(left, y, col, "hud_title", hudTitleEnabled, v -> hudTitleEnabled = v));
		EditBox scale = new EditBox(font, right, y, col, ROW, Component.translatable("quadautils.config.hud_title_scale"));
		scale.setMaxLength(3);
		scale.setValue(hudTitleScale);
		scale.setResponder(s -> hudTitleScale = s);
		addRenderableWidget(scale);
		y += ROW + 2;
		addRenderableWidget(hint(right, y, col, Component.translatable("quadautils.config.hud_title_hint")));
		y += 12;
		addRenderableWidget(toggle(left, y, col, "axiom_keys", axiomKeys, v -> axiomKeys = v));
		addRenderableWidget(toggle(right, y, col, "axiom_phantom_key", axiomPhantomKey, v -> axiomPhantomKey = v));
		y += ROW + GAP;

		addRenderableWidget(label(left, y, col, Component.translatable("quadautils.config.resource_ignore")));
		addRenderableWidget(label(right, y, col, Component.translatable("quadautils.config.shader_ignore")));
		y += 12;
		// ⚠ 1280x720 · GUI 3 (높이 240) 에서 바닥 버튼이 화면 안에 들게 — 가장 작게 28
		int boxH = Math.max(28, this.height - y - (ROW + 2 * GAP + 12));
		MultiLineEditBox rp = MultiLineEditBox.builder().setX(left).setY(y)
				.build(font, col, boxH, Component.translatable("quadautils.config.resource_ignore"));
		rp.setValue(resourceIgnore);
		rp.setValueListener(s -> resourceIgnore = s);
		addRenderableWidget(rp);
		MultiLineEditBox sp = MultiLineEditBox.builder().setX(right).setY(y)
				.build(font, col, boxH, Component.translatable("quadautils.config.shader_ignore"));
		sp.setValue(shaderIgnore);
		sp.setValueListener(s -> shaderIgnore = s);
		addRenderableWidget(sp);
		y += boxH + 2;
		addRenderableWidget(hint(left, y, w, Component.translatable("quadautils.config.ignore_hint")));
		y += 10 + GAP;

		int b = (w - 3 * GAP) / 4;
		addRenderableWidget(Button.builder(Component.translatable("quadautils.config.key_filter_screen"), btn ->
				this.minecraft.gui.setScreen(new KeyFilterScreen(this))).bounds(left, y, b, ROW).build());
		addRenderableWidget(Button.builder(Component.translatable("quadautils.config.defaults"), btn -> {
			load(new QuConfig());
			rebuildWidgets();
		}).bounds(left + b + GAP, y, b, ROW).build());
		addRenderableWidget(Button.builder(Component.translatable("gui.cancel"), btn -> back()).bounds(left + 2 * (b + GAP), y, b, ROW).build());
		addRenderableWidget(Button.builder(Component.translatable("gui.done"), btn -> {
			save();
			back();
		}).bounds(left + 3 * (b + GAP), y, b, ROW).build());
	}

	private CycleButton<Boolean> toggle(int x, int y, int w, String key, boolean value, java.util.function.Consumer<Boolean> set) {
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
