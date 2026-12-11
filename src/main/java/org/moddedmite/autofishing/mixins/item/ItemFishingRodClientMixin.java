package org.moddedmite.autofishing.mixins.item;

import moddedmite.rustedironcore.api.chat.TextColor;
import moddedmite.rustedironcore.api.chat.TextComponent;
import net.minecraft.EntityPlayer;
import net.minecraft.ItemFishingRod;
import org.moddedmite.autofishing.AutoFishing;
import org.moddedmite.autofishing.AutoFishingPlayerAccess;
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
        AutoFishing.TOGGLE_HINT.show(player,
                TextComponent.translatable(enabled ? "autofishing.hint.enabled" : "autofishing.hint.disabled")
                        .withStyle(style -> style.withColor(TextColor.parse(enabled ? "green" : "red"))));
    }
}
