package kr.asmbl.quadautils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import kr.asmbl.quadautils.axiom.KbmKeys;
import kr.asmbl.quadautils.axiom.MenuLayout;
import kr.asmbl.quadautils.axiom.MenuLayout.Rect;
import org.junit.jupiter.api.Test;

class AxiomMenuTest {
	private static final List<Rect> MENU = List.of(new Rect(229, 157, 60, 20), new Rect(290, 157, 60, 20), new Rect(351, 157, 60, 20),
			new Rect(229, 136, 182, 20), new Rect(229, 115, 182, 20), new Rect(416, 192, 12, 12));

	@Test
	void keyNames() {
		assertEquals(new KbmKeys.Glyph("q", 12), KbmKeys.find("key.keyboard.q"));
		assertEquals(new KbmKeys.Glyph("mouse_left", 12), KbmKeys.find("key.mouse.left"));
		assertEquals(64, KbmKeys.find("key.keyboard.space").width());
		assertNull(KbmKeys.find("key.keyboard.unknown"), "안 묶인 키");
		assertNull(KbmKeys.find("key.keyboard.world.1"), "표에 없는 키");
	}

	@Test
	void iconsSitLeftOfButtons() {
		Rect a = MenuLayout.anchor(MENU);
		assertEquals(new Rect(229, 157, 60, 20), a);
		assertEquals(199, MenuLayout.iconX(a, 12) + 12, "버튼 왼쪽 끝(201)에서 2 띄움");
		assertEquals(122, MenuLayout.iconY(a, 0, 12));
		assertEquals(122 + 9 * 22, MenuLayout.iconY(a, 9, 12));
		assertEquals(10, MenuLayout.KEYS.length);
		assertEquals(MenuLayout.PHANTOM_KEY, MenuLayout.KEYS[0]);
		assertEquals("axiom.keybind.toggle_no_clip_cap", MenuLayout.KEYS[1]);
	}

	@Test
	void otherScreensHaveNoAnchor() {
		assertNull(MenuLayout.anchor(List.of()));
		assertNull(MenuLayout.anchor(MENU.subList(0, 3)), "위 넓은 버튼이 없으면 다른 화면");
		assertNull(MenuLayout.anchor(MENU.subList(1, 6)));
	}
}
