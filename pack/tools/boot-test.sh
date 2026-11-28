#!/usr/bin/env bash
# Installs the pack into pack-run/server (NeoForge dedicated server) and pack-run/client/mods, then boots the server
# once and keeps the log. Needs Java 21, packwiz and network access to Modrinth, CurseForge and maven.neoforged.net.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
PACK="$ROOT/pack"
RUN="$ROOT/pack-run"
NEOFORGE="$(sed -n 's/^neoforge = "\(.*\)"/\1/p' "$PACK/pack.toml")"
BOOT="$RUN/packwiz-installer-bootstrap.jar"
mkdir -p "$RUN/server" "$RUN/client"
(cd "$PACK" && packwiz refresh)
[ -f "$BOOT" ] || curl -fL -o "$BOOT" https://github.com/packwiz/packwiz-installer-bootstrap/releases/latest/download/packwiz-installer-bootstrap.jar

# NeoForge server
cd "$RUN/server"
if [ ! -f run.sh ]; then
  curl -fL -o neoforge-installer.jar "https://maven.neoforged.net/releases/net/neoforged/neoforge/$NEOFORGE/neoforge-$NEOFORGE-installer.jar"
  java -jar neoforge-installer.jar --install-server .
fi
echo "eula=true" > eula.txt
java -jar "$BOOT" -g -s server "file://$PACK/pack.toml"

# Client mods folder (for the Prism instance, #3)
(cd "$RUN/client" && java -jar "$BOOT" -g -s client "file://$PACK/pack.toml")

# Boot once: stop as soon as the server reports Done, or give up after 15 minutes.
cd "$RUN/server"
rm -f boot.log
mkfifo -m 600 console.fifo 2>/dev/null || true
( sleep 900; echo stop ) > console.fifo &
TIMER=$!
./run.sh nogui < console.fifo 2>&1 | tee boot.log | while IFS= read -r line; do
  case "$line" in *"Done ("*) kill "$TIMER" 2>/dev/null; echo stop > console.fifo & ;; esac
done
rm -f console.fifo
grep -E "Done \(|ERROR|Exception|Mixin apply failed|Missing or unsupported mandatory dependencies" boot.log | head -200 > boot-summary.txt || true
echo "Log: $RUN/server/boot.log  Summary: $RUN/server/boot-summary.txt"
