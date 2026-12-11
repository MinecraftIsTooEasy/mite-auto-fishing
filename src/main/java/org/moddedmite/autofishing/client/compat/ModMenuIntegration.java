package org.moddedmite.autofishing.client.compat;

import org.moddedmite.autofishing.AutoFishingConfig;
import io.github.prospector.modmenu.api.ConfigScreenFactory;
import io.github.prospector.modmenu.api.ModMenuApi;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.GuiScreen;

@Environment(EnvType.CLIENT)
public final class ModMenuIntegration implements ModMenuApi {

    @Override
    public ConfigScreenFactory<GuiScreen> getModConfigScreenFactory() {
        return parent -> AutoFishingConfig.getInstance().getConfigScreen(parent);
    }
}
