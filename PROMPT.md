# OneConfigFixes

Standalone Ornithe 1.8.9 client mod that patches OneConfig v1 profile and file-watcher behavior without forking OneConfig:

1. **`Mixin_FileBackend`** (`org.polyfrost.oneconfig.api.config.v1.backend.impl.FileBackend`, `remap = false`):
   - Seeds `knownContent` with SHA-256 digests of existing regular files at `addWatcher()` return (while still holding the monitor on `this`, before `isExternalChange` can run) and on `load0(Path, String)` return.
   - Stops metadata/attribute-only `WatchService` events (e.g. cloud-sync clients touching folder/file attributes) from triggering false reloads and firing option `addCallback` listeners when file contents have not changed.
2. **`Mixin_ConfigManagerCompanion`** (`org.polyfrost.oneconfig.api.config.v1.ConfigManager$Companion`, `remap = false`):
   - Clears the DOS `readonly` attribute (`dos:readonly = false`, `NOFOLLOW_LINKS`) recursively before `deleteDirectory(Path)` runs `Files.deleteIfExists(...)`, fixing `AccessDeniedException` when deleting OneConfig profiles stored in cloud-synced directories on Windows.
   - Hides the locked empty-string root `""` ("Default") profile from `ConfigManager.profiles()` whenever named profiles exist.
   - On startup (`initProfiles()`), clears any stale `""` favorite and migrates off `""` onto an existing named profile (preferring favorites), or copies root config into a real, editable `profiles/Default` profile on a brand-new installation with zero named profiles.
   - Replaces `deleteProfile0(String)` so deleting the only remaining named profile is blocked (`Cannot delete your only remaining profile.`), and deleting the active profile switches cleanly to another named profile (preferring favorites, otherwise first alphabetically) instead of falling back to `""`.
3. **Unit Tests (`ProfileSelectionLogicTest`):** Covers root-profile filtering, case-insensitive deletion exclusion, last-profile detection, and favorite-first fallback selection.
4. **Recently Viewed Mod Sort Order (`OneConfigFixesClient`, `RecentlyViewedLogic`, `RecentlyViewedModStore`, `Mixin_ModCardGrouping`, `Mixin_ModOrder`, `Mixin_ShellNavigation`, `Mixin_ModsScreen`, `Mixin_CommandPalette`):**
   - Registers a `Recently viewed` (`recently-viewed`) mod list sort mode via OneConfig's public `ModSortModes.register(ModSortMode)` API (persisted automatically by `ModSortStore`).
   - Persists viewed mod IDs (most recent first, deduplicated, capped at 512) in `mod-recently-viewed` inside OneConfig's internal folder using `AtomicFiles.write(...)`.
   - Records opens from `ShellNavigation.navigate(ModConfigRoute)`, `ModsKt.openModCard`, and `CommandPaletteKt.openMod` (including third-party `onOpen` mods).
   - Orders mod cards by group rank, pinned favorite status, recency rank, HUD card flag, and case-insensitive title, and folds a Compose-observable revision into `ModOrder.getRevision()` so the grid updates immediately.
   - Covered by JUnit 5 tests in `RecentlyViewedLogicTest`.
