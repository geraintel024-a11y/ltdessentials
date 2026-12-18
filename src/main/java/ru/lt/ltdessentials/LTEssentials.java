package ru.lt.ltdessentials;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.lt.ltdessentials.command.EssentialsCommands;
import ru.lt.ltdessentials.config.EssentialsConfig;
import ru.lt.ltdessentials.data.PlayerDataStore;

public final class LTEssentials implements ModInitializer {
    public static final String MOD_ID = "ltdessentials";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static EssentialsConfig CONFIG;
    public static PlayerDataStore DATA;

    @Override
    public void onInitialize() {
        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            CONFIG = EssentialsConfig.load(server);
            DATA = PlayerDataStore.load(server);
        });
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            if (DATA != null) DATA.save();
        });
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                EssentialsCommands.register(dispatcher));
        LOGGER.info("LT Essentials initialized (server-side).");
    }
}
