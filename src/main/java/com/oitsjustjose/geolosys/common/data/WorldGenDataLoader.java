package com.oitsjustjose.geolosys.common.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.oitsjustjose.geolosys.Geolosys;
import com.oitsjustjose.geolosys.api.GeolosysAPI;
import com.oitsjustjose.geolosys.api.world.AbstractDeposit;
import com.oitsjustjose.geolosys.api.world.deposits.*;
import com.oitsjustjose.geolosys.common.data.serializer.SerializerUtils;
import com.oitsjustjose.geolosys.common.utils.Prospecting;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.conditions.ICondition;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

/** Reads data/&lt;namespace&gt;/deposits. See docs/wiki/Datapacks.md. */
public class WorldGenDataLoader extends SimpleJsonResourceReloadListener {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final Map<ResourceLocation, AbstractDeposit> LOADED = new LinkedHashMap<>();

    private final ICondition.IContext conditions;

    public WorldGenDataLoader(ICondition.IContext conditions) {
        super(GSON, "deposits");
        this.conditions = conditions;
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> datamap, @Nonnull ResourceManager manager, @NotNull ProfilerFiller profiler) {
        Logger log = Geolosys.getInstance().LOGGER;
        GeolosysAPI.plutonRegistry.clear();
        LOADED.clear();
        int off = 0, broken = 0;
        for (Map.Entry<ResourceLocation, JsonElement> file : new TreeMap<>(datamap).entrySet()) {
            ResourceLocation id = file.getKey();
            SerializerUtils.setSource("deposit " + id);
            try {
                if (!file.getValue().isJsonObject()) {
                    throw new IllegalArgumentException("the file must be one {...} block");
                }
                JsonObject root = file.getValue().getAsJsonObject();
                if (isOff(root)) {
                    log.info("Deposit {} is turned off by a datapack", id);
                    off++;
                    continue;
                }
                AbstractDeposit deposit = parse(root);
                GeolosysAPI.plutonRegistry.addDeposit(deposit);
                LOADED.put(id, deposit);
                log.debug("Loaded {}: {}", id, deposit);
            } catch (Exception e) {
                broken++;
                log.error("Skipped deposit {} (data/{}/deposits/{}.json): {}", id, id.getNamespace(), id.getPath(), e.getMessage());
            }
        }
        SerializerUtils.setSource("a deposit");
        log.info("Loaded {} deposits, {} turned off, {} skipped because of errors", LOADED.size(), off, broken);

        Prospecting.populateDepositBlocks();
    }

    /** An empty file, "enabled": false, or conditions that aren't met. */
    private boolean isOff(JsonObject root) {
        if (root.size() == 0) {
            return true;
        }
        if (root.has("enabled") && !SerializerUtils.require(root, "enabled", "true or false", e -> {
            if (!e.getAsJsonPrimitive().isBoolean()) throw new IllegalArgumentException();
            return e.getAsBoolean();
        })) {
            return true;
        }
        // recipes use the first key, biome modifiers the second. Accept both
        return !CraftingHelper.processConditions(root, "conditions", this.conditions) || !CraftingHelper.processConditions(root, "forge:conditions", this.conditions);
    }

    private static AbstractDeposit parse(JsonObject root) {
        String type = SerializerUtils.require(root, "type", "a deposit type", JsonElement::getAsString);
        JsonObject config = SerializerUtils.requireObject(root, "config");
        return switch (type) {
            case DenseDeposit.JSON_TYPE -> DenseDeposit.parse(config);
            case SparseDeposit.JSON_TYPE -> SparseDeposit.parse(config);
            case DikeDeposit.JSON_TYPE -> DikeDeposit.parse(config);
            case LayerDeposit.JSON_TYPE -> LayerDeposit.parse(config);
            case TopLayerDeposit.JSON_TYPE -> TopLayerDeposit.parse(config);
            default -> throw new IllegalArgumentException("unknown \"type\" " + type + ". Use geolosys:deposit_dense, _sparse, _dike, _layer or _top_layer");
        };
    }

    /** Biome tags are only known after everything has loaded. A misspelled one would otherwise never be noticed. */
    public static void warnAboutEmptyBiomeTags(RegistryAccess registries) {
        var biomes = registries.registryOrThrow(Registries.BIOME);
        LOADED.forEach((id, deposit) -> {
            if (biomes.getTag(deposit.getBiomeTag()).map(set -> set.size() == 0).orElse(true)) {
                Geolosys.getInstance().LOGGER.warn("Deposit {} never generates: no biome has the tag #{}", id, deposit.getBiomeTag().location());
            }
        });
    }

    /** @return the loaded deposits by file */
    public static Map<ResourceLocation, AbstractDeposit> getLoaded() {
        return Map.copyOf(LOADED);
    }
}
