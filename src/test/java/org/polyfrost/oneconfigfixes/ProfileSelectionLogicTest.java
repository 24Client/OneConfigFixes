package org.polyfrost.oneconfigfixes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

class ProfileSelectionLogicTest {

    @Test
    void hideRootProfileRemovesEmptyEntryWhenNamedProfilesExist() {
        List<String> result = ProfileSelectionLogic.hideRootProfile(Arrays.asList("", "Backup", "Main"));
        assertEquals(Arrays.asList("Backup", "Main"), result);
    }

    @Test
    void hideRootProfileKeepsOriginalWhenOnlyRootExists() {
        List<String> onlyRoot = Collections.singletonList("");
        assertEquals(onlyRoot, ProfileSelectionLogic.hideRootProfile(onlyRoot));
    }

    @Test
    void remainingNamedProfilesExcludesDeletedCaseInsensitively() {
        List<String> remaining = ProfileSelectionLogic.remainingNamedProfiles(
            Arrays.asList("Main", "Backup", "PvP"),
            "main"
        );
        assertEquals(Arrays.asList("Backup", "PvP"), remaining);
    }

    @Test
    void remainingNamedProfilesEmptyWhenDeletingLastProfile() {
        List<String> remaining = ProfileSelectionLogic.remainingNamedProfiles(
            Collections.singletonList("Main"),
            "Main"
        );
        assertTrue(remaining.isEmpty());
    }

    @Test
    void pickFallbackProfilePrefersFavoritedProfile() {
        String picked = ProfileSelectionLogic.pickFallbackProfile(
            Arrays.asList("Alpha", "Beta", "Gamma"),
            Collections.singletonList("beta")
        );
        assertEquals("Beta", picked);
    }

    @Test
    void pickFallbackProfileFallsBackToFirstAlphabetically() {
        String picked = ProfileSelectionLogic.pickFallbackProfile(
            Arrays.asList("Alpha", "Beta"),
            Collections.emptyList()
        );
        assertEquals("Alpha", picked);
        assertNull(ProfileSelectionLogic.pickFallbackProfile(Collections.emptyList(), Collections.emptyList()));
    }
}
