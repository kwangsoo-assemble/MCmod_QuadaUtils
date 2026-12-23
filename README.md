# MCmod_QuadaUtils

A Fabric mod with small client utilities for Minecraft 26.4.1, all in one jar.
This mod was written with an AI coding tool (Claude Code) and is checked by the maintainer in real use.

## At a glance

| Item | Value |
|---|---|
| Version | `0.5.0` |
| Target | Minecraft 26.4.1, Fabric, client only |
| Requires | Fabric Loader 0.20.1+ (no Fabric API needed) |
| Java | 25 |
| Works with | Iris (nested shader packs), Mod Menu (settings screen), Axiom (key images in its menu, Phantom key) |
| Settings | `config/quadautils.json`, or Mod Menu → QuadaUtils |

Downloads are on the [Releases](https://github.com/kwangsoo-assemble/MCmod_QuadaUtils/releases) page.
Every feature can be turned off in the settings.
Turned off, the game behaves like vanilla.

## What it does

- Resource packs in sub-folders show up in the vanilla resource pack screen.
- Shader packs in sub-folders show up in the Iris shader list.
- Path ignore rules, written like gitignore, skip folders when looking for nested packs.
- Hides the warning icon next to the title of vanilla dialogs.
- Keeps the scroll position of vanilla dialogs when they are shown again.
- Sets the window title to any text.
- Hides the Help group on the F3 debug screen.
- Scales the on-screen title and subtitle.
- Saves and loads control profiles from the Controls screen.
- Hides, orders and locks keys on the Key Binds screen.
- Shows the bound key next to each toggle in the Axiom context menu.
- Adds a Toggle Phantom key to the Axiom key category.

## More

The [wiki](https://github.com/kwangsoo-assemble/MCmod_QuadaUtils/wiki) has the details.

- [Nested packs](https://github.com/kwangsoo-assemble/MCmod_QuadaUtils/wiki/Nested-Packs): resource and shader packs in sub-folders
- [Ignore rules](https://github.com/kwangsoo-assemble/MCmod_QuadaUtils/wiki/Ignore-Rules)
- [Screen tweaks](https://github.com/kwangsoo-assemble/MCmod_QuadaUtils/wiki/Screen-Tweaks): dialog icon and scroll, window title, F3 Help, title size, Axiom menu keys and the Phantom key
- [Controls](https://github.com/kwangsoo-assemble/MCmod_QuadaUtils/wiki/Controls): control profiles and the key filter
- [Settings](https://github.com/kwangsoo-assemble/MCmod_QuadaUtils/wiki/Settings)
- [Building](https://github.com/kwangsoo-assemble/MCmod_QuadaUtils/wiki/Building)
- [Credits](https://github.com/kwangsoo-assemble/MCmod_QuadaUtils/wiki/Credits)

## License

MPL-2.0 (`LICENSE`).
Full third-party notices are in `THIRD_PARTY_LICENSES`.
