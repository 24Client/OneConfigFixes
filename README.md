# OneConfigFixes

Lightweight Ornithe 1.8.9 fix mod for OneConfig v1:

1. **Spurious config watcher reloads:** Seeds `FileBackend`'s SHA-256 content cache when the directory watcher starts and when config files are loaded, preventing metadata-only file events (such as OneDrive sync touches) from triggering false external-modification reloads and firing option callbacks.
2. **Profile deletion on read-only directories:** Clears the Windows DOS `readonly` attribute on files and folders inside a profile directory before OneConfig removes it via Java NIO.
3. **No locked root "Default" profile:** Hides the un-renameable, un-deletable root `""` ("Default") profile from the Profiles screen, migrates away from it on startup (creating a normal editable profile on fresh installs), blocks deleting the last remaining profile, and switches directly to another named profile (preferring favorites) when deleting the active profile.
