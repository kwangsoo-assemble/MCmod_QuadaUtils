/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * From Recursive Resources quadaFork (nl.enjarai.recursiveresources.mixin.RrMixinPlugin, MPL-2.0).
 */
package kr.asmbl.quadautils.mixin;

import java.util.List;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/** Iris 가 없으면 {@code mixin.iris} 아래 믹스인을 건너뛴다(셰이더 기능만 빠지고 게임은 뜬다). */
public final class QuMixinPlugin implements IMixinConfigPlugin {
	private static final boolean IRIS = FabricLoader.getInstance().isModLoaded("iris");

	@Override
	public void onLoad(String mixinPackage) {
		if (!IRIS) {
			org.slf4j.LoggerFactory.getLogger("QuadaUtils").info("Iris 가 없다 — 셰이더팩 하위 폴더 기능은 빠진다");
		}
	}

	@Override
	public String getRefMapperConfig() {
		return null;
	}

	@Override
	public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
		return !mixinClassName.contains(".mixin.iris.") || IRIS;
	}

	@Override
	public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
	}

	@Override
	public List<String> getMixins() {
		return null;
	}

	@Override
	public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
	}

	@Override
	public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
	}
}
