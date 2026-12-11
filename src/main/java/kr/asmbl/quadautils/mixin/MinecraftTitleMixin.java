/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package kr.asmbl.quadautils.mixin;

import kr.asmbl.quadautils.QuadaUtils;
import kr.asmbl.quadautils.config.QuConfig;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 창 제목 — 바닐라가 제목을 만드는 자리({@code createTitle})의 반환만 바꾼다.
 * 바닐라가 제목을 다시 쓰는 모든 때(월드 들어감 · 나감 · 접속)에 그대로 따라오고, 설정을 저장하면 {@code updateTitle()} 로 바로 바뀐다.
 */
@Mixin(Minecraft.class)
public abstract class MinecraftTitleMixin {
	@Shadow
	public abstract User getUser();

	@Inject(method = "createTitle", at = @At("HEAD"), cancellable = true)
	private void quadautils$title(CallbackInfoReturnable<String> cir) {
		QuConfig c = QuadaUtils.config();
		if (!c.windowTitle.enabled) return;
		User user = getUser();
		String title = QuConfig.formatTitle(c.windowTitle.format, SharedConstants.getCurrentVersion().name(), user == null ? "" : user.getName());
		if (!title.isBlank()) cir.setReturnValue(title);
	}
}
