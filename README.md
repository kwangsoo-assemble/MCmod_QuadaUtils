# MCmod_QuadaUtils

> A Fabric mod with small client utilities for Minecraft **26.4.1** in one jar — resource and shader packs in sub-folders, path ignore rules, hide the dialog warning icon, custom window title, hide the F3 Help group.

> This mod was written with an AI coding tool (Claude Code) and is checked by the maintainer in real use.

## At a glance

| Item | Value |
|---|---|
| Version | `0.1.3` |
| Target | Minecraft 26.4.1 · Fabric · **client only** |
| Requires | Fabric Loader 0.20.1+ · Java 25 (no Fabric API needed) |
| Works with | Iris (nested shader packs — without it only that feature is off) · Mod Menu (settings screen) |
| Settings | `config/quadautils.json` · Mod Menu → QuadaUtils |

Every feature can be turned off in the settings; turned off, the game behaves like vanilla.

## Features

### ① Resource packs in sub-folders

Resource packs inside folders under `resourcepacks/` show up in the vanilla resource pack screen under their own name · hover a pack to see its folder path.

```
resourcepacks/
  BasePack/                        ← top-level pack · vanilla as is, «BasePack»
  RaD_ResourcePacks/               ← group folder · not listed · walked into
    Daily/§cCore System/           ← listed «Core System» (its own colors) · tooltip «RaD_ResourcePacks/Daily/» (gray) + «Core System»
    Daily/old.zip                  ← listed «old.zip» · tooltip «RaD_ResourcePacks/Daily/» + «old.zip»
```

- A pack is a folder with `pack.mcmeta` **directly inside**, or a `.zip` · the walk stops at a pack · no depth limit
- Pack ids are vanilla-style `file/<relative path>` — packs enabled in `options.txt` stay enabled (same ids as Recursive Resources)
- No folder-tree screen and no `folder.json` — one list of pack names, the path in the tooltip
- A pack added deep inside a folder while the screen is open appears after reopening the screen (vanilla only watches the first sub-folder level)
- A single scan stops after 20000 folders with a warning in the log — put huge folders in the ignore rules

### ② Shader packs in sub-folders (Iris)

Shader packs inside folders under `shaderpacks/` show up in the Iris shader list and can be applied.

- A pack is a folder with `shaders/` **directly inside**, or a `.zip` · up to 4 levels deep · the walk stops at a pack
- A nested pack is listed by its own name (long paths are no longer cut off) · hover it to see the folder path
- Packs directly in `shaderpacks/` keep their usual names · Iris saves a nested pack's settings next to it
- Without Iris only this feature is off; the game starts as usual

### ③ Path ignore rules

Folders and files to skip when looking for nested packs, written like gitignore (separate lists for resource packs and shader packs).

```
# comment
.git                                            ← no / : a name, at any depth
RaD_ResourcePacks/RaD_ResourcePacks_Security/백업   ← with / : a path from the packs folder, only there
*.bak                                           ← * = text without / · ** = text with / · ? = one character
```

- An ignored folder is not walked into · case-insensitive · `\` and `/` are the same
- No gitignore `!` (un-ignore)
- Defaults — resource packs `.git` · `.vscode` · `.idea` · `RaD_ResourcePacks/RaD_ResourcePacks_Security/백업` / shader packs `.git` · `.vscode` · `.idea`
- Top-level resource packs are never ignored (vanilla lists them)

### ④ Hide the dialog warning icon

Removes the warning icon next to the title of vanilla dialogs (the «sent by the server» marker).

### ⑤ Window title

Sets the window title to any text · default `Minecraft %version% - %player%`.

- `%version%` = game version (e.g. `26.4.1`) · `%player%` = player name · unknown `%…%` stay as written
- Pressing «Done» in the settings screen changes it at once · it stays when joining or leaving a world
- The window icon is not changed

### ⑥ Hide F3 Help

Hides the Help group (key hints) on the F3 debug screen.

### ⑦ Title size

Scales the on-screen title and subtitle together by one factor · default 50 % (half of vanilla).

- 10 ~ 200 % · 100 = vanilla size · turned off, vanilla as is
- Position (screen center) · shadow · fade stay vanilla · only the size changes
- Pressing «Done» in the settings screen applies from the next title

## Settings screen

Mod Menu → QuadaUtils → settings.
Six on/off buttons · one line for the title format · one box for the title size · two multi-line boxes for ignore rules · Defaults / Cancel / Done.
A broken settings file is not touched; the mod runs with defaults and logs one warning.

## Build

```
./gradlew build      # JDK 25 · build/libs/quadautils-<version>+26.4.jar · unit tests run too
```

Mod Menu is compile-only — put it in `.libs/` under the name in `gradle.properties` `modmenu_jar`.

## Credits · license

MPL-2.0 (`LICENSE`).

- Nested shader and resource pack discovery is ported and adapted from the quadaFork of [Recursive Resources](https://github.com/enjarai/recursive-resources) (MPL-2.0)
- Hiding the dialog warning targets the same spots as [No Dialog Warning](https://github.com/lumiscosity/no-dialog-warning) (lumiscosity · MIT) — the code was written anew
- The window title idea comes from [Custom Window Title](https://github.com/chylex/Minecraft-Window-Title) (chylex · Unlicense) — the code was written anew

Full notices in `THIRD_PARTY_LICENSES`.

---

# 한국어

> Minecraft **26.4.1** 클라이언트 편의 기능을 한 jar 에 담은 Fabric 모드다 — 하위 폴더 리소스팩 · 셰이더팩, 경로 무시 규칙, 다이얼로그 경고 아이콘 끄기, 창 제목 바꾸기, F3 Help 숨기기.

> 이 모드는 AI 코딩 도구(Claude Code)로 작성했고 유지보수자가 실제 사용으로 확인한다.

## 한눈에

| 항목 | 값 |
|---|---|
| 버전 | `0.1.3` |
| 타깃 | Minecraft 26.4.1 · Fabric · **클라이언트 전용** |
| 의존 | Fabric Loader 0.20.1+ · Java 25 (Fabric API 필요 없음) |
| 함께 쓰면 | Iris(셰이더팩 하위 폴더 — 없으면 그 기능만 빠진다) · Mod Menu(설정 화면 진입) |
| 설정 | `config/quadautils.json` · Mod Menu → QuadaUtils |

모든 기능은 설정에서 따로 끌 수 있고, 끄면 바닐라 동작 그대로다.

## 기능

### ① 리소스팩 하위 폴더

`resourcepacks/` 아래 폴더 안에 둔 리소스팩도 바닐라 리소스팩 화면에 팩 이름으로 뜬다 · 마우스를 올리면 폴더 경로가 툴팁으로 보인다.

```
resourcepacks/
  기본팩/                          ← 바로 아래 팩 · 바닐라 그대로 «기본팩»
  RaD_ResourcePacks/               ← 묶음 폴더 · 목록에 안 뜸 · 안으로
    Daily/§c코어 시스템/            ← 목록 «코어 시스템» (원래 색) · 툴팁 «RaD_ResourcePacks/Daily/» (회색) + «코어 시스템»
    Daily/옛팩.zip                 ← 목록 «옛팩.zip» · 툴팁 «RaD_ResourcePacks/Daily/» + «옛팩.zip»
```

- 팩 = 폴더 **바로 아래** `pack.mcmeta` 가 있거나 `.zip` · 팩을 만나면 그 안으로 안 내려간다 · 깊이 제한 없음
- 팩 ID 는 바닐라와 같은 `file/<상대 경로>` 다 — `options.txt` 에 켠 팩이 그대로 남는다(Recursive Resources 의 ID 와도 같다)
- 폴더 트리 화면 · `folder.json` 은 없다 — 목록 하나에 팩 이름으로 보이고 경로는 툴팁에 있다
- 화면을 연 채로 깊은 폴더에 팩을 넣으면 화면을 다시 열어야 보인다(바닐라 폴더 감시가 바로 아래 폴더까지만 본다)
- 한 번에 폴더 20000 개를 넘게 훑으면 멈추고 로그에 경고한다 — 큰 폴더는 무시 규칙에 넣는다

### ② 셰이더팩 하위 폴더 (Iris)

`shaderpacks/` 아래 폴더 안에 둔 셰이더팩도 Iris 셰이더 목록에 뜨고 켤 수 있다.

- 팩 = 폴더 **바로 아래** `shaders/` 가 있거나 `.zip` · 안으로 최대 4단계 · 팩을 만나면 그 안으로 안 내려간다
- 하위 팩은 목록에 팩 이름만 보인다(긴 경로가 잘리지 않는다) · 마우스를 올리면 폴더 경로가 툴팁으로 보인다
- `shaderpacks/` 바로 아래 팩은 이름이 원래 그대로 · 하위 팩의 셰이더 설정은 Iris 가 팩 옆에 저장한다
- Iris 가 없으면 이 기능만 빠지고 게임은 그대로 뜬다

### ③ 경로 무시 규칙

리소스팩 · 셰이더팩 하위 폴더 찾기에서 뺄 폴더 · 파일을 gitignore 처럼 적는다(리소스팩 · 셰이더팩 따로).

```
# 주석
.git                                            ← / 가 없으면 이름 — 어느 깊이든
RaD_ResourcePacks/RaD_ResourcePacks_Security/백업   ← / 가 있으면 팩 폴더 기준 경로 — 그 자리만
*.bak                                           ← * 는 / 를 넘지 않는 글 · ** 는 / 를 넘는 글 · ? 는 한 글자
```

- 걸린 폴더는 안으로 내려가지 않는다 · 대소문자는 가리지 않는다 · `\` 와 `/` 는 같다
- gitignore 의 `!`(되살리기)는 없다
- 기본값 — 리소스팩 `.git` · `.vscode` · `.idea` · `RaD_ResourcePacks/RaD_ResourcePacks_Security/백업` / 셰이더팩 `.git` · `.vscode` · `.idea`
- 리소스팩 최상위 팩에는 걸리지 않는다(바닐라가 보여 주는 팩이다)

### ④ 다이얼로그 경고 아이콘 끄기

바닐라 다이얼로그 제목 옆에 붙는 경고 아이콘(서버가 보낸 다이얼로그라는 표시)을 없앤다.

### ⑤ 창 제목

창 제목을 원하는 글로 바꾼다 · 기본 `Minecraft %version% - %player%`.

- `%version%` = 게임 판(예: `26.4.1`) · `%player%` = 접속 이름 · 모르는 `%…%` 는 그대로 둔다
- 설정 화면에서 «완료» 를 누르면 바로 바뀐다 · 월드에 들어가고 나갈 때도 이 제목이 남는다
- 창 아이콘은 바꾸지 않는다

### ⑥ F3 Help 숨기기

F3 디버그 화면의 Help 묶음(단축키 안내)을 숨긴다.

### ⑦ 타이틀 크기

화면 타이틀과 부제를 한 배율로 함께 줄이거나 키운다 · 기본 50 %(바닐라의 절반).

- 10 ~ 200 % · 100 = 바닐라 크기 · 끄면 바닐라 그대로
- 자리(화면 가운데) · 그림자 · 페이드는 바닐라 그대로 · 크기만 바뀐다
- 설정 화면에서 «완료» 를 누르면 다음 타이틀부터 바뀐다

## 설정 화면

Mod Menu → QuadaUtils → 설정.
켜기 단추 여섯 · 창 제목 꼴 한 줄 · 타이틀 크기 한 칸 · 무시 규칙 여러 줄 상자 둘(한글 입력 됨) · 기본값 / 취소 / 완료.
설정 파일이 깨졌으면 기본값으로 돌고 파일은 건드리지 않는다(로그에 경고 한 줄).

## 빌드

```
./gradlew build      # JDK 25 · build/libs/quadautils-<판>+26.4.jar · 단위 시험이 같이 돈다
```

Mod Menu 는 컴파일 전용이다 — `.libs/` 에 `gradle.properties` 의 `modmenu_jar` 이름으로 둔다.

## 출처 · 라이선스

MPL-2.0 (`LICENSE`).

- 하위 폴더 셰이더팩 · 리소스팩 찾기는 [Recursive Resources](https://github.com/enjarai/recursive-resources)(MPL-2.0)의 quadaFork 에서 옮겨 고쳤다
- 다이얼로그 경고 끄기는 [No Dialog Warning](https://github.com/lumiscosity/no-dialog-warning)(lumiscosity · MIT)과 같은 자리를 막는다 — 코드는 새로 썼다
- 창 제목은 [Custom Window Title](https://github.com/chylex/Minecraft-Window-Title)(chylex · Unlicense)의 생각을 빌렸다 — 코드는 새로 썼다

고지 전문은 `THIRD_PARTY_LICENSES`.
