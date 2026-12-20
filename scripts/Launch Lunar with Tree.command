#!/bin/bash
# installs the loader + newest tree jar into ~/.weave and adds weave to lunar's jvm args, then opens lunar
here="$(cd "$(dirname "$0")" && pwd)"
mods="$HOME/.weave/mods/1.8.9"
agent="$HOME/.weave/weave-loader.jar"
settings="$HOME/.lunarclient/settings/launcher.json"

mkdir -p "$mods"
cp -f "$(ls -t "$here"/weave-loader-*.jar | head -1)" "$agent"
rm -f "$HOME/.weave/mods"/tree-lunar-*.jar "$mods"/tree-lunar-*.jar
cp -f "$(ls -t "$here"/tree-lunar-*.jar | head -1)" "$mods/"

# lunar has to be closed or it can write its settings back over ours
osascript -e 'quit app "Lunar Client"' >/dev/null 2>&1
for _ in $(seq 1 40); do pgrep -xq "Lunar Client" || break; sleep 0.5; done

[ -f "$settings.tree-backup" ] || cp "$settings" "$settings.tree-backup"
osascript -l JavaScript - "$settings" "$agent" <<'EOF'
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
echo "Done. Launch 1.8.9 from the launcher, Tree loads with it."
