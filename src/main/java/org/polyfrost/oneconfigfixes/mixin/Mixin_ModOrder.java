package org.polyfrost.oneconfigfixes.mixin;

import org.polyfrost.oneconfig.internal.ui.api.ModOrder;
import org.polyfrost.oneconfig.internal.ui.api.ModSortStore;
import org.polyfrost.oneconfigfixes.RecentlyViewedLogic;
import org.polyfrost.oneconfigfixes.RecentlyViewedModStore;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Fold recency revisions into {@link ModOrder#getRevision()} so the Mods grid recomposes
 * immediately when a mod is viewed while sorted by "Recently viewed".
 */
@Mixin(value = ModOrder.class, remap = false)
public abstract class Mixin_ModOrder {

    @Inject(method = "getRevision", at = @At("RETURN"), cancellable = true)
    private void oneconfigfixes$includeRecencyRevision(CallbackInfoReturnable<Integer> cir) {
        int recencyRev = RecentlyViewedModStore.revision();
        if (RecentlyViewedLogic.SORT_ID.equals(ModSortStore.INSTANCE.getSelectedId())) {
            cir.setReturnValue(cir.getReturnValueI() + recencyRev * 31);
        }
    }
}
