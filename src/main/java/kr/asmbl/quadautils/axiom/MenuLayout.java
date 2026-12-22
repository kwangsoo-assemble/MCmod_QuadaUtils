/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package kr.asmbl.quadautils.axiom;

import java.util.List;

/**
 * Axiom 컨텍스트 메뉴의 왼쪽 기능 버튼 자리. 마인크래프트를 모른다.
 * 그 버튼들은 바닐라 위젯이 아니라 화면에서 자리를 읽을 수 없다 — 바닐라 위젯인 게임모드 버튼 줄을 기준점으로 삼고,
 * 화면 그림에서 잰 거리를 더한다(Axiom 6.2.1 · 2026-12-22). 기준점이 안 맞으면 아무것도 그리지 않는다.
 */
public final class MenuLayout {
	/** Axiom 에 없어 이 모드가 더한 키({@link PhantomKey}). */
	public static final String PHANTOM_KEY = "key.quadautils.axiom_phantom";

	/** 버튼 열 위 → 아래의 키 이름. */
	public static final String[] KEYS = {
			PHANTOM_KEY,
			"axiom.keybind.toggle_no_clip_cap",
			"axiom.keybind.toggle_angel_placement_cap",
			"axiom.keybind.toggle_fast_place_cap",
			"axiom.keybind.toggle_infinite_reach_cap",
			"axiom.keybind.toggle_tinker_cap",
			"axiom.keybind.toggle_no_updates_cap",
			"axiom.keybind.toggle_force_place_cap",
			"axiom.keybind.toggle_replace_mode_cap",
			"axiom.keybind.toggle_bulldozer_cap",
	};

	private static final int BUTTON = 20;
	private static final int PITCH = 22;
	private static final int FROM_ANCHOR_X = -28;
	private static final int FROM_ANCHOR_Y = -39;
	private static final int GAP = 2;

	private static final int MODE_W = 60;
	private static final int MODE_STEP = 61;
	private static final int WIDE_W = 182;
	private static final int WIDE_STEP = 21;

	public record Rect(int x, int y, int w, int h) {
	}

	private MenuLayout() {
	}

	/** 게임모드 버튼 셋(한 줄) + 바로 위 넓은 버튼 — 그 줄의 첫 버튼 · 못 찾으면 null. */
	public static Rect anchor(List<Rect> widgets) {
		for (Rect r : widgets) {
			if (r.w != MODE_W || r.h != BUTTON) continue;
			if (widgets.contains(new Rect(r.x + MODE_STEP, r.y, MODE_W, BUTTON))
					&& widgets.contains(new Rect(r.x + 2 * MODE_STEP, r.y, MODE_W, BUTTON))
					&& widgets.contains(new Rect(r.x, r.y - WIDE_STEP, WIDE_W, BUTTON))) {
				return r;
			}
		}
		return null;
	}

	/** 버튼 왼쪽에 오른쪽 맞춤. */
	public static int iconX(Rect anchor, int iconWidth) {
		return anchor.x + FROM_ANCHOR_X - GAP - iconWidth;
	}

	public static int iconY(Rect anchor, int row, int iconHeight) {
		return anchor.y + FROM_ANCHOR_Y + row * PITCH + (BUTTON - iconHeight) / 2;
	}
}
