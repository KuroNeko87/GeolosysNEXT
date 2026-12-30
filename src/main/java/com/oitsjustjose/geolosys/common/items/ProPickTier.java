package com.oitsjustjose.geolosys.common.items;

import com.oitsjustjose.geolosys.common.config.CommonConfig;

public enum ProPickTier {
    COPPER("copper", 13),
    IRON("iron", 14),
    GOLD("gold", 22);

    /** Repair material, as in the common ingots tag */
    public final String metal;
    public final int enchantability;

    ProPickTier(String metal, int enchantability) {
        this.metal = metal;
        this.enchantability = enchantability;
    }

    public int durability() {
        return CommonConfig.PICKS.get(this).durability().get();
    }

    public int range() {
        return CommonConfig.PICKS.get(this).range().get();
    }

    public int width() {
        return CommonConfig.PICKS.get(this).width().get();
    }

    /** How many chunks beyond the current one the chunk scan reaches */
    public int chunkRadius() {
        return CommonConfig.PICKS.get(this).chunkRadius().get();
    }
}
