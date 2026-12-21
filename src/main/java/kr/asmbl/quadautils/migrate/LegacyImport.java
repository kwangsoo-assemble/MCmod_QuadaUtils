/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package kr.asmbl.quadautils.migrate;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Consumer;
import kr.asmbl.quadautils.controls.ProfileStore;
import kr.asmbl.quadautils.keyfilter.KeyFilterConfig;

/**
 * 옛 두 모드(KeyBindProfiles · Key Filter)의 파일을 한 번 들인다 — 옛 파일은 건드리지 않는다.
 * 키 필터는 새 파일이 없을 때만 · 프로필은 프로필 뿌리가 처음 생길 때만(지운 프로필이 되살아나지 않게).
 * 마인크래프트를 모른다.
 */
public final class LegacyImport {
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
			if (store.ensureRoot()) {
				int n = store.importKbp(configDir.resolve("keybindprofiles"), warn);
				if (n > 0) info.accept("옛 KeyBindProfiles 프로필을 들였다: " + n + "개");
			}
		} catch (IOException e) {
			warn.accept("프로필 폴더를 만들지 못했다: " + e);
		}
	}
}
