# MoniTracker

Personal Android SMS expense tracker. Automatically parses incoming SMS messages, categorizes your spending, and lets you review it through dashboards, reports, and JSON backup/restore.

---

## Download

Get the latest release APK from the **Releases** section on the right side of this repository.

### Requirements

- Android 8.0+ (API 30) or newer
- Permission to read SMS messages (granted on first launch)

### Install

1. Download the `monitracker-release-signed.apk` from the latest release.
2. Transfer it to your phone (or download directly on the phone).
3. Open the file to install. If you see "Install blocked," enable **Install from unknown sources** for your browser or file manager in Android Settings.
4. Open **MoniTracker** from your app launcher.
5. Grant the SMS permission when prompted so the app can start capturing messages.

---

## First Run

- On first launch, the app scans your SMS inbox for expense-related messages (newest 1,000).
- Messages from unknown senders are stored but excluded from your totals and shown faded.
- Use **Resync** in Settings to scan for new messages without re-parsing old ones.
- Use **Rescan** to re-parse all scanned messages and repair any legacy rows.

---

## Using the App

| Screen | What you can do |
|--------|-----------------|
| **Dashboard** | View monthly debit/credit totals, category breakdown, recent transactions, and highlights. Tap a category to drill down. |
| **Transactions** | Search, filter, add a transaction, edit vendor/category/notes, toggle exclude, delete, or mark as reviewed. |
| **Category** | See all transactions for one category in one month. |
| **Settings** | Run Resync/Rescan, load sample data, toggle highlights, add/edit/delete categories, export/import JSON backups, clear all data, send a test report. |

---

## Backup & Restore

- **Export:** Settings → Export backup → saves a `monitracker-backup` JSON file.
- **Import:** Settings → Import backup → choose a previously exported file. Old backups with removed fields still import fine.
- Backups include your transactions and categories. Keep a copy somewhere safe.

---

## Troubleshooting

| Problem | Fix |
|---------|-----|
| App won't install | Make sure you allowed installs from unknown sources for the app you used to download the APK. |
| No SMS captured | Grant the SMS permission in **Settings → Apps → MoniTracker → Permissions**. |
| "App not installed" error | Uninstall any older version first, then reinstall. |
| Data not showing after import | Make sure you selected the correct `.json` backup file exported from MoniTracker. |
| App crashes | Make sure you're on Android 8.0+ and have granted all requested permissions. |

---

## Need Help?

Open an issue in this repository if something isn't working. Include your Android version and a description of what happens.