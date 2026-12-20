# Tree Client (Lunar)

Tree Client built as a [Weave](https://github.com/Weave-MC/Weave-Loader) mod so it runs inside Lunar Client 1.8.9.

## Build

```
./gradlew build
```

Jar ends up in `build/libs/tree-lunar-<version>.jar`. Needs JDK 17+ to run Gradle; the Java 8 toolchain downloads itself.

## Install (Mac)

1. Put the Weave loader and the mod in place:
   ```
   mkdir -p ~/.weave/mods
   cp weave-loader-1.4.1.jar ~/.weave/
   cp tree-lunar-<version>.jar ~/.weave/mods/
   ```
2. Lunar launcher -> Settings -> JVM Arguments, add (full path, `~` doesn't work there):
   ```
   -javaagent:/Users/<you>/.weave/weave-loader-1.4.1.jar
   ```
3. Launch 1.8.9. Weave's log lines show up in Lunar's game log.

Weave loader jar: `net.weavemc:loader:1.4.1:all` from Weave's maven (`https://gitlab.com/api/v4/projects/80566527/packages/maven`).

## Differences from the Forge build

- No Forge, so the events Forge used to fire (tick, render, keys, world load, connect) come from our own mixins in `hook/Hooks`.
- `/tree` is caught in `sendChatMessage` instead of being a registered command.
- Mixins are written against MCP names and Weave remaps them, so there's no refmap. Injections that Lunar changed just get skipped instead of crashing (`defaultRequire: 0`).
