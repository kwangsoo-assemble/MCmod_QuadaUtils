/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package kr.asmbl.quadautils.keyfilter.gui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import kr.asmbl.quadautils.QuadaUtils;
import kr.asmbl.quadautils.keyfilter.KeyFilterConfig;
import kr.asmbl.quadautils.keyfilter.OrderRules;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/**
 * 키 필터 한 창 — 왼쪽 카테고리(40 %) · 오른쪽 고른 카테고리의 키(60 %).
 * 숨김 · 잠금 · 고정 목록 순서를 여기서 다 정한다 · 키 값은 보여 주지 않는다 · 저장은 화면이 닫힐 때 한 번.
 */
public final class KeyFilterScreen extends Screen {
	private static final int ROW_H = 22;
	private static final int PAD = 6;
	private static final int MID = 6;
	private static final int SMALL = 12;
	private static final int DIM = 0xFF808080;
	private static final int HEAD = 0xFFA0A0A0;
	private static final int WARN = 0xFFFF6060;

	private final Screen parent;
	private final KeyFilterConfig cfg = QuadaUtils.keyFilter();
	/** 지금 있는 카테고리 자리(바닐라 차례) → 이름. Figura 는 한 자리. */
	private final Map<String, Component> present = new LinkedHashMap<>();
	/** 자리 → 키들(바닐라 차례 · Figura 는 옷장 차례). */
	private final Map<String, List<KeyMapping>> keysBySlot = new HashMap<>();
	private String selected;
	private RowList left;
	private RowList right;
	private Button clearKeys;
	private boolean dirty;

	public KeyFilterScreen(Screen parent) {
		super(Component.translatable("quadautils.keyfilter.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		scan();
		int top = 34;
		int bottom = this.height - 54;
		int inner = this.width - 2 * PAD - MID;
		int lw = inner * 40 / 100;
		int rw = inner - lw;
		int rx = PAD + lw + MID;
		left = addRenderableWidget(new RowList(this.minecraft, lw, bottom - top, top));
		left.updateSizeAndPosition(lw, bottom - top, PAD, top);
		right = addRenderableWidget(new RowList(this.minecraft, rw, bottom - top, top));
		right.updateSizeAndPosition(rw, bottom - top, rx, top);

		int cw = Math.min(100, lw);
		addRenderableWidget(Button.builder(Component.translatable("quadautils.keyfilter.clear"), b -> {
			cfg.categoryOrder.clear();
			changed();
		}).bounds(PAD + (lw - cw) / 2, bottom + 4, cw, 20).build());
		clearKeys = addRenderableWidget(Button.builder(Component.translatable("quadautils.keyfilter.clear"), b -> {
			cfg.keyOrder.remove(selected);
			changed();
		}).bounds(rx + (rw - Math.min(100, rw)) / 2, bottom + 4, Math.min(100, rw), 20).build());

		int y = this.height - 26;
		addRenderableWidget(CycleButton.onOffBuilder(cfg.conflictHighlight).create(PAD, y, 150, 20,
				Component.translatable("quadautils.keyfilter.conflict"), (b, v) -> cfg.conflictHighlight = v));
		addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose()).bounds(this.width - PAD - 100, y, 100, 20).build());
		rebuild();
	}

	/** 지금 있는 키를 자리별로 모은다 — 카테고리는 바닐라 차례로 처음 나온 자리. */
	private void scan() {
		present.clear();
		keysBySlot.clear();
		KeyMapping[] all = this.minecraft.options.keyMappings;
		KeyMapping[] sorted = Arrays.copyOf(all, all.length);
		Arrays.sort(sorted);
		for (KeyMapping k : sorted) {
			String id = k.getCategory().id().toString();
			String slot = OrderRules.slot(id);
			if (OrderRules.isFiguraCategory(id)) {
				present.putIfAbsent(slot, Component.translatable("quadautils.keyfilter.figura"));
			} else {
				present.putIfAbsent(slot, k.getCategory().label());
				keysBySlot.computeIfAbsent(slot, s -> new ArrayList<>()).add(k);
			}
		}
		// ⚠ Figura 안은 옷장 차례 = 키 배열 차례(코어가 아바타 키를 등록 차례로 끝에 붙인다)
		for (KeyMapping k : all) {
			if (OrderRules.isFiguraCategory(k.getCategory().id().toString())) {
				keysBySlot.computeIfAbsent(OrderRules.FIGURA_SLOT, s -> new ArrayList<>()).add(k);
			}
		}
		if (selected == null || !present.containsKey(selected)) {
			selected = null;
			for (String id : cfg.categoryOrder) {
				if (present.containsKey(id)) {
					selected = id;
					break;
				}
			}
			if (selected == null && !present.isEmpty()) selected = present.keySet().iterator().next();
		}
	}

	/** 누른 버튼의 줄이 목록에서 빠지지 않게 — 목록은 다음 그리기 때 간다. */
	private void changed() {
		dirty = true;
	}

	private void rebuild() {
		fill(left, categoryRows());
		fill(right, keyRows());
		clearKeys.active = selected != null && !OrderRules.FIGURA_SLOT.equals(selected) && cfg.keyOrder.containsKey(selected);
	}

	private static void fill(RowList list, List<Row> rows) {
		double s = list.scrollAmount();
		list.replaceEntries(rows);
		list.setScrollAmount(s);
	}

	// ---- 왼쪽: 카테고리

	private List<Row> categoryRows() {
		List<Row> rows = new ArrayList<>();
		List<String> order = cfg.categoryOrder;
		if (!order.isEmpty()) rows.add(Row.header(Component.translatable("quadautils.keyfilter.pinned")));
		for (int i = 0; i < order.size(); i++) {
			String id = order.get(i);
			boolean here = present.containsKey(id);
			Component name = here ? present.get(id) : absent(id);
			Row r = new Row(Component.literal((i + 1) + " ").append(name), here ? -1 : DIM, moveButtons(order, i, () -> {
			}));
			if (here) r.select(id.equals(selected), () -> {
				selected = id;
				changed();
			});
			rows.add(r);
		}
		rows.add(Row.header(Component.translatable("quadautils.keyfilter.rest")));
		for (Map.Entry<String, Component> e : present.entrySet()) {
			String id = e.getKey();
			if (order.contains(id)) continue;
			Row r = new Row(e.getValue(), -1, List.of(new Slot(pinButton(() -> order.add(id)), 0)));
			r.select(id.equals(selected), () -> {
				selected = id;
				changed();
			});
			rows.add(r);
		}
		return rows;
	}

	private Component absent(String id) {
		Component base = OrderRules.FIGURA_SLOT.equals(id) ? Component.translatable("quadautils.keyfilter.figura") : Component.literal(id);
		return base.copy().append(" ").append(Component.translatable("quadautils.keyfilter.absent"));
	}

	// ---- 오른쪽: 고른 카테고리의 키

	private List<Row> keyRows() {
		List<Row> rows = new ArrayList<>();
		if (selected == null) return rows;
		List<KeyMapping> keys = keysBySlot.getOrDefault(selected, List.of());
		if (OrderRules.FIGURA_SLOT.equals(selected)) {
			rows.add(Row.header(Component.translatable("quadautils.keyfilter.wardrobe")));
			for (KeyMapping k : keys) rows.add(keyRow(Component.translatable(k.getName()), k.getName(), List.of()));
			return rows;
		}
		Map<String, KeyMapping> byName = new HashMap<>();
		for (KeyMapping k : keys) byName.put(k.getName(), k);
		List<String> pinned = cfg.keyOrder.getOrDefault(selected, new ArrayList<>());
		if (!pinned.isEmpty()) rows.add(Row.header(Component.translatable("quadautils.keyfilter.pinned")));
		for (int i = 0; i < pinned.size(); i++) {
			String n = pinned.get(i);
			KeyMapping k = byName.get(n);
			Component label = k == null ? Component.literal(n).append(" ").append(Component.translatable("quadautils.keyfilter.absent")) : Component.translatable(n);
			List<Slot> order = moveButtons(pinned, i, () -> {
				if (pinned.isEmpty()) cfg.keyOrder.remove(selected);
			});
			rows.add(keyRow(Component.literal((i + 1) + " ").append(label), n, order));
		}
		rows.add(Row.header(Component.translatable("quadautils.keyfilter.rest")));
		String cat = selected;
		for (KeyMapping k : keys) {
			if (pinned.contains(k.getName())) continue;
			rows.add(keyRow(Component.translatable(k.getName()), k.getName(),
					List.of(new Slot(pinButton(() -> cfg.keyOrder.computeIfAbsent(cat, c -> new ArrayList<>()).add(k.getName())), 0))));
		}
		return rows;
	}

	private Row keyRow(Component label, String name, List<Slot> order) {
		List<Slot> w = new ArrayList<>(order);
		w.add(new Slot(IconToggle.eye(!cfg.hidden.contains(name), shown -> {
			if (shown) cfg.hidden.remove(name);
			else cfg.hidden.add(name);
			changed();
		}), 4));
		w.add(new Slot(IconToggle.lock(cfg.locked.contains(name), locked -> {
			if (locked) cfg.locked.add(name);
			else cfg.locked.remove(name);
		}), 2));
		return new Row(label, cfg.hidden.contains(name) ? DIM : -1, w);
	}

	// ---- 순서 버튼

	private List<Slot> moveButtons(List<String> list, int i, Runnable afterRemove) {
		Button up = small("▲", () -> list.add(i - 1, list.remove(i)));
		up.active = i > 0;
		Button down = small("▼", () -> list.add(i + 1, list.remove(i)));
		down.active = i < list.size() - 1;
		Button remove = small("✕", () -> {
			list.remove(i);
			afterRemove.run();
		});
		return List.of(new Slot(up, 0), new Slot(down, 1), new Slot(remove, 1));
	}

	private Button small(String text, Runnable act) {
		return Button.builder(Component.literal(text), b -> {
			act.run();
			changed();
		}).size(SMALL, 20).build();
	}

	private Button pinButton(Runnable act) {
		return Button.builder(Component.translatable("quadautils.keyfilter.pin"), b -> {
			act.run();
			changed();
		}).size(3 * SMALL + 2, 20).build();
	}

	// ---- 그리기 · 닫기

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		if (dirty) {
			dirty = false;
			rebuild();
		}
		super.extractRenderState(graphics);
		graphics.text(font, this.title, (this.width - font.width(this.title)) / 2, 8, -1);
		if (cfg.readOnly) {
			Component w = Component.translatable("quadautils.keyfilter.read_only");
			graphics.text(font, w, (this.width - font.width(w)) / 2, 18, WARN);
		}
		graphics.text(font, Component.translatable("quadautils.keyfilter.categories"), left.getX() + 2, 24, HEAD);
		if (selected != null) {
			Component name = present.containsKey(selected) ? present.get(selected) : Component.literal(selected);
			graphics.text(font, Component.translatable("quadautils.keyfilter.keys_of", name), right.getX() + 2, 24, HEAD);
		}
	}

	@Override
	public void removed() {
		QuadaUtils.saveKeyFilter(cfg);
	}

	@Override
	public void onClose() {
		this.minecraft.gui.setScreen(parent);
	}

	// ---- 목록 · 줄

	private record Slot(AbstractWidget widget, int gapBefore) {
	}

	private static final class RowList extends ContainerObjectSelectionList<Row> {
		RowList(Minecraft mc, int width, int height, int y) {
			super(mc, width, height, y, ROW_H);
		}

		@Override
		public int getRowLeft() {
			return this.getX() + 2;
		}

		@Override
		public int getRowWidth() {
			return this.width - 12;
		}

		@Override
		protected int scrollBarX() {
			return this.getRight() - 6;
		}
	}

	private static final class Row extends ContainerObjectSelectionList.Entry<Row> {
		private final Component label;
		private final int color;
		private final boolean header;
		private final List<Slot> slots;
		private final List<AbstractWidget> widgets = new ArrayList<>();
		private boolean selected;
		private Runnable onSelect;

		Row(Component label, int color, List<Slot> slots) {
			this(label, color, false, slots);
		}

		private Row(Component label, int color, boolean header, List<Slot> slots) {
			this.label = label;
			this.color = color;
			this.header = header;
			this.slots = slots;
			for (Slot s : slots) widgets.add(s.widget());
		}

		static Row header(Component label) {
			return new Row(label, HEAD, true, List.of());
		}

		void select(boolean now, Runnable act) {
			this.selected = now;
			this.onSelect = act;
		}

		@Override
		public void extractContent(GuiGraphicsExtractor graphics, boolean hovered) {
			var font = Minecraft.getInstance().font;
			int ty = getContentYMiddle() - 4;
			if (header) {
				graphics.text(font, label, getContentX() + (getContentWidth() - font.width(label)) / 2, ty, color);
				return;
			}
			if (selected) graphics.fill(getX(), getY(), getX() + getWidth(), getY() + getHeight(), 0x30FFFFFF);
			int total = 0;
			for (Slot s : slots) total += s.gapBefore() + s.widget().getWidth();
			int right = getContentX() + getContentWidth();
			int x = right - total;
			int nameW = x - getContentX() - 4;
			for (Slot s : slots) {
				x += s.gapBefore();
				s.widget().setPosition(x, getContentYMiddle() - 10);
				s.widget().extractRenderState(graphics);
				x += s.widget().getWidth();
			}
			String text = label.getString();
			boolean cut = font.width(text) > nameW;
			if (cut) text = font.plainSubstrByWidth(text, Math.max(0, nameW - font.width("…"))) + "…";
			graphics.text(font, text, getContentX(), ty, color);
			if (cut && hovered && graphics.mouseX() < getContentX() + nameW) {
				graphics.setTooltipForNextFrame(font, label, graphics.mouseX(), graphics.mouseY());
			}
		}

		@Override
		public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
			if (super.mouseClicked(event, doubleClick)) return true;
			if (onSelect != null && !selected) {
				onSelect.run();
				return true;
			}
			return false;
		}

		@Override
		public List<? extends GuiEventListener> children() {
			return widgets;
		}

		@Override
		public List<? extends NarratableEntry> narratables() {
			return widgets;
		}
	}
}
