#!/usr/bin/env bash
set -e
bad=$(grep -rL "GNU General Public License" --include=*.kt . | grep -v build/ || true)
[ -z "$bad" ] || { echo "Missing GPL header:"; echo "$bad"; exit 1; }
