#!/usr/bin/env bash
# capability-coverage.sh — core/CAPABILITIES.yaml stays TRUE: every capability the template claims
# has a real entry point and a demo that actually calls it.
#
# WHY THIS EXISTS
# The template already had a per-feature analytics tracker, a share manager, a toast dispatcher and
# a feature-tab aggregator — and NOT ONE demo called them. A sample that nothing invokes teaches a
# generator to emit code that nothing invokes. This check makes "provided" mean "proven".
#
#   CAP-1 every row's `entry` exists and declares its `symbol`
#   CAP-2 every `showcases[]` path exists and references the `symbol`
#   CAP-3 `status: showcased` → >= 1 showcase · `api-only` / `seam` → non-empty `reason`
#   CAP-4 every core/* and core-base/* module with commonMain source is claimed by >= 1 row
#   CAP-5 every id appears in docs/architecture/CAPABILITIES.md
#
# CAP-2 is the load-bearing one: it compares the CLAIM against the SOURCE, so a showcase that stops
# calling what it is listed for fails here, not in a reader's head six months later.
#
# Exit 0 PASS · 1 FAIL · 2 WARN. Pure bash + awk/grep.
set -uo pipefail
: "${HEALTH_ROOT:?capability-coverage: HEALTH_ROOT not set (run via product-health.sh)}"
ROOT="$HEALTH_ROOT"
REG="${CAP_REGISTRY:-$ROOT/core/CAPABILITIES.yaml}"
DOC="${CAP_DOC:-$ROOT/docs/architecture/CAPABILITIES.md}"

# shellcheck source=../lib.sh
. "$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)/lib.sh"
stripped=0
wl_demos_stripped "$ROOT" && stripped=1

fail=0; warn=0
# Print a failing assertion and mark the run FAIL (exit 1), without stopping — every problem reports in one run.
bad()  { printf '  ✗ %s\n' "$1"; fail=1; }
# Print an advisory finding and mark the run WARN (exit 2) — a registry smell that does not block the build.
note() { printf '  ⚠ %s\n' "$1"; warn=1; }

[ -f "$REG" ] || { echo "  ✗ CAP-0 missing $REG — the capability map has no source of truth"; exit 1; }

# id<TAB>module<TAB>entry<TAB>symbol<TAB>status<TAB>has_reason<TAB>showcase,showcase
ROWS=$(awk '
  function flush() { if (id != "") print id "\t" mod "\t" entry "\t" sym "\t" status "\t" reason "\t" sc }
  /^  - id:/      { flush(); id=$3; mod=""; entry=""; sym=""; status=""; reason=0; sc=""; next }
  /^    module:/  { mod=$2; next }
  /^    entry:/   { entry=$2; next }
  /^    symbol:/  { sym=$2; next }
  /^    status:/  { status=$2; next }
  /^    reason:/  { reason=1; next }
  /^      - /     { sc = sc (sc == "" ? "" : ",") $2; next }
  END { flush() }
' "$REG")

n=0
while IFS=$'\t' read -r id mod entry sym status reason sc; do
  [ -z "$id" ] && continue
  n=$((n + 1))
  for k in module entry symbol status; do
    v=""; case $k in module) v=$mod;; entry) v=$entry;; symbol) v=$sym;; status) v=$status;; esac
    [ -z "$v" ] && bad "CAP-1 $id has no $k"
  done
  if [ ! -f "$ROOT/$entry" ]; then
    bad "CAP-1 $id entry missing on disk: $entry"
  elif ! grep -q "$sym" "$ROOT/$entry" 2>/dev/null; then
    bad "CAP-1 $id entry $entry does not declare '$sym'"
  fi
  case "$status" in
    showcased)
      if [ -z "$sc" ]; then
        bad "CAP-3 $id is 'showcased' but lists no showcase — either add the demo that calls $sym or mark it api-only with a reason"
      fi
      ;;
    api-only|seam)
      [ "$reason" = "1" ] || bad "CAP-3 $id is '$status' with no reason — say why nothing calls $sym, or add a showcase"
      ;;
    *) bad "CAP-3 $id has unknown status '$status' (showcased | api-only | seam)" ;;
  esac
  if [ -n "$sc" ]; then
    if [ "$stripped" = 1 ]; then
      :  # the demo is gone on this fork; CAP-2 has nothing to compare against
    else
      IFS=',' read -ra paths <<< "$sc"
      for p in "${paths[@]}"; do
        if [ ! -f "$ROOT/$p" ]; then
          bad "CAP-2 $id showcase missing on disk: $p"
        elif ! grep -q "$sym" "$ROOT/$p" 2>/dev/null; then
          bad "CAP-2 $id showcase $p never references '$sym' — it does not show this capability"
        fi
      done
    fi
  fi
  if [ -f "$DOC" ] && ! grep -q "\`$id\`" "$DOC" 2>/dev/null; then
    bad "CAP-5 $id is not listed in docs/architecture/CAPABILITIES.md"
  fi
done <<< "$ROWS"

[ -f "$DOC" ] || bad "CAP-5 missing $DOC — the registry has no human-readable twin"

# CAP-4 — a module that ships source but is claimed by no row is an undocumented capability.
for m in "$ROOT"/core/*/ "$ROOT"/core-base/*/; do
  [ -d "$m/src/commonMain" ] || continue
  rel="${m#$ROOT/}"; rel="${rel%/}"
  if ! printf '%s\n' "$ROWS" | awk -F'\t' -v mod="$rel" '$2 == mod { found=1 } END { exit found ? 0 : 1 }'; then
    bad "CAP-4 $rel ships commonMain source but no capability row claims it — what is it FOR, and which demo proves it?"
  fi
done

[ "$stripped" = 1 ] && note "demo showcase is stripped on this fork — CAP-2 showcase checks skipped (entries, statuses and module coverage still verified)"
[ "$fail" = 0 ] || exit 1
echo "capability coverage: $n capabilities mapped; every entry declares its symbol, every showcase calls it, every module is claimed"
[ "$warn" = 0 ] || exit 2
exit 0
