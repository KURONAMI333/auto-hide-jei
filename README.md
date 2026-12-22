# Auto-Hide JEI

> Hides JEI's item list while the search field is empty, so the inventory stays clear until you start typing a search.

[![License: All Rights Reserved](https://img.shields.io/badge/License-All_Rights_Reserved-red.svg)](LICENSE)

---

## Supported Loaders / Versions

| Minecraft | NeoForge | Fabric |
|---|:---:|:---:|
| 26.4 / 26.4.1 | ✅ | ✅ |
| 26.3 | ✅ | ✅ |

Requires JEI. Client side only.

## What it does

- Open the inventory with an empty JEI search field and the item list on the right stays hidden. The bookmarks on the left stay as JEI shows them (there is a setting, off by default, to hide those too while the search is empty).
- Typing in the search field brings the item list back at once.
- One key (F6 by default, rebindable) switches between hiding and always showing the list for the current session. It is separate from JEI's own keys.
- On by default. On NeoForge the two settings live in the client config screen; on Fabric they are read from `config/autohidejei.json`.

## Building from source

`neoforge-26.4/`, `fabric-26.4/`, `neoforge-26.3/` and `fabric-26.3/` are separate Gradle builds that share the Java sources in `common/`. Run the `build` task in the directory for the loader and Minecraft version you want; jars are written to that directory's `build/libs/`.

`mixin-require.txt` sets whether a missing JEI hook is fatal (`1`) or skipped with plain JEI behaviour (`0`, used for released jars).

## License

[All Rights Reserved](LICENSE) — modpack inclusion welcome, no credit required.

## Credits

- Author: KURONAMI333
- JEI by mezz
