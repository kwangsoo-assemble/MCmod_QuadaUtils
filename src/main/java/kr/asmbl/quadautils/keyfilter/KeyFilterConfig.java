/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package kr.asmbl.quadautils.keyfilter;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/**
 * 키 필터 설정 {@code config/quadautils/keyfilter.json} — 숨김 · 잠금 · 충돌 표시 · 고정 목록 순서.
 * 이름은 지금 목록에 없어도 지우지 않는다(아바타를 안 입은 동안의 Figura 키 · 뺀 모드의 키). 마인크래프트를 모른다.
 * ⚠ 파일이 깨졌으면 기본값으로 돌고 저장하지 않는다(🙋 가 쓴 것을 덮어쓰지 않게 · 저장소 규칙).
 */
public final class KeyFilterConfig {
	public static final int FORMAT = 1;
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

	public int format = FORMAT;
	public Set<String> hidden = new LinkedHashSet<>();
	public Set<String> locked = new LinkedHashSet<>();
	public boolean conflictHighlight = true;
	/** 카테고리 고정 목록 — Figura 카테고리 모두는 {@link OrderRules#FIGURA_SLOT} 한 자리. */
	public List<String> categoryOrder = new ArrayList<>();
	/** 카테고리 id → 그 안 키 고정 목록(Figura 는 없다 · 옷장 차례). */
	public Map<String, List<String>> keyOrder = new LinkedHashMap<>();

	/** 깨진 파일을 읽어 기본값으로 도는 중이면 참 — 이때는 저장하지 않는다. */
	public transient boolean readOnly;

	public static KeyFilterConfig load(Path file, Consumer<String> warn) {
		if (!Files.isRegularFile(file)) return new KeyFilterConfig();
		try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
			KeyFilterConfig c = GSON.fromJson(r, KeyFilterConfig.class);
			if (c == null) throw new JsonParseException("빈 파일");
			return c.fillMissing();
		} catch (IOException | RuntimeException e) {
			warn.accept("키 필터 설정을 읽지 못해 기본값으로 돈다(파일은 그대로 두고 저장하지 않는다): " + e.getMessage());
			KeyFilterConfig c = new KeyFilterConfig();
			c.readOnly = true;
			return c;
		}
	}

	public void save(Path file) throws IOException {
		if (readOnly) throw new IOException("깨진 설정 파일을 덮어쓰지 않는다: " + file);
		Files.createDirectories(file.getParent());
		try (Writer w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
			GSON.toJson(this, w);
		}
	}

	private KeyFilterConfig fillMissing() {
		if (hidden == null) hidden = new LinkedHashSet<>();
		if (locked == null) locked = new LinkedHashSet<>();
		if (categoryOrder == null) categoryOrder = new ArrayList<>();
		if (keyOrder == null) keyOrder = new LinkedHashMap<>();
		keyOrder.values().removeIf(v -> v == null);
		return this;
	}

	/**
	 * 옛 Key Filter {@code config/keyfilter.json} 에서 숨김 · 잠금 · 충돌 표시만 — {@code disabledKeys} 는 들이지 않는다(🙋 P1).
	 * 옛 파일이 없거나 깨졌으면 null · 옛 파일은 건드리지 않는다.
	 */
	public static KeyFilterConfig fromLegacy(Path legacy, Consumer<String> warn) {
		if (!Files.isRegularFile(legacy)) return null;
		try (Reader r = Files.newBufferedReader(legacy, StandardCharsets.UTF_8)) {
			JsonElement el = JsonParser.parseReader(r);
			if (!el.isJsonObject()) throw new JsonParseException("객체가 아니다");
			JsonObject o = el.getAsJsonObject();
			KeyFilterConfig c = new KeyFilterConfig();
			addAll(c.hidden, o.get("hiddenKeys"));
			addAll(c.locked, o.get("lockedKeys"));
			if (o.has("checkKeyConflicts") && o.get("checkKeyConflicts").isJsonPrimitive()) c.conflictHighlight = o.get("checkKeyConflicts").getAsBoolean();
			return c;
		} catch (IOException | RuntimeException e) {
			warn.accept("옛 키 필터 설정을 읽지 못했다(그대로 둔다): " + e.getMessage());
			return null;
		}
	}

	private static void addAll(Set<String> to, JsonElement arr) {
		if (arr == null || !arr.isJsonArray()) return;
		for (JsonElement e : (JsonArray) arr) {
			if (e.isJsonPrimitive()) to.add(e.getAsString());
		}
	}
}
