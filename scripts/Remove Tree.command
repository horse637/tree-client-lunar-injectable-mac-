#!/bin/bash
# takes tree and the loader back out, everything else in lunar's settings stays
agent="$HOME/.weave/weave-loader.jar"
settings="$HOME/.lunarclient/settings/launcher.json"

osascript -e 'quit app "Lunar Client"' >/dev/null 2>&1
for _ in $(seq 1 40); do pgrep -xq "Lunar Client" || break; sleep 0.5; done
pgrep -xq "Lunar Client" && { echo "Lunar Client is still open. Close it (Cmd+Q) and run this again."; exit 1; }

rm -f "$HOME/.weave/mods"/tree-lunar-*.jar "$HOME/.weave/mods/1.8.9"/tree-lunar-*.jar

# other weave mods still need the loader
if [ -n "$(find "$HOME/.weave/mods" -name '*.jar' 2>/dev/null | head -1)" ]; then
    echo "Tree is removed. The Weave loader stays because you have other Weave mods."
    exit 0
fi

if [ -f "$settings" ]; then
    osascript -l JavaScript - "$settings" "$agent" <<'EOF' || { echo "Couldn't change Lunar's settings, nothing else was removed."; exit 1; }
ObjC.import('Foundation');
function run(argv) {
    const [path, agent] = argv;
    const d = JSON.parse($.NSString.stringWithContentsOfFileEncodingError(path, $.NSUTF8StringEncoding, null).js);
    if (!d.settings || !d.settings.jvmArgs) return 'nothing to change in the settings';
    d.settings.jvmArgs = d.settings.jvmArgs.split('-javaagent:' + agent).join('').replace(/ {2,}/g, ' ').trim();
    $(JSON.stringify(d, null, '\t')).writeToFileAtomicallyEncodingError(path, true, $.NSUTF8StringEncoding, null);
    return 'JVM args: ' + d.settings.jvmArgs;
}
EOF
fi
rm -f "$agent"
echo "Tree is removed. Lunar works like before."
