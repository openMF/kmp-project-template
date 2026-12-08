#!/usr/bin/env bash
# legal/_shared/config.sh
#
# Reads app-profile/app.yaml (the fork SoT), then gradle/fork.properties
# and gradle/libs.versions.toml as fallbacks, and exports the variables the templates use.
#
# Usage: source legal/_shared/config.sh
# Then:  envsubst "${LEGAL_VARS}" < template.md > output.md

set -euo pipefail

REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"

# ── Read helpers ──────────────────────────────────────────────────────────────

_toml() {
  grep -E "^\s*$1\s*=" "$REPO_ROOT/gradle/libs.versions.toml" \
    | head -1 | grep -oE '"[^"]+"' | head -1 | tr -d '"'
}

# Reads through the ONE bash reader (scripts/_shared/fork-props.sh) rather than re-deriving the
# parse. The previous inline version had head -1 but no inline-`#` strip, so `key=value  # note`
# would have leaked the comment into a rendered legal document.
# shellcheck source=../../scripts/_shared/fork-props.sh
. "$REPO_ROOT/scripts/_shared/fork-props.sh"

# Read one key from gradle/fork.properties via the shared fp_get reader.
# Never parse fork.properties directly — scripts/_shared/fork-props.sh is the
# single reader, enforced by product-health's fork-props-single-reader check.
_prop() {
  # Absent bridge or key → empty, never an error: under `set -e` a missing key used to end the
  # generator silently, and gradle/fork.properties is gitignored, so every fresh clone hit it.
  FORK_PROPERTIES="$REPO_ROOT/gradle/fork.properties" fp_get "$1" || true
}

# ── app-profile (the fork SoT) through the same reader the privacy policy uses ─────
# legal/privacy/inventory.rb owns the app.yaml → variable mapping, so the shell does not parse
# app-profile a second way. Each value lands in _AP_<VAR>; ENV still wins, fork.properties is last.
if [ -f "$REPO_ROOT/app-profile/app.yaml" ] && command -v ruby >/dev/null 2>&1; then
  while IFS=$'\t' read -r _k _v; do
    [ -n "$_k" ] && printf -v "_AP_$_k" '%s' "$_v"
  done < <(ruby "$REPO_ROOT/legal/privacy/inventory.rb" identity "$REPO_ROOT" 2>/dev/null || true)
fi

# _pick <VAR> <fork.properties key> — ENV, then app-profile, then the fork.properties bridge.
_pick() {
  local var="$1" ap="_AP_$1" cur="${!1:-}"
  [ -n "$cur" ] || cur="${!ap:-}"
  [ -n "$cur" ] || cur="$(_prop "$2")"
  export "$var=$cur"
}

# ── App identity ──────────────────────────────────────────────────────────────

_pick APP_NAME app.display.name
_pick APP_ID app.id
export APP_NAME="${APP_NAME:-$(_toml appDisplayName)}"
export APP_ID="${APP_ID:-$(_toml appId)}"
export APP_PROJECT_NAME="${APP_PROJECT_NAME:-$(_toml projectName)}"

# ── Organization and legal entity ─────────────────────────────────────────────

_pick ORG_NAME org.name
_pick ORG_EMAIL org.email
_pick APP_WEBSITE org.marketing.url
_pick COMPANY_NAME legal.company.name
_pick JURISDICTION legal.jurisdiction
_pick EFFECTIVE_DATE legal.effective.date
_pick LEGAL_CONTACT_EMAIL legal.contact.email
_pick PRIVACY_POLICY_URL org.privacy.url
_pick SUPPORT_URL org.support.url

# Legal fields fall back to the organization; support falls back to the website.
export COMPANY_NAME="${COMPANY_NAME:-${ORG_NAME}}"
export LEGAL_CONTACT_EMAIL="${LEGAL_CONTACT_EMAIL:-${ORG_EMAIL}}"
export SUPPORT_URL="${SUPPORT_URL:-${APP_WEBSITE}}"
export APP_SUPPORT_URL="${APP_SUPPORT_URL:-${SUPPORT_URL}}"

# ── Explicit variable list for envsubst (prevents substituting unrelated $vars) ─

export LEGAL_VARS="\
\${APP_NAME}\
\${APP_ID}\
\${APP_PROJECT_NAME}\
\${COMPANY_NAME}\
\${ORG_NAME}\
\${JURISDICTION}\
\${EFFECTIVE_DATE}\
\${LEGAL_CONTACT_EMAIL}\
\${APP_WEBSITE}\
\${SUPPORT_URL}\
\${PRIVACY_POLICY_URL}\
"
