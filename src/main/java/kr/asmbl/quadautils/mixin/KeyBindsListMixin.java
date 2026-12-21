/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package kr.asmbl.quadautils.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import kr.asmbl.quadautils.QuadaUtils;
import kr.asmbl.quadautils.keyfilter.gui.KeyListOrder;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.options.controls.KeyBindsList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** 키 지정 목록 — 숨긴 키를 빼고, 고정 목록 · Figura 옷장 차례로 늘어놓는다. 목록은 화면을 열 때마다 새로 만든다. */
@Mixin(KeyBindsList.class)
public abstract class KeyBindsListMixin {
	// ⚠ Operation.call 은 가변 인자 — 배열을 넘길 때는 (Object) 로 감싸야 원소로 흩어지지 않는다
	@WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lorg/apache/commons/lang3/ArrayUtils;clone([Ljava/lang/Object;)[Ljava/lang/Object;"))
	private Object[] quadautils$hide(Object[] keys, Operation<Object[]> original) {
		Object[] out = original.call((Object) keys);
		if (!QuadaUtils.config().keyFilter.enabled) return out;
		try {
			return KeyListOrder.hide((KeyMapping[]) out, QuadaUtils.keyFilter());
		} catch (RuntimeException e) {
			QuadaUtils.LOGGER.error("키 필터 숨김을 못 했다 - 바닐라 목록으로 둔다", e);
			return out;
		}
	}

	@WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Ljava/util/Arrays;sort([Ljava/lang/Object;)V"))
	private void quadautils$sort(Object[] keys, Operation<Void> original) {
		if (!QuadaUtils.config().keyFilter.enabled) {
			original.call((Object) keys);
			return;
		}
		try {
			KeyListOrder.sort(keys, Minecraft.getInstance().options.keyMappings, QuadaUtils.keyFilter());
		} catch (RuntimeException e) {
			QuadaUtils.LOGGER.error("키 필터 순서를 못 정했다 - 바닐라 차례로 둔다", e);
			original.call((Object) keys);
		}
	}
}
