/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package kr.asmbl.quadautils;

import java.nio.file.Path;
import kr.asmbl.quadautils.config.QuConfig;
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

	@Override
	public void onInitializeClient() {
		QuConfig c = config();
		LOGGER.info("QuadaUtils 켜짐 — 리소스팩 하위 폴더 {} · 셰이더팩 하위 폴더 {} · 다이얼로그 경고 끄기 {} · 창 제목 {} · F3 Help 숨김 {}",
				c.resourcePacks.nested, c.shaderPacks.nested, c.dialog.hideWarning, c.windowTitle.enabled, c.debug.hideHelp);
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
