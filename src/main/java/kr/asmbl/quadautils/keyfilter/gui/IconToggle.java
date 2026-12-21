/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package kr.asmbl.quadautils.keyfilter.gui;

import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * 누를 때마다 켜고 끄는 20×20 아이콘 버튼 — 바닐라 그림만 쓴다(리소스팩이 바꾸면 같이 바뀐다).
 * 눈은 테 없는 16×16 이라 바닐라 버튼 바탕 가운데에 얹고(친구 화면과 같다), 자물쇠는 테까지 든 20×20 을 그대로 그린다(난이도 잠금 버튼과 같다).
 */
public final class IconToggle extends Button {
	private static final Identifier EYE_OPEN = Identifier.withDefaultNamespace("friends/presence_all");
	private static final Identifier EYE_SHUT = Identifier.withDefaultNamespace("friends/presence_none");

	private final boolean lock;
	private final Component tipOn;
	private final Component tipOff;
	private boolean on;

	private IconToggle(boolean lock, boolean on, Component tipOn, Component tipOff, Consumer<Boolean> changed) {
		super(0, 0, 20, 20, Component.empty(), b -> {
			IconToggle t = (IconToggle) b;
			t.set(!t.on);
			changed.accept(t.on);
		}, DEFAULT_NARRATION);
		this.lock = lock;
		this.tipOn = tipOn;
		this.tipOff = tipOff;
		set(on);
	}

	/** 눈 — {@code shown} 이 참이면 뜬 눈. 툴팁은 누르면 무엇이 되나(«숨기기» · «보이기»). */
	public static IconToggle eye(boolean shown, Consumer<Boolean> changed) {
		return new IconToggle(false, shown, Component.translatable("quadautils.keyfilter.hide"), Component.translatable("quadautils.keyfilter.show"), changed);
	}

	/** 자물쇠 — {@code locked} 가 참이면 잠긴 자물쇠. */
	public static IconToggle lock(boolean locked, Consumer<Boolean> changed) {
		return new IconToggle(true, locked, Component.translatable("quadautils.keyfilter.unlock"), Component.translatable("quadautils.keyfilter.lock"), changed);
	}

	private void set(boolean v) {
		on = v;
		Component tip = v ? tipOn : tipOff;
		setMessage(tip);
		setTooltip(Tooltip.create(tip));
	}

	@Override
	protected void extractContents(GuiGraphicsExtractor graphics) {
		if (lock) {
			String state = !this.active ? "_disabled" : this.isHighlighted() ? "_highlighted" : "";
			Identifier sprite = Identifier.withDefaultNamespace("widget/" + (on ? "locked_button" : "unlocked_button") + state);
			graphics.blitSprite(GuiPipeline.TEXTURED, sprite, getX(), getY(), width, height);
		} else {
			extractDefaultSprite(graphics);
			graphics.blitSprite(GuiPipeline.TEXTURED, on ? EYE_OPEN : EYE_SHUT, getX() + 2, getY() + 2, 16, 16);
		}
	}
}
