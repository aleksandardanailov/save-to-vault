# Privacy and data handling

Save to Vault is designed as a local Android capture tool. The current manifest declares no Internet permission. The app does not implement network requests, analytics, advertising, user accounts or an application-operated cloud service.

When a user selects a folder through the Android system picker, the app requests persistent read/write access to that folder. Android may grant access to its descendants; the app currently scans only Markdown files directly inside the selected folder. It reads opening metadata to compare URLs and discover categories, and writes newly created Markdown notes with the selected category, link, description and creation date. Idea notes do not contain a URL. Duplicate review does not modify or delete existing notes.

The original shared URL is stored as supplied (including query parameters and fragments), so users should not share links containing private tokens or authorization data. Other apps or your chosen sync service may access or synchronize the saved files according to their own settings. The Android share menu passes shared text into the app; the app extracts an HTTP(S) link and may use shared text as a title.

The app stores the selected folder URI and remembered custom categories in Android app preferences. Changing the folder releases the previous saved access grant where possible. Clearing app data or uninstalling removes local preferences and persisted grants; files created in the shared folder remain until you delete them separately. Android backup is disabled in this manifest.

This describes the reviewed source of the v1.2 candidate, not an assurance of perfect security or behavior of external storage providers or sync tools.
