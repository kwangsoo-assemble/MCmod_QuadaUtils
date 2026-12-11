/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * Based on Recursive Resources quadaFork (nl.enjarai.recursiveresources.pack.NestedFolderPackProvider, MPL-2.0):
 * same pack rule and the same «file/<relative path>» id. Rewritten without Minecraft classes for QuadaUtils.
 */
package kr.asmbl.quadautils.scan;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

/**
 * resourcepacks 폴더의 <b>하위 폴더</b> 리소스팩 찾기 — 마인크래프트를 모른다(게임 없이 시험한다).
 * 팩 = 바로 아래 {@code pack.mcmeta} 가 있는 폴더 또는 {@code .zip} · 팩을 만나면 그 안으로 안 내려간다 · 깊이 제한 없음.
 * 최상위 바로 아래의 팩은 바닐라가 만든다 — 여기서는 안 낸다(같은 ID 가 두 번 생기지 않게).
 */
public final class NestedPackFinder {
	/** 한 번 훑을 때 들어가 보는 폴더 수 상한 — 무시 규칙을 빠뜨린 거대한 폴더 대비. */
	public static final int MAX_FOLDERS = 20000;

	/** 찾은 팩 하나 — {@code rel} 은 루트 기준 상대 경로({@code /} 구분). */
	public record Found(String rel, Path path, boolean zip) {
		/** 바닐라와 같은 꼴의 팩 ID — {@code file/<상대 경로>}(옛 Recursive Resources 와 같음 · options.txt 가 이 이름을 쓴다). */
		public String id() {
			return "file/" + rel;
		}

		/** 폴더 부분({@code §} 서식을 지우고 끝 {@code /} 포함) — 최상위면 빈 글. */
		public String folderPart() {
			int slash = rel.lastIndexOf('/');
			return slash < 0 ? "" : ShaderpackTree.removeFormatting(rel.substring(0, slash + 1));
		}

		/** 팩 이름(서식 그대로). */
		public String name() {
			int slash = rel.lastIndexOf('/');
			return slash < 0 ? rel : rel.substring(slash + 1);
		}
	}

	/** 결과 — {@code truncated} 면 상한에 걸려 멈췄다. */
	public record Result(List<Found> packs, int folders, boolean truncated) {
	}

	private NestedPackFinder() {
	}

	public static Result find(Path root, IgnoreRules rules) throws IOException {
		return find(root, rules, MAX_FOLDERS);
	}

	public static Result find(Path root, IgnoreRules rules, int maxFolders) throws IOException {
		IgnoreRules r = rules == null ? IgnoreRules.NONE : rules;
		List<Found> out = new ArrayList<>();
		int[] folders = {0};
		boolean[] truncated = {false};
		for (Path c : sorted(root)) {
			String name = c.getFileName().toString();
			// 최상위 팩 · 최상위 zip 은 바닐라 몫 · 최상위에는 무시 규칙을 걸지 않지만, 내려갈 폴더는 규칙으로 거른다
			if (!Files.isDirectory(c) || Files.isSymbolicLink(c) || isFolderPack(c)) continue;
			if (r.ignored(name)) continue;
			walk(c, name, r, out, folders, truncated, maxFolders);
			if (truncated[0]) break;
		}
		return new Result(List.copyOf(out), folders[0], truncated[0]);
	}

	public static boolean isFolderPack(Path p) {
		return Files.isDirectory(p) && Files.isRegularFile(p.resolve("pack.mcmeta"));
	}

	public static boolean isZipPack(Path p) {
		return Files.isRegularFile(p) && p.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".zip");
	}

	private static void walk(Path dir, String rel, IgnoreRules rules, List<Found> out, int[] folders, boolean[] truncated, int max) throws IOException {
		if (++folders[0] > max) {
			truncated[0] = true;
			return;
		}
		for (Path c : sorted(dir)) {
			String name = c.getFileName().toString();
			String childRel = rel + "/" + name;
			if (rules.ignored(childRel)) continue;
			if (Files.isDirectory(c)) {
				if (Files.isSymbolicLink(c)) continue;
				if (isFolderPack(c)) {
					out.add(new Found(childRel, c, false));
				} else {
					walk(c, childRel, rules, out, folders, truncated, max);
					if (truncated[0]) return;
				}
			} else if (isZipPack(c)) {
				out.add(new Found(childRel, c, true));
			}
		}
	}

	private static List<Path> sorted(Path dir) throws IOException {
		try (Stream<Path> s = Files.list(dir)) {
			return s.sorted(Comparator.comparing(p -> p.getFileName().toString())).toList();
		}
	}
}
