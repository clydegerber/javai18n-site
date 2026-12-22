#!/bin/sh
# Generates src/generated/site-text.json from the i18n-core bundles in
# i18n/src/main/resources. Run it after changing a bundle, then commit both.
#
# Usage: i18n/build.sh    (set MVN if mvn is not on the PATH)
set -eu

SITE=$(cd "$(dirname "$0")/.." && pwd)
"${MVN:-mvn}" -q -f "$SITE/i18n/pom.xml" compile exec:exec
