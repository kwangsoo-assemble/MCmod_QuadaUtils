/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package kr.asmbl.quadautils.controls;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;

/** 프로필에 담는 칸 — 조작 화면 아홉 · 마우스 설정 화면 여섯 + 키 지정. */
public final class ControlFields {
	/** Figura 포크 코어의 «비추는 키» — 코어를 import 하지 않고 이름으로 가른다(코어 없는 프로필에서도 돈다). */
	public static final String FIGURA_MIRROR = "org.figuramc.figura.lua.api.keybind.VanillaMirrorKeyMapping";

	private record Field<T>(String name, Function<Options, OptionInstance<T>> get, Class<T> type) {
	}

	// ⚠ 이름은 options.txt 이름 그대로 — 바꾸면 옛 프로필 파일의 그 칸이 조용히 건너뛰어진다
	private static final List<Field<?>> FIELDS = List.of(
			new Field<>("toggleCrouch", Options::toggleCrouch, Boolean.class),
			new Field<>("toggleSprint", Options::toggleSprint, Boolean.class),
			new Field<>("toggleAttack", Options::toggleAttack, Boolean.class),
			new Field<>("toggleUse", Options::toggleUse, Boolean.class),
			new Field<>("autoJump", Options::autoJump, Boolean.class),
			new Field<>("sprintWindow", Options::sprintWindow, Integer.class),
			new Field<>("quitShortcuts", Options::quitShortcuts, Boolean.class),
			new Field<>("ctrlClickEmulatesRightClick", Options::ctrlClickEmulatesRightClick, Boolean.class),
			new Field<>("operatorItemsTab", Options::operatorItemsTab, Boolean.class),
			new Field<>("mouseSensitivity", Options::sensitivity, Double.class),
			new Field<>("mouseWheelSensitivity", Options::mouseWheelSensitivity, Double.class),
			new Field<>("discrete_mouse_scroll", Options::discreteMouseScroll, Boolean.class),
			new Field<>("invertXMouse", Options::invertMouseX, Boolean.class),
			new Field<>("invertYMouse", Options::invertMouseY, Boolean.class),
			new Field<>("allowCursorChanges", Options::allowCursorChanges, Boolean.class));

	private ControlFields() {
	}

	public static boolean isFiguraMirror(KeyMapping k) {
		return k.getClass().getName().equals(FIGURA_MIRROR);
	}

	/** 지금 조작 설정을 프로필로 — Figura 비추는 키는 담지 않는다. */
	public static ControlProfile capture(Options o) {
		ControlProfile p = new ControlProfile();
		for (Field<?> f : FIELDS) {
			p.options.put(f.name(), f.get().apply(o).get());
		}
		for (KeyMapping k : o.keyMappings) {
			if (!isFiguraMirror(k)) p.keys.put(k.getName(), k.saveString());
		}
		return p;
	}

	/**
	 * 프로필을 입힌다 — 값 넣기 → {@code resetMapping} → {@code options.save()} 뿐.
	 * ⚠ {@code Options.load()} 를 부르지 않는다(부르면 GUI 비율이 창 상한으로 깎인다 · 2026-12-21 원인 조사).
	 * 모르는 칸 · 꼴이 틀린 값 · 범위 밖 값 · 없는 키 이름은 건너뛴다 · 프로필에 없는 키는 그대로. 넣은 칸 수를 돌린다.
	 */
	public static int apply(ControlProfile p, Options o) {
		int n = 0;
		for (Field<?> f : FIELDS) {
			Object v = p.options.get(f.name());
			if (v != null && set(f, o, v)) n++;
		}
		for (KeyMapping k : o.keyMappings) {
			if (isFiguraMirror(k)) continue;
			String v = p.keys.get(k.getName());
			if (v == null) continue;
			try {
				k.setKey(InputConstants.getKey(v));
				n++;
			} catch (RuntimeException e) {
				// 틀린 키 값 — 그 키만 건너뛴다
			}
		}
		KeyMapping.resetMapping();
		o.save();
		return n;
	}

	/** 돌아갈 조작 화면의 칸을 지금 값으로 — 이미 init 된 화면은 다시 만들어지지 않아 옛 값이 남는다. */
	public static void refresh(Screen screen, Options o) {
		if (screen instanceof OptionsSubScreen s) {
			for (Field<?> f : FIELDS) s.resetOption(f.get().apply(o));
		}
	}

	private static <T> boolean set(Field<T> f, Options o, Object raw) {
		T v = convert(f.type(), raw);
		if (v == null) return false;
		OptionInstance<T> inst = f.get().apply(o);
		// ⚠ 범위 밖 값을 그대로 set 하면 바닐라가 기본값으로 되돌린다 — 먼저 걸러 건너뛴다
		if (inst.values().validateValue(v).isEmpty()) return false;
		inst.set(v);
		return true;
	}

	private static <T> T convert(Class<T> type, Object raw) {
		if (type == Boolean.class && raw instanceof Boolean b) return type.cast(b);
		if (type == Integer.class && raw instanceof Number n) return type.cast(n.intValue());
		if (type == Double.class && raw instanceof Number n) return type.cast(n.doubleValue());
		return null;
	}
}
