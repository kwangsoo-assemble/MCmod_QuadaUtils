/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package kr.asmbl.quadautils.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import kr.asmbl.quadautils.scan.IgnoreRules;

/**
 * 설정 파일 {@code config/quadautils.json} — 마인크래프트를 모른다(게임 없이 시험한다).
 * ⚠ 파일이 깨졌으면 기본값으로 돌고 파일은 건드리지 않는다(🙋 가 쓴 규칙을 덮어쓰지 않게 · 백업 파일도 안 만든다).
 */
public final class QuConfig {
	public static final String DEFAULT_TITLE = "Minecraft %version% - %player%";

	public int version = 1;
	public Packs resourcePacks = Packs.resourceDefaults();
	public Packs shaderPacks = Packs.shaderDefaults();
	public Dialog dialog = new Dialog();
	public WindowTitle windowTitle = new WindowTitle();
	public Debug debug = new Debug();
	public HudTitle hudTitle = new HudTitle();
	/** 조작 화면의 «프로필…» 버튼과 프로필 화면. */
	public Toggle controlProfiles = new Toggle();
	/** 키 지정 화면의 숨김 · 잠금 · 순서 · 충돌 표시 끄기(설정은 config/quadautils/keyfilter.json). */
	public Toggle keyFilter = new Toggle();
	/** Axiom 컨텍스트 메뉴의 기능 버튼 옆 키 그림. */
	public Toggle axiomKeys = new Toggle();
	/** Axiom 기능 키 분류에 팬텀 켜기/끄기 키(키 목록에서 빠지는 것은 다시 켠 뒤). */
	public Toggle axiomPhantomKey = new Toggle();

	public static final class Packs {
		public boolean nested = true;
		public List<String> ignore = new ArrayList<>();

		static Packs resourceDefaults() {
			Packs p = new Packs();
			p.ignore = new ArrayList<>(List.of(".git", ".vscode", ".idea", "RaD_ResourcePacks/RaD_ResourcePacks_Security/백업"));
			return p;
		}

		static Packs shaderDefaults() {
			Packs p = new Packs();
			p.ignore = new ArrayList<>(List.of(".git", ".vscode", ".idea"));
			return p;
		}

		public IgnoreRules rules(Consumer<String> warn) {
			return IgnoreRules.parse(ignore, warn);
		}
	}

	public static final class Dialog {
		public boolean hideWarning = true;
		public boolean keepScroll = true;
	}

	public static final class WindowTitle {
		public boolean enabled = true;
		public String format = DEFAULT_TITLE;
	}

	public static final class Toggle {
		public boolean enabled = true;
	}

	public static final class Debug {
		public boolean hideHelp = true;
	}

	/** 화면 타이틀 · 부제 크기 — 한 배율로 함께(퍼센트 · 100 = 바닐라). */
	public static final class HudTitle {
		public static final int MIN = 10;
		public static final int MAX = 200;

		public boolean enabled = true;
		public int scale = 50;

		/** 바닐라 배율(타이틀 4 · 부제 2)에 곱할 값 — 꺼져 있으면 1. */
		public float factor() {
			return enabled ? Math.clamp(scale, MIN, MAX) / 100f : 1f;
		}
	}

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

	/** 없으면 기본값으로 만들어 쓴다 · 깨졌으면 기본값(파일은 그대로) — {@code warn} 에 까닭. */
	public static QuConfig load(Path file, Consumer<String> warn) {
		if (!Files.isRegularFile(file)) {
			QuConfig c = new QuConfig();
			try {
				c.save(file);
			} catch (IOException e) {
				warn.accept("설정 파일을 만들지 못했다: " + e);
			}
			return c;
		}
		try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
			QuConfig c = GSON.fromJson(r, QuConfig.class);
			if (c == null) throw new JsonParseException("빈 파일");
			return c.fillMissing();
		} catch (IOException | RuntimeException e) {
			warn.accept("설정 파일을 읽지 못해 기본값으로 돈다(파일은 그대로 둔다): " + e.getMessage());
			return new QuConfig();
		}
	}

	public void save(Path file) throws IOException {
		Files.createDirectories(file.getParent());
		try (Writer w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
			GSON.toJson(this, w);
		}
	}

	/** 옛 파일에 없던 칸은 기본값으로(Gson 은 없는 칸을 null 로 둔다). */
	private QuConfig fillMissing() {
		QuConfig d = new QuConfig();
		if (resourcePacks == null) resourcePacks = d.resourcePacks;
		if (resourcePacks.ignore == null) resourcePacks.ignore = new ArrayList<>();
		if (shaderPacks == null) shaderPacks = d.shaderPacks;
		if (shaderPacks.ignore == null) shaderPacks.ignore = new ArrayList<>();
		if (dialog == null) dialog = d.dialog;
		if (windowTitle == null) windowTitle = d.windowTitle;
		if (windowTitle.format == null) windowTitle.format = DEFAULT_TITLE;
		if (debug == null) debug = d.debug;
		if (hudTitle == null) hudTitle = d.hudTitle;
		if (controlProfiles == null) controlProfiles = d.controlProfiles;
		if (keyFilter == null) keyFilter = d.keyFilter;
		if (axiomKeys == null) axiomKeys = d.axiomKeys;
		if (axiomPhantomKey == null) axiomPhantomKey = d.axiomPhantomKey;
		return this;
	}

	/** 창 제목 꼴 채우기 — 모르는 {@code %…%} 는 그대로 둔다. */
	public static String formatTitle(String format, String version, String player) {
		if (format == null) return "";
		return format.replace("%version%", version == null ? "" : version).replace("%player%", player == null ? "" : player);
	}
}
