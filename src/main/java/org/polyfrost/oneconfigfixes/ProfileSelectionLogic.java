package org.polyfrost.oneconfigfixes;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Pure helper methods for filtering out the hidden root ("Default", empty-string) profile
 * and selecting safe fallback named profiles on startup or active-profile deletion.
 */
public final class ProfileSelectionLogic {

    public static final String INITIAL_PROFILE_NAME = "Default";

    private ProfileSelectionLogic() {
    }

    /**
     * Removes the empty-string root profile when at least one named profile exists.
     */
    public static List<String> hideRootProfile(List<String> profiles) {
        if (profiles == null || profiles.isEmpty()) {
            return Collections.emptyList();
        }
        List<String> named = new ArrayList<>(profiles.size());
        for (String id : profiles) {
            if (id != null && !id.isEmpty()) {
                named.add(id);
            }
        }
        if (named.isEmpty()) {
            return profiles;
        }
        return Collections.unmodifiableList(named);
    }

    /**
     * Filters out the profile being deleted (case-insensitively to match Windows folders)
     * and returns all other valid named profiles in sorted order.
     */
    public static List<String> remainingNamedProfiles(Collection<String> allNamedProfiles, String deletingProfile) {
        if (allNamedProfiles == null || allNamedProfiles.isEmpty()) {
            return Collections.emptyList();
        }
        List<String> remaining = new ArrayList<>();
        for (String name : allNamedProfiles) {
            if (name == null || name.isEmpty()) {
                continue;
            }
            if (deletingProfile != null && name.equalsIgnoreCase(deletingProfile)) {
                continue;
            }
            remaining.add(name);
        }
        remaining.sort(String.CASE_INSENSITIVE_ORDER);
        return remaining;
    }

    /**
     * Picks the best fallback named profile from {@code candidates}, preferring the first
     * favorited profile if present, otherwise the first candidate alphabetically.
     */
    public static String pickFallbackProfile(List<String> candidates, Collection<String> favorites) {
        if (candidates == null || candidates.isEmpty()) {
            return null;
        }
        if (favorites != null && !favorites.isEmpty()) {
            Set<String> favLower = new HashSet<>();
            for (String fav : favorites) {
                if (fav != null && !fav.isEmpty()) {
                    favLower.add(fav.toLowerCase(Locale.ROOT));
                }
            }
            for (String candidate : candidates) {
                if (favLower.contains(candidate.toLowerCase(Locale.ROOT))) {
                    return candidate;
                }
            }
        }
        return candidates.get(0);
    }
}
