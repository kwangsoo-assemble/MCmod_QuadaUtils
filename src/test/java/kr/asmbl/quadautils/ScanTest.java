package kr.asmbl.quadautils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import kr.asmbl.quadautils.config.QuConfig;
import kr.asmbl.quadautils.dialog.ScrollMemory;
import kr.asmbl.quadautils.scan.IgnoreRules;
import kr.asmbl.quadautils.scan.NestedPackFinder;
import kr.asmbl.quadautils.scan.PackPath;
import kr.asmbl.quadautils.scan.ShaderpackTree;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ScanTest {
	private static final String ARCHIVE = "RaD_ResourcePacks/RaD_ResourcePacks_Security/백업";

	// ---- 무시 규칙

	@Test
	void nameRuleMatchesAnyDepthCaseInsensitive() {
		IgnoreRules r = IgnoreRules.parse(List.of(".git"));
		assertTrue(r.ignored(".git"));
		assertTrue(r.ignored("a/.git"));
		assertTrue(r.ignored("a/b/.GIT"));
		assertFalse(r.ignored("a/.github"));
		assertFalse(r.ignored("a/.git/x"), "이름 규칙은 마지막 이름에만 — 걸린 폴더 안으로는 애초에 안 내려간다");
	}

	@Test
	void pathRuleMatchesOnlyThatPlace() {
		IgnoreRules r = IgnoreRules.parse(List.of(ARCHIVE));
		assertTrue(r.ignored(ARCHIVE));
		assertFalse(r.ignored("RaD_ResourcePacks/RaD_ResourcePacks_Security/.프로젝트"));
		assertFalse(r.ignored("백업"));
		assertFalse(r.ignored("x/" + ARCHIVE));
	}

	@Test
	void slashesAndBackslashesAreTheSame() {
		IgnoreRules r = IgnoreRules.parse(List.of("RaD_ResourcePacks\\RaD_ResourcePacks_Security\\백업\\", "/top/"));
		assertTrue(r.ignored(ARCHIVE));
		assertTrue(r.ignored("top/x".substring(0, 3)));
		assertTrue(r.ignored("top"));
	}

	@Test
	void commentsBlankAndOddLines() {
		List<String> warns = new ArrayList<>();
		IgnoreRules r = IgnoreRules.parse(List.of("# 주석", "", "   ", "[", "/", ".vscode"), warns::add);
		assertTrue(r.ignored("a/.vscode"));
		assertTrue(r.ignored("x/["), "[ 는 글자 그대로");
		assertFalse(r.ignored("x/#"));
		assertEquals(1, warns.size(), "«/» 뿐인 줄 하나만 버린다");
	}

	@Test
	void globs() {
		IgnoreRules r = IgnoreRules.parse(List.of("*.bak", "a/*/old", "**/temp", "b?c"));
		assertTrue(r.ignored("x/y/pack.bak"));
		assertTrue(r.ignored("a/q/old"));
		assertFalse(r.ignored("a/q/w/old"), "* 는 / 를 넘지 않는다");
		assertTrue(r.ignored("temp"));
		assertTrue(r.ignored("x/y/temp"));
		assertTrue(r.ignored("z/bxc"));
		assertFalse(r.ignored("z/bxxc"));
	}

	// ---- 셰이더 목록

	@Test
	void shaderTreeUsesRulesInsteadOfDotSkip(@TempDir Path root) throws IOException {
		Files.createDirectories(root.resolve("RaD_ShaderPacks/팩A/shaders"));
		Files.createDirectories(root.resolve("RaD_ShaderPacks/.git/숨은팩/shaders"));
		Files.createDirectories(root.resolve(".묶음/팩B/shaders"));
		Files.createFile(root.resolve("바로.zip"));
		Files.createDirectories(root.resolve("a/b/c/d/깊은팩/shaders"));

		List<String> none = ShaderpackTree.list(root, IgnoreRules.NONE);
		assertTrue(none.contains("RaD_ShaderPacks/팩A"));
		assertTrue(none.contains("RaD_ShaderPacks/.git/숨은팩"), "규칙이 없으면 점 폴더도 훑는다(옛 고정 동작 대신 규칙)");
		assertTrue(none.contains(".묶음/팩B"));
		assertTrue(none.contains("바로.zip"));
		assertFalse(none.contains("a/b/c/d/깊은팩"), "깊이 4 미만");

		List<String> withGit = ShaderpackTree.list(root, IgnoreRules.parse(List.of(".git")));
		assertFalse(withGit.contains("RaD_ShaderPacks/.git/숨은팩"));
		assertTrue(withGit.contains(".묶음/팩B"));
	}

	// ---- 리소스팩 하위 폴더

	@Test
	void nestedPacks(@TempDir Path root) throws IOException {
		pack(root.resolve("최상위팩"));
		Files.createFile(root.resolve("최상위.zip"));
		pack(root.resolve("RaD_ResourcePacks/RaD_ResourcePacks_Daily/.프로젝트/§c코어 시스템"));
		pack(root.resolve("RaD_ResourcePacks/RaD_ResourcePacks_Daily/.프로젝트/§c코어 시스템/안쪽/팩아님"));
		pack(root.resolve(ARCHIVE + "/컴플릿/옛팩"));
		pack(root.resolve("RaD_ResourcePacks/.git/x"));
		Files.createDirectories(root.resolve("묶음"));
		Files.createFile(root.resolve("묶음/팩.zip"));
		Files.createFile(root.resolve("묶음/메모.txt"));

		NestedPackFinder.Result none = NestedPackFinder.find(root, IgnoreRules.NONE);
		List<String> ids = none.packs().stream().map(NestedPackFinder.Found::id).toList();
		assertTrue(ids.contains("file/RaD_ResourcePacks/RaD_ResourcePacks_Daily/.프로젝트/§c코어 시스템"), "옛 Recursive Resources · options.txt 와 같은 ID");
		assertTrue(ids.contains("file/" + ARCHIVE + "/컴플릿/옛팩"));
		assertTrue(ids.contains("file/묶음/팩.zip"));
		assertFalse(ids.contains("file/최상위팩"), "최상위는 바닐라 몫");
		assertFalse(ids.contains("file/최상위.zip"));
		assertFalse(ids.stream().anyMatch(i -> i.contains("팩아님")), "팩 안으로는 안 내려간다");

		IgnoreRules rules = new QuConfig().resourcePacks.rules(w -> {
		});
		List<String> ids2 = NestedPackFinder.find(root, rules).packs().stream().map(NestedPackFinder.Found::id).toList();
		assertFalse(ids2.contains("file/" + ARCHIVE + "/컴플릿/옛팩"), "기본 규칙이 아카이브를 막는다");
		assertFalse(ids2.stream().anyMatch(i -> i.contains(".git")));
		assertTrue(ids2.contains("file/RaD_ResourcePacks/RaD_ResourcePacks_Daily/.프로젝트/§c코어 시스템"), "점 폴더 .프로젝트 는 막지 않는다");
	}

	@Test
	void displayParts(@TempDir Path root) throws IOException {
		pack(root.resolve("RaD/.프로젝트/§c코어 시스템"));
		NestedPackFinder.Found f = NestedPackFinder.find(root, IgnoreRules.NONE).packs().get(0);
		assertEquals("RaD/.프로젝트/", f.folderPart());
		assertEquals("§c코어 시스템", f.name());
	}

	@Test
	void packPath() {
		assertTrue(PackPath.nested("RaD/.프로젝트/§c코어 시스템"));
		assertFalse(PackPath.nested("rad_font_1218"));
		assertEquals("RaD/묶음/", PackPath.folder("RaD/§b묶음/§c코어 시스템"), "폴더 부분은 서식을 지운다");
		assertEquals("§c코어 시스템", PackPath.name("RaD/§b묶음/§c코어 시스템"), "이름은 서식 그대로");
		assertEquals("", PackPath.folder("pack.zip"));
		assertEquals("pack.zip", PackPath.name("pack.zip"));
		assertEquals("BSL.zip", PackPath.name("묶음/BSL.zip"), "셰이더팩 zip 도 이름만");
	}

	@Test
	void folderLimit(@TempDir Path root) throws IOException {
		for (int i = 0; i < 5; i++) Files.createDirectories(root.resolve("a/d" + i));
		NestedPackFinder.Result r = NestedPackFinder.find(root, IgnoreRules.NONE, 3);
		assertTrue(r.truncated());
	}

	// ---- 설정 파일

	@Test
	void configDefaultsAndBrokenFile(@TempDir Path dir) throws IOException {
		Path f = dir.resolve("quadautils.json");
		QuConfig c = QuConfig.load(f, w -> {
		});
		assertTrue(Files.isRegularFile(f), "없으면 기본값으로 만든다");
		assertEquals(QuConfig.DEFAULT_TITLE, c.windowTitle.format);
		assertTrue(c.resourcePacks.ignore.contains(ARCHIVE));

		Files.writeString(f, "{ 깨짐", StandardCharsets.UTF_8);
		List<String> warns = new ArrayList<>();
		QuConfig broken = QuConfig.load(f, warns::add);
		assertEquals(QuConfig.DEFAULT_TITLE, broken.windowTitle.format);
		assertEquals("{ 깨짐", Files.readString(f, StandardCharsets.UTF_8), "깨진 파일은 건드리지 않는다");
		assertEquals(1, warns.size());

		Files.writeString(f, "{\"windowTitle\":{\"format\":\"T %player%\"}}", StandardCharsets.UTF_8);
		QuConfig partial = QuConfig.load(f, w -> {
		});
		assertEquals("T %player%", partial.windowTitle.format);
		assertTrue(partial.windowTitle.enabled);
		assertTrue(partial.resourcePacks.nested, "없던 칸은 기본값");
		assertTrue(partial.hudTitle.enabled, "옛 파일에 없던 타이틀 칸은 기본값");
		assertTrue(partial.dialog.keepScroll, "옛 파일에 없던 스크롤 칸은 기본값");
		assertEquals(50, partial.hudTitle.scale);
		assertEquals(0.5f, partial.hudTitle.factor());
	}

	@Test
	void scrollMemory() {
		ScrollMemory m = new ScrollMemory();
		assertEquals(0.0, m.get("인트로"), "처음 보는 창은 맨 위");
		m.put("인트로", 44);
		m.put("목록", 0);
		assertEquals(44.0, m.get("인트로"), "다른 창을 거쳐도 그 창 값");
		m.put("인트로", 0);
		assertEquals(0.0, m.get("인트로"), "맨 위로 올린 것도 기억한다");
		m.put("첫 창", 10);
		for (int i = 0; i < ScrollMemory.MAX; i++) m.put("창 " + i, i + 1);
		assertEquals(0.0, m.get("첫 창"), "오래된 창부터 잊는다");
	}

	@Test
	void hudTitleFactor() {
		QuConfig.HudTitle t = new QuConfig.HudTitle();
		t.scale = 300;
		assertEquals(2.0f, t.factor(), "위 끝 200");
		t.scale = 1;
		assertEquals(0.1f, t.factor(), "아래 끝 10");
		t.scale = 100;
		assertEquals(1.0f, t.factor());
		t.scale = 50;
		t.enabled = false;
		assertEquals(1.0f, t.factor(), "끄면 바닐라 크기");
	}

	@Test
	void titleFormat() {
		assertEquals("Minecraft 26.4 - aaaa_", QuConfig.formatTitle(QuConfig.DEFAULT_TITLE, "26.4", "aaaa_"));
		assertEquals("%모름% aaaa_", QuConfig.formatTitle("%모름% %player%", "26.4", "aaaa_"));
	}

	private static void pack(Path dir) throws IOException {
		Files.createDirectories(dir);
		Files.writeString(dir.resolve("pack.mcmeta"), "{\"pack\":{\"pack_format\":1,\"description\":\"\"}}", StandardCharsets.UTF_8);
	}
}
