package org.moddedmite.autofishing;

import net.minecraft.EntityPlayer;
import net.minecraft.InventoryPlayer;
import net.minecraft.Item;
import net.minecraft.ItemStack;

/**
 * Reproduces MITE's bait-slot exploit by moving bait out of the hotbar before
 * the automated reel-in, while leaving the vanilla fishing code unchanged.
 */
final class FishingBaitManager {

    private static final int NO_SLOT = -1;
    private static final int MAX_BAIT_SWAPS = InventoryPlayer.getHotbarSize();
    private static final Item BAIT_ITEM = Item.wormRaw;

    private final EntityPlayer player;
    private final int[] hotbarSlots = new int[MAX_BAIT_SWAPS];
    private final int[] storageSlots = new int[MAX_BAIT_SWAPS];
    private int swapCount;
    private boolean movedIntoHotbar;
    private boolean baitHidden;
    private ItemStack displacedStack;

    FishingBaitManager(EntityPlayer player) {
        this.player = player;
        clearReservation();
    }

    void prepareForCast() {
        if (this.isPrepared()) {
            return;
        }

        this.reset();
        if (this.swapCount > 0 || this.baitHidden) {
            return;
        }

        InventoryPlayer inventory = this.player.inventory;
        int[] hotbarBaits = new int[MAX_BAIT_SWAPS];
        int hotbarBaitCount = collectHotbarBaitSlots(inventory, hotbarBaits);
        if (hotbarBaitCount > 0) {
            int[] availableStorage = new int[MAX_BAIT_SWAPS];
            int storageCount = collectStorageSlots(inventory, availableStorage);
            if (storageCount < hotbarBaitCount) {
                return;
            }

            for (int index = 0; index < hotbarBaitCount; index++) {
                this.hotbarSlots[index] = hotbarBaits[index];
                this.storageSlots[index] = availableStorage[index];
            }
            this.swapCount = hotbarBaitCount;
            return;
        }

        int baitSlot = findBaitSlot(inventory, InventoryPlayer.getHotbarSize());
        if (baitSlot < 0) {
            return;
        }

        int targetSlot = findHotbarTarget(inventory);
        if (targetSlot < 0) {
            return;
        }

        this.hotbarSlots[0] = targetSlot;
        this.storageSlots[0] = baitSlot;
        this.swapCount = 1;
        this.movedIntoHotbar = true;
        this.displacedStack = inventory.getStackInSlot(targetSlot);
        swapSlots(inventory, baitSlot, targetSlot);
    }

    void moveBaitOutOfHotbar() {
        if (!this.isPrepared() || this.baitHidden || !this.canHideBait()) {
            return;
        }

        InventoryPlayer inventory = this.player.inventory;
        for (int index = 0; index < this.swapCount; index++) {
            swapSlots(inventory, this.hotbarSlots[index], this.storageSlots[index]);
        }
        this.baitHidden = true;
    }

    void restoreAfterReel() {
        if (!this.baitHidden || !this.canRestoreBait()) {
            return;
        }

        InventoryPlayer inventory = this.player.inventory;
        for (int index = 0; index < this.swapCount; index++) {
            swapSlots(inventory, this.hotbarSlots[index], this.storageSlots[index]);
        }
        this.baitHidden = false;
    }

    void reset() {
        this.restoreAfterReel();
        if (this.baitHidden) {
            return;
        }

        if (this.movedIntoHotbar
                && this.swapCount == 1
                && isBait(this.player.inventory.getStackInSlot(this.hotbarSlots[0]))
                && this.player.inventory.getStackInSlot(this.storageSlots[0]) == this.displacedStack) {
            swapSlots(this.player.inventory, this.storageSlots[0], this.hotbarSlots[0]);
        }

        clearReservation();
    }

    private boolean isPrepared() {
        if (this.swapCount == 0 || this.baitHidden) {
            return false;
        }

        for (int index = 0; index < this.swapCount; index++) {
            if (!isBait(this.player.inventory.getStackInSlot(this.hotbarSlots[index]))) {
                return false;
            }
        }
        return true;
    }

    private boolean canHideBait() {
        InventoryPlayer inventory = this.player.inventory;
        for (int index = 0; index < this.swapCount; index++) {
            if (!isBait(inventory.getStackInSlot(this.hotbarSlots[index]))
                    || isBait(inventory.getStackInSlot(this.storageSlots[index]))) {
                return false;
            }
        }
        return true;
    }

    private boolean canRestoreBait() {
        InventoryPlayer inventory = this.player.inventory;
        for (int index = 0; index < this.swapCount; index++) {
            if (isBait(inventory.getStackInSlot(this.hotbarSlots[index]))
                    || !isBait(inventory.getStackInSlot(this.storageSlots[index]))) {
                return false;
            }
        }
        return true;
    }

    private void clearReservation() {
        this.swapCount = 0;
        this.movedIntoHotbar = false;
        this.baitHidden = false;
        this.displacedStack = null;
        for (int index = 0; index < MAX_BAIT_SWAPS; index++) {
            this.hotbarSlots[index] = NO_SLOT;
            this.storageSlots[index] = NO_SLOT;
        }
    }

    private static int collectHotbarBaitSlots(InventoryPlayer inventory, int[] slots) {
        int count = 0;
        for (int slot = 0; slot < InventoryPlayer.getHotbarSize(); slot++) {
            if (isBait(inventory.getStackInSlot(slot))) {
                slots[count++] = slot;
            }
        }
        return count;
    }

    private static int collectStorageSlots(InventoryPlayer inventory, int[] slots) {
        int count = 0;
        for (int slot = InventoryPlayer.getHotbarSize();
             slot < inventory.mainInventory.length && count < MAX_BAIT_SWAPS;
             slot++) {
            if (!isBait(inventory.getStackInSlot(slot))) {
                slots[count++] = slot;
            }
        }
        return count;
    }

    private static int findBaitSlot(InventoryPlayer inventory, int startSlot) {
        for (int slot = startSlot; slot < inventory.mainInventory.length; slot++) {
            if (isBait(inventory.getStackInSlot(slot))) {
                return slot;
            }
        }
        return NO_SLOT;
    }

    private int findHotbarTarget(InventoryPlayer inventory) {
        int selectedSlot = inventory.currentItem;
        for (int slot = 0; slot < InventoryPlayer.getHotbarSize(); slot++) {
            if (slot != selectedSlot && inventory.getStackInSlot(slot) == null) {
                return slot;
            }
        }
        for (int slot = 0; slot < InventoryPlayer.getHotbarSize(); slot++) {
            if (slot != selectedSlot) {
                return slot;
            }
        }
        return NO_SLOT;
    }

    private static boolean isBait(ItemStack stack) {
        return stack != null && stack.stackSize > 0 && stack.getItem() == BAIT_ITEM;
    }

    private static void swapSlots(InventoryPlayer inventory, int firstSlot, int secondSlot) {
        ItemStack firstStack = inventory.getStackInSlot(firstSlot);
        ItemStack secondStack = inventory.getStackInSlot(secondSlot);
        inventory.setInventorySlotContents(firstSlot, secondStack);
        inventory.setInventorySlotContents(secondSlot, firstStack);
    }
}
