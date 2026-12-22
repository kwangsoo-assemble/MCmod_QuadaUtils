/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package kr.asmbl.quadautils.axiom;

import java.util.ArrayList;
import java.util.List;
import kr.asmbl.quadautils.QuadaUtils;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.Identifier;

/**
 * Axiom 컨텍스트 메뉴의 기능 버튼 옆에 묶인 키를 그린다(그림 = R&D팀 리소스팩).
 * ⚠ Axiom 은 EULA 가 역분석 · 수정을 막는다 — Axiom 클래스를 부르거나 믹스인하지 않는다. 바닐라 화면 · 키 목록만 읽는다.
 */
public final class ContextMenuKeys {
	private static final boolean AXIOM = FabricLoader.getInstance().isModLoaded("axiom");
	private static final String TITLE = "Switch Toolbar";

	private ContextMenuKeys() {
	}

	/** 화면을 다 그린 뒤 · 풍선말 앞에 매 프레임. */
	public static void draw(Screen screen, GuiGraphicsExtractor g) {
		if (!AXIOM || !QuadaUtils.config().axiomKeys.enabled || !TITLE.equals(screen.getTitle().getString())) return;
		MenuLayout.Rect anchor = MenuLayout.anchor(widgets(screen));
		if (anchor == null) return;
		Minecraft mc = Minecraft.getInstance();
		for (KeyMapping k : mc.options.keyMappings) {
			int row = row(k.getName());
			if (row < 0) continue;
			KbmKeys.Glyph glyph = KbmKeys.find(k.saveString());
			if (glyph == null) continue;
			Identifier png = Identifier.fromNamespaceAndPath("global", "textures/icon/kbm/" + glyph.name() + (row == 0 && PhantomKey.isOn() ? "_highlight" : "") + ".png");
			if (mc.getResourceManager().getResource(png).isEmpty()) continue;
			g.blit(GuiPipeline.TEXTURED, png, MenuLayout.iconX(anchor, glyph.width()), MenuLayout.iconY(anchor, row, KbmKeys.HEIGHT),
					0f, 0f, glyph.width(), KbmKeys.HEIGHT, glyph.width(), KbmKeys.HEIGHT);
		}
	}

	private static List<MenuLayout.Rect> widgets(Screen screen) {
		List<MenuLayout.Rect> out = new ArrayList<>();
		for (GuiEventListener c : screen.children()) {
			if (c instanceof AbstractWidget w) out.add(new MenuLayout.Rect(w.getX(), w.getY(), w.getWidth(), w.getHeight()));
		}
		return out;
	}

	private static int row(String keyName) {
		for (int i = 0; i < MenuLayout.KEYS.length; i++) {
			if (keyName.equals(MenuLayout.KEYS[i])) return i;
		}
		return -1;
	}
}
