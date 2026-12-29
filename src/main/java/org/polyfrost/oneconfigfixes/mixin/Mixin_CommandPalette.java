package org.polyfrost.oneconfigfixes.mixin;

import org.polyfrost.oneconfig.internal.ui.api.ConfigData;
import org.polyfrost.oneconfig.internal.ui.shell.CommandPaletteKt;
import org.polyfrost.oneconfig.internal.ui.shell.ShellNavigation;
import org.polyfrost.oneconfigfixes.RecentlyViewedModStore;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Records mod opens from the Command Palette, including third-party {@code onOpen} mods.
 */
@Mixin(value = CommandPaletteKt.class, remap = false)
public abstract class Mixin_CommandPalette {

    @Inject(method = "openMod", at = @At("HEAD"))
    private static void oneconfigfixes$recordCommandPaletteOpen(ConfigData mod, ShellNavigation nav, CallbackInfo ci) {
        if (mod != null) {
            RecentlyViewedModStore.recordView(mod.getId());
        }
    }
}
