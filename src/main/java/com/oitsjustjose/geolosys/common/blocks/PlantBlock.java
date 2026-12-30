package com.oitsjustjose.geolosys.common.blocks;

import com.mojang.serialization.MapCodec;
import com.oitsjustjose.geolosys.Geolosys;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.CommonHooks;
import org.jetbrains.annotations.NotNull;

public class PlantBlock extends BushBlock {
    public static final MapCodec<PlantBlock> CODEC = simpleCodec(PlantBlock::new);

    public PlantBlock(Properties props) {
        super(props);
    }

    public PlantBlock() {
        this(Properties.of().mapColor(MapColor.PLANT).noCollission().sound(SoundType.SWEET_BERRY_BUSH).randomTicks());
    }

    private static boolean isPeat(BlockState state) {
        return state.is(Geolosys.getInstance().REGISTRY.peat.get());
    }

    @Override
    protected @NotNull MapCodec<PlantBlock> codec() {
        return CODEC;
    }

    @Override
    public void entityInside(@NotNull BlockState state, Level level, @NotNull BlockPos pos, Entity entityIn) {
        if (entityIn instanceof LivingEntity && entityIn.getType() != EntityType.BEE) {
            entityIn.makeStuckInBlock(state, new Vec3(0.8F, 0.75D, 0.8F));
        }
    }

    @Override
    public boolean canSurvive(@NotNull BlockState state, LevelReader level, BlockPos pos) {
        return super.canSurvive(state, level, pos) || isPeat(level.getBlockState(pos.below()));
    }

    @Override
    public void randomTick(@NotNull BlockState state, ServerLevel level, BlockPos pos, @NotNull RandomSource random) {
        if (isPeat(level.getBlockState(pos.below())) && level.getRawBrightness(pos.above(), 0) >= 9 && CommonHooks.canCropGrow(level, pos, state, random.nextInt(10) == 0)) {
            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <= 1; z++) {
                    if (level.getBlockState(pos.offset(x, 0, z)).isAir() && isPeat(level.getBlockState(pos.offset(x, -1, z)))) {
                        level.setBlock(pos.offset(x, 0, z), this.defaultBlockState(), 2 | 16);
                        return;
                    }
                }
            }
        }
    }
}
