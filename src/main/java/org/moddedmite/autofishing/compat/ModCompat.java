package org.moddedmite.autofishing.compat;

import net.minecraft.EntityPlayer;
import net.xiaoyu233.fml.FishModLoader;
import org.moddedmite.autofishing.compat.carpet.CarpetIntegration;

public final class ModCompat {

    public static final boolean HAS_CARPET = FishModLoader.hasMod("carpet");

    public static boolean isCarpetFakePlayer(EntityPlayer player) {
        return HAS_CARPET && CarpetIntegration.isFakePlayer(player);
    }
}
