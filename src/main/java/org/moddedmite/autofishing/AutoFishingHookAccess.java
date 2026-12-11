package org.moddedmite.autofishing;

/** Exposes the native hook's current durability cost without reeling it in. */
public interface AutoFishingHookAccess {

    int autoFishing$getReelDamage();
}
