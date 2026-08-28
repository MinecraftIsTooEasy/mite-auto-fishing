package org.moddedmite.autofishing.compat.carpet;

import com.inf1nlty.carpet.util.FakePlayerController;
import net.minecraft.EntityPlayer;
import net.minecraft.ServerPlayer;

/**
 * Isolates the optional Carpet type reference from the fishing state machine.
 */
public final class CarpetIntegration {

    public static boolean isFakePlayer(EntityPlayer player) {
        if (!(player instanceof ServerPlayer)) {
            return false;
        }

        return FakePlayerController.isKnownFakeName(player.getCommandSenderName());
    }
}
