package org.polyfrost.oneconfigfixes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

class RecentlyViewedLogicTest {

    @Test
    void ignoresNullAndBlankIds() {
        List<String> history = new ArrayList<>();
        assertFalse(RecentlyViewedLogic.recordView(history, null));
        assertFalse(RecentlyViewedLogic.recordView(history, ""));
        assertFalse(RecentlyViewedLogic.recordView(history, "   \t  "));
        assertTrue(history.isEmpty());
    }

    @Test
    void movesViewedAndReviewedIdsToFrontWithoutDuplicates() {
        List<String> history = new ArrayList<>();
        assertTrue(RecentlyViewedLogic.recordView(history, "alpha"));
        assertTrue(RecentlyViewedLogic.recordView(history, "beta"));
        assertTrue(RecentlyViewedLogic.recordView(history, "gamma"));
        assertEquals(Arrays.asList("gamma", "beta", "alpha"), history);

        assertFalse(RecentlyViewedLogic.recordView(history, "gamma"));
        assertFalse(RecentlyViewedLogic.recordView(history, "  gamma "));

        assertTrue(RecentlyViewedLogic.recordView(history, "alpha"));
        assertEquals(Arrays.asList("alpha", "gamma", "beta"), history);
    }

    @Test
    void capsHistoryAtMaxSize() {
        List<String> history = new ArrayList<>();
        for (int i = 0; i < RecentlyViewedLogic.MAX_HISTORY + 10; i++) {
            assertTrue(RecentlyViewedLogic.recordView(history, "mod-" + i));
        }
        assertEquals(RecentlyViewedLogic.MAX_HISTORY, history.size());
        assertEquals("mod-" + (RecentlyViewedLogic.MAX_HISTORY + 9), history.get(0));
        assertEquals("mod-10", history.get(history.size() - 1));
    }

    @Test
    void sanitizeLoadedTrimsSkipsBlanksAndDeduplicatesKeepingFirst() {
        List<String> raw = Arrays.asList("  alpha ", "", null, "   ", "beta", "alpha", "gamma", "beta");
        List<String> cleaned = RecentlyViewedLogic.sanitizeLoaded(raw);
        assertEquals(Arrays.asList("alpha", "beta", "gamma"), cleaned);
        assertTrue(RecentlyViewedLogic.sanitizeLoaded(Collections.emptyList()).isEmpty());
        assertTrue(RecentlyViewedLogic.sanitizeLoaded(null).isEmpty());
    }

    @Test
    void recencyRankOrdersViewedAheadOfUnviewed() {
        List<String> history = Arrays.asList("first", "second", "third");
        assertEquals(0, RecentlyViewedLogic.recencyRank(history, "first"));
        assertEquals(1, RecentlyViewedLogic.recencyRank(history, "second"));
        assertEquals(2, RecentlyViewedLogic.recencyRank(history, "third"));
        assertEquals(Integer.MAX_VALUE, RecentlyViewedLogic.recencyRank(history, "unseen"));
        assertEquals(Integer.MAX_VALUE, RecentlyViewedLogic.recencyRank(history, null));
        assertEquals(Integer.MAX_VALUE, RecentlyViewedLogic.recencyRank(history, ""));
    }
}
