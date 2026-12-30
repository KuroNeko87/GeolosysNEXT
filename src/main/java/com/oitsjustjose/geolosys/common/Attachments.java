package com.oitsjustjose.geolosys.common;

import com.oitsjustjose.geolosys.capability.deposit.DepositCapability;
import com.oitsjustjose.geolosys.capability.deposit.IDepositCapability;
import com.oitsjustjose.geolosys.capability.world.ChunkGennedCapability;
import com.oitsjustjose.geolosys.capability.world.IChunkGennedCapability;
import com.oitsjustjose.geolosys.common.utils.Constants;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Per-dimension world data, saved with the level.
 */
public class Attachments {
    public static final DeferredRegister<AttachmentType<?>> REGISTRY = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Constants.MOD_ID);

    private static final DeferredHolder<AttachmentType<?>, AttachmentType<DepositCapability>> DEPOSITS = register("deposits", DepositCapability::new, DepositCapability::serializeNBT, DepositCapability::deserializeNBT);
    private static final DeferredHolder<AttachmentType<?>, AttachmentType<ChunkGennedCapability>> CHUNKS = register("chunks_generated", ChunkGennedCapability::new, ChunkGennedCapability::serializeNBT, ChunkGennedCapability::deserializeNBT);

    // World generation runs off the server thread, and the first call creates the data
    public static synchronized IDepositCapability deposits(ServerLevel level) {
        return level.getData(DEPOSITS);
    }

    public static synchronized IChunkGennedCapability chunks(ServerLevel level) {
        return level.getData(CHUNKS);
    }

    private static <T> DeferredHolder<AttachmentType<?>, AttachmentType<T>> register(String name, Supplier<T> factory, Function<T, CompoundTag> save, BiConsumer<T, CompoundTag> load) {
        return REGISTRY.register(name, () -> AttachmentType.builder(factory).serialize(new IAttachmentSerializer<CompoundTag, T>() {
            @Override
            public T read(IAttachmentHolder holder, CompoundTag tag, HolderLookup.Provider provider) {
                T data = factory.get();
                load.accept(data, tag);
                return data;
            }

            @Override
            public CompoundTag write(T data, HolderLookup.Provider provider) {
                return save.apply(data);
            }
        }).build());
    }
}
