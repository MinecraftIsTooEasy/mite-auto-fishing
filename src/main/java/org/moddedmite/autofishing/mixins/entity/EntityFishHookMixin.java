package org.moddedmite.autofishing.mixins.entity;

import net.minecraft.Entity;
import net.minecraft.EntityFishHook;
import net.minecraft.EntityPlayer;
import net.minecraft.World;
import org.moddedmite.autofishing.AutoFishingPlayerAccess;
import org.moddedmite.autofishing.AutoFishingHookAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = EntityFishHook.class, priority = 2000)
public abstract class EntityFishHookMixin extends Entity implements AutoFishingHookAccess {

    @Shadow
    public EntityPlayer angler;

    @Shadow public Entity bobber;
    @Shadow private boolean inGround;
    @Shadow private int ticksCatchable;

    public EntityFishHookMixin(World world) {
        super(world);
    }

    @Override
    public int autoFishing$getReelDamage() {
        return this.inGround ? 2 : this.bobber != null ? 3 : this.ticksCatchable > 0 ? 1 : 0;
    }

    @Inject(method = "checkForBite()Z", at = @At("RETURN"))
    private void autoFishing$checkForBite(CallbackInfoReturnable<Boolean> cir) {
        if (!this.worldObj.isRemote && this.angler != null && cir.getReturnValue()) {
            ((AutoFishingPlayerAccess)this.angler).autoFishing$onBiteDetected();
        }
    }
}
