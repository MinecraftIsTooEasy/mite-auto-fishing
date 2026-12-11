package org.moddedmite.autofishing;

import net.minecraft.EntityPlayer;
import net.minecraft.Curse;
import net.minecraft.ItemFishingRod;
import net.minecraft.ItemStack;
import org.moddedmite.autofishing.compat.ModCompat;

public final class AutoFishingController {

    private static final float ACTION_PARTIAL_TICK = 1.0F;

    private final EntityPlayer player;
    private final FishingBaitManager baitManager;
    private AutoFishingState state = AutoFishingState.READY_TO_CAST;
    private boolean carpetIdentityChecked;
    private boolean carpetFakePlayer;
    private boolean enabled;
    private int brokenRodSlot = -1;

    public AutoFishingController(EntityPlayer player) {
        this.player = player;
        this.baitManager = new FishingBaitManager(player);
    }

    public void tick() {
        if (!this.carpetIdentityChecked) {
            this.carpetFakePlayer = ModCompat.isCarpetFakePlayer(this.player);
            this.carpetIdentityChecked = true;
        }

        if (!this.enabled && !this.carpetFakePlayer) {
            return;
        }
        if (ModCompat.isInventoryOpen(this.player) || ModCompat.isPerformingActions(this.player)) {
            return;
        }

        if (!this.player.isEntityAlive() || this.player.isSleeping()
                || this.player.openContainer != this.player.inventoryContainer
                || this.player.inventory.getItemStack() != null) {
            suspend();
            return;
        }
        if (this.player.isUsingItem()) {
            return;
        }
        if (this.player.fishEntity == null) {
            // Settle the previous cast's borrowed bait before eating can move hotbar stacks.
            this.baitManager.reset();
            if (ModCompat.tryEat(this.player)) {
                resetState();
                return;
            }
        }

        ItemStack heldStack = this.player.getHeldItemStack();
        if (this.brokenRodSlot != this.player.inventory.currentItem || heldStack != null && heldStack.stackSize > 0) {
            this.brokenRodSlot = -1;
        }
        if (this.player.fishEntity == null && (this.carpetFakePlayer
                || heldStack != null && heldStack.getItem() instanceof ItemFishingRod || this.brokenRodSlot >= 0)) {
            heldStack = FishingRodManager.equipRod(this.player);
            if (heldStack != null) {
                this.brokenRodSlot = -1;
            }
        }
        if (heldStack == null || heldStack.stackSize <= 0 || !(heldStack.getItem() instanceof ItemFishingRod fishingRod)) {
            suspend();
            return;
        }

        switch (this.state) {
            case READY_TO_CAST -> {
                if (this.player.fishEntity == null) {
                    cast(fishingRod);
                } else {
                    this.state = AutoFishingState.WAITING_FOR_BITE;
                }
            }
            case WAITING_FOR_BITE -> {
                if (this.player.fishEntity == null) {
                    this.state = AutoFishingState.READY_TO_CAST;
                }
            }
            case BITE_DETECTED -> {
                if (this.player.fishEntity != null) {
                    reelIn(fishingRod);
                } else {
                    this.state = AutoFishingState.READY_TO_CAST;
                }
            }
        }
    }

    public boolean toggle() {
        this.enabled = !this.enabled;
        this.brokenRodSlot = -1;
        if (!this.enabled) {
            suspend();
        } else {
            resetState();
        }
        return this.enabled;
    }

    public void onBiteDetected() {
        if ((this.enabled || this.carpetFakePlayer) && this.state == AutoFishingState.WAITING_FOR_BITE) {
            this.state = AutoFishingState.BITE_DETECTED;
        }
    }

    private void cast(ItemFishingRod fishingRod) {
        this.baitManager.prepareForCast();
        fishingRod.onItemRightClick(this.player, ACTION_PARTIAL_TICK, false);
        this.state = AutoFishingState.WAITING_FOR_BITE;
    }

    private void reelIn(ItemFishingRod fishingRod) {
        if (AutoFishingConfig.PRESERVE_LAST_DURABILITY.getBooleanValue()) {
            ItemStack rod = this.player.getHeldItemStack();
            int damage = ((AutoFishingHookAccess) this.player.fishEntity).autoFishing$getReelDamage();
            if (this.player.hasCurse(Curse.equipment_decays_faster, false)) {
                damage *= 2;
            }
            if (damage > 0 && rod.getRemainingDurability() <= damage) {
                return;
            }
        }
        this.baitManager.moveBaitOutOfHotbar();
        try {
            fishingRod.onItemRightClick(this.player, ACTION_PARTIAL_TICK, false);
            this.state = AutoFishingState.READY_TO_CAST;
        } finally {
            this.baitManager.restoreAfterReel();
        }
        ItemStack remainingStack = this.player.getHeldItemStack();
        if (remainingStack == null || remainingStack.stackSize <= 0) {
            this.brokenRodSlot = this.player.inventory.currentItem;
        }
    }

    private void resetState() {
        this.state = AutoFishingState.READY_TO_CAST;
    }

    private void suspend() {
        this.baitManager.reset();
        resetState();
    }
}
