# Save to Vault for Android

Save web links and quick ideas directly into a Markdown folder, including an Obsidian vault, via the Android share menu. This independent project is not affiliated with or endorsed by Obsidian.

**Status:** v1.2 — initial public release.
Tested on a physical Android device.
Compatibility with all supported Android versions
has not yet been verified.

## Download

[Download Save to Vault v1.2](https://github.com/aleksandardanailov/save-to-vault/releases/tag/v1.2)

- Android 8.0 or newer (declared minimum)
- Free and open source
- No ads, registration or Internet permission

## Features
- Quick Save sends a shared HTTP(S) link to the Inbox category.
- Save with Details lets you specify a title, category and description.
- Capture ideas without a URL, define categories, and rediscover categories from existing notes.
- Review possible duplicate links without editing or deleting existing notes.
- Choose your own destination folder inside a Markdown vault.
- Return to the Android home screen after a successful save or duplicate skip.

## Getting started
1. Create a dedicated capture folder inside your vault (e.g. Links). Make a backup; use a test vault first.
2. Open Save to Vault and choose that folder using the Android system picker. The app needs read and write access to the selected folder; choose the smallest appropriate folder rather than an entire vault.
3. Share a web link as text from your browser or another Android app, then choose Save to Vault.
4. Save quickly to Inbox or add details. Check the resulting Markdown note in your vault.
5. The app does not synchronize files itself. If you use a sync solution, configure it separately.

The app reads opening YAML-style metadata in readable Markdown files directly inside the chosen folder to discover categories and duplicates. It does not recursively scan subfolders. The duplicate comparison ignores common tracking parameters and normalizes some social links. The **original URL** is written into the note, including query parameters and fragments. Avoid saving private authentication or authorization links. Short links and redirects can be missed; YouTube timestamps may be treated as duplicates.

## Compatibility
Android 8.0 (API 26) or later is the declared minimum; target API 35. Actual compatibility across devices must be tested. The app creates Markdown notes with bookmark/idea metadata; Obsidian templates, Bases, sync and custom folder organization are set up separately. It requests the home screen after a successful save, not a configurable launcher.

## Screenshots

| Quick Save | Duplicate Detection | New Idea |
| :---: | :---: | :---: |
| ![Quick Save](screenshots/Saving_Link.jpg) | ![Duplicate Detection](screenshots/Already_Saved.jpg) | ![New Idea](screenshots/New_Idea.jpg) |

| Home Screen | Custom Categories | Obsidian Integration |
| :---: | :---: | :---: |
| ![Home Screen](screenshots/Homepage.jpg) | ![Custom Categories](screenshots/New_Category.jpg) | ![Obsidian Integration](screenshots/Obsidian_Markdown.jpg) |

## Privacy
See [PRIVACY.md](PRIVACY.md). No Internet permission, analytics SDK or third-party runtime libraries are declared/included in this source. Settings and remembered categories are stored on-device.

## Build from source
Existing Linux build workflow: Java 21, zip, Android platform 35, Android SDK build tools 35.0.0, Eclipse ECJ 3.39.0. Use a clean project directory. Install the Android SDK and obtain ECJ from its official distribution. Set these environment variables to absolute paths:
- TOOLS: Android build tools directory
- ANDROID_JAR: Android platform android.jar
- ECJ: ecj.jar
- KEYSTORE: signing keystore outside this repository

Supply STORE_PASS securely as an environment variable (never commit passwords or private signing keys). Run bash build.sh. Output: out/Save-to-Vault.apk. A build signed with a different certificate cannot update an existing installation with the same package ID; do not uninstall without backing up notes and understanding that the app's settings and persisted folder permission will be lost.

### JVM-only tests
    javac -encoding UTF-8 -d checks Note.java Catalog.java Test.java Check.java
    java -cp checks io.github.aleksandardanailov.savetovault.Test
    java -cp checks io.github.aleksandardanailov.savetovault.Check

These test note formatting and duplicate comparisons, not Android folder access, UI, installation or upgrade.

## Feedback
Once the repository is public, GitHub Issues can be used to report issues. Include Android/app version and reproduction steps; never include private vault content, credentials, real customer data or authorization links.

## Development
Concept, workflow design and testing by Aleksandar Danailov, with AI-assisted implementation and documentation using ChatGPT.

## License
This project is licensed under the [MIT License](LICENSE).
