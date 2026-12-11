/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * Same two spots as No Dialog Warning (MIT, see THIRD_PARTY_LICENSES); rewritten with @WrapWithCondition
 * so it follows the QuadaUtils setting.
 */
package kr.asmbl.quadautils.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import kr.asmbl.quadautils.QuadaUtils;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.dialog.DialogScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** 다이얼로그 제목 옆 경고 아이콘 — 설정이 켜져 있으면 제목 줄에도 화면에도 넣지 않는다. */
@Mixin(DialogScreen.class)
public abstract class DialogScreenMixin {
	@WrapWithCondition(method = "createTitleWithWarningButton",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/layouts/LinearLayout;addChild(Lnet/minecraft/client/gui/layouts/LayoutElement;)Lnet/minecraft/client/gui/layouts/LayoutElement;", ordinal = 1))
	private boolean quadautils$titleRow(LinearLayout row, LayoutElement warning) {
		return !QuadaUtils.config().dialog.hideWarning;
	}

	@WrapWithCondition(method = "init",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/dialog/DialogScreen;addRenderableWidget(Lnet/minecraft/client/gui/components/events/GuiEventListener;)Lnet/minecraft/client/gui/components/events/GuiEventListener;"))
	private boolean quadautils$widget(DialogScreen<?> screen, GuiEventListener warning) {
		return !QuadaUtils.config().dialog.hideWarning;
	}
}
