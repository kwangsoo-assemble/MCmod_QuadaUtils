/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package kr.asmbl.quadautils.controls;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Stream;

/**
 * 프로필 폴더 — {@code config/quadautils/control_profiles/} 아래 {@code .json} 하나가 프로필 하나.
 * 팀 저장소는 그 안 {@link #TEAM_DIR} 에 클론 bat 가 받는다 · ⚠ 이 클래스는 그 폴더를 만들지 않는다
 * (만들면 클론 bat 가 «이미 있다» 며 멈춘다). 마인크래프트를 모른다.
 */
public final class ProfileStore {
	public static final String TEAM_DIR = "RaD_ControlProfiles";
	private static final String EXT = ".json";
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

	/** 목록 한 줄 — {@code profile} 이 null 이면 읽지 못한 파일. */
	public record Entry(String name, Path file, boolean team, ControlProfile profile) {
	}

	private final Path root;

	public ProfileStore(Path root) {
		this.root = root;
	}

	public Path root() {
		return root;
	}

	public Path teamDir() {
		return root.resolve(TEAM_DIR);
	}

	/** 뿌리가 없으면 만든다 — 이번에 만들었으면 참(옛 파일 들이기 때). */
	public boolean ensureRoot() throws IOException {
		if (Files.isDirectory(root)) return false;
		Files.createDirectories(root);
		return true;
	}

	/** 뿌리 바로 아래(팀 폴더 밖) 프로필 파일이 하나라도 있나. */
	public boolean hasLocalProfiles() throws IOException {
		if (!Files.isDirectory(root)) return false;
		try (var s = Files.list(root)) {
			return s.anyMatch(p -> Files.isRegularFile(p) && p.getFileName().toString().endsWith(EXT));
		}
	}

	/** 뿌리 아래 모든 프로필 — {@code .git} 은 건너뛴다 · 이름 가나다(대소문자 무시). */
	public List<Entry> list(Consumer<String> warn) {
		List<Entry> out = new ArrayList<>();
		if (!Files.isDirectory(root)) return out;
		Path team = teamDir();
		try {
			Files.walkFileTree(root, new SimpleFileVisitor<>() {
				@Override
				public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) {
					return dir.getFileName() != null && dir.getFileName().toString().equals(".git") ? FileVisitResult.SKIP_SUBTREE : FileVisitResult.CONTINUE;
				}

				@Override
				public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
					String n = file.getFileName().toString();
					if (attrs.isRegularFile() && n.toLowerCase().endsWith(EXT)) {
						out.add(new Entry(n.substring(0, n.length() - EXT.length()), file, file.startsWith(team), read(file, warn)));
					}
					return FileVisitResult.CONTINUE;
				}
			});
		} catch (IOException e) {
			warn.accept("프로필 폴더를 다 읽지 못했다: " + e);
		}
		out.sort(Comparator.comparing((Entry e) -> e.name().toLowerCase()).thenComparing(Entry::name));
		return out;
	}

	/** 깨진 파일은 null · 파일은 건드리지 않는다. */
	static ControlProfile read(Path file, Consumer<String> warn) {
		try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
			ControlProfile p = GSON.fromJson(r, ControlProfile.class);
			if (p == null) throw new JsonParseException("빈 파일");
			return p.fillMissing();
		} catch (IOException | RuntimeException e) {
			warn.accept("프로필을 읽지 못했다(파일은 그대로 둔다): " + file.getFileName() + " - " + e.getMessage());
			return null;
		}
	}

	static void write(Path file, ControlProfile p) throws IOException {
		Files.createDirectories(file.getParent());
		try (Writer w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
			GSON.toJson(p, w);
		}
	}

	/** 지금 있는 이름들 — {@code except} 는 뺀다(이름 바꾸기 때 자기 이름). */
	public List<String> names(List<Entry> entries, Entry except) {
		List<String> out = new ArrayList<>();
		for (Entry e : entries) {
			if (e != except) out.add(e.name());
		}
		return out;
	}

	/** 새로 만들기 — 팀 폴더가 있으면 그 안 · 없으면 뿌리. */
	public Path create(String name, ControlProfile p) throws IOException {
		ensureRoot();
		Path dir = Files.isDirectory(teamDir()) ? teamDir() : root;
		Path file = dir.resolve(name + EXT);
		if (Files.exists(file)) throw new IOException("같은 이름의 파일이 있다: " + file);
		write(file, p);
		return file;
	}

	/** 저장(덮어쓰기). */
	public void overwrite(Entry e, ControlProfile p) throws IOException {
		write(e.file(), p);
	}

	/** 이름 바꾸기 — 같은 폴더 안에서. 대소문자만 바꿔도 된다(Windows 는 두 번 옮긴다). */
	public Path rename(Entry e, String name) throws IOException {
		Path target = e.file().resolveSibling(name + EXT);
		if (e.name().equalsIgnoreCase(name)) {
			Path tmp = e.file().resolveSibling(name + ".rename-tmp");
			Files.move(e.file(), tmp);
			Files.move(tmp, target);
		} else {
			if (Files.exists(target)) throw new IOException("같은 이름의 파일이 있다: " + target);
			Files.move(e.file(), target);
		}
		return target;
	}

	public void delete(Entry e) throws IOException {
		Files.delete(e.file());
	}

	/**
	 * 옛 KeyBindProfiles {@code .kbp} 들을 뿌리로 — 키만 든 프로필 · 같은 이름이 있거나 이름이 틀리면 건너뛴다.
	 * 옛 파일은 건드리지 않는다. 들인 수를 돌린다.
	 */
	public int importKbp(Path kbpDir, Consumer<String> warn) {
		if (!Files.isDirectory(kbpDir)) return 0;
		List<Path> files;
		try (Stream<Path> s = Files.list(kbpDir)) {
			files = s.filter(f -> f.getFileName().toString().toLowerCase().endsWith(".kbp")).sorted().toList();
		} catch (IOException e) {
			warn.accept("옛 프로필 폴더를 읽지 못했다: " + e);
			return 0;
		}
		int n = 0;
		List<String> taken = names(list(warn), null);
		for (Path f : files) {
			String name = f.getFileName().toString();
			name = name.substring(0, name.length() - 4);
			if (ProfileName.problem(name, taken) != null) {
				warn.accept("옛 프로필을 건너뛴다(이름): " + name);
				continue;
			}
			try (Reader r = Files.newBufferedReader(f, StandardCharsets.UTF_8)) {
				JsonElement el = JsonParser.parseReader(r);
				JsonObject kb = el.isJsonObject() && el.getAsJsonObject().has("keybindings") ? el.getAsJsonObject().getAsJsonObject("keybindings") : null;
				if (kb == null) throw new JsonParseException("keybindings 칸이 없다");
				ControlProfile p = new ControlProfile();
				for (Map.Entry<String, JsonElement> k : kb.entrySet()) {
					if (k.getValue().isJsonPrimitive()) p.keys.put(k.getKey(), k.getValue().getAsString());
				}
				ensureRoot();
				write(root.resolve(name + EXT), p);
				taken.add(name);
				n++;
			} catch (IOException | RuntimeException e) {
				warn.accept("옛 프로필을 들이지 못했다: " + f.getFileName() + " - " + e.getMessage());
			}
		}
		return n;
	}
}
