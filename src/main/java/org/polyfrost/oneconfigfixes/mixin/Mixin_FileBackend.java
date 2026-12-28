package org.polyfrost.oneconfigfixes.mixin;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.concurrent.ConcurrentHashMap;
import org.polyfrost.oneconfig.api.config.v1.Tree;
import org.polyfrost.oneconfig.api.config.v1.backend.impl.FileBackend;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Seeds {@link FileBackend}'s SHA-256 content cache when the file watcher starts and when files are
 * loaded, so metadata-only filesystem events (such as cloud-sync attribute touches) do not trigger
 * spurious reloads and option callbacks when file contents have not changed.
 */
@Mixin(value = FileBackend.class, remap = false)
public abstract class Mixin_FileBackend {

    @Shadow
    @Final
    public Path folder;

    @Shadow
    @Final
    private ConcurrentHashMap<String, byte[]> knownContent;

    @Inject(method = "addWatcher", at = @At("RETURN"))
    private void oneconfigfixes$seedKnownContentOnWatch(CallbackInfoReturnable<FileBackend> cir) {
        if (this.folder == null || !Files.isDirectory(this.folder)) {
            return;
        }
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(this.folder)) {
            for (Path entry : stream) {
                if (!Files.isRegularFile(entry)) {
                    continue;
                }
                Path fileName = entry.getFileName();
                if (fileName == null) {
                    continue;
                }
                String name = fileName.toString();
                if (name.endsWith(".tmp") || name.contains(".corrupted")) {
                    continue;
                }
                oneconfigfixes$recordDigestIfAbsent(entry, name);
            }
        } catch (IOException ignored) {
            // Best-effort seed; fall back to default watcher behavior if the directory cannot be listed.
        }
    }

    @Inject(
        method = "load0(Ljava/nio/file/Path;Ljava/lang/String;)Lorg/polyfrost/oneconfig/api/config/v1/Tree;",
        at = @At("RETURN")
    )
    private void oneconfigfixes$seedKnownContentOnLoad(Path path, String id, CallbackInfoReturnable<Tree> cir) {
        if (path == null || id == null || !Files.isRegularFile(path)) {
            return;
        }
        oneconfigfixes$recordDigestIfAbsent(path, id);
    }

    @Unique
    private void oneconfigfixes$recordDigestIfAbsent(Path path, String id) {
        if (this.knownContent.containsKey(id)) {
            return;
        }
        try {
            byte[] data = Files.readAllBytes(path);
            this.knownContent.putIfAbsent(id, oneconfigfixes$sha256(data));
        } catch (IOException ignored) {
            // Skip unreadable or transiently locked files.
        }
    }

    @Unique
    private static byte[] oneconfigfixes$sha256(byte[] data) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(data);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
