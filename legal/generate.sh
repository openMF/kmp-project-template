#!/usr/bin/env bash
# legal/generate.sh
#
# Renders privacy-policy and terms templates into legal/output/.
#
# Usage (from repo root):
#   bash legal/generate.sh
#
# Prerequisites:
#   - app-profile/app.yaml (identity, org, legal) and app-profile/privacy.yaml (data inventory)
#   - ruby (renders the inventory; the same Ruby the deployment scripts use)
#   - envsubst available (part of GNU gettext — brew install gettext on macOS)
#
# Output:
#   legal/output/privacy-policy.md        — commit this file; publish it at org.privacy_url
#   legal/output/terms.md                 — commit this file; use its raw GitHub URL
#   legal/output/play-data-safety.csv     — Play Console → Data safety → Import from CSV
#   legal/output/store-privacy-answers.md — the Play and App Store privacy answers, in words
#
# The privacy policy and the store answers render from app-profile/privacy.yaml (the data
# inventory) when it exists; scripts/product-health/checks/privacy-inventory.sh checks that file
# against the code and fails when legal/output/ is not a fresh render of it.
#
# CI override (takes precedence over app-profile; inject via ENV):
#   COMPANY_NAME="Acme" JURISDICTION="India" EFFECTIVE_DATE="June 1, 2026" \
#   LEGAL_CONTACT_EMAIL="privacy@acme.com" bash legal/generate.sh

set -euo pipefail

REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
LEGAL_DIR="$REPO_ROOT"
OUTPUT_DIR="$LEGAL_DIR/output"

# ── Dependency check ──────────────────────────────────────────────────────────

if ! command -v envsubst &>/dev/null; then
  echo "ERROR: envsubst not found."
  echo "  macOS: brew install gettext && brew link gettext --force"
  echo "  Linux: apt-get install gettext / yum install gettext"
  exit 1
fi

# ── Load config ───────────────────────────────────────────────────────────────

# shellcheck source=_shared/config.sh
source "$LEGAL_DIR/_shared/config.sh"

# ── Validate required fields ──────────────────────────────────────────────────

MISSING=()
[[ -z "${APP_NAME:-}"            ]] && MISSING+=("APP_NAME (app-profile/app.yaml → identity.app_name)")
[[ -z "${COMPANY_NAME:-}"        ]] && MISSING+=("COMPANY_NAME (app-profile/app.yaml → legal.company_name or org.name)")
[[ -z "${JURISDICTION:-}"        ]] && MISSING+=("JURISDICTION (app-profile/app.yaml → legal.jurisdiction)")
[[ -z "${EFFECTIVE_DATE:-}"      ]] && MISSING+=("EFFECTIVE_DATE (app-profile/app.yaml → legal.effective_date)")
[[ -z "${LEGAL_CONTACT_EMAIL:-}" ]] && MISSING+=("LEGAL_CONTACT_EMAIL (app-profile/app.yaml → legal.contact_email or org.email)")

if [[ ${#MISSING[@]} -gt 0 ]]; then
  echo "ERROR: Missing required values:"
  for m in "${MISSING[@]}"; do echo "  • $m"; done
  echo ""
  echo "Fill in the legal: block of app-profile/app.yaml (or set the variables above in the environment)."
  exit 1
fi

# ── Render ────────────────────────────────────────────────────────────────────

mkdir -p "$OUTPUT_DIR"

# Render template $1 to $2, substituting only the variables in LEGAL_VARS.
# The explicit list matters: a bare `envsubst` would also expand anything else
# that looks like a shell variable in the legal text.
render() {
  local template="$1"
  local output="$2"
  envsubst "${LEGAL_VARS}" < "$template" > "$output"
  echo "  ✅ $(basename "$output")"
}

echo ""
echo "📄 Generating legal documents for: ${APP_NAME} (${APP_ID})"
echo "   Company:       ${COMPANY_NAME}"
echo "   Jurisdiction:  ${JURISDICTION}"
echo "   Effective:     ${EFFECTIVE_DATE}"
echo "   Contact:       ${LEGAL_CONTACT_EMAIL}"
echo ""
echo "Output:"

# The privacy policy renders from the fork's data inventory (app-profile/privacy.yaml), together with
# the Play Data safety CSV and the App Store privacy answers, so all three say the same thing. A fork
# that has no inventory yet keeps its own legal/privacy-policy/template.md, rendered as before.
if [[ -f "$LEGAL_DIR/../app-profile/privacy.yaml" ]]; then
  command -v ruby &>/dev/null || { echo "ERROR: ruby is required to render app-profile/privacy.yaml"; exit 1; }
  ruby "$LEGAL_DIR/privacy/inventory.rb" render "$LEGAL_DIR/.." "$OUTPUT_DIR"
else
  render "$LEGAL_DIR/privacy-policy/template.md" "$OUTPUT_DIR/privacy-policy.md"
fi
render "$LEGAL_DIR/terms/template.md"          "$OUTPUT_DIR/terms.md"

echo ""
echo "Raw GitHub URLs (after committing legal/output/):"

# Derive raw GitHub URL from git remote if possible
REMOTE_URL="$(git -C "$REPO_ROOT" remote get-url upstream 2>/dev/null \
  || git -C "$REPO_ROOT" remote get-url origin 2>/dev/null || echo "")"
GITHUB_SLUG="$(echo "$REMOTE_URL" \
  | sed 's|.*github\.com[:/]||;s|\.git$||' 2>/dev/null || echo "")"

if [[ -n "$GITHUB_SLUG" ]]; then
  BASE="https://raw.githubusercontent.com/${GITHUB_SLUG}/main/legal/output"
  echo "  Privacy policy: ${BASE}/privacy-policy.md"
  echo "  Terms:          ${BASE}/terms.md"
  echo ""
  echo "Publish privacy-policy.md where org.privacy_url in app-profile/app.yaml points,"
  echo "then run ./gradlew syncForkConfig to propagate that URL to all store metadata."
else
  echo "  Privacy policy: legal/output/privacy-policy.md"
  echo "  Terms:          legal/output/terms.md"
fi

echo ""
echo "Next: commit legal/output/, publish the policy at org.privacy_url, and import"
echo "      play-data-safety.csv in Play Console (see store-privacy-answers.md)."
