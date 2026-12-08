# `legal/`

> **Kind:** Generated legal documents  
> **Measured:** 11 tracked files — 5× `.md`, 2× `.sh`, 2× `.erb`, 1× `.csv`, 1× `.rb`

## Shape

| Path | Files |
|---|---:|
| `legal/output/` | 4 |
| `legal/privacy-policy/` | 2 |
| `legal/privacy/` | 2 |
| `legal/_shared/` | 1 |
| (files at the root) | 1 |
| `legal/terms/` | 1 |

## Docs in the tree

_Authored beside the code, where the module's own consumers read them._

| Path | |
|---|---|
| `legal/output/privacy-policy.md` | Privacy Policy — Money Toolkit |
| `legal/output/store-privacy-answers.md` | Store privacy answers — Money Toolkit |
| `legal/output/terms.md` | Terms of Service — Money Toolkit |
| `legal/privacy-policy/template.md` | Privacy Policy — ${APP_NAME} |
| `legal/terms/template.md` | Terms of Service — ${APP_NAME} |

<!-- tree-scaffold:end -->
## Significance

The privacy policy and terms, **generated** from `app-profile` by `legal/generate.sh` rather than
written per fork. A store rejects a listing whose policy names no legal entity, and a hand-written
policy drifts from the app the moment a data-collection answer changes.

`render()` substitutes only the variables in `LEGAL_VARS`. A bare `envsubst` would also expand
anything else in the legal text that happens to look like a shell variable — which in a document full
of `$` and braces is a real risk, not a theoretical one.

## The data inventory

The privacy policy is rendered from **`app-profile/privacy.yaml`**, the app's data inventory: every
category of data (what, why, where it is kept, legal basis, retention), every service the app talks
to, the permissions it requests, the security measures it may claim, and the contacts each law asks
for. `legal/privacy/inventory.rb` is the one reader of it. From the same inventory `legal/generate.sh`
writes three things, so they cannot disagree:

| Output | For |
|---|---|
| `legal/output/privacy-policy.md` | publish at `org.privacy_url` |
| `legal/output/play-data-safety.csv` | Play Console → Data safety → Import from CSV; also copied to `app-profile/platforms/android/app-content/data-safety.csv` |
| `legal/output/store-privacy-answers.md` | the Play and App Store privacy answers, in words |

The policy's legal structure (`legal/privacy-policy/policy.md.erb`: GDPR and UK GDPR, US state laws,
India's DPDP Act 2023, children, breach notification, changes) is template-owned and improves by sync.
Every fact is fork-owned, in the inventory. A fork with no inventory keeps rendering its own
`legal/privacy-policy/template.md` as before.

### Kept true by a check

`scripts/product-health/checks/privacy-inventory.sh` compares the inventory with the code, so the
policy cannot quietly fall behind it:

| Id | Fails when |
|---|---|
| PI-0 | the inventory is malformed (unknown storage or legal basis, a category naming an unknown service) |
| PI-1 | an access point in `app.yaml` is in neither `services` nor `not_contacted` |
| PI-2 | the inventory names an access point `app.yaml` no longer declares |
| PI-3 | the web relay it names is not the one `app.yaml#network.web_cors` uses |
| PI-4 | a consent-based category does not name its `app.yaml#privacy` default switch |
| PI-5 / PI-6 | the Android permissions or iOS usage descriptions differ from the manifest / `Info.plist` |
| PI-7 | a security claim is unbacked: `https` and `release_logging` are read from `app.yaml`; any other control names an `evidence` file that must exist |
| PI-8 | the Play Data safety answers in `app-profile` disagree with it |
| PI-9 | its minimum age disagrees with the Play target audience |
| PI-10 | `legal/output/` is not a fresh render |

Both incidents it was written for were statements that were true when made: the hosted policy named a
third-party CORS relay after the web build moved to its own, and the Play answers said "no data
collected" for an app that sends analytics once the user agrees.

Write only what the app does today. Add a security control when the code that implements it is
merged, not before — PI-7 refuses a claim whose evidence is not in the repository. The demo's rows sit
inside `# demo:begin … # demo:end`, so `scripts/remove-demo.sh` strips them with the demo.

The generated text is a template, not legal advice: have it reviewed for the places you publish in.
