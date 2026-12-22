#!/bin/sh
# Builds the in-browser i18n-swing demo into public/demo/lib.
#
# Usage: demo/build.sh /path/to/i18n-swing
#
# The demo classes are in i18n-swing's test sources, which are not published to Maven
# Central, so they are built from a checkout. Check out a release tag, or a commit after
# it, before running this. Set MVN if mvn is not on the PATH.
set -eu

SWING=$(cd "${1:?usage: demo/build.sh /path/to/i18n-swing}" && pwd)
SITE=$(cd "$(dirname "$0")/.." && pwd)
MVN=${MVN:-mvn}
OUT="$SITE/public/demo/lib"
WORK=$(mktemp -d)
trap 'rm -rf "$WORK"' EXIT

"$MVN" -q -f "$SWING/pom.xml" -DskipTests clean package dependency:copy-dependencies \
    -DincludeScope=runtime -DoutputDirectory="$WORK/deps"

rm -rf "$OUT"
mkdir -p "$OUT" "$WORK/launcher"
cp "$WORK"/deps/*.jar "$OUT/"
cp "$SWING"/target/i18n-swing-*[0-9].jar "$OUT/"
# The macOS app icons are only for the packaged desktop app.
(cd "$SWING/target/test-classes" && jar cf "$OUT/i18n-swing-demo.jar" \
    $(find . -type f ! -name 'app-icon.*' | sort))

javac --release 17 -d "$WORK/launcher" \
    -cp "$OUT/i18n-swing-demo.jar:$(ls "$OUT"/*.jar | tr '\n' ':')" \
    "$SITE/demo/src/demo/BrowserDemo.java"
(cd "$WORK/launcher" && jar cf "$OUT/browser-demo.jar" .)

chmod 644 "$OUT"/*.jar

# Name each jar after its contents, so a rebuilt jar gets a new URL and no browser or
# CheerpJ cache can serve the old one.
for jar in "$OUT"/*.jar
do
    hash=$(shasum -a 256 "$jar" | cut -c1-10)
    mv "$jar" "${jar%.jar}-$hash.jar"
done

# The page reads the class path from here, so it never names versions itself.
(cd "$OUT" && ls *.jar | sort | awk 'BEGIN { printf "[" } { printf "%s\"%s\"", (NR > 1 ? "," : ""), $0 } END { print "]" }') > "$OUT/classpath.json"

echo "Built the demo from $(git -C "$SWING" describe --tags --always) into $OUT:"
ls -l "$OUT"
