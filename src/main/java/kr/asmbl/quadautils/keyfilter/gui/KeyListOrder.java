/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package kr.asmbl.quadautils.keyfilter.gui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import kr.asmbl.quadautils.keyfilter.KeyFilterConfig;
import kr.asmbl.quadautils.keyfilter.OrderRules;
import net.minecraft.client.KeyMapping;

/**
 * 키 지정 목록의 숨김 · 순서 — 믹스인이 부른다.
 * ⚠ 믹스인 꾸러미({@code mixin/}) 안에는 이런 도우미 · record 를 두지 않는다 — Mixin 이 그 꾸러미 클래스를 싣지 못하게 막아 목록 생성자가 멈춘다.
 */
public final class KeyListOrder {
	private KeyListOrder() {
	}

	public static KeyMapping[] hide(KeyMapping[] keys, KeyFilterConfig c) {
		if (c.hidden.isEmpty()) return keys;
		return Arrays.stream(keys).filter(k -> !c.hidden.contains(k.getName())).toArray(KeyMapping[]::new);
	}

	/** {@code keys} 를 제자리에서 늘어놓는다 — {@code all} 은 등록 차례 배열(Figura 옷장 차례를 여기서 읽는다). */
	public static void sort(Object[] keys, KeyMapping[] all, KeyFilterConfig c) {
		Map<KeyMapping, Integer> at = new IdentityHashMap<>();
		for (int i = 0; i < all.length; i++) at.put(all[i], i);
		List<Item> items = new ArrayList<>(keys.length);
		for (Object o : keys) {
			KeyMapping k = (KeyMapping) o;
			items.add(new Item(k, k.getCategory().id().toString(), k.getName(), at.getOrDefault(k, Integer.MAX_VALUE)));
		}
		items.sort(OrderRules.comparator(c, (a, b) -> a.key().compareTo(b.key())));
		for (int i = 0; i < keys.length; i++) keys[i] = items.get(i).key();
	}

	private record Item(KeyMapping key, String categoryId, String keyName, int arrayIndex) implements OrderRules.Item {
	}
}
