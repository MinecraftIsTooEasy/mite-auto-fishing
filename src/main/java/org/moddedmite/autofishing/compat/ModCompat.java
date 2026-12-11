package org.moddedmite.autofishing.compat;

import net.minecraft.EntityPlayer;
import net.xiaoyu233.fml.FishModLoader;
import org.moddedmite.autofishing.compat.carpet.CarpetIntegration;

public final class ModCompat {

    public static final boolean HAS_CARPET = FishModLoader.hasMod("carpet");

    public static boolean isCarpetFakePlayer(EntityPlayer player) {
        return HAS_CARPET && CarpetIntegration.isFakePlayer(player);
    }

    public static boolean tryEat(EntityPlayer player) {
        return HAS_CARPET && CarpetIntegration.tryEat(player);
    }

    public static boolean isInventoryOpen(EntityPlayer player) {
        return HAS_CARPET && CarpetIntegration.isInventoryOpen(player);
    }

    public static boolean isPerformingActions(EntityPlayer player) {
        return HAS_CARPET && CarpetIntegration.isPerformingActions(player);
    }
}
