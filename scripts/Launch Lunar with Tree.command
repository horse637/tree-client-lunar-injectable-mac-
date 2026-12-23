#!/bin/bash
# installs the loader + newest tree jar into ~/.weave and adds weave to lunar's jvm args, then opens lunar
here="$(cd "$(dirname "$0")" && pwd)"
mods="$HOME/.weave/mods/1.8.9"
agent="$HOME/.weave/weave-loader.jar"
settings="$HOME/.lunarclient/settings/launcher.json"

stop() { echo; echo "Not installed: $1"; exit 1; }

loader="$(ls "$here"/weave-loader-*.jar 2>/dev/null | sort -V | tail -1)"
tree="$(ls "$here"/tree-lunar-*.jar 2>/dev/null | sort -V | tail -1)"
[ -n "$loader" ] && [ -n "$tree" ] || stop "weave-loader-*.jar and tree-lunar-*.jar have to be in the same folder as this file."
[ -f "$settings" ] || stop "Lunar Client hasn't been set up on this Mac yet. Open it once, log in, close it and run this again."

# lunar has to be closed or it can write its settings back over ours
osascript -e 'quit app "Lunar Client"' >/dev/null 2>&1
for _ in $(seq 1 40); do pgrep -xq "Lunar Client" || break; sleep 0.5; done
pgrep -xq "Lunar Client" && stop "Lunar Client is still open. Close it (Cmd+Q) and run this again."

mkdir -p "$mods" || stop "couldn't create $mods"
cp -f "$loader" "$agent" || stop "couldn't copy the loader."
rm -f "$HOME/.weave/mods"/tree-lunar-*.jar "$mods"/tree-lunar-*.jar
cp -f "$tree" "$mods/" || stop "couldn't copy Tree."

[ -f "$settings.tree-backup" ] || cp "$settings" "$settings.tree-backup"
osascript -l JavaScript - "$settings" "$agent" <<'EOF' || stop "couldn't change Lunar's settings."
ObjC.import('Foundation');
function run(argv) {
    const [path, agent] = argv;
    const d = JSON.parse($.NSString.stringWithContentsOfFileEncodingError(path, $.NSUTF8StringEncoding, null).js);
    d.settings = d.settings || {};
    let args = (d.settings.jvmArgs || '').trim();
    if (!args.includes(agent)) args = (args ? args + ' ' : '') + '-javaagent:' + agent;
    d.settings.jvmArgs = args;
    $(JSON.stringify(d, null, '\t')).writeToFileAtomicallyEncodingError(path, true, $.NSUTF8StringEncoding, null);
    return 'JVM args: ' + args;
}
EOF

open -a "Lunar Client"
echo
echo "Done, installed $(basename "$tree"). Launch 1.8.9 in Lunar, then press Right Shift in a world."
