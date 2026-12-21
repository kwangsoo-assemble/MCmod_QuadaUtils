/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package kr.asmbl.quadautils.migrate;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Consumer;
import kr.asmbl.quadautils.controls.ProfileStore;
import kr.asmbl.quadautils.keyfilter.KeyFilterConfig;

/**
 * 옛 두 모드(KeyBindProfiles · Key Filter)의 파일을 한 번 들인다 — 옛 파일은 건드리지 않는다.
 * 키 필터는 새 파일이 없을 때만 · 프로필은 표시 파일 {@value #KBP_MARK} 이 없을 때 한 번만(지운 프로필이 되살아나지 않게).
 * ⚠ «뿌리 폴더가 처음 생길 때» 로 가리지 않는다 — 팀 프로필 클론 bat 가 게임보다 먼저 그 폴더를 만든다.
 * 마인크래프트를 모른다.
 */
public final class LegacyImport {
	public static final String KBP_MARK = ".kbp_imported";

	private LegacyImport() {
	}

	public static void run(Path configDir, ProfileStore store, Path keyFilterFile, Consumer<String> info, Consumer<String> warn) {
		if (!Files.exists(keyFilterFile)) {
			KeyFilterConfig old = KeyFilterConfig.fromLegacy(configDir.resolve("keyfilter.json"), warn);
			if (old != null) {
				try {
					old.save(keyFilterFile);
					info.accept("옛 Key Filter 설정을 들였다: 숨김 " + old.hidden.size() + ", 잠금 " + old.locked.size() + ", 충돌 표시 " + old.conflictHighlight);
				} catch (IOException e) {
					warn.accept("옛 Key Filter 설정을 저장하지 못했다: " + e);
				}
			}
		}
		try {
			store.ensureRoot();
			Path mark = store.root().resolve(KBP_MARK);
			if (!Files.exists(mark)) {
				// 이미 이 PC 프로필이 있으면(0.2.0 이 들인 PC) 다시 들이지 않고 표시만 남긴다
				if (!store.hasLocalProfiles()) {
					int n = store.importKbp(configDir.resolve("keybindprofiles"), warn);
					if (n > 0) info.accept("옛 KeyBindProfiles 프로필을 들였다: " + n + "개");
				}
				Files.writeString(mark, "QuadaUtils - 옛 KeyBindProfiles 프로필은 이미 한 번 들였다\n", StandardCharsets.UTF_8);
			}
		} catch (IOException e) {
			warn.accept("옛 프로필을 들이지 못했다: " + e);
		}
	}
}
