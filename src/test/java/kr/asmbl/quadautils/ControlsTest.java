package kr.asmbl.quadautils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import kr.asmbl.quadautils.controls.ControlProfile;
import kr.asmbl.quadautils.controls.ProfileName;
import kr.asmbl.quadautils.controls.ProfileStore;
import kr.asmbl.quadautils.keyfilter.KeyFilterConfig;
import kr.asmbl.quadautils.keyfilter.OrderRules;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ControlsTest {
	private static final java.util.function.Consumer<String> QUIET = w -> {
	};

	// ---- 프로필 이름

	@Test
	void nameRules() {
		List<String> taken = List.of("기본 키설정");
		assertNull(ProfileName.problem("AAAA 개인 키설정", taken));
		assertEquals("empty", ProfileName.problem("", taken));
		assertEquals("spaces", ProfileName.problem(" a", taken));
		assertEquals("forbidden", ProfileName.problem("a/b", taken));
		assertEquals("forbidden", ProfileName.problem("a:b", taken));
		assertEquals("dot", ProfileName.problem("a.", taken));
		assertEquals("reserved", ProfileName.problem("con", taken));
		assertEquals("too_long", ProfileName.problem("x".repeat(ProfileName.MAX + 1), taken));
		assertEquals("taken", ProfileName.problem("기본 키설정", taken));
		assertEquals("taken", ProfileName.problem("ABC", List.of("abc")), "대소문자만 다른 이름은 Windows 에서 같은 파일");
	}

	// ---- 프로필 폴더

	@Test
	void storeCreateListRenameDelete(@TempDir Path dir) throws IOException {
		ProfileStore s = new ProfileStore(dir.resolve("control_profiles"));
		assertTrue(s.list(QUIET).isEmpty());
		ControlProfile p = new ControlProfile();
		p.options.put("toggleSprint", true);
		p.options.put("sprintWindow", 7);
		p.keys.put("key.jump", "key.keyboard.space");
		Path f = s.create("나", p);
		assertEquals(s.root().resolve("나.json"), f, "팀 폴더가 없으면 뿌리에");
		assertFalse(Files.exists(s.teamDir()), "팀 폴더는 만들지 않는다(클론 bat 가 멈춘다)");

		List<ProfileStore.Entry> l = s.list(QUIET);
		assertEquals(1, l.size());
		assertEquals("나", l.get(0).name());
		assertFalse(l.get(0).team());
		assertEquals(Boolean.TRUE, l.get(0).profile().options.get("toggleSprint"));
		assertEquals(7.0, ((Number) l.get(0).profile().options.get("sprintWindow")).doubleValue());

		s.rename(l.get(0), "너");
		assertEquals(List.of("너"), s.names(s.list(QUIET), null));
		s.rename(s.list(QUIET).get(0), "너"); // 같은 이름 · 아무 일 없음
		s.delete(s.list(QUIET).get(0));
		assertTrue(s.list(QUIET).isEmpty());
	}

	@Test
	void teamFolderWhenCloned(@TempDir Path dir) throws IOException {
		ProfileStore s = new ProfileStore(dir);
		Files.createDirectories(s.teamDir().resolve(".git"));
		Files.writeString(s.teamDir().resolve(".git").resolve("x.json"), "{}");
		Path f = s.create("팀 것", new ControlProfile());
		assertTrue(f.startsWith(s.teamDir()), "팀 폴더가 있으면 그 안에");
		List<ProfileStore.Entry> l = s.list(QUIET);
		assertEquals(1, l.size(), ".git 안은 건너뛴다");
		assertTrue(l.get(0).team());
	}

	@Test
	void brokenFileListedButNull(@TempDir Path dir) throws IOException {
		ProfileStore s = new ProfileStore(dir);
		Files.writeString(dir.resolve("깨짐.json"), "{ 틀림", StandardCharsets.UTF_8);
		List<ProfileStore.Entry> l = s.list(QUIET);
		assertEquals(1, l.size());
		assertNull(l.get(0).profile());
		assertEquals("{ 틀림", Files.readString(dir.resolve("깨짐.json"), StandardCharsets.UTF_8), "파일은 그대로");
	}

	@Test
	void importKbp(@TempDir Path dir) throws IOException {
		Path kbp = dir.resolve("keybindprofiles");
		Files.createDirectories(kbp);
		Files.writeString(kbp.resolve("기본 키설정.kbp"), "{\"name\":\"기본 키설정\",\"keybindings\":{\"key.jump\":\"key.keyboard.space\",\"figura.config.panic_button\":\"key.keyboard.unknown\"}}", StandardCharsets.UTF_8);
		Files.writeString(kbp.resolve("current_profile.txt"), "기본 키설정", StandardCharsets.UTF_8);
		Files.writeString(kbp.resolve("깨짐.kbp"), "x", StandardCharsets.UTF_8);
		ProfileStore s = new ProfileStore(dir.resolve("control_profiles"));
		assertEquals(1, s.importKbp(kbp, QUIET));
		ControlProfile p = s.list(QUIET).get(0).profile();
		assertEquals("key.keyboard.space", p.keys.get("key.jump"));
		assertTrue(p.options.isEmpty(), "키만 든 프로필");
		assertEquals(0, s.importKbp(kbp, QUIET), "같은 이름은 건너뛴다");
		assertTrue(Files.exists(kbp.resolve("기본 키설정.kbp")), "옛 파일은 그대로");
	}

	@Test
	void legacyImportAfterTeamClone(@TempDir Path dir) throws IOException {
		Path kbp = dir.resolve("keybindprofiles");
		Files.createDirectories(kbp);
		Files.writeString(kbp.resolve("내 키.kbp"), "{\"name\":\"내 키\",\"keybindings\":{\"key.jump\":\"key.keyboard.space\"}}", StandardCharsets.UTF_8);
		Path root = dir.resolve("control_profiles");
		Files.createDirectories(root.resolve(ProfileStore.TEAM_DIR));
		Files.writeString(root.resolve(ProfileStore.TEAM_DIR).resolve("기본 키설정.json"), "{\"format\":1,\"options\":{},\"keys\":{}}", StandardCharsets.UTF_8);
		ProfileStore s = new ProfileStore(root);
		kr.asmbl.quadautils.migrate.LegacyImport.run(dir, s, dir.resolve("kf.json"), m -> { }, QUIET);
		assertTrue(Files.exists(root.resolve("내 키.json")), "클론이 먼저 폴더를 만들어도 들인다");
		Files.delete(root.resolve("내 키.json"));
		kr.asmbl.quadautils.migrate.LegacyImport.run(dir, s, dir.resolve("kf.json"), m -> { }, QUIET);
		assertFalse(Files.exists(root.resolve("내 키.json")), "지운 프로필은 되살아나지 않는다");
	}

	@Test
	void legacyImportSkipsWhenLocalProfilesExist(@TempDir Path dir) throws IOException {
		Path kbp = dir.resolve("keybindprofiles");
		Files.createDirectories(kbp);
		Files.writeString(kbp.resolve("새.kbp"), "{\"name\":\"새\",\"keybindings\":{}}", StandardCharsets.UTF_8);
		Path root = dir.resolve("control_profiles");
		Files.createDirectories(root);
		Files.writeString(root.resolve("있던 것.json"), "{\"format\":1,\"options\":{},\"keys\":{}}", StandardCharsets.UTF_8);
		kr.asmbl.quadautils.migrate.LegacyImport.run(dir, new ProfileStore(root), dir.resolve("kf.json"), m -> { }, QUIET);
		assertFalse(Files.exists(root.resolve("새.json")), "0.2.0 이 이미 들인 PC 는 다시 안 들인다");
		assertTrue(Files.exists(root.resolve(kr.asmbl.quadautils.migrate.LegacyImport.KBP_MARK)));
	}

	// ---- 키 필터 설정

	@Test
	void keyFilterLegacyAndBroken(@TempDir Path dir) throws IOException {
		Path legacy = dir.resolve("keyfilter.json");
		Files.writeString(legacy, "{\"checkKeyConflicts\":false,\"lockedKeys\":[\"key.drop\"],\"hiddenKeys\":[\"a\",\"b\"],\"disabledKeys\":[\"c\"]}");
		KeyFilterConfig c = KeyFilterConfig.fromLegacy(legacy, QUIET);
		assertNotNull(c);
		assertEquals(List.of("a", "b"), new ArrayList<>(c.hidden));
		assertEquals(List.of("key.drop"), new ArrayList<>(c.locked));
		assertFalse(c.conflictHighlight);

		Path f = dir.resolve("quadautils").resolve("keyfilter.json");
		c.save(f);
		KeyFilterConfig back = KeyFilterConfig.load(f, QUIET);
		assertEquals(c.hidden, back.hidden);
		assertFalse(back.readOnly);

		Files.writeString(f, "틀림");
		KeyFilterConfig broken = KeyFilterConfig.load(f, QUIET);
		assertTrue(broken.readOnly);
		assertThrows(IOException.class, () -> broken.save(f));
		assertEquals("틀림", Files.readString(f), "깨진 파일은 덮지 않는다");
	}

	// ---- 순서

	record K(String categoryId, String keyName, int cat, int arrayIndex, String label) implements OrderRules.Item {
	}

	/** 바닐라 compareTo 흉내 — 카테고리 등록 차례 → 이름. */
	private static final Comparator<K> VANILLA = Comparator.comparingInt(K::cat).thenComparing(K::label);

	private static List<String> sorted(KeyFilterConfig c, List<K> keys) {
		List<K> l = new ArrayList<>(keys);
		l.sort(OrderRules.comparator(c, VANILLA));
		return l.stream().map(K::keyName).toList();
	}

	private static final List<K> KEYS = List.of(
			new K("minecraft:movement", "key.forward", 0, 0, "a 앞으로"),
			new K("minecraft:movement", "key.sprint", 0, 1, "d 달리기"),
			new K("minecraft:movement", "key.sneak", 0, 2, "c 웅크리기"),
			new K("minecraft:gameplay", "key.attack", 3, 3, "a 공격"),
			new K("figura:cat_bbb", "figura.bbb.2", 9, 6, "a 나중 키"),
			new K("figura:cat_bbb", "figura.bbb.1", 9, 5, "z 먼저 키"),
			new K("figura:cat_aaa", "figura.aaa.1", 8, 4, "m"));

	@Test
	void emptyOrderIsVanilla() {
		List<String> s = sorted(new KeyFilterConfig(), KEYS);
		assertEquals(List.of("key.forward", "key.sneak", "key.sprint", "key.attack", "figura.aaa.1", "figura.bbb.1", "figura.bbb.2"), s,
				"카테고리는 등록 차례 · 안은 바닐라 비교 · Figura 안은 옷장(배열) 차례");
	}

	@Test
	void pinnedFirstRestVanilla() {
		KeyFilterConfig c = new KeyFilterConfig();
		c.categoryOrder.add(OrderRules.FIGURA_SLOT);
		c.categoryOrder.add("없는:카테고리");
		c.keyOrder.put("minecraft:movement", new ArrayList<>(List.of("key.sprint", "key.없는것")));
		List<String> s = sorted(c, KEYS);
		assertEquals(List.of("figura.aaa.1", "figura.bbb.1", "figura.bbb.2", "key.sprint", "key.forward", "key.sneak", "key.attack"), s,
				"Figura 한 자리가 맨 앞 · 고정 키 하나만 앞 · 나머지는 바닐라 · 없는 이름은 무시하되 남긴다");
		assertTrue(c.keyOrder.get("minecraft:movement").contains("key.없는것"));
	}
}
