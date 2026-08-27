package org.moddedmite.autofishing.mixins.entity;

import net.minecraft.EntityLivingBase;
import net.minecraft.EntityPlayer;
import net.minecraft.World;
import org.moddedmite.autofishing.AutoFishingController;
import org.moddedmite.autofishing.AutoFishingPlayerAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EntityPlayer.class, priority = 2000)
public abstract class EntityPlayerMixin extends EntityLivingBase implements AutoFishingPlayerAccess {

    @Unique
    private final AutoFishingController autoFishing$controller = new AutoFishingController((EntityPlayer) (Object) this);

    public EntityPlayerMixin(World world) {
        super(world);
    }

    @Override
    public boolean autoFishing$toggle() {
        return this.autoFishing$controller.toggle();
    }

    @Override
    public void autoFishing$onBiteDetected() {
        this.autoFishing$controller.onBiteDetected();
    }

    @Inject(method = "onLivingUpdate()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/EntityLivingBase;onLivingUpdate()V", shift = At.Shift.AFTER))
    private void autoFishing$onLivingUpdate(CallbackInfo ci) {
        if (!this.worldObj.isRemote) {
            this.autoFishing$controller.tick();
        }
    }
}
