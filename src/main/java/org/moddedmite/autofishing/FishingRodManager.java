package org.moddedmite.autofishing;

import net.minecraft.EntityPlayer;
import net.minecraft.InventoryPlayer;
import net.minecraft.ItemFishingRod;
import net.minecraft.ItemStack;
import net.minecraft.Packet16BlockItemSwitch;

final class FishingRodManager {

    static ItemStack equipRod(EntityPlayer player) {
        ItemStack heldStack = player.getHeldItemStack();
        if (isUsableRod(heldStack)) {
            return heldStack;
        }

        InventoryPlayer inventory = player.inventory;
        for (int slot = 0; slot < inventory.mainInventory.length; slot++) {
            ItemStack rod = inventory.getStackInSlot(slot);
            if (isUsableRod(rod)) {
                if (slot < InventoryPlayer.getHotbarSize()) {
                    inventory.currentItem = slot;
                    player.sendPacket(new Packet16BlockItemSwitch(slot));
                } else {
                    inventory.setInventorySlotContents(slot, heldStack);
                    inventory.setInventorySlotContents(inventory.currentItem, rod);
                }
                inventory.onInventoryChanged();
                player.inventoryContainer.detectAndSendChanges();
                return rod;
            }
        }
        return null;
    }

    private static boolean isUsableRod(ItemStack stack) {
        return stack != null && stack.stackSize > 0 && stack.getItem() instanceof ItemFishingRod
                && (!AutoFishingConfig.PRESERVE_LAST_DURABILITY.getBooleanValue() || stack.getRemainingDurability() > 1);
    }
}
