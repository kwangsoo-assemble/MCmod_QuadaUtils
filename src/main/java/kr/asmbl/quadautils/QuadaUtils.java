/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package kr.asmbl.quadautils;

import java.nio.file.Path;
import java.io.IOException;
import kr.asmbl.quadautils.config.QuConfig;
import kr.asmbl.quadautils.controls.ProfileStore;
import kr.asmbl.quadautils.keyfilter.KeyFilterConfig;
import kr.asmbl.quadautils.migrate.LegacyImport;
import kr.asmbl.quadautils.scan.IgnoreRules;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * QuadaUtils — 클라 편의 기능 한 묶음(26.4 · 클라 전용).
 * 설정은 처음 쓸 때 읽는다 — 팩 저장소는 클라 진입점보다 먼저 만들어질 수 있다.
 */
public final class QuadaUtils implements ClientModInitializer {
	public static final String MOD_ID = "quadautils";
	public static final Logger LOGGER = LoggerFactory.getLogger("QuadaUtils");

	private static volatile QuConfig config;
	private static volatile IgnoreRules resourceRules;
	private static volatile IgnoreRules shaderRules;
	private static volatile KeyFilterConfig keyFilter;

	@Override
	public void onInitializeClient() {
		QuConfig c = config();
		LOGGER.info("QuadaUtils 켜짐: 리소스팩 하위 폴더 {}, 셰이더팩 하위 폴더 {}, 다이얼로그 경고 끄기 {}, 창 제목 {}, F3 Help 숨김 {}",
				c.resourcePacks.nested, c.shaderPacks.nested, c.dialog.hideWarning, c.windowTitle.enabled, c.debug.hideHelp);
		LegacyImport.run(FabricLoader.getInstance().getConfigDir(), profiles(), keyFilterFile(), LOGGER::info, LOGGER::warn);
	}

	/** 이 모드의 파일 자리 {@code config/quadautils/}. */
	public static Path dataDir() {
		return FabricLoader.getInstance().getConfigDir().resolve(MOD_ID);
	}

	public static ProfileStore profiles() {
		return new ProfileStore(dataDir().resolve("control_profiles"));
	}

	public static Path keyFilterFile() {
		return dataDir().resolve("keyfilter.json");
	}

	/** 키 필터 설정 — 처음 쓸 때 읽는다(키 지정 화면을 열 때마다 읽지 않는다). */
	public static KeyFilterConfig keyFilter() {
		KeyFilterConfig k = keyFilter;
		if (k == null) {
			synchronized (QuadaUtils.class) {
				k = keyFilter;
				if (k == null) keyFilter = k = KeyFilterConfig.load(keyFilterFile(), LOGGER::warn);
			}
		}
		return k;
	}

	/** 키 필터 화면이 닫힐 때 한 번. */
	public static synchronized void saveKeyFilter(KeyFilterConfig k) {
		keyFilter = k;
		try {
			k.save(keyFilterFile());
		} catch (IOException e) {
			LOGGER.warn("키 필터 설정을 저장하지 못했다. 이번 실행에만 쓴다", e);
		}
	}

	public static Path configFile() {
		return FabricLoader.getInstance().getConfigDir().resolve(MOD_ID + ".json");
	}

	public static QuConfig config() {
		QuConfig c = config;
		if (c == null) {
			synchronized (QuadaUtils.class) {
				c = config;
				if (c == null) {
					c = QuConfig.load(configFile(), LOGGER::warn);
					apply(c);
				}
			}
		}
		return c;
	}

	/** 설정 화면이 저장한 뒤 — 규칙을 다시 만든다. */
	public static synchronized void apply(QuConfig c) {
		resourceRules = c.resourcePacks.rules(w -> LOGGER.warn("리소스팩 무시 규칙: {}", w));
		shaderRules = c.shaderPacks.rules(w -> LOGGER.warn("셰이더팩 무시 규칙: {}", w));
		config = c;
	}

	public static IgnoreRules resourceRules() {
		config();
		return resourceRules;
	}

	public static IgnoreRules shaderRules() {
		config();
		return shaderRules;
	}
}
