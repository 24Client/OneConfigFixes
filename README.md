# OneConfigFixes

Lightweight Ornithe 1.8.9 fix mod targeting two OneConfig file-system bugs commonly triggered by cloud-synced directories (such as OneDrive) on Windows:

1. **Spurious config watcher reloads:** Seeds `FileBackend`'s SHA-256 content cache when the directory watcher starts and when config files are loaded, preventing metadata-only file events from triggering false external-modification reloads (which otherwise re-fire option callbacks across all mods, causing unexpected sound previews and resetting per-HUD styles).
2. **Profile deletion failures on read-only directories:** Clears the Windows DOS `readonly` attribute on files and folders inside a profile directory before OneConfig's `ConfigManager.deleteDirectory` removes it via Java NIO.
