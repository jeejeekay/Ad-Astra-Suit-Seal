#!/usr/bin/env bash
# Starts a real Fabric dedicated server with the built jar, Ad Astra and their dependencies, then fails if any
# mixin of this mod didn't apply. A dev run (runClient) uses Mojang's names and hides mixin mistakes that only
# show up in a real install, where Minecraft uses intermediary names; optional mixins there only log a warning.
# A small test mod (.github/smoke) makes Mixin force-load every class that has a mixin waiting for it, once the
# server is up, and checks the grindstone mixin is in place.
# Usage: fabric-smoke.sh <fabric project folder>
set -uo pipefail
trap "" PIPE   # writing "stop" to a server that already quit must not end the script
dir="$(cd "$1" && pwd)"
here="$(cd "$(dirname "$0")/.." && pwd)"
prop() { grep -E "^$1=" "$dir/gradle.properties" | head -1 | cut -d= -f2- | tr -d '\r'; }
mc=$(prop minecraft_version); fapi=$(prop fabric_api_version); aa=$(prop ad_astra_modrinth_id)
work="$(mktemp -d)"; mods="$work/mods"; mkdir -p "$mods"
ua="jeejeekay/Ad-Astra-Suit-Seal smoke test"
api() { curl -sfL -A "$ua" "https://api.modrinth.com/v2/$1"; }
fail() { echo "::error title=fabric smoke test::$1"; exit 1; }

loader=$(curl -sfL "https://meta.fabricmc.net/v2/versions/loader/$mc" | jq -r '[.[] | select(.loader.stable)][0].loader.version')
[ -n "$loader" ] && [ "$loader" != null ] || fail "no Fabric Loader for $mc"
echo "Minecraft $mc, Fabric Loader $loader (newest stable), Fabric API $fapi"

# --- the built jar
jar=$(ls "$dir"/build/libs/*.jar | grep -v -E -- '-(sources|dev|javadoc)\.jar$' | head -1)
[ -n "$jar" ] || fail "no built jar in $dir/build/libs"
cp "$jar" "$mods/"; echo "mod: $(basename "$jar")"

# --- dependencies from Modrinth: Fabric API (the version we build against), Ad Astra (same), and whatever they
# require, newest Fabric release for this Minecraft version when Modrinth names no exact version.
q="loaders=%5B%22fabric%22%5D&game_versions=%5B%22$mc%22%5D"
seen="$work/seen"; queue="$work/queue"; touch "$seen" "$queue"
add_version() { # file holding one Modrinth version → download its main file once per project, queue its deps
  local f="$1" pid url name
  pid=$(jq -r '.project_id // empty' "$f"); [ -n "$pid" ] || { echo "::warning title=fabric smoke test::no Modrinth version in $(head -c 200 "$f")"; return; }
  grep -qx "$pid" "$seen" && return; echo "$pid" >> "$seen"
  url=$(jq -r '((.files[] | select(.primary)) // .files[0]).url' "$f"); name=$(jq -r '((.files[] | select(.primary)) // .files[0]).filename' "$f")
  curl -sfL -A "$ua" -o "$mods/$name" "$url" || fail "download failed: $url"
  echo "dep: $name"
  jq -c '.dependencies[] | select(.dependency_type=="required")' "$f" >> "$queue"
}
add_newest() { # Modrinth project id or slug → newest Fabric release for this Minecraft version
  api "project/$1/version?$q" | jq 'map(select(.version_type=="release")) + . | .[0] // {}' > "$work/v.json"; add_version "$work/v.json"
}
drain_queue() {
  local n=0 d vid pid
  while [ "$(wc -l < "$queue")" -gt "$n" ]; do
    n=$((n+1)); d=$(sed -n "${n}p" "$queue")
    vid=$(jq -r '.version_id // empty' <<<"$d"); pid=$(jq -r '.project_id // empty' <<<"$d")
    if [ -n "$pid" ] && grep -qx "$pid" "$seen"; then continue; fi
    if [ -n "$vid" ]; then api "version/$vid" > "$work/v.json"; add_version "$work/v.json"
    elif [ -n "$pid" ]; then add_newest "$pid"; fi
  done
}
api "project/fabric-api/version?$q" | jq --arg n "$fapi" 'map(select(.version_number==$n)) + . | .[0]' > "$work/v.json"; add_version "$work/v.json"
api "version/$aa" > "$work/v.json"; add_version "$work/v.json"
drain_queue

# --- the test mod (compiled against Fabric Loader, not shipped anywhere)
curl -sfL -o "$work/loader.jar" "https://maven.fabricmc.net/net/fabricmc/fabric-loader/$loader/fabric-loader-$loader.jar" || fail "no fabric-loader $loader"
mkdir -p "$work/smoke-classes"
javac --release 17 -cp "$work/loader.jar" -d "$work/smoke-classes" "$here/smoke/SmokeTest.java" || fail "test mod didn't compile"
cp "$here/smoke/fabric.mod.json" "$work/smoke-classes/"
(cd "$work/smoke-classes" && jar cf "$mods/smoke-test.jar" .)

# --- server
installer=$(curl -sfL https://meta.fabricmc.net/v2/versions/installer | jq -r '[.[] | select(.stable)][0].version')
curl -sfL -o "$work/fabric-server-launch.jar" "https://meta.fabricmc.net/v2/versions/loader/$mc/$loader/$installer/server/jar" || fail "no Fabric server launcher for $mc / $loader"
echo "eula=true" > "$work/eula.txt"
printf 'online-mode=false\nview-distance=4\nsimulation-distance=4\nspawn-animals=false\nspawn-monsters=false\n' > "$work/server.properties"
log="$work/server.log"
cd "$work"
ok=1
for attempt in 1 2 3; do
  rm -f console smoke-go; mkfifo console; : > "$log"
  java -Xmx2G -jar fabric-server-launch.jar nogui < console > "$log" 2>&1 & pid=$!
  exec 3> console
  # The Fabric launcher may hand over to another Java process, so the log is watched, not the process id.
  dead='Incompatible mods found|Mod resolution failed|Crash report saved|Exception in server tick loop|Failed to start the minecraft server|Error: Could not find or load main class'
  waitfor() { # pattern seconds
    local t=0; until grep -q -E "$1" "$log"; do
      grep -q -E "$dead" "$log" && return 1; sleep 2; t=$((t+2)); [ $t -ge "$2" ] && return 1; done; return 0; }
  started=0
  if waitfor 'Done \(' 900; then
    started=1; touch smoke-go
    waitfor 'SMOKE-(AUDIT-DONE|AUDIT-ERROR)' 300 || ok=0
  fi
  { echo stop >&3; } 2>/dev/null
  t=0; while pgrep -f "$work|fabric-server-launch" >/dev/null && [ $t -lt 90 ]; do sleep 2; t=$((t+2)); done
  kill -9 $pid 2>/dev/null; pkill -9 -f "$work|fabric-server-launch" 2>/dev/null; exec 3>&-; wait 2>/dev/null
  [ $started -eq 1 ] && break
  # A mod Modrinth doesn't list as a dependency (e.g. Cloth Config for old Ad Astra): add what the loader asks for
  missing=$(grep -o -E -- '- Install [A-Za-z0-9_.-]+' "$log" | awk '{print $3}' | sort -u)
  [ -n "$missing" ] && [ $attempt -lt 3 ] || { ok=0; echo "::error title=fabric smoke test::the server didn't finish starting"; break; }
  for m in $missing; do echo "adding $m, which the loader asked for"; add_newest "$m"; done
  drain_queue
done

echo "----- server log -----"; cat "$log"; echo "----- end of server log -----"

# --- verdict
problems=$(grep -E 'Mixin apply.*failed|InvalidMixinException|InvalidInjectionException|MixinTransformerError|Critical injection failure|SMOKE-(FAIL|AUDIT-ERROR)' "$log" | grep -v -E 'smoke-test' | sort -u)
mine=$(grep -E 'adastra_sealing|SMOKE-' <<<"$problems")
if [ -n "$problems" ]; then
  while IFS= read -r line; do echo "::warning title=mixin problem::${line:0:400}"; done <<<"$problems"
fi
[ -n "$mine" ] && { while IFS= read -r line; do echo "::error title=adastra_sealing mixin::${line:0:400}"; done <<<"$mine"; ok=0; }
grep -q 'SMOKE-GRINDSTONE-OK' "$log" || { echo "::error title=fabric smoke test::grindstone mixin not found on the result slot"; ok=0; }
grep -q -E 'Incompatible mods? found|requires .* which is missing|Mod resolution failed' "$log" && { echo "::error title=fabric smoke test::$(grep -m1 -E 'Incompatible|which is missing|resolution failed' "$log" | cut -c1-300)"; ok=0; }
[ $ok -eq 1 ] && echo "Fabric smoke test passed: every mixin of this mod applied in a production-named server." || exit 1
