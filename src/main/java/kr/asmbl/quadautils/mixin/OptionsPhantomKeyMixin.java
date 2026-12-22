/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package kr.asmbl.quadautils.mixin;

import kr.asmbl.quadautils.axiom.PhantomKey;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 다른 모드는 {@code load} 맨 앞에서 키를 더한다 — 그 뒤 · 파일을 읽기 앞에 끼어야 Axiom 키가 보이고 저장된 키도 읽힌다. */
@Mixin(Options.class)
abstract class OptionsPhantomKeyMixin {
	@Shadow
	@Final
	@Mutable
	public KeyMapping[] keyMappings;

	@Inject(method = "load", at = @At(value = "INVOKE", target = "Ljava/io/File;exists()Z", ordinal = 0))
	private void quadautils$phantomKey(CallbackInfo ci) {
		keyMappings = PhantomKey.register(keyMappings);
	}
}
