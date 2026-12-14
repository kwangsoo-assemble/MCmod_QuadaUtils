/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package kr.asmbl.quadautils.mixin;

import kr.asmbl.quadautils.QuadaUtils;
import kr.asmbl.quadautils.packs.NestedPackSource;
import kr.asmbl.quadautils.scan.PackPath;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.packs.TransferableSelectionList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 리소스팩 목록 항목 — 하위 폴더 팩에 마우스를 올리면 툴팁으로 폴더 경로를 보인다(목록 제목은 팩 이름만). */
@Mixin(TransferableSelectionList.PackEntry.class)
public abstract class PackEntryMixin {
	private static final String FILE = "file/";

	@Inject(method = "extractContent", at = @At("TAIL"))
	private void quadautils$pathTooltip(GuiGraphicsExtractor graphics, boolean hovered, CallbackInfo ci) {
		if (!hovered || !QuadaUtils.config().resourcePacks.nested) return;
		String id = ((TransferableSelectionList.PackEntry) (Object) this).getPackId();
		if (!id.startsWith(FILE)) return;
		String rel = id.substring(FILE.length());
		if (!PackPath.nested(rel)) return;
		graphics.setTooltipForNextFrame(Minecraft.getInstance().font, NestedPackSource.pathTooltip(rel), graphics.mouseX(), graphics.mouseY());
	}
}
