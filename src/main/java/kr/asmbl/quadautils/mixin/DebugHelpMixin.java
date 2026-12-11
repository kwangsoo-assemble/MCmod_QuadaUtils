/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package kr.asmbl.quadautils.mixin;

import kr.asmbl.quadautils.QuadaUtils;
import net.minecraft.client.gui.components.debug.DebugGroup;
import net.minecraft.client.gui.components.debug.DebugGroups;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * F3 화면의 Help 묶음 — 줄을 받는 쪽({@code DebugScreenOverlay$1.addToGroup}) 한 자리에서 HELP 만 버린다.
 * ⚠ 익명 클래스 번호({@code $1})는 MC 판이 바뀌면 밀릴 수 있다 — {@code require = 0} 이라 빠져도 게임은 뜨고 Help 만 다시 보인다.
 */
@Mixin(targets = "net.minecraft.client.gui.components.DebugScreenOverlay$1")
public abstract class DebugHelpMixin {
	@Inject(method = "addToGroup(Lnet/minecraft/client/gui/components/debug/DebugGroup;Ljava/lang/String;)V",
			at = @At("HEAD"), cancellable = true, require = 0)
	private void quadautils$line(DebugGroup group, String line, CallbackInfo ci) {
		if (hide(group)) ci.cancel();
	}

	@Inject(method = "addToGroup(Lnet/minecraft/client/gui/components/debug/DebugGroup;Ljava/util/Collection;)V",
			at = @At("HEAD"), cancellable = true, require = 0)
	private void quadautils$lines(DebugGroup group, java.util.Collection<String> lines, CallbackInfo ci) {
		if (hide(group)) ci.cancel();
	}

	@Inject(method = "addToGroup(Lnet/minecraft/client/gui/components/debug/DebugGroup;Lnet/minecraft/client/gui/components/debug/DebugCustomRenderer;)V",
			at = @At("HEAD"), cancellable = true, require = 0)
	private void quadautils$custom(DebugGroup group, net.minecraft.client.gui.components.debug.DebugCustomRenderer renderer, CallbackInfo ci) {
		if (hide(group)) ci.cancel();
	}

	private static boolean hide(DebugGroup group) {
		return group == DebugGroups.HELP && QuadaUtils.config().debug.hideHelp;
	}
}
