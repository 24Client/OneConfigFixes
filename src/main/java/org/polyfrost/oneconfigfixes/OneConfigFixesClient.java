package org.polyfrost.oneconfigfixes;

import kotlin.Unit;
import net.fabricmc.api.ClientModInitializer;
import org.polyfrost.oneconfig.api.ui.v1.ModSortMode;
import org.polyfrost.oneconfig.api.ui.v1.ModSortModes;

/**
 * Registers OneConfigFixes UI extensions once the client initializes.
 */
public final class OneConfigFixesClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ModSortModes.register(new ModSortMode(
            RecentlyViewedLogic.SORT_ID,
            "eye",
            "Recently viewed",
            (String) null,
            (String) null,
            () -> Unit.INSTANCE
        ));
    }
}
