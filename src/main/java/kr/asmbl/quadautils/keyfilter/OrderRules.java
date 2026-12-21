/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package kr.asmbl.quadautils.keyfilter;

import java.util.Comparator;
import java.util.List;

/**
 * 키 목록 순서 — «고정 목록에 넣은 것만 먼저 그 차례로, 나머지는 바닐라 차례».
 * 고정 목록이 비면 바닐라와 똑같다(켜고 끄는 버튼이 따로 없다 · 🙋 P9). 마인크래프트를 모른다.
 */
public final class OrderRules {
	/** Figura 카테고리 모두(`figura:cat_<해시>`)가 함께 움직이는 한 자리. */
	public static final String FIGURA_SLOT = "figura:*";

	private OrderRules() {
	}

	/** 정렬할 키 하나 — 게임 쪽이 채운다. */
	public interface Item {
		/** 카테고리 id 문자열(예: {@code minecraft:movement}). */
		String categoryId();

		/** 키 이름(예: {@code key.jump}). */
		String keyName();

		/** 키 목록 배열 안 자리 — Figura 카테고리 안 차례(옷장 차례)로 쓴다. */
		int arrayIndex();
	}

	public static boolean isFiguraCategory(String categoryId) {
		return categoryId.startsWith("figura:cat_");
	}

	public static String slot(String categoryId) {
		return isFiguraCategory(categoryId) ? FIGURA_SLOT : categoryId;
	}

	/**
	 * 바닐라 키 비교({@code KeyMapping.compareTo} — 카테고리 등록 차례 · 그 안 order · 이름)를 받아 고정 목록을 입힌 비교를 만든다.
	 * 카테고리 등록 차례는 바닐라만 안다(private) — 그래서 고정이 아닌 쪽은 바닐라 비교에 넘긴다.
	 */
	public static <T extends Item> Comparator<T> comparator(KeyFilterConfig c, Comparator<? super T> vanillaKeyOrder) {
		return (a, b) -> {
			String ca = a.categoryId();
			String cb = b.categoryId();
			if (!ca.equals(cb)) {
				int pa = c.categoryOrder.indexOf(slot(ca));
				int pb = c.categoryOrder.indexOf(slot(cb));
				if (pa >= 0 || pb >= 0) {
					if (pa < 0) return 1;
					if (pb < 0) return -1;
					if (pa != pb) return Integer.compare(pa, pb);
				}
				return vanillaKeyOrder.compare(a, b);
			}
			if (isFiguraCategory(ca)) return Integer.compare(a.arrayIndex(), b.arrayIndex());
			List<String> pinned = c.keyOrder.get(ca);
			int pa = pinned == null ? -1 : pinned.indexOf(a.keyName());
			int pb = pinned == null ? -1 : pinned.indexOf(b.keyName());
			if (pa >= 0 || pb >= 0) {
				if (pa < 0) return 1;
				if (pb < 0) return -1;
				return Integer.compare(pa, pb);
			}
			return vanillaKeyOrder.compare(a, b);
		};
	}
}
