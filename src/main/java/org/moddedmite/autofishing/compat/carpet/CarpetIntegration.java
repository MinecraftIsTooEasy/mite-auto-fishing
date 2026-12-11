package org.moddedmite.autofishing.compat.carpet;

import carpet.inventory.FakePlayerInventory;
import carpet.util.FakePlayerController;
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

    public static boolean tryEat(EntityPlayer player) {
        return player instanceof ServerPlayer serverPlayer && FakePlayerController.tryEat(serverPlayer);
    }

    public static boolean isInventoryOpen(EntityPlayer player) {
        return FakePlayerInventory.isOpen(player);
    }

    public static boolean isPerformingActions(EntityPlayer player) {
        return player instanceof ServerPlayer serverPlayer && FakePlayerController.isPerformingActions(serverPlayer);
    }
}
