package com.oitsjustjose.geolosys.common.network;

import com.oitsjustjose.geolosys.common.utils.Constants;
import com.oitsjustjose.geolosys.common.utils.Utils;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.Direction;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.Optional;

/**
 * Tells a client what its prospector's pick found, so the ore names are shown in that client's language.
 *
 * @param direction where the ores are, or empty if they are only somewhere in the chunk
 */
public record ProspectingPayload(HashSet<BlockState> blocks, Optional<Direction> direction) implements CustomPacketPayload {
    public static final Type<ProspectingPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "prospecting"));

    public static final StreamCodec<ByteBuf, ProspectingPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.collection(HashSet::new, ByteBufCodecs.idMapper(Block.BLOCK_STATE_REGISTRY)), ProspectingPayload::blocks,
            ByteBufCodecs.optional(Direction.STREAM_CODEC), ProspectingPayload::direction,
            ProspectingPayload::new);

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(TYPE, CODEC, (msg, context) -> {
            String ores = PacketHelpers.messagify(msg.blocks);
            context.player().displayClientMessage(msg.direction
                    .map(dir -> Utils.tryTranslate("geolosys.pro_pick.tooltip.found", ores, dir.getName()))
                    .orElseGet(() -> Utils.tryTranslate("geolosys.pro_pick.tooltip.found_surface", ores)), true);
        });
    }

    @Override
    public @NotNull Type<ProspectingPayload> type() {
        return TYPE;
    }
}
