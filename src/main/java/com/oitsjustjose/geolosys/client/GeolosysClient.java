package com.oitsjustjose.geolosys.client;

import com.oitsjustjose.geolosys.client.render.BlockColorInit;
import com.oitsjustjose.geolosys.client.render.ProPickOverlay;
import com.oitsjustjose.geolosys.common.config.ClientConfig;
import com.oitsjustjose.geolosys.common.utils.Constants;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@Mod(value = Constants.MOD_ID, dist = Dist.CLIENT)
public class GeolosysClient {
    public GeolosysClient(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, ClientConfig.CLIENT_CONFIG);
        modBus.addListener(BlockColorInit::registerBlockColors);
        modBus.addListener(BlockColorInit::registerItemColors);
        modBus.addListener((RegisterGuiLayersEvent event) -> event.registerAboveAll(ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "propick_depth"), ProPickOverlay::render));
        NeoForge.EVENT_BUS.addListener(GeolosysClient::onHover);
    }

    private static void onHover(ItemTooltipEvent event) {
        if (ClientConfig.ENABLE_TAG_DEBUG.get() && Minecraft.getInstance().options.advancedItemTooltips) {
            event.getItemStack().getTags().forEach(x -> event.getToolTip().add(Component.literal("\u00A78#" + x.location() + "\u00A7r")));
        }
    }
}
