package geolosys.verify;

import com.mojang.authlib.GameProfile;
import com.oitsjustjose.geolosys.capability.deposit.DepositCapability;
import com.oitsjustjose.geolosys.capability.world.ChunkGennedCapability;
import com.oitsjustjose.geolosys.common.Attachments;
import com.oitsjustjose.geolosys.common.network.ProspectingPayload;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

import java.nio.file.Files;
import java.util.*;
import java.util.stream.Collectors;

/** Minecraft 1.21.1, NeoForge. */
@Mod("geolosys_verify")
public class Platform {
    static final String COMMON = "c", RECIPES = "recipe";
    static final int PACK_FORMAT = 48;
    static final List<String> MESSAGES = new ArrayList<>();

    public Platform(IEventBus modBus) {
        modBus.addListener((RegisterGameTestsEvent e) -> e.register(Platform.class));
        if (System.getProperty("geolosys.verify.client") == null) NeoForge.EVENT_BUS.addListener((ServerStartedEvent e) -> Verify.run(e.getServer()));
    }

    /** The test server won't start without a registered test. The real checks run once it has started. */
    @GameTest(templateNamespace = "geolosys_verify", template = "none")
    public static void placeholder(GameTestHelper helper) {
        helper.succeed();
    }

    static ResourceLocation rl(String s) {
        return ResourceLocation.parse(s);
    }

    static boolean modLoaded(String id) {
        return ModList.get().isLoaded(id);
    }

    static ItemStack enchanted(ServerLevel level, String ench, int lvl) {
        ItemStack s = new ItemStack(Items.NETHERITE_PICKAXE);
        s.enchant(level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(ResourceKey.create(Registries.ENCHANTMENT, rl(ench))), lvl);
        return s;
    }

    static int experience(ServerLevel level, Block b, ItemStack tool) {
        return EnchantmentHelper.processBlockExperience(level, tool, b.defaultBlockState().getExpDrop(level, BlockPos.ZERO, null, null, tool));
    }

    static boolean canEnchant(ServerLevel level, ItemStack s, String ench) {
        return s.supportsEnchantment(level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(ResourceKey.create(Registries.ENCHANTMENT, rl(ench))));
    }

    static Set<String> recipeIds(MinecraftServer s) {
        return s.getRecipeManager().getRecipeIds().map(Object::toString).collect(Collectors.toSet());
    }

    static String cook(MinecraftServer s, ItemStack in, boolean blast) {
        var c = new SingleRecipeInput(in);
        var r = blast ? s.getRecipeManager().getRecipeFor(RecipeType.BLASTING, c, s.overworld()).map(x -> x.value().getResultItem(s.registryAccess()))
                : s.getRecipeManager().getRecipeFor(RecipeType.SMELTING, c, s.overworld()).map(x -> x.value().getResultItem(s.registryAccess()));
        return r.map(x -> BuiltInRegistries.ITEM.getKey(x.getItem()).toString()).orElse("");
    }

    static ServerPlayer player(ServerLevel level) {
        GameProfile profile = new GameProfile(UUID.nameUUIDFromBytes("verify".getBytes()), "verify");
        ServerPlayer p = new FakePlayer(level, profile) {
            @Override
            public void displayClientMessage(Component message, boolean actionBar) {
                MESSAGES.add(Verify.keys(message));
            }
        };
        p.connection = new ServerGamePacketListenerImpl(level.getServer(), new Connection(PacketFlow.SERVERBOUND), p, CommonListenerCookie.createInitial(profile, false)) {
            @Override
            public void send(Packet<?> packet) {
                if (packet instanceof ClientboundCustomPayloadPacket c && c.payload() instanceof ProspectingPayload msg) MESSAGES.add(msg.blocks() + " " + msg.direction());
            }

            @Override
            public void send(Packet<?> packet, PacketSendListener listener) {
                send(packet);
            }
        };
        return p;
    }

    static boolean sawProspecting(ServerPlayer p, String ore) {
        return MESSAGES.size() == 1 && MESSAGES.get(0).contains("geolosys:" + ore) && MESSAGES.get(0).contains("down");
    }

    static void rightClick(ServerPlayer p, ServerLevel level, BlockPos pos) {
        p.gameMode.useItemOn(p, level, p.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
    }

    static void extraChecks(MinecraftServer server) {
        HashSet<BlockState> blocks = new HashSet<>(List.of(Blocks.STONE.defaultBlockState(), BuiltInRegistries.BLOCK.get(rl("geolosys:ruby_ore")).defaultBlockState()));
        var a = new ProspectingPayload(blocks, Optional.empty());
        var b = new ProspectingPayload(blocks, Optional.of(Direction.DOWN));
        var buf = Unpooled.buffer();
        ProspectingPayload.CODEC.encode(buf, a);
        ProspectingPayload.CODEC.encode(buf, b);
        Verify.check("T-NET-1", ProspectingPayload.CODEC.decode(buf).equals(a) && ProspectingPayload.CODEC.decode(buf).equals(b) && !buf.isReadable(), "prospecting packets round-trip");
        Map<String, Integer> want = Verify.fuels(), got = new TreeMap<>();
        want.keySet().forEach(k -> got.put(k, Verify.stack("geolosys:" + k).getBurnTime(RecipeType.SMELTING)));
        Verify.check("T-FUEL-1", want.equals(got), "burn times " + got);
    }

    static void persistence(MinecraftServer server) throws Exception {
        ServerLevel level = server.getLevel(Level.NETHER);
        BlockPos far = new BlockPos(100000, 40, 100000);
        Attachments.deposits(level).putPendingBlock(far, Blocks.STONE.defaultBlockState());
        var file = server.getWorldPath(LevelResource.ROOT).resolve("DIM-1/data/neoforge_data_attachments.dat");
        Files.deleteIfExists(file); // a world kept from an earlier run must not count
        server.saveEverything(true, true, true);
        // written by a background thread
        for (int i = 0; i < 100 && !Files.exists(file); i++) Thread.sleep(100);
        level.getDataStorage().save();
        CompoundTag data = NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap()).getCompound("data");
        var d = new DepositCapability();
        d.deserializeNBT(data.getCompound("geolosys:deposits"));
        var c = new ChunkGennedCapability();
        c.deserializeNBT(data.getCompound("geolosys:chunks_generated"));
        Verify.check("T-SAVE-1", d.getPendingBlocks(new ChunkPos(far)).size() == 1 && c.hasChunkGenerated(new ChunkPos(0, 0)), "pending blocks and generated chunks read back from the saved world: " + data.getAllKeys());
        Attachments.deposits(level).removePendingBlocksForChunk(new ChunkPos(far));
    }
}
