package kr.asmbl.quadautils.mixin;

import kr.asmbl.quadautils.QuadaUtils;
import kr.asmbl.quadautils.dialog.ScrollMemory;
import net.minecraft.client.gui.components.ScrollableLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.dialog.DialogScreen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 다이얼로그 스크롤 유지 — 서버가 창을 다시 띄우면 바닐라는 새 화면을 만들어 맨 위로 간다.
 * 새 창이 만들어질 때 앞 창의 스크롤을 그 제목으로 적어 두고, 이 제목으로 적힌 자리로 옮긴다.
 */
@Mixin(DialogScreen.class)
public abstract class DialogScrollMixin extends Screen {
	@Unique
	private static final ScrollMemory quadautils$memory = new ScrollMemory();
	@Unique
	private static @Nullable String quadautils$lastTitle;
	@Unique
	private static @Nullable ScrollableLayout quadautils$lastBody;

	@Shadow
	private @Nullable ScrollableLayout bodyScroll;

	protected DialogScrollMixin(Component title) {
		super(title);
	}

	@Inject(method = "init", at = @At("TAIL"))
	private void quadautils$keepScroll(CallbackInfo ci) {
		if (quadautils$lastBody != null) quadautils$memory.put(quadautils$lastTitle, quadautils$lastBody.getScrollAmount());
		quadautils$lastTitle = this.title.getString();
		quadautils$lastBody = this.bodyScroll;
		if (this.bodyScroll != null && QuadaUtils.config().dialog.keepScroll) {
			this.bodyScroll.setScrollAmount(quadautils$memory.get(quadautils$lastTitle));
		}
	}
}
