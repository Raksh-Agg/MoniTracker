# MoniTracker — Knowledge Base

> **How to use this file:** start a new OpenCode/AI session with:
>
> `Read KnowledgeBase.md, then continue from the snapshot below.`
>
> This file is self-contained. No prior chat history is needed.
>
> **Last updated:** 2026-11-29. `prompt.txt` (original task spec) has been deleted; this file (`KnowledgeBase.md`, formerly `RESUME.md`) is the single source of truth.

---

## 1. Snapshot

| Item | Value |
|---|---|
| App | MoniTracker — Android SMS expense tracker |
| Package | `com.monitracker.app` |
| Version | `versionCode 1`, `versionName "1.0"` (unchanged) |
| SDK | min 30, target/compile 34 |
| Language / UI | Kotlin 1.9.22, Jetpack Compose (BOM 2024.05.00), Material 3 |
| Architecture | Single module, Hilt DI, Room, WorkManager, Compose Navigation, StateFlow |
| Test device | Pixel 10a, Android 17 (SDK 37), serial `64291XEA34J1E5` |
| Installed build | **Signed release APK, ~2.8 MB** (debug-key signature) |
| Database on phone | **v13**, last verified with 1,259 payments and 15 categories |
| Build status | `assembleDebug`, `testDebugUnitTest`, `assembleRelease` all pass |
| Git | Branch `master`, last commit `8b05271 "Release version created"` |
| Working tree | **All cleanup changes are uncommitted** (intentionally) |

**The cleanup task described in `prompt.txt` is complete. Do not redo it.** Treat the
current source as the baseline and start new work from there.

---

## 2. Hard rules (do not violate)

1. **Never modify anything under** `app/src/main/java/com/monitracker/app/monix/`.
   That includes parser rules, regexes, confidence scores, merchant data, bank data,
   reconciliation, sender/noise filters, and the Monix tests. It is the verbatim
   parsing engine.
2. **Do not change parsing behavior, credit/debit logic, financial calculations, or
   category semantics.** The 15 canonical categories and the
   Bills/Utilities + Transport/Fuel splits must stay exactly as they are.
3. **Do not change the Obsidian & Champagne UI design, navigation behavior, button
   actions, screen layouts, or the feature set** unless the user explicitly asks.
4. **No destructive Room migration fallback.** A missing migration must fail loudly;
   never add `fallbackToDestructiveMigration()`.
5. **Old JSON backups must remain importable**, including backups with removed fields
   such as `merchantCategories`. Ignore unknown fields gracefully.
6. **Leave changes uncommitted** unless the user explicitly asks to commit. Never
   commit `app/build/` or `.gradle/` artifacts.
7. If a removal or fix is uncertain, or would change behavior, **leave it and report
   it** instead of guessing.
8. Do not add a release signing config to the project. Release APKs are signed
   locally with the debug keystore for device testing only.

---

## 3. Quick start

One command for build → install → launch:

```bash
./build-install-run.sh            # debug build (default)
./build-install-run.sh test       # debug build + unit tests
./build-install-run.sh release    # R8 release, signed with debug keystore
```

Or run the steps manually:

```bash
cd /home/rakshit/Gen/Coding/MoniTracker
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64

# Full verification
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:assembleRelease --console=plain

# Device
adb devices
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.monitracker.app/.MainActivity
```

- Build tooling: AGP 8.2.0, Gradle wrapper, JDK 17.
- `local.properties` already points at the local Android SDK.
- `run.sh` installs + launches the debug APK.
- The repo **tracks** `app/build/` and `.gradle/` from old commits, so `git status`
  is very noisy. Use path-scoped diffs instead:

```bash
git diff --stat -- 'app/src/**' app/build.gradle.kts app/proguard-rules.pro gradle/libs.versions.toml
git status --porcelain -- 'app/src/**' app/build.gradle.kts app/proguard-rules.pro gradle/libs.versions.toml
```

Current source-only diff: **40 files changed, +120 / −1,462 lines**; 45 Kotlin files,
~7,650 lines. New untracked source files: `ui/components/MoniIcons.kt`,
`res/mipmap-anydpi-v26/ic_launcher.xml`, `res/mipmap-anydpi-v26/ic_launcher_round.xml`.

---

## 4. Build, sign, install

### Release build + local signing

```bash
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
./gradlew :app:assembleRelease --console=plain

"$HOME/Android/Sdk/build-tools/34.0.0/apksigner" sign \
  --ks "$HOME/.android/debug.keystore" \
  --ks-pass pass:android --key-pass pass:android \
  --ks-key-alias androiddebugkey \
  --out /tmp/opencode/monitracker-release-signed.apk \
  app/build/outputs/apk/release/app-release-unsigned.apk

adb install -r /tmp/opencode/monitracker-release-signed.apk
adb shell am start -n com.monitracker.app/.MainActivity
```

- Debug and release APKs share the debug certificate
  (`SHA-256 39a6e083a8ab5817e0a6718d8819989e79a863a4696c8022df89f06bb5355fc3`),
  so `adb install -r` preserves app data.
- If `INSTALL_FAILED_UPDATE_INCOMPATIBLE` appears, the signatures differ. **Do not
  uninstall** (that wipes the ledger); re-sign the release with the debug keystore.
- The release APK is **not debuggable**, so `run-as` does not work on it. Install the
  debug APK first when you need to pull the database.

### Debug database inspection

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.monitracker.app/.MainActivity
sleep 7
adb exec-out run-as com.monitracker.app cat databases/monitracker_db > /tmp/opencode/monitracker.db

sqlite3 /tmp/opencode/monitracker.db "
PRAGMA user_version;
SELECT COUNT(*) FROM payments;
SELECT COUNT(*) FROM categories;
SELECT name FROM sqlite_master WHERE type='table' ORDER BY name;
"
```

### Runtime checks

```bash
adb logcat -c
adb shell am start -n com.monitracker.app/.MainActivity
sleep 6
adb logcat -d -b crash | tail -40
adb logcat -d | grep -E "FATAL EXCEPTION|AndroidRuntime|SmsProcessor|SmsInboxScanner|SpendReports|WorkManager"
adb exec-out screencap -p > /tmp/opencode/screen.png
```

---

## 5. Code map

| Path | Role |
|---|---|
| `app/src/main/java/com/monitracker/app/MoniTrackerApp.kt` | `@HiltAndroidApp` |
| `.../MainActivity.kt` | Permissions, first-run inbox scan, schedules reports, Compose host |
| `.../AppModule.kt` | Hilt providers for DB, DAOs, repository |
| `.../monix/` | **READ-ONLY** Monix parsing engine + tests |
| `.../data/sms/SmsReceiver.kt` | Live `SMS_RECEIVED` broadcast → `SmsProcessor.process` |
| `.../data/sms/SmsInboxScanner.kt` | Queries the SMS provider; min 30 chars; newest 1,000 |
| `.../data/sms/SmsProcessor.kt` | Live / diagnose / re-evaluate pipelines, majority voting |
| `.../data/local/db/MoniTrackerDatabase.kt` | Room v13, migrations, seed callback |
| `.../data/local/db/PaymentEntity.kt` | Full transaction row (Monix columns included) |
| `.../data/local/db/PaymentDao.kt` | Queries, majority votes, updates, highlights |
| `.../data/local/db/CategoryEntity.kt` / `CategoryDao.kt` | Category list |
| `.../data/repository/PaymentRepository.kt` | Thin DAO wrapper used by ViewModels |
| `.../data/backup/BackupManager.kt` | JSON export/import (`monitracker-backup`) |
| `.../data/AppPreferences.kt` | `highlight_enabled` StateFlow |
| `.../domain/model/Models.kt` | `TransactionType`, `CategorySummary`, `monthRange()`, `monthLabel()` |
| `.../notifications/SpendReports.kt` | Daily 11 PM + weekly Sunday 10 PM workers |
| `.../ui/navigation/AppNavigation.kt` | Bottom tabs + routes |
| `.../ui/dashboard/` | Monthly totals, breakdown, recent list, highlights |
| `.../ui/transactions/` | List/search/filters/add/detail edit/delete |
| `.../ui/category/` | Category drill-down for a month |
| `.../ui/settings/` | Resync/rescan, sample data, categories, backup, notifications |
| `.../ui/components/` | Shared cards, buttons, formatting, custom icons, emoji maps |
| `.../ui/theme/Theme.kt` | Obsidian & Champagne palette (final) |
| `app/src/test/.../monix/` | Monix corpus/parser/simulation tests |

Design references in the repo root: `colors.html`, `obsidian_colors.html`.

---

## 6. Data and database

- Room DB name: `monitracker_db`, **version 13**.
- Entities: only `PaymentEntity` (`payments`) and `CategoryEntity` (`categories`).
  The old `merchant_categories` table was **dropped in v13**.
- Migrations kept: **11→12** and **12→13** only.
  - `11→12` splits `Bills & Utilities` into `Bills` / `Utilities`, rewriting
    `payments` and `merchant_categories`.
  - `12→13` runs `DROP TABLE IF EXISTS merchant_categories`.
  - `MIGRATION_11_12` still references `merchant_categories`; that is intentional
    because it only runs on v11/v12 databases where the table exists. Do not "fix" it.
- Databases older than v11 are unsupported and must **fail loudly** (no fallback).
- Fresh installs seed the 15 categories through `SeedCallback`.
- Canonical categories (order matters):
  `Food & Dining 🍔`, `Groceries 🛒`, `Transport 🚗`, `Fuel ⛽`, `Trips ✈️`,
  `Sports 🏅`, `Shopping 🛍️`, `Bills 🧾`, `Utilities 💡`, `Entertainment 🎬`,
  `Health & Pharmacy 🏥`, `Investments & EMI 📈`, `Transfers 🔄`, `Other 📦`,
  `Uncategorized ❓`.
- Amounts are rupees as `Double`; `type` is stored as `DEBIT` / `CREDIT`.
- Dedup key is `smsRawHash = body.hashCode()`; `txnId` is the deterministic Monix id.
- Majority learning reads `payments` directly via `getMajorityVendor` /
  `getMajorityCategory` keyed by `merchantKey` (UPI VPA → raw merchant → merchant
  name → blank). Blank key means no learning for that SMS.

### Handy SQL

```sql
PRAGMA user_version;
SELECT COUNT(*) FROM payments;
SELECT COUNT(*) FROM payments WHERE txnId = '';          -- legacy rows
SELECT COUNT(*) FROM payments WHERE isExcluded = 1;      -- unknown senders etc.
SELECT category, COUNT(*), ROUND(SUM(amount), 2)
  FROM payments WHERE type = 'DEBIT' AND isExcluded = 0
  GROUP BY category ORDER BY 3 DESC;
SELECT name, emoji, sortOrder FROM categories ORDER BY sortOrder;
SELECT smsRawHash, COUNT(*) FROM payments GROUP BY smsRawHash HAVING COUNT(*) > 1;
```

Last verified on the phone (before installing the release build): **1,259 payments,
15 categories, 69 `merchant_categories` rows dropped, 580 legacy rows with blank
`txnId`.** The 580 rows are why the legacy-replacement branch in `reevaluateBatch`
was kept. A manual **Rescan** upgrades them; **Resync** does not re-parse existing
rows.

---

## 7. SMS pipeline semantics

| Entry point | Behavior |
|---|---|
| `SmsProcessor.process` | Live SMS. Parses with Monix, dedups by body hash, backfills sender/date, applies majority vendor/category. |
| `SmsInboxScanner.scanAll(reevaluate = false)` | **Resync**: newest 1,000 SMS, min 30 chars, pre-parse hash check; inserts only new messages. |
| `SmsInboxScanner.scanAll(reevaluate = true)` | **Rescan**: re-parses every scanned message; replaces legacy rows (preserving user `isExcluded` + `notes`), deletes legacy rows Monix no longer parses, keeps fresh rows. |

- Category mapping at the app boundary (`appCategoryOf`):
  - `TRANSPORT_AND_FUEL` → `Fuel` for fuel-station markers, else `Transport`.
  - `BILLS_AND_UTILITIES` → `Utilities` for utility-provider markers, else `Bills`.
- Unknown senders are stored with `isExcluded = true` and shown faded; they are
  excluded from totals. They are **not** dropped.
- `reevaluateBatch` calls `excludeUnknownSenders()` as a repair; keep it.
- First launch only scans the inbox when `payments` is empty. After that the user
  must press Resync or Rescan in Settings.

---

## 8. Features that must keep working

- Dashboard: monthly debit/credit totals, category breakdown with bars, recent
  transactions, month navigation, category tap-through, highlight long-press.
- Transactions: search, filters, add transaction, detail screen, edit vendor/
  category/notes, exclude toggle, delete, highlight/review mode.
- Category screen: transactions for one category in one month.
- Settings: Resync, Rescan, load sample data, highlight toggle, category add/edit/
  delete, export backup, import backup, clear all, send test report.
- Live SMS auto-capture and first-run inbox scan.
- Spend reports: daily 11:00 PM and weekly Sunday 10:00 PM; tapping opens the
  Transactions tab.
- JSON backup/restore, including old files with removed fields.

---

## 9. What changed in the completed cleanup

- Deleted old pre-Monix parser `SmsParser.kt` + `SmsParserTest.kt`, plus
  `AutoCategorizeUseCase.kt`, `MerchantCategoryEntity/Dao`, `CategoryRepository.kt`,
  and `SecurePreferences.kt`.
- Removed dead models, DAO/repository methods, `MoniQuietTextButton`, `LightColors`,
  `values-night/themes.xml`, and 9 density launcher XMLs.
- Removed migrations 4→11; removed per-launch repairs (`dedupeBySmsRawHash`,
  `excludeUnknownSenders`, `backfillFromNotes`) after verifying the phone had zero
  duplicates / notes-JSON rows / unexcluded unknown senders.
- Fixed Resync: `diagnoseBatch` checks `existsBySmsRawHash` before parsing, so
  `alreadyKnown` is real and old messages are not re-parsed.
- Fixed permission flow: if SMS permission is granted later in system settings, the
  next `onResume` starts the first scan; `permissionRequested` prevents prompt loops.
- Removed `merchantCategories` and the unused `version` field from backup export;
  import still ignores unknown fields.
- Refactors: `monthRange()` / `monthLabel()` in `Models.kt` used by three
  ViewModels; `navigateToTab()` in `AppNavigation.kt`.
- Resources: removed unused strings/colors; single adaptive launcher icon; custom
  `ReceiptLong` / `SmsFailed` vectors; `material-icons-core` instead of extended.
- Build: R8 + resource shrinking; removed `appcompat`, `security-crypto`,
  Compose tooling, `vectorDrawables.useSupportLibrary`; removed the blanket keep rule.
  Kept a targeted WorkManager worker keep rule because WorkManager instantiates
  workers reflectively.
- Added `MIGRATION_12_13` and bumped Room to v13; trimmed the migration chain to the
  paths that exist in the wild.

### Size result

| Artifact | Size |
|---|---|
| Baseline release APK | 44,238,873 bytes (~42.2 MiB) |
| New unsigned release APK | 2,901,312 bytes (~2.77 MiB) |
| New signed release APK | 2,916,887 bytes (~2.78 MiB) |
| Debug APK (unminified) | 23,276,221 bytes (~22.2 MiB) |

Single release DEX ~2.44 MiB. Reduction is ~94%.

---

## 10. Known limitations and deferred work

These are **intentionally not done**. Do not treat them as regressions.

1. **Category rename does not rewrite payments.** `SettingsViewModel.updateCategory`
   updates only `categories`; existing `payments.category` strings keep the old name.
   `deleteCategory` refuses when the name is in use. Fixing this needs a transaction
   that rewrites payments (and considers `merchantKey` history) while preserving UI.
2. **Two sources of truth for category emoji.** The DB stores per-category emoji
   (editable in Settings), but dashboard/transactions/detail/category screens use the
   hardcoded `categoryEmojis` map in `ui/components/Components.kt`. Custom emojis
   therefore do not show on those screens. A DB-backed registry was deferred.
3. **The three SMS loops are not unified.** `process`, `diagnoseBatch`, and
   `reevaluateBatch` still have separate implementations with intentional differences.
4. **Hilt was not removed.** It still provides DB/DAOs/repository; removing it would
   shrink the APK further but is a risky refactor.
5. **Inbox scan is capped at the newest 1,000 SMS.** Older messages are not scanned.
6. **580 legacy rows may still exist** if the user has not run Rescan since the
   cleanup. Resync will not upgrade them.
7. **Databases older than v11 fail loudly.** This is deliberate; do not add a fallback.
8. **Periodic reports use initial delay + 24 h / 7 d periods**, so they can drift from
   the exact wall-clock time after the first run. Existing behavior.
9. **Release is signed with the debug keystore** for device testing; there is no
   production signing setup.
10. **The repo tracks build artifacts** (`app/build/`, `.gradle/`) and has no
    `.gitignore`. Keep source changes uncommitted and never stage build output.

---

## 11. Troubleshooting

| Symptom | Check / fix |
|---|---|
| Gradle uses the wrong JDK | `export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64` |
| No device | `adb devices`; reconnect/authorize serial `64291XEA34J1E5` |
| `run-as` denied | Release is not debuggable; install the debug APK to pull the DB |
| Signature mismatch on install | Re-sign release with the debug keystore; do **not** uninstall |
| R8-only crash | `adb logcat -b crash`; add a targeted keep rule in `app/proguard-rules.pro`; rebuild release |
| WorkManager worker not found | Keep rule for `androidx.work.ListenableWorker` subclasses must stay |
| Room migration exception | Add the missing migration; never add a destructive fallback |
| `git status` looks huge | Build artifacts are tracked; use path-scoped status/diff |

---

## 12. Starting a new task

Use this template with the AI:

```text
Read KnowledgeBase.md first.

Goal:
<what to build/fix>

Likely files:
<paths if known>

Constraints:
Follow KnowledgeBase.md section 2. Do not touch monix/. Leave changes uncommitted.

Done when:
- ./gradlew :app:assembleDebug :app:testDebugUnitTest :app:assembleRelease passes
- installed on the Pixel and verified via adb
- no Monix/UI/navigation regressions
```

### Definition of done

- [ ] Debug + release builds succeed.
- [ ] All unit tests pass, including Monix corpus tests.
- [ ] App installs and launches on the phone; no crash in logcat.
- [ ] Dashboard, month navigation, category drill-down work.
- [ ] Transactions list/search/filters/add/detail edit/delete work.
- [ ] Resync and Rescan work; Resync does not re-parse known messages.
- [ ] Unknown senders stay stored, excluded, and faded.
- [ ] Highlight/review, spend reports, and test notification work.
- [ ] Export/import work; an old backup with `merchantCategories` imports.
- [ ] No destructive migration fallback; DB version still 13.
- [ ] Obsidian & Champagne visuals and navigation unchanged.
- [ ] Monix files untouched.
- [ ] Changes remain uncommitted.

---

## 13. Useful facts

- Signed release APK: `/tmp/opencode/monitracker-release-signed.apk`
  (SHA-256 `cea01b122a9bf3c1c29513ab11d2e8f18b60c3210bfd0baf443270c65870a884`)
- Pulled DB copies: `/tmp/opencode/monitracker_db` (pre-v13) and
  `/tmp/opencode/monitracker_v13.db` (post-migration verification copy)
- Debug keystore: `$HOME/.android/debug.keystore` (`androiddebugkey`, password
  `android`)
- Android build-tools: `$HOME/Android/Sdk/build-tools/34.0.0`
- Original task specification: `prompt.txt` (deleted; contents were absorbed into this Knowledge Base)
- R8 mapping: `app/build/outputs/mapping/release/mapping.txt`
