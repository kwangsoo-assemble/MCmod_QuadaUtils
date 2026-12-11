/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * Based on Recursive Resources quadaFork (nl.enjarai.recursiveresources.mixin.ResourcePackManagerMixin, MPL-2.0).
 */
package kr.asmbl.quadautils.mixin;

import com.google.common.collect.ImmutableSet;
import java.util.Set;
import kr.asmbl.quadautils.packs.NestedPackSource;
import net.minecraft.client.resources.ClientPackSource;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.FolderRepositorySource;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.RepositorySource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 클라 리소스팩 저장소에만 하위 폴더 소스를 더한다 — 데이터팩 저장소는 건드리지 않는다.
 * 폴더는 저장소 안의 바닐라 리소스팩 폴더 소스에서 꺼낸다(이 때 Minecraft 는 아직 만들어지는 중이다).
 */
@Mixin(PackRepository.class)
public abstract class PackRepositoryMixin {
	@Shadow
	@Final
	@Mutable
	private Set<RepositorySource> sources;

	@Inject(method = "<init>", at = @At("RETURN"))
	private void quadautils$addNested(RepositorySource[] given, CallbackInfo ci) {
		if (sources.stream().noneMatch(ClientPackSource.class::isInstance)) return;
		for (RepositorySource s : sources) {
			if (s instanceof FolderRepositorySource folder) {
				FolderRepositorySourceAccessor a = (FolderRepositorySourceAccessor) folder;
				if (a.quadautils$packType() != PackType.CLIENT_RESOURCES) continue;
				sources = ImmutableSet.<RepositorySource>builder()
						.addAll(sources)
						.add(new NestedPackSource(a.quadautils$folder(), FolderRepositorySourceAccessor.quadautils$discoveredConfig()))
						.build();
				return;
			}
		}
	}
}
