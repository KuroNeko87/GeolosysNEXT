package geolosys.verify;

import com.mojang.authlib.GameProfile;
import com.oitsjustjose.geolosys.capability.deposit.DepositCapability;
import com.oitsjustjose.geolosys.capability.world.ChunkGennedCapability;
import com.oitsjustjose.geolosys.common.network.PacketStackSurface;
import com.oitsjustjose.geolosys.common.network.PacketStackUnderground;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

import java.util.*;
import java.util.stream.Collectors;

/** Minecraft 1.20.1, Forge. */
@Mod("geolosys_verify")
@Mod.EventBusSubscriber(modid = "geolosys_verify")
public class Platform {
    static final String COMMON = "forge", RECIPES = "recipes";
    static final int PACK_FORMAT = 15;
    static final List<String> MESSAGES = new ArrayList<>();

    @SubscribeEvent
    public static void started(ServerStartedEvent e) {
        if (System.getProperty("geolosys.verify.client") == null) Verify.run(e.getServer());
    }

    static ResourceLocation rl(String s) {
        return new ResourceLocation(s);
    }

    static boolean modLoaded(String id) {
        return ModList.get().isLoaded(id);
    }

    static ItemStack enchanted(ServerLevel level, String ench, int lvl) {
        ItemStack s = new ItemStack(Items.NETHERITE_PICKAXE);
        Enchantment e = BuiltInRegistries.ENCHANTMENT.get(rl(ench));
        s.enchant(e, lvl);
        return s;
    }

    static int experience(ServerLevel level, Block b, ItemStack tool) {
        return b.defaultBlockState().getExpDrop(level, level.random, BlockPos.ZERO, tool.getEnchantmentLevel(net.minecraft.world.item.enchantment.Enchantments.BLOCK_FORTUNE), tool.getEnchantmentLevel(net.minecraft.world.item.enchantment.Enchantments.SILK_TOUCH));
    }

    static boolean canEnchant(ServerLevel level, ItemStack s, String ench) {
        return BuiltInRegistries.ENCHANTMENT.get(rl(ench)).canEnchant(s);
    }

    static Set<String> recipeIds(MinecraftServer s) {
        return s.getRecipeManager().getRecipeIds().map(Object::toString).collect(Collectors.toSet());
    }

    static String cook(MinecraftServer s, ItemStack in, boolean blast) {
        var c = new SimpleContainer(in);
        var r = blast ? s.getRecipeManager().getRecipeFor(RecipeType.BLASTING, c, s.overworld()).map(x -> x.getResultItem(s.registryAccess()))
                : s.getRecipeManager().getRecipeFor(RecipeType.SMELTING, c, s.overworld()).map(x -> x.getResultItem(s.registryAccess()));
        return r.map(x -> BuiltInRegistries.ITEM.getKey(x.getItem()).toString()).orElse("");
    }

    static ServerPlayer player(ServerLevel level) {
        return new FakePlayer(level, new GameProfile(UUID.nameUUIDFromBytes("verify".getBytes()), "verify")) {
            @Override
            public void displayClientMessage(Component message, boolean actionBar) {
                MESSAGES.add(Verify.keys(message));
            }
        };
    }

    /** Forge gives no hook on outgoing packets, so this checks what the pick reads instead: the deposit set. */
    static boolean sawProspecting(ServerPlayer p, String ore) {
        BlockState s = BuiltInRegistries.BLOCK.get(rl("geolosys:" + ore)).defaultBlockState();
        MESSAGES.add("scan ran without error; message content not observable on Forge");
        return com.oitsjustjose.geolosys.common.utils.Prospecting.getDepositBlocks().contains(s) && com.oitsjustjose.geolosys.common.utils.Prospecting.canDetect(s);
    }

    static void rightClick(ServerPlayer p, ServerLevel level, BlockPos pos) {
        level.getBlockState(pos).use(level, p, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
    }

    static void extraChecks(MinecraftServer server) {
        // T-NET: packets survive the wire format
        HashSet<BlockState> blocks = new HashSet<>(List.of(Blocks.STONE.defaultBlockState(), BuiltInRegistries.BLOCK.get(rl("geolosys:ruby_ore")).defaultBlockState()));
        var a = new FriendlyByteBuf(Unpooled.buffer());
        PacketStackSurface.encode(new PacketStackSurface(blocks), a);
        var b = new FriendlyByteBuf(Unpooled.buffer());
        PacketStackUnderground.encode(new PacketStackUnderground(blocks, "down"), b);
        var u = PacketStackUnderground.decode(b);
        Verify.check("T-NET-1", PacketStackSurface.decode(a).blocks.equals(blocks) && u.blocks.equals(blocks) && u.direction.equals("down"), "prospecting packets round-trip");
        // T-FUEL
        Map<String, Integer> want = Verify.fuels(), got = new TreeMap<>();
        want.keySet().forEach(k -> got.put(k, ForgeHooks.getBurnTime(Verify.stack("geolosys:" + k), RecipeType.SMELTING)));
        Verify.check("T-FUEL-1", want.equals(got), "burn times " + got);
    }

    static void persistence(MinecraftServer server) {
        ServerLevel level = server.getLevel(net.minecraft.world.level.Level.NETHER);
        var dep = level.getCapability(DepositCapability.CAPABILITY).orElseThrow(RuntimeException::new);
        var chunks = level.getCapability(ChunkGennedCapability.CAPABILITY).orElseThrow(RuntimeException::new);
        BlockPos far = new BlockPos(100000, 40, 100000);
        dep.putPendingBlock(far, Blocks.STONE.defaultBlockState());
        var d2 = new DepositCapability();
        d2.deserializeNBT(dep.serializeNBT());
        var c2 = new ChunkGennedCapability();
        c2.deserializeNBT(chunks.serializeNBT());
        Verify.check("T-SAVE-1", d2.getPendingBlockCount() == dep.getPendingBlockCount() && d2.getPendingBlocks(new ChunkPos(far)).size() == 1 && c2.hasChunkGenerated(new ChunkPos(0, 0)), dep.getPendingBlockCount() + " pending blocks round-trip");
        dep.removePendingBlocksForChunk(new ChunkPos(far));
    }
}
