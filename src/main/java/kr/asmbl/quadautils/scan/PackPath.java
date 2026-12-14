/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package kr.asmbl.quadautils.scan;

/**
 * 하위 폴더 팩 경로({@code /} 구분 · 루트 기준)를 화면용으로 나눈다 — 목록에는 이름만, 툴팁에는 경로.
 */
public final class PackPath {
	private PackPath() {
	}

	/** 하위 폴더에 있는가 — 최상위 팩이면 거짓(툴팁을 띄우지 않는다). */
	public static boolean nested(String rel) {
		return rel.indexOf('/') >= 0;
	}

	/** 폴더 부분({@code §} 서식을 지우고 끝 {@code /} 포함) — 최상위면 빈 글. */
	public static String folder(String rel) {
		int slash = rel.lastIndexOf('/');
		return slash < 0 ? "" : ShaderpackTree.removeFormatting(rel.substring(0, slash + 1));
	}

	/** 팩 이름(서식 그대로) — 마지막 {@code /} 뒤. */
	public static String name(String rel) {
		int slash = rel.lastIndexOf('/');
		return slash < 0 ? rel : rel.substring(slash + 1);
	}
}
