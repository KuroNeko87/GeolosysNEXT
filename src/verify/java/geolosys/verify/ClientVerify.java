package geolosys.verify;

import com.oitsjustjose.geolosys.common.items.ProPickItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.File;
import java.util.*;

/** Starts the real client, checks every model and name, takes pictures and quits. Only with -Dgeolosys.verify.client=folder. */
@Mod.EventBusSubscriber(modid = "geolosys_verify", value = Dist.CLIENT)
public class ClientVerify {
    private static final String OUT = System.getProperty("geolosys.verify.client");
    private int ticks = -1;
    private boolean started;

    private static final ClientVerify INSTANCE = new ClientVerify();

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent e) {
        if (OUT != null && e.phase == TickEvent.Phase.END) INSTANCE.tick(Minecraft.getInstance());
    }

    private void tick(Minecraft mc) {
        if (!started && mc.screen instanceof TitleScreen && mc.getOverlay() == null) {
            started = true;
            models(mc);
            mc.setScreen(new Sheet());
            ticks = -40;
        } else if (started) {
            ticks++;
            try {
                step(mc);
            } catch (Throwable t) {
                t.printStackTrace();
                Verify.check("T-CLIENT-RUN", false, t.toString());
                finish();
            }
        }
    }

    private void step(Minecraft mc) throws Exception {
        if (ticks == -20) shot(mc, "items");
        if (ticks == -10) {
            mc.createWorldOpenFlows().createFreshLevel("verify", new LevelSettings("verify", GameType.CREATIVE, false, Difficulty.PEACEFUL, true, new GameRules(), WorldDataConfiguration.DEFAULT),
                    new WorldOptions(1, false, false), ra -> ra.registryOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).createWorldDimensions());
        }
        if (ticks > 0 && (mc.player == null || mc.level == null || mc.screen != null && ticks < 60)) ticks = 0;
        if (ticks == 60) mc.getSingleplayerServer().execute(() -> scene(mc.getSingleplayerServer().getPlayerList().getPlayers().get(0)));
        if (ticks == 160) shot(mc, "ores");
        if (ticks == 165) view(mc, 0.5, -48, -7, 0, 38);
        if (ticks == 200) shot(mc, "samples");
        if (ticks == 210) mc.getSingleplayerServer().execute(() -> {
            ServerPlayer p = mc.getSingleplayerServer().getPlayerList().getPlayers().get(0);
            BlockPos rock = new BlockPos(0, -40, 40);
            p.serverLevel().setBlock(rock, Blocks.STONE.defaultBlockState(), 3);
            p.serverLevel().setBlock(rock.below(3), BuiltInRegistries.BLOCK.get(Platform.rl("geolosys:ruby_ore")).defaultBlockState(), 3);
            ItemStack pick = p.getMainHandItem();
            pick.useOn(new net.minecraft.world.item.context.UseOnContext(p, InteractionHand.MAIN_HAND, new net.minecraft.world.phys.BlockHitResult(rock.getCenter(), Direction.UP, rock, false)));
        });
        if (ticks == 225) {
            var f = net.minecraft.client.gui.Gui.class.getDeclaredField("overlayMessageString");
            f.setAccessible(true);
            Component msg = (Component) f.get(mc.gui);
            String text = msg == null ? "" : msg.getString();
            Verify.check("T-CLIENT-3", text.contains("Ruby") && text.contains("down"), "client shows: " + text);
            Verify.check("T-CLIENT-4", mc.player.getMainHandItem().getItem() instanceof ProPickItem, "pick in hand for the depth display picture");
            // tags only exist once a world is loaded
            boolean before = mc.options.advancedItemTooltips;
            mc.options.advancedItemTooltips = true;
            String tip = new net.minecraft.world.item.ItemStack(BuiltInRegistries.ITEM.get(Platform.rl("geolosys:tin_ingot"))).getTooltipLines(mc.player, net.minecraft.world.item.TooltipFlag.Default.ADVANCED).stream().map(net.minecraft.network.chat.Component::getString).toList().toString();
            mc.options.advancedItemTooltips = before;
            Verify.check("T-CLIENT-6", tip.contains("#forge:ingots/tin"), "advanced tooltip lists tags: " + tip);
            shot(mc, "pick");
        }
        if (ticks == 230) mc.getSingleplayerServer().execute(() -> {
            // the signal is sent as a translatable message, so this checks what a player really reads
            ServerPlayer p = mc.getSingleplayerServer().getPlayerList().getPlayers().get(0);
            BlockPos rock = new BlockPos(8, -40, 72);
            p.serverLevel().setBlock(rock, Blocks.STONE.defaultBlockState(), 3);
            for (int i = 0; i < 100; i++) p.serverLevel().setBlock(rock.offset(16 + i % 5, 40 + i / 25, i / 5 % 5), BuiltInRegistries.BLOCK.get(Platform.rl("geolosys:ruby_ore")).defaultBlockState(), 3);
            ItemStack pick = Verify.stack("geolosys:golden_prospectors_pick");
            p.setItemInHand(InteractionHand.MAIN_HAND, pick);
            pick.useOn(new net.minecraft.world.item.context.UseOnContext(p, InteractionHand.MAIN_HAND, new net.minecraft.world.phys.BlockHitResult(rock.getCenter(), Direction.UP, rock, false)));
        });
        if (ticks == 245) {
            var f = net.minecraft.client.gui.Gui.class.getDeclaredField("overlayMessageString");
            f.setAccessible(true);
            String text = ((Component) f.get(mc.gui)).getString();
            Verify.check("T-CLIENT-5", text.equals("Strong signal to the east, above you"), "client shows: " + text);
            shot(mc, "signal");
        }
        if (ticks == 255) finish();
    }

    private static void finish() {
        Verify.note("CLIENT-DONE");
        Runtime.getRuntime().halt(0);
    }

    private static void view(Minecraft mc, double x, double y, double z, float yaw, float pitch) {
        var s = mc.getSingleplayerServer();
        s.execute(() -> {
            ServerPlayer p = s.getPlayerList().getPlayers().get(0);
            p.teleportTo(p.serverLevel(), x, y, z, yaw, pitch);
        });
    }

    private static void scene(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        level.setDayTime(6000);
        p.getAbilities().flying = true;
        p.onUpdateAbilities();
        p.setItemInHand(InteractionHand.MAIN_HAND, Verify.stack("geolosys:prospectors_pick"));
        for (int x = -12; x <= 12; x++) for (int z = -8; z <= 6; z++) level.setBlock(new BlockPos(x, -53, z), Blocks.GRASS_BLOCK.defaultBlockState(), 3);
        List<Block> ores = Verify.blocks(n -> n.endsWith("_ore")), samples = Verify.blocks(n -> n.endsWith("_sample") || n.equals("peat"));
        for (int i = 0; i < ores.size(); i++) level.setBlock(new BlockPos(9 - i % 18, -52 + i / 18, 5), ores.get(i).defaultBlockState(), 3);
        for (int i = 0; i < samples.size(); i++) level.setBlock(new BlockPos(9 - (i % 10) * 2, -52, 3 - (i / 10)), samples.get(i).defaultBlockState(), 3);
        p.teleportTo(level, 0.5, -51.5, -7, 0, 0);
    }

    private static void models(Minecraft mc) {
        BakedModel missing = mc.getModelManager().getMissingModel();
        List<String> bad = new ArrayList<>(), names = new ArrayList<>();
        int n = 0;
        RandomSource random = RandomSource.create(1);
        for (Block b : Verify.blocks(x -> true))
            for (BlockState s : b.getStateDefinition().getPossibleStates()) {
                n++;
                BakedModel m = mc.getModelManager().getModel(BlockModelShaper.stateToModelLocation(s));
                if (m == missing || broken(m, s, random)) bad.add(s.toString());
                if (!I18n.exists(b.getDescriptionId())) names.add(b.getDescriptionId());
            }
        for (Item i : BuiltInRegistries.ITEM)
            if (BuiltInRegistries.ITEM.getKey(i).getNamespace().equals("geolosys")) {
                n++;
                BakedModel m = mc.getItemRenderer().getItemModelShaper().getItemModel(i);
                if (m == null || m == missing || broken(m, null, random)) bad.add("item " + i);
                if (!I18n.exists(i.getDescriptionId())) names.add(i.getDescriptionId());
            }
        Verify.checkEmpty("T-CLIENT-1", n + " block states and items have a model and textures", bad);
        Verify.checkEmpty("T-CLIENT-2", "every block and item has an English name", names);
    }

    private static boolean broken(BakedModel m, BlockState s, RandomSource random) {
        for (int d = -1; d < 6; d++)
            for (var q : m.getQuads(s, d < 0 ? null : Direction.from3DDataValue(d), random))
                if (q.getSprite().contents().name().equals(MissingTextureAtlasSprite.getLocation())) return true;
        return false;
    }

    private static void shot(Minecraft mc, String name) throws Exception {
        try (var image = Screenshot.takeScreenshot(mc.getMainRenderTarget())) {
            File f = new File(OUT, name + ".png");
            f.getParentFile().mkdirs();
            image.writeToFile(f);
        }
    }

    /** Every item and block of the mod as shown in an inventory. */
    private static class Sheet extends Screen {
        Sheet() {
            super(Component.literal("Geolosys"));
        }

        @Override
        public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
            g.fill(0, 0, width, height, 0xFF8B8B8B);
            int i = 0;
            for (Item item : BuiltInRegistries.ITEM)
                if (BuiltInRegistries.ITEM.getKey(item).getNamespace().equals("geolosys")) {
                    int perRow = width / 19;
                    g.renderItem(new ItemStack(item), 2 + (i % perRow) * 19, 2 + (i / perRow) * 19);
                    i++;
                }
        }
    }
}
