package org.polyfrost.oneconfigfixes;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Pure ordering and history rules for the "Recently viewed" mod list sort mode.
 */
public final class RecentlyViewedLogic {

    public static final String SORT_ID = "recently-viewed";
    public static final String FILE_NAME = "mod-recently-viewed";
    public static final int MAX_HISTORY = 512;

    private RecentlyViewedLogic() {
    }

    /**
     * Normalizes persisted lines: trims whitespace, drops blank entries, deduplicates preserving
     * the first (most recent) occurrence, and caps the list at {@link #MAX_HISTORY}.
     */
    public static List<String> sanitizeLoaded(List<String> lines) {
        if (lines == null || lines.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> seen = new LinkedHashSet<>();
        for (String line : lines) {
            if (line == null) {
                continue;
            }
            String trimmed = line.trim();
            if (!trimmed.isEmpty()) {
                seen.add(trimmed);
                if (seen.size() >= MAX_HISTORY) {
                    break;
                }
            }
        }
        return new ArrayList<>(seen);
    }

    /**
     * Moves {@code rawId} to the front (index 0) of {@code history}, removing any prior occurrence
     * and capping length at {@link #MAX_HISTORY}.
     *
     * @return {@code true} if {@code history} was modified and should be persisted; {@code false}
     *     if {@code rawId} is blank or already at index 0.
     */
    public static boolean recordView(List<String> history, String rawId) {
        if (history == null || rawId == null) {
            return false;
        }
        String id = rawId.trim();
        if (id.isEmpty()) {
            return false;
        }
        if (!history.isEmpty() && id.equals(history.get(0))) {
            return false;
        }
        history.remove(id);
        history.add(0, id);
        while (history.size() > MAX_HISTORY) {
            history.remove(history.size() - 1);
        }
        return true;
    }

    /**
     * Returns the recency rank for {@code id} ({@code 0} = most recently viewed), or
     * {@link Integer#MAX_VALUE} if {@code id} is null or has never been viewed.
     */
    public static int recencyRank(List<String> history, String id) {
        if (history == null || id == null || id.isEmpty()) {
            return Integer.MAX_VALUE;
        }
        int index = history.indexOf(id);
        return index >= 0 ? index : Integer.MAX_VALUE;
    }
}
