package org.polyfrost.oneconfigfixes.mixin;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import org.polyfrost.oneconfig.internal.ui.api.ConfigData;
import org.polyfrost.oneconfig.internal.ui.api.ModCardGroupingKt;
import org.polyfrost.oneconfig.internal.ui.api.ModFavorites;
import org.polyfrost.oneconfig.internal.ui.api.ModSortStore;
import org.polyfrost.oneconfig.internal.ui.components.TextKt;
import org.polyfrost.oneconfig.internal.ui.hud.HudModCardDataKt;
import org.polyfrost.oneconfigfixes.RecentlyViewedLogic;
import org.polyfrost.oneconfigfixes.RecentlyViewedModStore;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Supplies a comparator for the "Recently viewed" mod list sort mode while preserving
 * mod card type groups and pinned favorites.
 */
@Mixin(value = ModCardGroupingKt.class, remap = false)
public abstract class Mixin_ModCardGrouping {

    @Inject(method = "modCardOrder", at = @At("HEAD"), cancellable = true)
    private static void oneconfigfixes$recentlyViewedOrder(CallbackInfoReturnable<Comparator<ConfigData>> cir) {
        if (!RecentlyViewedLogic.SORT_ID.equals(ModSortStore.INSTANCE.getSelectedId())) {
            return;
        }
        Map<String, Integer> groupRanks = new HashMap<>();
        Comparator<ConfigData> comparator = (a, b) -> {
            String idA = a.getId();
            String idB = b.getId();

            int groupA = groupRanks.computeIfAbsent(idA, ModCardGroupingKt::modCardGroupRank);
            int groupB = groupRanks.computeIfAbsent(idB, ModCardGroupingKt::modCardGroupRank);
            int cmp = Integer.compare(groupA, groupB);
            if (cmp != 0) {
                return cmp;
            }

            boolean favA = ModFavorites.INSTANCE.isFavorite(idA);
            boolean favB = ModFavorites.INSTANCE.isFavorite(idB);
            cmp = Boolean.compare(favB, favA);
            if (cmp != 0) {
                return cmp;
            }

            cmp = Integer.compare(
                RecentlyViewedModStore.recencyRank(idA),
                RecentlyViewedModStore.recencyRank(idB)
            );
            if (cmp != 0) {
                return cmp;
            }

            int hudA = HudModCardDataKt.isHudModCard(idA) ? 1 : 0;
            int hudB = HudModCardDataKt.isHudModCard(idB) ? 1 : 0;
            cmp = Integer.compare(hudA, hudB);
            if (cmp != 0) {
                return cmp;
            }

            return String.CASE_INSENSITIVE_ORDER.compare(
                TextKt.asRenderText(a.getTitle()),
                TextKt.asRenderText(b.getTitle())
            );
        };
        cir.setReturnValue(comparator);
    }
}
