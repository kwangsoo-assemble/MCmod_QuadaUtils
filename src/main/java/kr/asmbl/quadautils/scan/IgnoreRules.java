/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package kr.asmbl.quadautils.scan;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.regex.Pattern;

/**
 * gitignore 를 줄인 경로 무시 규칙 — 마인크래프트를 모른다(게임 없이 시험한다).
 * <ul>
 *   <li>한 줄에 규칙 하나 · {@code #} 로 시작하면 주석 · 빈 줄 무시 · {@code \} 는 {@code /} 로 · 끝 {@code /} 는 뗀다</li>
 *   <li>{@code /} 가 없으면 이름 규칙 — 어느 깊이든 그 이름(예: {@code .git})</li>
 *   <li>{@code /} 가 있으면 경로 규칙 — 루트(팩 폴더) 기준 상대 경로 전체(앞 {@code /} 는 뗀다)</li>
 *   <li>{@code *} 는 {@code /} 를 넘지 않는 아무 글 · {@code **} 는 {@code /} 를 넘는 아무 글 · {@code ?} 는 한 글자 · 나머지는 글자 그대로</li>
 *   <li>대소문자는 무시한다(Windows 파일 시스템과 같게)</li>
 * </ul>
 * gitignore 의 {@code !}(되살리기)는 없다 — 걸린 폴더 안으로는 내려가지 않아 되살릴 수 없다.
 */
public final class IgnoreRules {
	public static final IgnoreRules NONE = new IgnoreRules(List.of(), List.of());

	private final List<Pattern> names;
	private final List<Pattern> paths;

	private IgnoreRules(List<Pattern> names, List<Pattern> paths) {
		this.names = names;
		this.paths = paths;
	}

	public static IgnoreRules parse(List<String> lines) {
		return parse(lines, w -> {
		});
	}

	/** 쓸 수 없는 줄은 {@code warn} 에 알리고 버린다 — 나머지 규칙은 산다. */
	public static IgnoreRules parse(List<String> lines, Consumer<String> warn) {
		List<Pattern> names = new ArrayList<>();
		List<Pattern> paths = new ArrayList<>();
		if (lines == null) return NONE;
		for (String raw : lines) {
			if (raw == null) continue;
			String s = raw.strip().replace('\\', '/');
			if (s.isEmpty() || s.startsWith("#")) continue;
			while (s.endsWith("/")) s = s.substring(0, s.length() - 1);
			boolean path = s.indexOf('/') >= 0;
			while (s.startsWith("/")) s = s.substring(1);
			if (s.isEmpty()) {
				warn.accept("빈 규칙(«/» 뿐): " + raw);
				continue;
			}
			Pattern p = Pattern.compile(globToRegex(s.toLowerCase(Locale.ROOT)));
			(path ? paths : names).add(p);
		}
		return new IgnoreRules(List.copyOf(names), List.copyOf(paths));
	}

	/** {@code relPath} — 루트 기준 상대 경로({@code /} 구분 · 앞뒤 {@code /} 없음). */
	public boolean ignored(String relPath) {
		if (relPath == null || relPath.isEmpty()) return false;
		String rel = relPath.replace('\\', '/').toLowerCase(Locale.ROOT);
		int slash = rel.lastIndexOf('/');
		String name = slash < 0 ? rel : rel.substring(slash + 1);
		for (Pattern p : names) {
			if (p.matcher(name).matches()) return true;
		}
		for (Pattern p : paths) {
			if (p.matcher(rel).matches()) return true;
		}
		return false;
	}

	public boolean isEmpty() {
		return names.isEmpty() && paths.isEmpty();
	}

	static String globToRegex(String glob) {
		StringBuilder b = new StringBuilder();
		int i = 0;
		while (i < glob.length()) {
			char c = glob.charAt(i);
			if (c == '*') {
				if (i + 1 < glob.length() && glob.charAt(i + 1) == '*') {
					// «**/» 는 0개 이상의 폴더(앞 폴더가 없어도 맞게)
					if (i + 2 < glob.length() && glob.charAt(i + 2) == '/') {
						b.append("(?:.*/)?");
						i += 3;
					} else {
						b.append(".*");
						i += 2;
					}
					continue;
				}
				b.append("[^/]*");
			} else if (c == '?') {
				b.append("[^/]");
			} else {
				b.append(Pattern.quote(String.valueOf(c)));
			}
			i++;
		}
		return b.toString();
	}
}
