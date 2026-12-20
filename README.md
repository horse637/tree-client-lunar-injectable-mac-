# Tree Client (Lunar)

Tree Client built as a [Weave](https://github.com/Weave-MC/Weave-Loader) mod so it runs inside Lunar Client 1.8.9.

## Build

```
./gradlew build
```

Jar ends up in `build/libs/tree-lunar-<version>.jar`. Needs JDK 17+ to run Gradle; the Java 8 toolchain downloads itself.

## Install (Mac)

Lunar's launcher has no JVM arguments box anymore, so the agent goes in through `JAVA_TOOL_OPTIONS`, which the game JVM inherits from the launcher.

Put `scripts/Launch Lunar with Tree.command` in the same folder as `weave-loader-1.4.1.jar` and `tree-lunar-<version>.jar`, then double-click it. It copies both into `~/.weave`, restarts the Lunar launcher with Weave attached, and you launch 1.8.9 as usual. Use it every time you want Tree loaded; opening Lunar normally runs it clean.

Weave loader jar: `net.weavemc:loader:1.4.1:all` from Weave's maven (`https://gitlab.com/api/v4/projects/80566527/packages/maven`).

## Differences from the Forge build

- No Forge, so the events Forge used to fire (tick, render, keys, world load, connect) come from our own mixins in `hook/Hooks`.
- `/tree` is caught in `sendChatMessage` instead of being a registered command.
- Mixins are written against MCP names and Weave remaps them, so there's no refmap. Injections that Lunar changed just get skipped instead of crashing (`defaultRequire: 0`).
