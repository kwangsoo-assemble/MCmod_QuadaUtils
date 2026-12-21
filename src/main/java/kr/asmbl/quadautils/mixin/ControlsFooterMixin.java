/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package kr.asmbl.quadautils.mixin;

import kr.asmbl.quadautils.QuadaUtils;
import kr.asmbl.quadautils.controls.gui.ProfileListScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.OptionsList;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.gui.screens.options.controls.ControlsScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 조작 화면 바닥 줄 — [완료](200) 하나를 [프로필…](150) [완료](150) 로.
 * {@code ControlsScreen} 은 {@code addFooter} 를 따로 두지 않아 부모 {@code OptionsSubScreen} 에 끼우고 화면 종류로 가른다.
 */
@Mixin(OptionsSubScreen.class)
public abstract class ControlsFooterMixin extends Screen {
	@Shadow
	@Final
	public HeaderAndFooterLayout layout;

	@Shadow
	protected @Nullable OptionsList list;

	protected ControlsFooterMixin(Component title) {
		super(title);
	}

	@Inject(method = "addFooter", at = @At("HEAD"), cancellable = true)
	private void quadautils$profileButton(CallbackInfo ci) {
		if (!((Object) this instanceof ControlsScreen) || !QuadaUtils.config().controlProfiles.enabled) return;
		Screen self = this;
		LinearLayout row = layout.addToFooter(LinearLayout.horizontal().spacing(8));
		row.addChild(Button.builder(Component.translatable("quadautils.controls.button"), b -> {
			// ⚠ 슬라이더는 마우스를 놓기 전까지 값을 options 에 안 넣는다 — 먼저 넣어야 «저장» 이 지금 값을 담는다
			if (list != null) list.applyUnsavedChanges();
			this.minecraft.gui.setScreen(new ProfileListScreen(self));
		}).width(150).build());
		row.addChild(Button.builder(CommonComponents.GUI_DONE, b -> self.onClose()).width(150).build());
		ci.cancel();
	}
}
