/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package kr.asmbl.quadautils.controls;

import java.util.Collection;
import java.util.Locale;

/** 프로필 이름 검사 — 이름이 곧 Windows 파일 이름이다. 마인크래프트를 모른다. */
public final class ProfileName {
	public static final int MAX = 32;
	private static final String FORBIDDEN = "\\/:*?\"<>|";

	private ProfileName() {
	}

	/** 틀린 까닭(언어 키 끝 · {@code empty} 등) — 맞으면 null. {@code taken} 은 이미 있는 이름들(자기 이름은 빼고 넘긴다). */
	public static String problem(String name, Collection<String> taken) {
		if (name == null || name.isEmpty()) return "empty";
		if (!name.equals(name.strip())) return "spaces";
		if (name.length() > MAX) return "too_long";
		for (int i = 0; i < name.length(); i++) {
			char c = name.charAt(i);
			if (c < 0x20 || FORBIDDEN.indexOf(c) >= 0) return "forbidden";
		}
		if (name.endsWith(".")) return "dot";
		String base = name.toUpperCase(Locale.ROOT);
		int dot = base.indexOf('.');
		if (dot >= 0) base = base.substring(0, dot);
		if (base.matches("CON|PRN|AUX|NUL|COM[0-9]|LPT[0-9]")) return "reserved";
		for (String t : taken) {
			if (t.equalsIgnoreCase(name)) return "taken";
		}
		return null;
	}
}
