package org.moddedmite.autofishing.mixins.item;

import net.minecraft.EntityPlayer;
import net.minecraft.ItemFishingRod;
import org.moddedmite.autofishing.AutoFishingPlayerAccess;
import org.moddedmite.autofishing.client.HotbarHint;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ItemFishingRod.class, priority = 2000)
public abstract class ItemFishingRodClientMixin {

    @Inject(method = "onItemRightClick(Lnet/minecraft/EntityPlayer;FZ)Z", at = @At("RETURN"))
    private void autoFishing$showToggleHint(EntityPlayer player, float partial_tick, boolean ctrl_is_down, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue() || !player.worldObj.isRemote || !ctrl_is_down) {
            return;
        }

        boolean enabled = ((AutoFishingPlayerAccess) player).autoFishing$toggle();
        HotbarHint.showToggleState(player, enabled);
    }
}
