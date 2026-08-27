package org.moddedmite.autofishing;

import net.minecraft.EntityPlayer;
import net.minecraft.Item;
import net.minecraft.ItemFishingRod;

public final class AutoFishingController {

    private static final float ACTION_PARTIAL_TICK = 1.0F;

    private final EntityPlayer player;
    private AutoFishingState state = AutoFishingState.READY_TO_CAST;
    private boolean enabled;

    public AutoFishingController(EntityPlayer player) {
        this.player = player;
    }

    public void tick() {
        if (!this.enabled) {
            return;
        }

        Item heldItem = this.player.getHeldItem();
        if (!(heldItem instanceof ItemFishingRod fishingRod)) {
            resetState();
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
        resetState();
        return this.enabled;
    }

    public void onBiteDetected() {
        if (this.enabled && this.state == AutoFishingState.WAITING_FOR_BITE) {
            this.state = AutoFishingState.BITE_DETECTED;
        }
    }

    private void cast(ItemFishingRod fishingRod) {
        fishingRod.onItemRightClick(this.player, ACTION_PARTIAL_TICK, false);
        this.state = AutoFishingState.WAITING_FOR_BITE;
    }

    private void reelIn(ItemFishingRod fishingRod) {
        fishingRod.onItemRightClick(this.player, ACTION_PARTIAL_TICK, false);
        this.state = AutoFishingState.READY_TO_CAST;
    }

    private void resetState() {
        this.state = AutoFishingState.READY_TO_CAST;
    }
}
