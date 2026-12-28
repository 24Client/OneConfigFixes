# OneConfigFixes

Standalone Ornithe 1.8.9 client mod that patches two OneConfig v1 file-system issues without forking OneConfig:

1. **`Mixin_FileBackend`** (`org.polyfrost.oneconfig.api.config.v1.backend.impl.FileBackend`, `remap = false`):
   - Seeds `knownContent` with SHA-256 digests of existing regular files at `addWatcher()` return (while still holding the monitor on `this`, before `isExternalChange` can run) and on `load0(Path, String)` return.
   - Stops metadata/attribute-only `WatchService` events (e.g. cloud-sync clients touching folder/file attributes) from triggering false reloads and firing option `addCallback` listeners when file contents have not changed.
2. **`Mixin_ConfigManagerCompanion`** (`org.polyfrost.oneconfig.api.config.v1.ConfigManager$Companion`, `remap = false`):
   - Clears the DOS `readonly` attribute (`dos:readonly = false`, `NOFOLLOW_LINKS`) recursively before `deleteDirectory(Path)` runs `Files.deleteIfExists(...)`, fixing `AccessDeniedException` when deleting OneConfig profiles stored in cloud-synced directories on Windows.
