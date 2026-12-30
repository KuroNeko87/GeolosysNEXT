package com.oitsjustjose.geolosys.common.utils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;

import javax.annotation.Nullable;
import java.util.HashSet;

/**
 * The ore in one chunk, as seen from a distance.
 *
 * @param east  how many chunks further east it is than the player's own chunk
 * @param south how many chunks further south
 */
public record OreSignal(int count, int averageY, int east, int south, HashSet<BlockState> ores) {
    /**
     * @return the chunk with the most ore within the given radius, or null if there is none. Only looks at chunks that
     * are already loaded, so prospecting never generates terrain.
     */
    @Nullable
    public static OreSignal strongest(ServerLevel level, BlockPos pos, int radius) {
        int chunkX = SectionPos.blockToSectionCoord(pos.getX());
        int chunkZ = SectionPos.blockToSectionCoord(pos.getZ());
        OreSignal best = scan(level, chunkX, chunkZ, 0, 0);
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                OreSignal other = x == 0 && z == 0 ? null : scan(level, chunkX, chunkZ, x, z);
                if (other != null && (best == null || other.count > best.count)) {
                    best = other;
                }
            }
        }
        return best;
    }

    @Nullable
    private static OreSignal scan(ServerLevel level, int chunkX, int chunkZ, int east, int south) {
        LevelChunk chunk = level.getChunkSource().getChunkNow(chunkX + east, chunkZ + south);
        if (chunk == null) {
            return null;
        }

        HashSet<BlockState> wanted = Prospecting.getSignalBlocks();
        HashSet<BlockState> ores = new HashSet<>();
        int count = 0;
        long sumY = 0;
        LevelChunkSection[] sections = chunk.getSections();
        for (int i = 0; i < sections.length; i++) {
            // Most sections hold no ore at all, which their palette tells without looking at the blocks
            if (sections[i].hasOnlyAir() || !sections[i].maybeHas(wanted::contains)) {
                continue;
            }
            int bottom = SectionPos.sectionToBlockCoord(level.getSectionYFromSectionIndex(i));
            for (int y = 0; y < 16; y++) {
                for (int x = 0; x < 16; x++) {
                    for (int z = 0; z < 16; z++) {
                        BlockState state = sections[i].getBlockState(x, y, z);
                        if (wanted.contains(state)) {
                            ores.add(state);
                            count++;
                            sumY += bottom + y;
                        }
                    }
                }
            }
        }
        return count == 0 ? null : new OreSignal(count, Math.round((float) sumY / count), east, south, ores);
    }

    public String strength() {
        return this.count < 15 ? "faint" : this.count < 80 ? "moderate" : "strong";
    }

    public String depth(int fromY) {
        int below = fromY - this.averageY;
        return below < -8 ? "above" : below <= 8 ? "level" : below <= 40 ? "below" : "deep";
    }

    public String direction() {
        String northSouth = this.south < 0 ? "north" : this.south > 0 ? "south" : "";
        String eastWest = this.east > 0 ? "east" : this.east < 0 ? "west" : "";
        return northSouth + eastWest;
    }

    public Component describe(BlockPos from) {
        Component strength = Component.translatable("geolosys.pro_pick.signal.strength." + this.strength());
        Component depth = Component.translatable("geolosys.pro_pick.signal.depth." + this.depth(from.getY()));
        if (this.east == 0 && this.south == 0) {
            return Component.translatable("geolosys.pro_pick.signal.here", strength, depth);
        }
        return Component.translatable("geolosys.pro_pick.signal.away", strength, Component.translatable("geolosys.pro_pick.signal.direction." + this.direction()), depth);
    }
}
