package org.moddedmite.autofishing;

import net.fabricmc.api.ModInitializer;
import net.xiaoyu233.fml.ModResourceManager;

public final class AutoFishing implements ModInitializer {

    public static final String NAMESPACE = "autofishing";

    @Override
    public void onInitialize() {
        ModResourceManager.addResourcePackDomain(NAMESPACE);
    }
}
