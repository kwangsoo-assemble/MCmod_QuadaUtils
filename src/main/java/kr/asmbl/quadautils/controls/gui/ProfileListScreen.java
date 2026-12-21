/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package kr.asmbl.quadautils.controls.gui;

import com.mojang.blaze3d.Blaze3D;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import kr.asmbl.quadautils.QuadaUtils;
import kr.asmbl.quadautils.controls.ControlFields;
import kr.asmbl.quadautils.controls.ControlProfile;
import kr.asmbl.quadautils.controls.ProfileStore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/**
 * 조작 프로필 화면 — 줄마다 [불러오기] [이름] [저장] [삭제] · 아래 [새로 만들기…] [폴더 열기] [완료].
 * 묻는 것은 덮어쓰는 저장 · 삭제뿐이다(불러오기는 다른 프로필을 다시 불러오면 된다).
 */
public final class ProfileListScreen extends Screen {
	private static final int BTN = 56;
	private static final int GAP = 4;
	private static final int ROW_H = 24;
	private static final int LOCAL_COLOR = 0xFFA0A0A0;
	private static final SystemToast.SystemToastId TOAST = new SystemToast.SystemToastId(2000L);

	private final Screen parent;
	private final ProfileStore store = QuadaUtils.profiles();
	private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
	private List<ProfileStore.Entry> entries = List.of();
	private RowList list;

	public ProfileListScreen(Screen parent) {
		super(Component.translatable("quadautils.controls.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		layout.addTitleHeader(this.title, font);
		list = layout.addToContents(new RowList(this.minecraft, this.width, layout.getContentHeight(), layout.getHeaderHeight()));
		LinearLayout foot = layout.addToFooter(LinearLayout.horizontal().spacing(8));
		foot.addChild(Button.builder(Component.translatable("quadautils.controls.new"), b -> askNew()).width(100).build());
		foot.addChild(Button.builder(Component.translatable("quadautils.controls.open_folder"), b -> openFolder()).width(100).build());
		foot.addChild(Button.builder(CommonComponents.GUI_DONE, b -> onClose()).width(100).build());
		layout.visitWidgets(this::addRenderableWidget);
		reload();
		repositionElements();
	}

	@Override
	protected void repositionElements() {
		layout.arrangeElements();
		if (list != null) list.updateSize(this.width, layout);
	}

	private void reload() {
		entries = store.list(QuadaUtils.LOGGER::warn);
		List<Row> rows = new ArrayList<>();
		for (ProfileStore.Entry e : entries) rows.add(new Row(e));
		list.replaceEntries(rows);
	}

	private void back() {
		this.minecraft.gui.setScreen(this);
		reload();
	}

	// ---- 동작

	private void load(ProfileStore.Entry e) {
		ControlFields.apply(e.profile(), this.minecraft.options);
		// ⚠ 돌아갈 조작 화면은 이미 그려져 있어 옛 값을 보인다 — 칸을 지금 값으로 맞춘다
		ControlFields.refresh(parent, this.minecraft.options);
		toast("quadautils.controls.loaded", e.name());
	}

	private void rename(ProfileStore.Entry e) {
		this.minecraft.gui.setScreen(new ProfileNameScreen(this, Component.translatable("quadautils.controls.rename_title"), e.name(), store.names(entries, e), n -> {
			if (n.equals(e.name())) return;
			try {
				store.rename(e, n);
			} catch (IOException ex) {
				fail(ex);
			}
			reload();
		}));
	}

	private void save(ProfileStore.Entry e) {
		this.minecraft.gui.setScreen(new ConfirmScreen(yes -> {
			if (yes) {
				try {
					store.overwrite(e, ControlFields.capture(this.minecraft.options));
					toast("quadautils.controls.saved", e.name());
				} catch (IOException ex) {
					fail(ex);
				}
			}
			back();
		}, Component.translatable("quadautils.controls.save_title"), Component.translatable("quadautils.controls.save_message", e.name())));
	}

	private void delete(ProfileStore.Entry e) {
		this.minecraft.gui.setScreen(new ConfirmScreen(yes -> {
			if (yes) {
				try {
					store.delete(e);
				} catch (IOException ex) {
					fail(ex);
				}
			}
			back();
		}, Component.translatable("quadautils.controls.delete_title"), Component.translatable("quadautils.controls.delete_message", e.name())));
	}

	private void askNew() {
		this.minecraft.gui.setScreen(new ProfileNameScreen(this, Component.translatable("quadautils.controls.new_title"), "", store.names(entries, null), n -> {
			try {
				ControlProfile p = ControlFields.capture(this.minecraft.options);
				store.create(n, p);
				toast("quadautils.controls.saved", n);
			} catch (IOException ex) {
				fail(ex);
			}
			reload();
		}));
	}

	private void openFolder() {
		try {
			store.ensureRoot();
			Blaze3D.openPath(store.root());
		} catch (IOException ex) {
			fail(ex);
		}
	}

	private void toast(String key, String name) {
		SystemToast.addOrUpdate(this.minecraft.gui.toastManager(), TOAST, Component.translatable(key), Component.literal(name));
	}

	private void fail(IOException ex) {
		QuadaUtils.LOGGER.warn("조작 프로필 파일을 다루지 못했다", ex);
		SystemToast.addOrUpdate(this.minecraft.gui.toastManager(), TOAST, Component.translatable("quadautils.controls.failed"), Component.literal(String.valueOf(ex.getMessage())));
	}

	@Override
	public void onClose() {
		this.minecraft.gui.setScreen(parent);
	}

	// ---- 목록

	private final class RowList extends ContainerObjectSelectionList<Row> {
		RowList(Minecraft mc, int width, int height, int y) {
			super(mc, width, height, y, ROW_H);
		}

		@Override
		public int getRowWidth() {
			return Math.min(420, this.width - 24);
		}
	}

	private final class Row extends ContainerObjectSelectionList.Entry<Row> {
		private final ProfileStore.Entry entry;
		private final List<Button> buttons;

		Row(ProfileStore.Entry e) {
			this.entry = e;
			Button load = Button.builder(Component.translatable("quadautils.controls.load"), b -> load(e)).size(BTN, 20).build();
			load.active = e.profile() != null;
			buttons = List.of(load,
					Button.builder(Component.translatable("quadautils.controls.rename"), b -> rename(e)).size(BTN, 20).build(),
					Button.builder(Component.translatable("quadautils.controls.save"), b -> save(e)).size(BTN, 20).build(),
					Button.builder(Component.translatable("quadautils.controls.delete"), b -> delete(e)).size(BTN, 20).build());
		}

		@Override
		public void extractContent(GuiGraphicsExtractor graphics, boolean hovered) {
			int right = getContentX() + getContentWidth();
			int x = right - buttons.size() * BTN - (buttons.size() - 1) * GAP;
			int y = getContentYMiddle() - 10;
			for (Button b : buttons) {
				b.setPosition(x, y);
				b.extractRenderState(graphics);
				x += BTN + GAP;
			}
			int nameW = right - buttons.size() * (BTN + GAP) - getContentX() - GAP;
			Component tag = entry.profile() == null ? Component.translatable("quadautils.controls.broken")
					: entry.team() ? null : Component.translatable("quadautils.controls.local");
			int tagW = tag == null ? 0 : font.width(tag) + 4;
			String name = entry.name();
			boolean cut = font.width(name) > nameW - tagW;
			if (cut) name = font.plainSubstrByWidth(name, Math.max(0, nameW - tagW - font.width("…"))) + "…";
			int ty = getContentYMiddle() - 4;
			graphics.text(font, name, getContentX(), ty, entry.team() ? -1 : LOCAL_COLOR);
			if (tag != null) graphics.text(font, tag, getContentX() + font.width(name) + 4, ty, LOCAL_COLOR);
			if (cut && hovered && graphics.mouseX() < getContentX() + nameW) {
				graphics.setTooltipForNextFrame(font, Component.literal(entry.name()), graphics.mouseX(), graphics.mouseY());
			}
		}

		@Override
		public List<? extends GuiEventListener> children() {
			return buttons;
		}

		@Override
		public List<? extends NarratableEntry> narratables() {
			return buttons;
		}
	}
}
