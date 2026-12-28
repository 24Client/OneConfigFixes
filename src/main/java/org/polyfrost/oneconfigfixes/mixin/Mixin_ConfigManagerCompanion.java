package org.polyfrost.oneconfigfixes.mixin;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.stream.Stream;
import org.polyfrost.oneconfig.api.config.v1.ConfigManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Clears the Windows DOS read-only attribute before OneConfig deletes a profile directory.
 * Cloud-sync providers such as OneDrive frequently stamp FILE_ATTRIBUTE_READONLY on synced
 * directories, which causes Java NIO's {@link Files#deleteIfExists(Path)} to throw
 * {@link java.nio.file.AccessDeniedException} on Windows.
 */
@Mixin(value = ConfigManager.Companion.class, remap = false)
public abstract class Mixin_ConfigManagerCompanion {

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
}
