package com.oitsjustjose.geolosys.common.items;

import net.minecraft.world.item.Item;

/**
 * Coal and coke. Burn times are in data/neoforge/data_maps/item/furnace_fuels.json, so datapacks can change them.
 */
public class FuelItem extends Item {
    public FuelItem() {
        super(new Properties().fireResistant());
    }
}
