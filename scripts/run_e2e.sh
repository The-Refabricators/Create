#!/usr/bin/env bash
# Boot a clean Fabric dedicated server with the built distributable jar and run Create's
# production GameTest suite (78 tests) through Fabric GameTest API.
set -euo pipefail

ROOT=$(cd "$(dirname "$0")/.." && pwd)
cd "$ROOT"

E2E_ROOT="$ROOT/build/e2e-server"
CACHE_DIR="$ROOT/build/e2e-cache"
mkdir -p "$E2E_ROOT" "$CACHE_DIR"

rm -rf "$E2E_ROOT/mods" "$E2E_ROOT/world" "$E2E_ROOT/logs" "$E2E_ROOT/config" \
  "$E2E_ROOT/defaultconfigs" "$E2E_ROOT/schematics" "$E2E_ROOT/build" \
  "$E2E_ROOT/.fabric" "$E2E_ROOT/crash-reports" "$E2E_ROOT/console.log"
mkdir -p "$E2E_ROOT/mods" "$E2E_ROOT/build"

JAR=$(find build/libs -maxdepth 1 -name 'create-fabric-*.jar' ! -name '*-sources.jar' ! -name '*-dev.jar' | head -n 1)
if [ -z "$JAR" ] || [ ! -f "$JAR" ]; then
  echo "Built mod jar is missing; run ./gradlew build first." >&2
  exit 1
fi

minecraft_version=$(sed -n 's/^val minecraftVersion = "\(.*\)"/\1/p' build.gradle.kts | head -n 1)
loader_version=$(sed -n 's/^val loaderVersion = "\(.*\)"/\1/p' build.gradle.kts | head -n 1)
fapi_version=$(sed -n 's/^val fapiVersion = "\(.*\)"/\1/p' build.gradle.kts | head -n 1)
if [ -z "$minecraft_version" ] || [ -z "$loader_version" ] || [ -z "$fapi_version" ]; then
  echo "Could not read Minecraft/Loader/Fabric API versions from build.gradle.kts" >&2
  exit 1
fi

GRADLE_CACHE="${GRADLE_USER_HOME:-$HOME/.gradle}/caches/modules-2/files-2.1"
find_cached() {
  local group="$1" artifact="$2" version="$3" file="$4"
  find "$GRADLE_CACHE/$group/$artifact/$version" -name "$file" 2>/dev/null | head -n 1 || true
}

fapi_version_url="${fapi_version//+/%2B}"
fapi_jar=$(find_cached net.fabricmc.fabric-api fabric-api "$fapi_version" "fabric-api-$fapi_version.jar")
if [ -z "$fapi_jar" ] || [ ! -f "$fapi_jar" ]; then
  fapi_jar="$CACHE_DIR/fabric-api-$fapi_version.jar"
  if [ ! -f "$fapi_jar" ]; then
    curl -fsSL "https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/$fapi_version_url/fabric-api-$fapi_version_url.jar" -o "$fapi_jar"
  fi
fi

pom=$(find_cached net.fabricmc.fabric-api fabric-api "$fapi_version" "fabric-api-$fapi_version.pom")
if [ -z "$pom" ] || [ ! -f "$pom" ]; then
  pom="$CACHE_DIR/fabric-api-$fapi_version.pom"
  if [ ! -f "$pom" ]; then
    curl -fsSL "https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/$fapi_version_url/fabric-api-$fapi_version_url.pom" -o "$pom"
  fi
fi
gametest_version=$(python3 -c 'import sys, xml.etree.ElementTree as ET
r = ET.parse(sys.argv[1]).getroot()
ns = {"m": "http://maven.apache.org/POM/4.0.0"}
for dep in r.findall(".//m:dependency", ns):
    if dep.findtext("m:artifactId", namespaces=ns) == "fabric-gametest-api-v1":
        print(dep.findtext("m:version", namespaces=ns))
        break
' "$pom")
if [ -z "$gametest_version" ]; then
  echo "Could not find fabric-gametest-api-v1 version in $pom" >&2
  exit 1
fi
gametest_version_url="${gametest_version//+/%2B}"
gametest_jar=$(find_cached net.fabricmc.fabric-api fabric-gametest-api-v1 "$gametest_version" "fabric-gametest-api-v1-$gametest_version.jar")
if [ -z "$gametest_jar" ] || [ ! -f "$gametest_jar" ]; then
  gametest_jar="$CACHE_DIR/fabric-gametest-api-v1-$gametest_version.jar"
  if [ ! -f "$gametest_jar" ]; then
    curl -fsSL "https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-gametest-api-v1/$gametest_version_url/fabric-gametest-api-v1-$gametest_version_url.jar" -o "$gametest_jar"
  fi
fi

launcher_cache="$CACHE_DIR/fabric-server-launch.jar"
if [ ! -f "$launcher_cache" ]; then
  curl -fsSL "https://meta.fabricmc.net/v2/versions/loader/$minecraft_version/$loader_version/1.1.0/server/jar" -o "$launcher_cache"
fi
cp "$launcher_cache" "$E2E_ROOT/fabric-server-launch.jar"

printf 'eula=true\n' > "$E2E_ROOT/eula.txt"
printf 'online-mode=false\nlevel-name=world\nmax-tick-time=-1\n' > "$E2E_ROOT/server.properties"
printf 'serverJar=server.jar\n' > "$E2E_ROOT/fabric-server-launcher.properties"

cp "$JAR" "$E2E_ROOT/mods/"
cp "$fapi_jar" "$E2E_ROOT/mods/"
cp "$gametest_jar" "$E2E_ROOT/mods/"

set +e
(
  cd "$E2E_ROOT"
  timeout 300 "${JAVA_BIN:-java}" -Xmx2G \
    -Dfabric-api.gametest \
    -Dfabric-api.gametest.report-file="$E2E_ROOT/build/junit.xml" \
    -jar fabric-server-launch.jar nogui > "$E2E_ROOT/console.log" 2>&1
)
status=$?
set -e

if [ "$status" -ne 0 ]; then
  echo "Production E2E server exited with status $status. Tail of console log:" >&2
  tail -100 "$E2E_ROOT/console.log" >&2
  exit 1
fi

python3 "$ROOT/scripts/check_e2e_report.py" "$E2E_ROOT/console.log" "$E2E_ROOT/build/junit.xml"
