#!/bin/bash
# copies the loader + newest tree jar into ~/.weave, then starts lunar with weave attached
here="$(cd "$(dirname "$0")" && pwd)"
mkdir -p "$HOME/.weave/mods"
cp -f "$here"/weave-loader-*.jar "$HOME/.weave/weave-loader.jar"
rm -f "$HOME/.weave/mods"/tree-lunar-*.jar
cp -f "$(ls -t "$here"/tree-lunar-*.jar | head -1)" "$HOME/.weave/mods/"

app=""
for a in "/Applications/Lunar Client.app" "$HOME/Applications/Lunar Client.app"; do
    [ -d "$a" ] && app="$a" && break
done
if [ -z "$app" ]; then
    echo "Couldn't find Lunar Client.app in Applications"
    read -n 1 -s -r -p "Press any key to close"
    exit 1
fi
exe="$app/Contents/MacOS/$(defaults read "$app/Contents/Info" CFBundleExecutable)"

osascript -e 'quit app "Lunar Client"' >/dev/null 2>&1
sleep 2

export JAVA_TOOL_OPTIONS="-javaagent:$HOME/.weave/weave-loader.jar"
nohup "$exe" >/dev/null 2>&1 &
disown
echo "Lunar started with Weave. Launch 1.8.9 from the launcher."
sleep 2
