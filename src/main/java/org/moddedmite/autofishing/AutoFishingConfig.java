package org.moddedmite.autofishing;

import fi.dy.masa.malilib.config.ConfigManager;
import fi.dy.masa.malilib.config.SimpleConfigs;
import fi.dy.masa.malilib.config.options.ConfigBoolean;

import java.util.List;

public final class AutoFishingConfig extends SimpleConfigs {

    public static final ConfigBoolean PRESERVE_LAST_DURABILITY = new ConfigBoolean("autofishing.preserveLastDurability", true, "config.comment.autofishing.preserveLastDurability");

    private static final AutoFishingConfig INSTANCE = new AutoFishingConfig();

    private AutoFishingConfig() {
        super("AutoFishing", null, List.of(PRESERVE_LAST_DURABILITY));
    }

    public static void initialize() {
        INSTANCE.load();
        ConfigManager.getInstance().registerConfig(INSTANCE);
    }

    public static AutoFishingConfig getInstance() {
        return INSTANCE;
    }
}
