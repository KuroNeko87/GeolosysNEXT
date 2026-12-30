package com.oitsjustjose.geolosys.common.data.serializer;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.oitsjustjose.geolosys.Geolosys;
import com.oitsjustjose.geolosys.common.utils.Utils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.registries.BuiltInRegistries;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map.Entry;

public class SerializerUtils {

    /**
     * @return the block's default state, or null (with a warning) if no such block is registered. Without this check
     * an unknown block becomes air, and the deposit carves holes instead of placing ore.
     */
    @Nullable
    public static BlockState fromString(String string) {
        ResourceLocation r = ResourceLocation.parse(string);
        if (!BuiltInRegistries.BLOCK.containsKey(r)) {
            Geolosys.getInstance().LOGGER.warn("Ignoring unknown block {} in a deposit", string);
            return null;
        }
        return BuiltInRegistries.BLOCK.get(r).defaultBlockState();
    }

    public static String[] toStringArray(JsonArray arr) {
        String[] ret = new String[arr.size()];

        for (int i = 0; i < arr.size(); i++) {
            ret[i] = arr.get(i).getAsString();
        }

        return ret;
    }

    public static HashSet<BlockState> toBlockStateList(JsonArray arr) {
        HashSet<BlockState> ret = new HashSet<BlockState>();

        for (String s : toStringArray(arr)) {
            BlockState state = fromString(s);
            if (state != null) {
                ret.add(state);
            }
        }

        return ret;
    }

    public static HashMap<BlockState, Float> buildMultiBlockMap(JsonObject obj, String key) {
        HashMap<BlockState, Float> ret = new HashMap<BlockState, Float>();

        if (!obj.has(key)) return ret;
        if (!obj.get(key).isJsonArray()) return ret;

        for (JsonElement j : obj.getAsJsonArray(key)) {
            JsonObject pair = j.getAsJsonObject();
            if (pair.get("block").isJsonNull()) {
                addChance(ret, null, pair.get("chance").getAsFloat());
            } else {
                addChance(ret, fromString(pair.get("block").getAsString()), pair.get("chance").getAsFloat());
            }
        }

        return ret;
    }

    private static void addChance(HashMap<BlockState, Float> map, @Nullable BlockState state, float chance) {
        map.put(state, map.getOrDefault(state, 0.0F) + chance);
    }

    public static JsonArray deconstructMultiBlockMap(HashMap<BlockState, Float> in) {
        JsonArray ret = new JsonArray();

        for (Entry<BlockState, Float> e : in.entrySet()) {
            JsonObject obj = new JsonObject();
            obj.addProperty("block", e.getKey() == null ? null : Utils.getRegistryName(e.getKey().getBlock()));
            obj.addProperty("chance", e.getValue());
            ret.add(obj);
        }

        return ret;
    }

    public static HashMap<String, HashMap<BlockState, Float>> buildMultiBlockMatcherMap(JsonObject obj) {
        HashMap<String, HashMap<BlockState, Float>> ret = new HashMap<>();

        obj.keySet().forEach((key) -> {
            HashMap<BlockState, Float> value = buildMultiBlockMap(obj, key);
            ret.put(key, value);
        });

        return ret;
    }

    public static JsonObject deconstructMultiBlockMatcherMap(HashMap<String, HashMap<BlockState, Float>> in) {
        JsonObject ret = new JsonObject();

        for (Entry<String, HashMap<BlockState, Float>> i : in.entrySet()) {
            String key = i.getKey();
            JsonArray value = deconstructMultiBlockMap(i.getValue());
            ret.add(key, value);
        }

        return ret;
    }
}
