package com.oitsjustjose.geolosys;

import com.oitsjustjose.geolosys.common.Registry;
import com.oitsjustjose.geolosys.common.config.CommonConfig;
import com.oitsjustjose.geolosys.common.data.WorldGenDataLoader;
import com.oitsjustjose.geolosys.common.network.ProspectingPayload;
import com.oitsjustjose.geolosys.common.utils.Constants;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(Constants.MOD_ID)
public class Geolosys {
    private static Geolosys instance;

    public final Registry REGISTRY;
    public final Logger LOGGER = LogManager.getLogger();

    public Geolosys(IEventBus modBus, ModContainer container) {
        instance = this;
        // STARTUP because the prospector's pick needs its durability before items are registered
        container.registerConfig(ModConfig.Type.STARTUP, CommonConfig.COMMON_CONFIG, "geolosys-common.toml");

        REGISTRY = new Registry();
        REGISTRY.RegisterAll(modBus);
        modBus.addListener(ProspectingPayload::register);
        NeoForge.EVENT_BUS.addListener((AddReloadListenerEvent evt) -> evt.addListener(new WorldGenDataLoader()));
        NeoForge.EVENT_BUS.addListener((TagsUpdatedEvent evt) -> {
            if (evt.getUpdateCause() == TagsUpdatedEvent.UpdateCause.SERVER_DATA_LOAD) {
                WorldGenDataLoader.warnAboutEmptyBiomeTags(evt.getRegistryAccess());
            }
        });
    }

    public static Geolosys getInstance() {
        return instance;
    }
}
