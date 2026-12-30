package com.oitsjustjose.geolosys.client.render;

import com.oitsjustjose.geolosys.Geolosys;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.GrassColor;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

public class BlockColorInit {
    public static void registerBlockColors(RegisterColorHandlersEvent.Block evt) {
        evt.register((unknown, lightReader, pos, unknown2) -> lightReader != null && pos != null ? BiomeColors.getAverageGrassColor(lightReader, pos) : GrassColor.get(0.5D, 1.0D), Geolosys.getInstance().REGISTRY.peat.get());
        evt.register((unknown, lightReader, pos, unknown2) -> lightReader != null && pos != null ? BiomeColors.getAverageGrassColor(lightReader, pos) : GrassColor.get(0.5D, 1.0D), Geolosys.getInstance().REGISTRY.rhododendron.get());
    }

    public static void registerItemColors(RegisterColorHandlersEvent.Item evt) {
        final BlockColors blockColors = evt.getBlockColors();

        // Use the Block's colour handler for an ItemBlock
        ItemColor itemBlockColourHandler = (stack, tintIndex) -> {
            BlockState state = ((BlockItem) stack.getItem()).getBlock().defaultBlockState();
            return FastColor.ARGB32.opaque(blockColors.getColor(state, null, null, tintIndex)); // item colours need alpha since 1.21
        };

        evt.register(itemBlockColourHandler, Geolosys.getInstance().REGISTRY.peat.get());
        evt.register(itemBlockColourHandler, Geolosys.getInstance().REGISTRY.rhododendron.get());
    }
}
