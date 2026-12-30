package com.oitsjustjose.geolosys.common.data.serializer;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.oitsjustjose.geolosys.Geolosys;
import com.oitsjustjose.geolosys.common.utils.Utils;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.registries.BuiltInRegistries;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map.Entry;
import java.util.function.Function;

public class SerializerUtils {
    /** What is being read, so that messages can name the file. Data is only loaded on the server thread. */
    private static String source = "a deposit";

    public static void setSource(String name) {
        source = name;
    }

    /**
     * @return the value of a required field
     * @throws IllegalArgumentException naming the field, for the log
     */
    public static <T> T require(JsonObject json, String key, String kind, Function<JsonElement, T> read) {
        JsonElement value = json.get(key);
        if (value == null) {
            throw new IllegalArgumentException("\"" + key + "\" is missing");
        }
        try {
            return read.apply(value);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("\"" + key + "\" must be " + kind + ", but is " + value);
        }
    }

    public static int requireInt(JsonObject json, String key) {
        return require(json, key, "a whole number", JsonElement::getAsInt);
    }

    public static JsonObject requireObject(JsonObject json, String key) {
        return require(json, key, "a {...} block", JsonElement::getAsJsonObject);
    }

    public static TagKey<Biome> requireBiomeTag(JsonObject json) {
        return require(json, "biomeTag", "a biome tag such as \"#minecraft:is_overworld\"", e -> TagKey.create(Registries.BIOME, ResourceLocation.parse(e.getAsString().replace("#", ""))));
    }

    public static int requireWeight(JsonObject json) {
        int weight = requireInt(json, "generationWeight");
        if (weight < 0) {
            throw new IllegalArgumentException("\"generationWeight\" must be 0 or more, but is " + weight);
        }
        return weight;
    }


    /**
     * @return the block's default state, or null (with a warning) if no such block is registered. Without this check
     * an unknown block becomes air, and the deposit carves holes instead of placing ore.
     */
    @Nullable
    public static BlockState fromString(String string) {
        ResourceLocation r = ResourceLocation.parse(string);
        if (!BuiltInRegistries.BLOCK.containsKey(r)) {
            Geolosys.getInstance().LOGGER.warn("Ignoring unknown block {} in {}", string, source);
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
            if (!j.isJsonObject()) {
                throw new IllegalArgumentException("every entry of \"" + key + "\" needs a \"block\" and a \"chance\", but one is " + j);
            }
            JsonObject pair = j.getAsJsonObject();
            float chance = require(pair, "chance", "a number", JsonElement::getAsFloat);
            BlockState state = require(pair, "block", "a block id or null", e -> e.isJsonNull() ? null : fromString(e.getAsString()));
            addChance(ret, state, chance);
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
            if (key.equals("default")) {
                ret.put(key, value);
            } else if (fromString(key) != null) {
                // "deepslate" means "minecraft:deepslate", and has to match the full id later
                ret.put(ResourceLocation.parse(key).toString(), value);
            }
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
