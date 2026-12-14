/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package kr.asmbl.quadautils.mixin.iris;

import kr.asmbl.quadautils.QuadaUtils;
import kr.asmbl.quadautils.packs.NestedPackSource;
import kr.asmbl.quadautils.scan.PackPath;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Iris 셰이더팩 목록 항목 — 하위 폴더 팩은 이름만 그리고, 마우스를 올리면 툴팁으로 폴더 경로를 보인다.
 * 불러오기 · 설정 저장은 Iris 그대로(항목이 쥔 이름 = shaderpacks 기준 경로 · 그리는 글만 바꾼다).
 */
@Pseudo
@Mixin(targets = "net.irisshaders.iris.gui.element.ShaderPackSelectionList$ShaderPackEntry", remap = false)
public abstract class ShaderPackEntryMixin {
	@Shadow(remap = false)
	@Final
	private String packName;

	// 이름 폭 재기 · 그리기 — 둘 다 이 호출로 글을 만든다
	@Redirect(method = "extractContent", remap = false, require = 0,
			at = @At(value = "INVOKE", target = "Lnet/minecraft/network/chat/Component;literal(Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;", remap = false))
	private MutableComponent quadautils$shownName(String text) {
		return Component.literal(shown(text));
	}

	// 이름이 줄보다 길 때 자르기 — 경로가 아니라 이름을 자른다
	@Redirect(method = "extractContent", remap = false, require = 0,
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Font;plainSubstrByWidth(Ljava/lang/String;I)Ljava/lang/String;", remap = false))
	private String quadautils$cutName(Font font, String text, int width) {
		return font.plainSubstrByWidth(shown(text), width);
	}

	@Inject(method = "extractContent", at = @At("TAIL"), remap = false, require = 0)
	private void quadautils$pathTooltip(GuiGraphicsExtractor graphics, boolean hovered, CallbackInfo ci) {
		if (!QuadaUtils.config().shaderPacks.nested || !PackPath.nested(this.packName)) return;
		if (!((GuiEventListener) (Object) this).isMouseOver(graphics.mouseX(), graphics.mouseY())) return;
		graphics.setTooltipForNextFrame(Minecraft.getInstance().font, NestedPackSource.pathTooltip(this.packName), graphics.mouseX(), graphics.mouseY());
	}

	private static String shown(String text) {
		return QuadaUtils.config().shaderPacks.nested ? PackPath.name(text) : text;
	}
}
