# StorePOS Android v1.9.0-rc1 — Cashier Experience Update

Build 42 • Android 8.0+ • Package com.storepos.app

This release candidate carries the dashboard and cashier modernization onto the published v1.8.9 source, preserving its trusted offline catalog, inventory queues, cash-sale receipt recovery, receipt freebie claims, and signature-continuity release checks.

## New
- Responsive product grid with HTTPS thumbnails and fallback icons; category filtering and cached category names.
- Full-catalog barcode lookup, compact mobile cart and tablet side-by-side cart.
- Quantity controls including weighed items, price override, remove-item actions and prominent checkout.
- Amount-due panel, cash shortcuts, validation messages, and in-flight submission lock.
- Improved dashboard refresh/error states, card styles, dark theme contrast and mobile navigation.

## Test before production
- Install over v1.8.9; do not uninstall or clear app data, particularly with unsynced sales.
- Verify HID and camera scanning, category filters, offline sales, manual/automatic sync, manager review, inventory conflicts, cash and split tender, QR payment, receipts and freebie claim slips.
- The UI submission lock is not a guarantee of server-side exactly-once execution.
- GitHub workflow runs unit tests, lint, builds the APK, verifies signature and checks compatibility with the installed signing certificate before publication.
- This is a prerelease; no production database or main-branch changes. Device acceptance testing has not been completed.
