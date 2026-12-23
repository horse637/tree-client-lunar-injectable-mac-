# Tree Client (Lunar)

Tree Client built as a [Weave](https://github.com/Weave-MC/Weave-Loader) mod so it runs inside Lunar Client 1.8.9.

## Build

```
./gradlew build
```

Jar ends up in `build/libs/tree-lunar-<version>.jar`. Needs JDK 17+ to run Gradle; the Java 8 toolchain downloads itself.

## Install (Mac)

Lunar keeps its JVM arguments in `~/.lunarclient/settings/launcher.json` (`settings.jvmArgs`); the box only shows in the launcher with Advanced Mode on.

Put `scripts/Launch Lunar with Tree.command` next to `weave-loader-1.4.1.jar` and `tree-lunar-<version>.jar` and double-click it. It copies the loader to `~/.weave/weave-loader.jar` and the newest mod jar to `~/.weave/mods/1.8.9/`, closes Lunar, appends `-javaagent:~/.weave/weave-loader.jar` to the JVM args (keeps whatever was there, backup in `launcher.json.tree-backup`), and reopens Lunar. After that Tree loads every time 1.8.9 launches. Run it again whenever there's a new jar.

## Install (Windows)

Same jars. Put `scripts/Launch Lunar with Tree.bat` and `scripts/install-windows.ps1` next to them and double-click the `.bat`. It does the same thing as the Mac script with `%USERPROFILE%\.weave` and `%USERPROFILE%\.lunarclient`.

`Remove Tree.command` / `Remove Tree.bat` undo the install. The step-by-step guides that ship with the jars are in `scripts/guide`.

Weave loader jar: `net.weavemc:loader:1.4.1:all` from Weave's maven (`https://gitlab.com/api/v4/projects/80566527/packages/maven`).

## Differences from the Forge build

- No Forge, so the events Forge used to fire (tick, render, keys, world load, connect) come from our own mixins in `hook/Hooks`.
- `/tree` is caught in `sendChatMessage` instead of being a registered command.
- Mixins are written against MCP names and Weave remaps them, so there's no refmap. Injections that Lunar changed just get skipped instead of crashing (`defaultRequire: 0`).
