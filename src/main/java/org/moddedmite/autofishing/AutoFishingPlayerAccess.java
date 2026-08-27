package org.moddedmite.autofishing;

/**
 * Bridge implemented by the player mixin for code compiled against EntityPlayer.
 */
public interface AutoFishingPlayerAccess {

    boolean autoFishing$toggle();

    void autoFishing$onBiteDetected();
}
