/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package kr.asmbl.quadautils.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import kr.asmbl.quadautils.QuadaUtils;
import net.minecraft.client.gui.Hud;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * 화면 타이틀 · 부제 크기 — 바닐라 {@code Hud.extractTitle} 의 크기 두 번(타이틀 4 · 부제 2)에 설정 배율을 곱한다.
 * 자리(화면 가운데) · 그림자 · 배경 · 페이드는 바닐라 그대로다. 26.4.1 에서 두 번이 아니면 켜질 때 바로 멈춘다(require 2).
 */
@Mixin(Hud.class)
public abstract class HudTitleScaleMixin {
	@WrapOperation(method = "extractTitle",
			at = @At(value = "INVOKE", target = "Lorg/joml/Matrix3x2fStack;scale(FF)Lorg/joml/Matrix3x2f;"), require = 2)
	private Matrix3x2f quadautils$titleScale(Matrix3x2fStack pose, float x, float y, Operation<Matrix3x2f> original) {
		float k = QuadaUtils.config().hudTitle.factor();
		return original.call(pose, x * k, y * k);
	}
}
