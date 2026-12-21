/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package kr.asmbl.quadautils.controls.gui;

import java.util.List;
import java.util.function.Consumer;
import kr.asmbl.quadautils.controls.ProfileName;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** 이름 묻기 — 새로 만들기 · 이름 바꾸기가 같이 쓴다. 틀린 이름이면 까닭을 띄우고 «완료» 를 끈다. */
public final class ProfileNameScreen extends Screen {
	private static final int W = 200;
	private static final int ERROR_COLOR = 0xFF6060;

	private final Screen parent;
	private final List<String> taken;
	private final Consumer<String> done;
	private String value;
	private EditBox box;
	private Button ok;

	public ProfileNameScreen(Screen parent, Component title, String initial, List<String> taken, Consumer<String> done) {
		super(title);
		this.parent = parent;
		this.value = initial;
		this.taken = taken;
		this.done = done;
	}

	@Override
	protected void init() {
		int x = (this.width - W) / 2;
		int y = this.height / 2 - 30;
		box = new EditBox(font, x, y, W, 20, this.title);
		box.setMaxLength(ProfileName.MAX);
		box.setValue(value);
		box.setResponder(s -> {
			value = s;
			ok.active = problem() == null;
		});
		addRenderableWidget(box);
		int b = (W - 4) / 2;
		ok = addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, btn -> submit()).bounds(x, y + 40, b, 20).build());
		addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, btn -> onClose()).bounds(x + b + 4, y + 40, b, 20).build());
		ok.active = problem() == null;
		setInitialFocus(box);
	}

	private String problem() {
		return ProfileName.problem(value, taken);
	}

	private void submit() {
		if (problem() != null) return;
		this.minecraft.gui.setScreen(parent);
		done.accept(value);
	}

	@Override
	public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
		if (event.isConfirmation() && box.isFocused()) {
			submit();
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		graphics.text(font, this.title, (this.width - font.width(this.title)) / 2, this.height / 2 - 46, -1);
		String p = problem();
		if (p != null && !value.isEmpty()) {
			Component msg = Component.translatable("quadautils.controls.name." + p);
			graphics.text(font, msg, (this.width - font.width(msg)) / 2, this.height / 2 - 6, ERROR_COLOR | 0xFF000000);
		}
	}

	@Override
	public void onClose() {
		this.minecraft.gui.setScreen(parent);
	}
}
