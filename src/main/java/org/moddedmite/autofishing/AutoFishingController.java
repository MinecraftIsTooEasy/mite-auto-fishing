package org.moddedmite.autofishing;

import net.minecraft.EntityPlayer;
import net.minecraft.Item;
import net.minecraft.ItemFishingRod;
import org.moddedmite.autofishing.compat.ModCompat;

public final class AutoFishingController {

    private static final float ACTION_PARTIAL_TICK = 1.0F;

    private final EntityPlayer player;
    private final FishingBaitManager baitManager;
    private AutoFishingState state = AutoFishingState.READY_TO_CAST;
    private boolean carpetIdentityChecked;
    private boolean carpetFakePlayer;
    private boolean enabled;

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

        Item heldItem = this.player.getHeldItem();
        if (!(heldItem instanceof ItemFishingRod fishingRod)) {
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
        this.baitManager.moveBaitOutOfHotbar();
        try {
            fishingRod.onItemRightClick(this.player, ACTION_PARTIAL_TICK, false);
            this.state = AutoFishingState.READY_TO_CAST;
        } finally {
            this.baitManager.restoreAfterReel();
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
