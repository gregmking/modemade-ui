#!/usr/bin/env bash
# Prints Gradle tasks for every skin of an app, from modemade.skins in its gradle.properties. Run it from the app's
# folder, with % where a task has the skin's name:
#
#     tasks=$(modemade-ui/scripts/skin-tasks.sh :app:lint%Debug :app:test%DebugUnitTest)
#     ./gradlew $tasks
#
# Keep the two steps apart: inside one command, a failure here would go unnoticed.
set -euo pipefail

skins=$(sed -n 's/^modemade\.skins[[:space:]]*=//p' gradle.properties | tr -d '[:space:]' | tr ',' ' ')
[ -n "$skins" ] || { echo "gradle.properties: no modemade.skins" >&2; exit 1; }
[ $# -gt 0 ] || { echo "Name at least one task, such as :app:lint%Debug" >&2; exit 1; }
for task in "$@"; do
  for skin in $skins; do echo "${task//%/${skin^}}"; done
done
