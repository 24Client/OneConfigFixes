package org.polyfrost.oneconfigfixes;

import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.SnapshotIntStateKt;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.polyfrost.oneconfig.api.config.v1.ConfigManager;
import org.polyfrost.oneconfig.api.config.v1.internal.AtomicFiles;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Persistent, Compose-observable history of recently opened mod config screens.
 */
public final class RecentlyViewedModStore {

    private static final Logger LOGGER = LoggerFactory.getLogger("OneConfigFixes/RecentlyViewed");
    private static final List<String> HISTORY = new ArrayList<>();
    private static final MutableIntState REVISION = SnapshotIntStateKt.mutableIntStateOf(0);
    private static boolean loaded;

    private RecentlyViewedModStore() {
    }

    public static int revision() {
        return REVISION.getIntValue();
    }

    public static synchronized int recencyRank(String id) {
        ensureLoaded();
        return RecentlyViewedLogic.recencyRank(HISTORY, id);
    }

    public static synchronized void recordView(String id) {
        ensureLoaded();
        if (!RecentlyViewedLogic.recordView(HISTORY, id)) {
            return;
        }
        REVISION.setIntValue(REVISION.getIntValue() + 1);
        persist();
    }

    private static Path file() {
        return ConfigManager.Companion.internal().getFolder().resolve(RecentlyViewedLogic.FILE_NAME);
    }

    private static void ensureLoaded() {
        if (loaded) {
            return;
        }
        loaded = true;
        try {
            Path path = file();
            if (Files.exists(path)) {
                List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
                HISTORY.clear();
                HISTORY.addAll(RecentlyViewedLogic.sanitizeLoaded(lines));
            }
        } catch (IOException e) {
            LOGGER.error("Failed to load recently viewed mod history", e);
        }
    }

    private static void persist() {
        try {
            Path path = file();
            Files.createDirectories(path.getParent());
            AtomicFiles.write(path, String.join("\n", HISTORY).getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            LOGGER.error("Failed to persist recently viewed mod history", e);
        }
    }
}
