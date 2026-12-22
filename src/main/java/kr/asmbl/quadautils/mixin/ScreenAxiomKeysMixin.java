/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package kr.asmbl.quadautils.mixin;

import kr.asmbl.quadautils.axiom.ContextMenuKeys;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 바닐라 화면 그리기 끝(풍선말 바로 앞) — 풍선말이 키 그림에 가리지 않는다. */
@Mixin(Screen.class)
abstract class ScreenAxiomKeysMixin {
	@Inject(method = "extractRenderStateWithTooltipAndSubtitles",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;extractDeferredElements()V"))
	private void quadautils$axiomKeys(GuiGraphicsExtractor g, CallbackInfo ci) {
		ContextMenuKeys.draw((Screen) (Object) this, g);
	}
}
