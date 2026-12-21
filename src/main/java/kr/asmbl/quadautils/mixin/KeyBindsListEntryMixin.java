/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package kr.asmbl.quadautils.mixin;

import kr.asmbl.quadautils.QuadaUtils;
import kr.asmbl.quadautils.keyfilter.KeyFilterConfig;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.Button;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 키 지정 목록 한 줄 — 잠근 키는 바꾸기 · 초기화 버튼을 끄고, 충돌 표시를 끈 설정이면 노란 [ ] 와 줄을 안 그린다. */
@Mixin(targets = "net.minecraft.client.gui.screens.options.controls.KeyBindsList$KeyEntry")
public abstract class KeyBindsListEntryMixin {
	@Shadow
	@Final
	private KeyMapping key;

	@Shadow
	@Final
	private Button changeButton;

	@Shadow
	@Final
	private Button resetButton;

	@Shadow
	private boolean hasCollision;

	@Shadow
	protected abstract void updateChangeButtonMessage();

	@Inject(method = "refreshEntry", at = @At("TAIL"))
	private void quadautils$filter(CallbackInfo ci) {
		try {
			quadautils$apply();
		} catch (RuntimeException e) {
			QuadaUtils.LOGGER.error("키 필터 잠금 · 충돌 표시를 못 했다", e);
		}
	}

	private void quadautils$apply() {
		if (!QuadaUtils.config().keyFilter.enabled) return;
		KeyFilterConfig c = QuadaUtils.keyFilter();
		if (!c.conflictHighlight && hasCollision) {
			hasCollision = false;
			changeButton.setTooltip(null);
			updateChangeButtonMessage();
		}
		if (c.locked.contains(key.getName())) {
			changeButton.active = false;
			resetButton.active = false;
		}
	}
}
