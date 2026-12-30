package com.oitsjustjose.geolosys.common.items;

import com.oitsjustjose.geolosys.common.network.ProspectingPayload;
import com.oitsjustjose.geolosys.common.config.CommonConfig;
import com.oitsjustjose.geolosys.common.utils.OreSignal;
import com.oitsjustjose.geolosys.common.utils.Prospecting;
import com.oitsjustjose.geolosys.common.utils.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;

/**
 * Names the ores right behind the clicked block. If there are none, tells roughly how much ore the surrounding chunk
 * holds and how deep, without naming it: the samples on the surface are for that.
 */
public class ProPickItem extends Item {
    private final ProPickTier tier;

    public ProPickItem(ProPickTier tier) {
        super(CommonConfig.PICKS_WEAR_OUT.get() ? new Item.Properties().durability(tier.durability()) : new Item.Properties().stacksTo(1));
        this.tier = tier;
    }

    @Override
    public @NotNull InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }

        if (player.isCrouching()) {
            return InteractionResult.CONSUME;
        }

        player.swing(context.getHand());
        if (context.getLevel() instanceof ServerLevel level && player instanceof ServerPlayer serverPlayer) {
            BlockPos pos = context.getClickedPos();
            Direction inward = context.getClickedFace().getOpposite();
            HashSet<BlockState> found = scanClose(level, pos, inward);
            if (!found.isEmpty()) {
                PacketDistributor.sendToPlayer(serverPlayer, new ProspectingPayload(found, Optional.of(inward)));
                level.playSound(null, pos, SoundEvents.ANVIL_PLACE, SoundSource.PLAYERS, 0.15F, 2F);
            } else {
                scanChunks(level, pos, serverPlayer);
            }

            if (!player.isCreative()) {
                context.getItemInHand().hurtAndBreak(1, player, LivingEntity.getSlotForHand(context.getHand()));
            }
        }
        return InteractionResult.CONSUME;
    }

    private HashSet<BlockState> scanClose(Level level, BlockPos pos, Direction inward) {
        HashSet<BlockState> found = new HashSet<>();
        HashSet<BlockState> depositBlocks = Prospecting.getDepositBlocks();
        int side = this.tier.width() / 2;
        // A box reaching inward from the clicked block and to every side of it
        BlockPos far = pos.relative(inward, this.tier.range());
        int x = inward.getAxis() == Direction.Axis.X ? 0 : side;
        int y = inward.getAxis() == Direction.Axis.Y ? 0 : side;
        int z = inward.getAxis() == Direction.Axis.Z ? 0 : side;

        BlockPos.betweenClosedStream(
                Math.min(pos.getX(), far.getX()) - x, Math.min(pos.getY(), far.getY()) - y, Math.min(pos.getZ(), far.getZ()) - z,
                Math.max(pos.getX(), far.getX()) + x, Math.max(pos.getY(), far.getY()) + y, Math.max(pos.getZ(), far.getZ()) + z
        ).filter(level::isLoaded).forEach(p -> {
            BlockState state = level.getBlockState(p);
            if (depositBlocks.contains(state) && Prospecting.canDetect(state)) {
                found.add(state);
            }
        });
        return found;
    }

    private void scanChunks(ServerLevel level, BlockPos pos, ServerPlayer player) {
        OreSignal signal = OreSignal.strongest(level, pos, this.tier.chunkRadius());
        if (signal == null) {
            player.displayClientMessage(Utils.tryTranslate("geolosys.pro_pick.tooltip.nonefound_surface"), true);
        } else if (CommonConfig.CHUNK_SCAN_NAMES_ORES.get()) {
            PacketDistributor.sendToPlayer(player, new ProspectingPayload(signal.ores(), Optional.empty()));
        } else {
            player.displayClientMessage(signal.describe(pos), true);
        }
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        int chunks = this.tier.chunkRadius() * 2 + 1;
        tooltip.add(Component.translatable("geolosys.pro_pick.tooltip.close", this.tier.range(), this.tier.width(), this.tier.width()).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("geolosys.pro_pick.tooltip.chunks", chunks, chunks).withStyle(ChatFormatting.GRAY));
    }

    @Override
    public boolean isValidRepairItem(@NotNull ItemStack stack, @NotNull ItemStack repair) {
        return repair.is(TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "ingots/" + this.tier.metal)));
    }

    @Override
    public int getEnchantmentValue() {
        return this.tier.enchantability;
    }

    @Override
    public boolean supportsEnchantment(@NotNull ItemStack stack, @NotNull Holder<Enchantment> enchantment) {
        // Mending would remove the only drawback of the gold pick
        return (this.tier != ProPickTier.GOLD || !enchantment.is(Enchantments.MENDING)) && super.supportsEnchantment(stack, enchantment);
    }
}
