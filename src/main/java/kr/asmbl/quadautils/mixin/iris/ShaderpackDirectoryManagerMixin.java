/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * From Recursive Resources quadaFork (nl.enjarai.recursiveresources.mixin.iris.ShaderpackDirectoryManagerMixin, MPL-2.0).
 * Changed for QuadaUtils: setting switch and ignore rules.
 */
package kr.asmbl.quadautils.mixin.iris;

import java.nio.file.Path;
import java.util.List;
import kr.asmbl.quadautils.QuadaUtils;
import kr.asmbl.quadautils.scan.ShaderpackTree;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Iris 셰이더 목록 — 바로 아래만 보던 것을 하위 폴더 팩까지({@link ShaderpackTree}).
 * 불러오기 · 설정 저장은 Iris 그대로(이름 = shaderpacks 기준 경로).
 */
@Pseudo
@Mixin(targets = "net.irisshaders.iris.shaderpack.discovery.ShaderpackDirectoryManager", remap = false)
public abstract class ShaderpackDirectoryManagerMixin {
	@Shadow(remap = false)
	@Final
	private Path root;

	@Inject(method = "enumerate", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
	private void quadautils$nestedPacks(CallbackInfoReturnable<List<String>> cir) {
		if (!QuadaUtils.config().shaderPacks.nested) return;
		try {
			cir.setReturnValue(ShaderpackTree.list(this.root, QuadaUtils.shaderRules()));
		} catch (Exception e) {
			// ⚠ 실패하면 Iris 원래 목록으로(바로 아래만) — 셰이더 화면이 비지 않게
			QuadaUtils.LOGGER.warn("하위 폴더 셰이더팩을 찾지 못해 Iris 원래 목록으로 돈다", e);
		}
	}
}
