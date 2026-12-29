package org.polyfrost.oneconfigfixes.mixin;

import org.polyfrost.oneconfig.internal.ui.api.ConfigData;
import org.polyfrost.oneconfig.internal.ui.screens.ModsKt;
import org.polyfrost.oneconfig.internal.ui.shell.ShellNavigation;
import org.polyfrost.oneconfigfixes.RecentlyViewedModStore;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Records mod card opens on the Mods screen, including third-party {@code onOpen} mods that
 * launch external screens instead of navigating to a {@code ModConfigRoute}.
 */
@Mixin(value = ModsKt.class, remap = false)
public abstract class Mixin_ModsScreen {

    @Inject(method = "openModCard", at = @At("HEAD"))
    private static void oneconfigfixes$recordModCardOpen(ConfigData mod, ShellNavigation nav, CallbackInfo ci) {
        if (mod != null) {
            RecentlyViewedModStore.recordView(mod.getId());
        }
    }
}
