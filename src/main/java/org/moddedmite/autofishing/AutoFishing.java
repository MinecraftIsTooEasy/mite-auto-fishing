package org.moddedmite.autofishing;

import moddedmite.rustedironcore.api.hud.HotbarHint;
import net.fabricmc.api.ModInitializer;
import net.minecraft.ResourceLocation;
import net.xiaoyu233.fml.ModResourceManager;

public final class AutoFishing implements ModInitializer {

    public static final String NAMESPACE = "autofishing";
    public static final HotbarHint TOGGLE_HINT = HotbarHint.register(new ResourceLocation(NAMESPACE, "hint"), 0);

    @Override
    public void onInitialize() {
        AutoFishingConfig.initialize();
        ModResourceManager.addResourcePackDomain(NAMESPACE);
    }
}
