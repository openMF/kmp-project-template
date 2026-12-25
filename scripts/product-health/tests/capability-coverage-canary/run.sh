#!/usr/bin/env bash
# capability-coverage-canary — checks/capability-coverage.sh keeps core/CAPABILITIES.yaml honest.
#
#   C-1 GREEN: one row, entry declares symbol, showcase references it, id in the doc, module claimed → PASS (0)
#   C-2 RED:   the showcase file stops referencing the symbol → FAIL (1), names CAP-2
#   C-3 RED:   a `showcased` row with no showcases → FAIL (1), names CAP-3
#   C-4 RED:   a core/<mod>/src/commonMain module no row claims → FAIL (1), names CAP-4
#   C-5 RED:   the id is missing from docs/architecture/CAPABILITIES.md → FAIL (1), names CAP-5
# Every RED leg asserts the CHECK ID (CI-1).
set -uo pipefail
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT="$(cd "$HERE/../../../.." && pwd)"
CHECK="$ROOT/scripts/product-health/checks/capability-coverage.sh"
rc=0; ok() { echo "   ✅ $1"; }; bad() { echo "   ❌ $1"; rc=1; }

sandbox() { # sandbox <registry-rows> <showcase-body> <doc-ids> [<extra-module>]
  local sb; sb="$(mktemp -d)"
  mkdir -p "$sb/core/alpha/src/commonMain/kotlin" "$sb/feature/beta/src/commonMain/kotlin" "$sb/docs/architecture" "$sb/scripts/product-health"
  cp "$ROOT/scripts/product-health/lib.sh" "$sb/scripts/product-health/lib.sh"
  printf 'object AlphaThing\n' > "$sb/core/alpha/src/commonMain/kotlin/AlphaThing.kt"
  printf '%s\n' "$2" > "$sb/feature/beta/src/commonMain/kotlin/BetaScreen.kt"
  printf 'capabilities:\n%s\n' "$1" > "$sb/core/CAPABILITIES.yaml"
  printf '# Capabilities\n\n%s\n' "$3" > "$sb/docs/architecture/CAPABILITIES.md"
  [ -n "${4:-}" ] && mkdir -p "$sb/core/$4/src/commonMain/kotlin" && printf 'object Other\n' > "$sb/core/$4/src/commonMain/kotlin/Other.kt"
  echo "$sb"
}
ROW='  - id: alpha-thing
    need: "x"
    module: core/alpha
    entry: core/alpha/src/commonMain/kotlin/AlphaThing.kt
    symbol: AlphaThing
    docs: docs/architecture/CAPABILITIES.md
    status: showcased
    showcases:
      - feature/beta/src/commonMain/kotlin/BetaScreen.kt'
run() { HEALTH_ROOT="$1" bash "$CHECK" 2>&1; }

sb=$(sandbox "$ROW" 'val x = AlphaThing' '- `alpha-thing`')
out=$(run "$sb"); code=$?
if [ "$code" = 0 ]; then ok "C-1 honest registry passes"; else bad "C-1 should pass (exit $code): $out"; fi
rm -rf "$sb"

sb=$(sandbox "$ROW" 'val x = 1' '- `alpha-thing`')
out=$(run "$sb"); code=$?
if [ "$code" = 1 ] && printf '%s' "$out" | grep -q 'CAP-2'; then ok "C-2 showcase that stopped calling the symbol fails naming CAP-2"; else bad "C-2 should fail with CAP-2 (exit $code): $out"; fi
rm -rf "$sb"

sb=$(sandbox "$(printf '%s' "$ROW" | sed '/showcases:/,$d')" 'val x = AlphaThing' '- `alpha-thing`')
out=$(run "$sb"); code=$?
if [ "$code" = 1 ] && printf '%s' "$out" | grep -q 'CAP-3'; then ok "C-3 showcased row with no showcase fails naming CAP-3"; else bad "C-3 should fail with CAP-3 (exit $code): $out"; fi
rm -rf "$sb"

sb=$(sandbox "$ROW" 'val x = AlphaThing' '- `alpha-thing`' gamma)
out=$(run "$sb"); code=$?
if [ "$code" = 1 ] && printf '%s' "$out" | grep -q 'CAP-4'; then ok "C-4 unclaimed module fails naming CAP-4"; else bad "C-4 should fail with CAP-4 (exit $code): $out"; fi
rm -rf "$sb"

sb=$(sandbox "$ROW" 'val x = AlphaThing' '- `something-else`')
out=$(run "$sb"); code=$?
if [ "$code" = 1 ] && printf '%s' "$out" | grep -q 'CAP-5'; then ok "C-5 id missing from the doc fails naming CAP-5"; else bad "C-5 should fail with CAP-5 (exit $code): $out"; fi
rm -rf "$sb"

[ "$rc" = 0 ] && echo "capability-coverage-canary: PASS" || echo "capability-coverage-canary: FAIL"
exit $rc
