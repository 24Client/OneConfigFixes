package org.polyfrost.oneconfigfixes.mixin;

import org.polyfrost.oneconfig.internal.ui.navigation.graph.ModConfigRoute;
import org.polyfrost.oneconfig.internal.ui.shell.ShellNavigation;
import org.polyfrost.oneconfigfixes.RecentlyViewedModStore;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Records any navigation to a {@link ModConfigRoute} (from Mods, Search, Command Palette,
 * HUD editor, or deep links).
 */
@Mixin(value = ShellNavigation.class, remap = false)
public abstract class Mixin_ShellNavigation {

    @Inject(method = "navigate", at = @At("HEAD"))
    private void oneconfigfixes$recordModRouteView(Object route, boolean clearBackStack, boolean replace, CallbackInfo ci) {
        if (route instanceof ModConfigRoute) {
            RecentlyViewedModStore.recordView(((ModConfigRoute) route).getId());
        }
    }
}
