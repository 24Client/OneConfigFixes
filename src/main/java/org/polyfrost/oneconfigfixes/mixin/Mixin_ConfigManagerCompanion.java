package org.polyfrost.oneconfigfixes.mixin;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import org.polyfrost.oneconfig.api.config.v1.ConfigManager;
import org.polyfrost.oneconfigfixes.ProfileSelectionLogic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Patches OneConfig's profile management:
 * <ol>
 *   <li>Clears the Windows DOS read-only attribute before deleting a profile directory so
 *       cloud-synced folders (such as OneDrive) delete cleanly without {@code AccessDeniedException}.</li>
 *   <li>Hides the locked root {@code ""} ("Default") profile in favor of regular, renameable and
 *       deletable named profiles inside {@code profiles/}.</li>
 *   <li>Prevents deleting the only remaining named profile, and switches directly to another
 *       named profile (preferring favorites) instead of {@code ""} when deleting the active profile.</li>
 * </ol>
 */
@Mixin(value = ConfigManager.Companion.class, remap = false)
public abstract class Mixin_ConfigManagerCompanion {

    @Shadow
    public abstract String activeProfile();

    @Shadow
    public abstract List<String> favoriteProfiles();

    @Shadow
    public abstract void setFavoriteProfile(String profile, boolean favorite);

    @Shadow
    public abstract void setProfileIcon(String profile, String icon);

    @Shadow
    private void openProfile(String profile, boolean restoreDefaults) {
        throw new AssertionError();
    }

    @Shadow
    private void openProfileOnUiThread(String profile, boolean restoreDefaults) {
        throw new AssertionError();
    }

    @Shadow
    private String normalizeProfileName(String profile, boolean allowRoot) {
        throw new AssertionError();
    }

    @Shadow
    private Path profilePath(String profile) {
        throw new AssertionError();
    }

    @Shadow
    private void deleteDirectory(Path path) throws IOException {
        throw new AssertionError();
    }

    @Shadow
    private void notifyProfileDeleted(String profile) {
        throw new AssertionError();
    }

    @Shadow
    private void notifyProfileChanged(String profile) {
        throw new AssertionError();
    }

    @Shadow
    private Set<String> ownedProfileEntries() {
        throw new AssertionError();
    }

    @Shadow
    private void copyProfileFiles(Path source, Path target, Set<String> ownedEntries) throws IOException {
        throw new AssertionError();
    }

    /**
     * On startup, migrate off the root "" profile onto an existing named profile (or create a
     * real, editable "Default" profile in {@code profiles/} on a brand-new installation).
     */
    @Inject(method = "initProfiles", at = @At("RETURN"))
    private void oneconfigfixes$avoidRootProfileOnStartup(CallbackInfo ci) {
        if (this.favoriteProfiles().contains("")) {
            this.setFavoriteProfile("", false);
        }
        if (!this.activeProfile().isEmpty()) {
            return;
        }
        List<String> named = oneconfigfixes$listNamedProfileDirs();
        if (!named.isEmpty()) {
            String target = ProfileSelectionLogic.pickFallbackProfile(named, this.favoriteProfiles());
            if (target != null) {
                this.openProfile(target, false);
            }
            return;
        }
        // Brand-new installation with no named profiles yet: migrate root config into a real profile.
        String initialName = ProfileSelectionLogic.INITIAL_PROFILE_NAME;
        Path targetDir = this.profilePath(initialName);
        try {
            Files.createDirectories(ConfigManager.PROFILES_DIR);
            if (!Files.exists(targetDir)) {
                Files.createDirectory(targetDir);
            }
            this.copyProfileFiles(Paths.get("config"), targetDir, this.ownedProfileEntries());
            this.openProfile(initialName, false);
        } catch (IOException ignored) {
            // Fall back to OneConfig's default behavior if directory creation fails.
        }
    }

    /**
     * Hide the locked empty-string root profile from the Profiles screen, Favorites, and keybinds
     * whenever at least one named profile exists.
     */
    @Inject(method = "profiles", at = @At("RETURN"), cancellable = true)
    private void oneconfigfixes$hideRootProfileFromList(CallbackInfoReturnable<List<String>> cir) {
        List<String> original = cir.getReturnValue();
        List<String> filtered = ProfileSelectionLogic.hideRootProfile(original);
        if (filtered != original) {
            cir.setReturnValue(filtered);
        }
    }

    /**
     * Prevent deleting the only remaining named profile, and switch directly to another named
     * profile (never the hidden root "") when deleting the currently active profile.
     */
    @Inject(method = "deleteProfile0", at = @At("HEAD"), cancellable = true)
    private void oneconfigfixes$deleteProfileWithoutRootFallback(String profile, CallbackInfo ci) {
        String normalizedProfile = this.normalizeProfileName(profile, false);
        Path targetPath;
        String fallbackProfile = null;
        boolean deletingActive;

        synchronized (ConfigManager.class) {
            targetPath = this.profilePath(normalizedProfile);
            if (!Files.isDirectory(targetPath)) {
                throw new IllegalArgumentException("Profile does not exist: " + normalizedProfile);
            }
            List<String> remaining = ProfileSelectionLogic.remainingNamedProfiles(
                oneconfigfixes$listNamedProfileDirs(),
                normalizedProfile
            );
            if (remaining.isEmpty()) {
                throw new IllegalStateException("Cannot delete your only remaining profile.");
            }
            deletingActive = this.activeProfile().equalsIgnoreCase(normalizedProfile);
            if (deletingActive) {
                fallbackProfile = ProfileSelectionLogic.pickFallbackProfile(remaining, this.favoriteProfiles());
            }
        }

        if (deletingActive && fallbackProfile != null) {
            this.openProfileOnUiThread(fallbackProfile, false);
        }

        IllegalStateException failure = null;
        synchronized (ConfigManager.class) {
            try {
                this.deleteDirectory(targetPath);
                this.setProfileIcon(normalizedProfile, null);
                this.setFavoriteProfile(normalizedProfile, false);
            } catch (IOException e) {
                failure = new IllegalStateException("Failed to delete profile: " + normalizedProfile, e);
            }
        }

        if (failure != null) {
            if (deletingActive && fallbackProfile != null) {
                this.notifyProfileChanged(fallbackProfile);
            }
            throw failure;
        }

        this.notifyProfileDeleted(normalizedProfile);
        if (deletingActive && fallbackProfile != null) {
            this.notifyProfileChanged(fallbackProfile);
        }
        ci.cancel();
    }

    @Inject(method = "deleteDirectory", at = @At("HEAD"))
    private void oneconfigfixes$clearReadOnlyBeforeDelete(Path path, CallbackInfo ci) {
        if (path == null || !Files.exists(path, LinkOption.NOFOLLOW_LINKS)) {
            return;
        }
        try (Stream<Path> stream = Files.walk(path)) {
            stream.forEach(entry -> {
                try {
                    Files.setAttribute(entry, "dos:readonly", Boolean.FALSE, LinkOption.NOFOLLOW_LINKS);
                } catch (UnsupportedOperationException | IOException ignored) {
                    // Non-DOS filesystem or already inaccessible; let OneConfig's delete handle it.
                }
            });
        } catch (IOException ignored) {
            // Let OneConfig's own deleteDirectory report any real I/O failure.
        }
    }

    @Unique
    private static List<String> oneconfigfixes$listNamedProfileDirs() {
        List<String> names = new ArrayList<>();
        if (!Files.isDirectory(ConfigManager.PROFILES_DIR)) {
            return names;
        }
        try (Stream<Path> stream = Files.list(ConfigManager.PROFILES_DIR)) {
            stream.filter(Files::isDirectory)
                .map(p -> p.getFileName().toString())
                .filter(name -> !name.startsWith(".") && name.equals(name.trim()))
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .forEach(names::add);
        } catch (IOException ignored) {
            // Best-effort directory scan.
        }
        return names;
    }
}
