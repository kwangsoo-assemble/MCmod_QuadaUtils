/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * Based on Recursive Resources quadaFork (nl.enjarai.recursiveresources.pack.NestedFolderPackProvider, MPL-2.0).
 * Changed for QuadaUtils: ignore rules, pack-name titles with a folder-path tooltip, 26.4 pack API.
 */
package kr.asmbl.quadautils.packs;

import java.nio.file.Path;
import java.util.Optional;
import java.util.function.Consumer;
import kr.asmbl.quadautils.QuadaUtils;
import kr.asmbl.quadautils.scan.NestedPackFinder;
import kr.asmbl.quadautils.scan.PackPath;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.packs.FilePackResources;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.RepositorySource;

/**
 * resourcepacks 폴더의 하위 폴더 리소스팩을 바닐라 팩으로 낸다 — 최상위는 바닐라 {@code FolderRepositorySource} 몫.
 * ID 는 바닐라 · 옛 Recursive Resources 와 같은 {@code file/<상대 경로>}(options.txt 가 그대로 이어진다).
 */
public final class NestedPackSource implements RepositorySource {
	/** 툴팁의 폴더 부분 글 색 — 바닐라 팩 설명 글과 비슷한 밝기. */
	public static final int FOLDER_COLOR = 0xA0A0A0;

	private final Path root;
	private final PackSelectionConfig selection;

	public NestedPackSource(Path root, PackSelectionConfig selection) {
		this.root = root;
		this.selection = selection;
	}

	@Override
	public void loadPacks(Consumer<Pack> out) {
		if (!QuadaUtils.config().resourcePacks.nested) return;
		NestedPackFinder.Result r;
		try {
			r = NestedPackFinder.find(root, QuadaUtils.resourceRules());
		} catch (Exception e) {
			QuadaUtils.LOGGER.warn("하위 폴더 리소스팩을 찾지 못했다 — 최상위 팩만 보인다", e);
			return;
		}
		if (r.truncated()) {
			QuadaUtils.LOGGER.warn("하위 폴더 리소스팩 찾기가 폴더 {} 개에서 멈췄다 — 큰 폴더를 무시 규칙에 넣어 주세요", NestedPackFinder.MAX_FOLDERS);
		}
		for (NestedPackFinder.Found f : r.packs()) {
			Pack.ResourcesSupplier supplier = f.zip()
					? new FilePackResources.FileResourcesSupplier(f.path())
					: new PathPackResources.PathResourcesSupplier(f.path());
			PackLocationInfo info = new PackLocationInfo(f.id(), Component.literal(f.name()), PackSource.DEFAULT, Optional.empty());
			// pack.mcmeta 가 깨졌으면 null — 그 팩만 빠진다(바닐라와 같음)
			Pack pack = Pack.readMetaAndCreate(info, supplier, PackType.CLIENT_RESOURCES, selection);
			if (pack != null) out.accept(pack);
		}
	}

	/**
	 * 툴팁 글 — 회색 폴더 경로 + 원래 팩 이름(리소스팩 · 셰이더팩 같이 쓴다).
	 * 목록 제목은 이름만이라 경로가 길어도 이름이 잘리지 않는다 · 부모 색이 자식에 번지지 않게 빈 글에 둘을 따로 붙인다.
	 */
	public static Component pathTooltip(String rel) {
		MutableComponent t = Component.empty();
		String folder = PackPath.folder(rel);
		if (!folder.isEmpty()) t.append(Component.literal(folder).withColor(FOLDER_COLOR));
		return t.append(Component.literal(PackPath.name(rel)));
	}
}
