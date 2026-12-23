# quada_utils — 작업 안내

Minecraft 26.4 클라 전용 Fabric 모드 QuadaUtils(mod id `quadautils`) — 하위 폴더 리소스팩 · 셰이더팩 · 경로 무시 규칙 · 다이얼로그 경고 끄기 · 스크롤 유지 · 창 제목 · F3 Help 숨기기.

- 설계 정본: 하네스 `projects/mc_repositories/design/QuadaUtils/plan.md`(설정 키 2절 · 기능별 설계 3절 · 상수 6절)
- 빌드: `JAVA_HOME="C:/Program Files/Java/jdk-25.0.4.1+1" ./gradlew build` → `build/libs/quadautils-<판>+26.4.jar` · 단위 시험(JUnit)이 같이 돈다
- 판: `gradle.properties` `mod_version` — jar 코드가 바뀌면 올린다
- 올리기: 하네스 `repos.py publish quadautils` 로만 · 배포: 하네스 `deploy_264.py`(본계 · 부계 프로필)
- README: 영어 겉장 · 자세한 것은 위키(원본 하네스 `projects/mc_repositories/wiki/MCmod_QuadaUtils/` → `repos.py wiki quadautils`)

## 규칙

- **`scan/` · `config/QuConfig` 는 Minecraft 클래스를 import 하지 않는다** — JUnit 이 게임 없이 돈다(`ScanTest`)
- **기능마다 설정으로 끈다** — 끄면 바닐라 동작 그대로 · 새 기능도 `QuConfig` 칸 · 설정 화면 단추 · 언어 두 파일을 같이 더한다
- **Iris 는 있을 때만** — Iris 믹스인은 `mixin/iris/` 에만 · `@Pseudo` · `remap = false` · `require = 0` · `QuMixinPlugin` 이 Iris 없으면 뺀다
- **Axiom 은 읽지도 고치지도 않는다** — EULA 가 역컴파일 · 역분석 · 수정을 막는다. Axiom 클래스를 부르거나 믹스인하지 않는다 · 그리기 호출을 엿보지 않는다 · 바닐라 화면 · 키 목록만(`axiom/`) · 버튼 자리는 화면 그림에서 잰 값이라 Axiom 판이 오르면 다시 본다
- 팬텀 키(`PhantomKey`)는 서버 AxiomPaper(MIT)가 받는 신호 `axiom:set_no_physical_trigger`(참 · 거짓 하나)를 직접 보낸다 — Axiom 메뉴의 팬텀 버튼 표시는 안 바뀐다 · AxiomPaper 판이 오르면 신호 이름과 꼴을 다시 본다
- **`assets/quadautils/kbm_keys.json` 은 하네스 `output/rp_2641/kbm_glyphs.json` 에서 뽑는다** — 키 그림이 바뀌면 다시 뽑는다
- **Mod Menu 는 컴파일 전용**(`.libs/` · git 밖) — `ModMenuEntry` 밖에서 Mod Menu 클래스를 쓰지 않는다
- **설정 파일이 깨졌으면 기본값으로 돌고 파일은 건드리지 않는다** — 백업 파일을 만들지 않는다
- **팩 ID 는 `file/<상대 경로>`** — 바닐라 · Recursive Resources 와 같아야 `options.txt` 가 이어진다 · 바꾸지 않는다
- **화면 글에 굵게(§l · bold)를 쓰지 않는다**
- **라이선스** — Recursive Resources 에서 온 파일은 MPL-2.0 머리와 «바꾼 점» 줄을 지우지 않는다 · 새로 옮기면 `THIRD_PARTY_LICENSES` 의 «Used in» 에 더한다
