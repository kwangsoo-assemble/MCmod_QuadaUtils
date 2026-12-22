/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package kr.asmbl.quadautils.axiom;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * 키 id({@code key.keyboard.q}) → 키 그림 이름 · 폭. 마인크래프트를 모른다.
 * ⚠ {@code kbm_keys.json} 은 하네스 {@code output/rp_2641/kbm_glyphs.json} 에서 뽑는다 — 손으로 고치지 않는다.
 */
public final class KbmKeys {
	/** 그림 높이 — 모든 키가 같다. */
	public static final int HEIGHT = 12;

	public record Glyph(String name, int width) {
	}

	private static final Map<String, Glyph> ALL = load();

	private KbmKeys() {
	}

	/** 안 묶인 키 · 표에 없는 키는 null. */
	public static Glyph find(String keyId) {
		return ALL.get(keyId);
	}

	private static Map<String, Glyph> load() {
		try (InputStream in = KbmKeys.class.getResourceAsStream("/assets/quadautils/kbm_keys.json")) {
			if (in == null) return Map.of();
			return new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), new TypeToken<Map<String, Glyph>>() {
			}.getType());
		} catch (IOException e) {
			return Map.of();
		}
	}
}
