/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package kr.asmbl.quadautils.controls;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * 조작 프로필 하나 — 이름은 파일 이름이라 여기 두지 않는다(두 곳에 두면 어긋난다).
 * 칸 이름은 {@code options.txt} 이름 그대로 · 키 값은 {@code options.txt} 의 {@code key_…} 값 꼴 그대로.
 * 마인크래프트를 모른다(게임 없이 시험한다).
 */
public final class ControlProfile {
	public static final int FORMAT = 1;

	public int format = FORMAT;
	/** 조작 · 마우스 칸 — 값은 JSON 제 꼴(참 · 정수 · 실수) · 칸 차례를 지킨다. */
	public Map<String, Object> options = new LinkedHashMap<>();
	/** 키 이름 → 키 값 — 이름 차례로 적는다(팀 저장소 diff 가 깔끔하게). */
	public Map<String, String> keys = new TreeMap<>();

	/** 옛 파일 · 손으로 고친 파일에 빠진 칸을 채운다(Gson 은 없는 칸을 null 로 둔다). */
	ControlProfile fillMissing() {
		if (options == null) options = new LinkedHashMap<>();
		if (keys == null) keys = new TreeMap<>();
		else if (!(keys instanceof TreeMap)) keys = new TreeMap<>(keys);
		return this;
	}
}
