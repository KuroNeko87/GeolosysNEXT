package com.oitsjustjose.geolosys.common.utils;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public class Constants {
    public static final String MOD_ID = "geolosys";
    public static final TagKey<Block> SUPPORTS_SAMPLE = BlockTags.create(ResourceLocation.fromNamespaceAndPath(MOD_ID, "supports_sample"));
}
