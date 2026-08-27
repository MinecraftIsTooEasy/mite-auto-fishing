package org.moddedmite.autofishing.client;

import net.minecraft.EntityPlayer;
import net.minecraft.EnumChatFormatting;
import net.minecraft.Minecraft;
import net.minecraft.Translator;

public final class HotbarHint {

    private static final String ENABLED_KEY = "autofishing.hint.enabled";
    private static final String DISABLED_KEY = "autofishing.hint.disabled";

    public static void showToggleState(EntityPlayer player, boolean enabled) {
        showHint(player, enabled ? ENABLED_KEY : DISABLED_KEY, enabled ? EnumChatFormatting.GREEN : EnumChatFormatting.RED);
    }

    private static void showHint(EntityPlayer player, String translationKey, EnumChatFormatting color) {
        if (!player.isLocalClient()) {
            return;
        }

        Minecraft.getMinecraft().ingameGUI.func_110326_a(color + Translator.get(translationKey), false);
    }
}
