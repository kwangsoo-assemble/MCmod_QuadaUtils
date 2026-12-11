/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package kr.asmbl.quadautils.mixin;

import java.nio.file.Path;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.FolderRepositorySource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** 바닐라 리소스팩 폴더 소스에서 폴더 · 팩 종류 · 발견 팩 설정을 꺼낸다(하위 폴더 팩도 같게 만들려고). */
@Mixin(FolderRepositorySource.class)
public interface FolderRepositorySourceAccessor {
	@Accessor("folder")
	Path quadautils$folder();

	@Accessor("packType")
	PackType quadautils$packType();

	@Accessor("DISCOVERED_PACK_SELECTION_CONFIG")
	static PackSelectionConfig quadautils$discoveredConfig() {
		throw new AssertionError();
	}
}
