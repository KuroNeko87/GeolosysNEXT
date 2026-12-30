package geolosys.verify;

import com.google.gson.JsonParser;
import com.oitsjustjose.geolosys.api.GeolosysAPI;
import com.oitsjustjose.geolosys.api.world.AbstractDeposit;
import com.oitsjustjose.geolosys.api.world.deposits.*;
import com.oitsjustjose.geolosys.common.config.CommonConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/** The checks shared by every version. Anything loader- or version-specific is in {@link Platform}. */
public final class Verify {
    private static final List<String> LINES = new ArrayList<>();
    private static int failed;

    static void run(MinecraftServer server) {
        try {
            registries();
            tools();
            drops(server.overworld());
            recipes(server);
            tags();
            deposits();
            malformed();
            interactions(server.overworld());
            Platform.extraChecks(server);
            generation(server);
            Platform.persistence(server);
        } catch (Throwable t) {
            t.printStackTrace();
            check("T-RUN", false, "stopped by " + t);
        }
        note("RESULT failed=" + failed);
        Path out = Path.of(System.getProperty("geolosys.verify.report", "verify-report.txt"));
        try (PrintWriter w = new PrintWriter(Files.newBufferedWriter(out, StandardCharsets.UTF_8))) {
            LINES.forEach(w::println);
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.flush();
        Runtime.getRuntime().halt(failed == 0 ? 0 : 1);
    }

    static void check(String id, boolean ok, String detail) {
        if (!ok) failed++;
        note((ok ? "PASS " : "FAIL ") + id + " " + detail);
    }

    static void note(String line) {
        LINES.add(line);
        System.out.println("VERIFY " + line);
    }

    static void checkEmpty(String id, String what, Collection<?> bad) {
        check(id, bad.isEmpty(), what + (bad.isEmpty() ? "" : ": " + bad));
    }

    static String id(Block b) {
        return BuiltInRegistries.BLOCK.getKey(b).toString();
    }

    static List<Block> blocks(Predicate<String> path) {
        return BuiltInRegistries.BLOCK.stream().filter(b -> {
            ResourceLocation k = BuiltInRegistries.BLOCK.getKey(b);
            return k.getNamespace().equals("geolosys") && path.test(k.getPath());
        }).toList();
    }

    static ItemStack stack(String id) {
        return new ItemStack(BuiltInRegistries.ITEM.get(Platform.rl(id)));
    }

    // T-REG: every ID a world, recipe or datapack may refer to still exists, and nothing unexpected was added
    private static void registries() throws Exception {
        Set<String> expected;
        try (var in = Verify.class.getResourceAsStream("/registry-ids.txt")) {
            expected = new TreeSet<>(new String(Objects.requireNonNull(in).readAllBytes(), StandardCharsets.UTF_8).lines().filter(s -> !s.isBlank()).toList());
        }
        Set<String> actual = new TreeSet<>();
        BuiltInRegistries.BLOCK.keySet().stream().filter(k -> k.getNamespace().equals("geolosys")).forEach(k -> actual.add("block " + k));
        BuiltInRegistries.ITEM.keySet().stream().filter(k -> k.getNamespace().equals("geolosys")).forEach(k -> actual.add("item " + k));
        BuiltInRegistries.FEATURE.keySet().stream().filter(k -> k.getNamespace().equals("geolosys")).forEach(k -> actual.add("feature " + k));
        Set<String> missing = new TreeSet<>(expected), extra = new TreeSet<>(actual);
        missing.removeAll(actual);
        extra.removeAll(expected);
        check("T-REG-1", missing.isEmpty() && extra.isEmpty(), actual.size() + " ids, missing " + missing + ", unexpected " + extra);
    }

    // T-TOOL: every ore needs a pickaxe and respects its tier
    private static void tools() {
        List<String> bad = new ArrayList<>();
        for (Block b : blocks(p -> p.endsWith("_ore"))) {
            BlockState s = b.defaultBlockState();
            boolean coalLike = id(b).contains("coal") || id(b).contains("lignite") || id(b).contains("bauxite");
            if (!new ItemStack(Items.NETHERITE_PICKAXE).isCorrectToolForDrops(s)) bad.add(id(b) + " not minable");
            if (new ItemStack(Items.DIAMOND_SHOVEL).isCorrectToolForDrops(s) && !coalLike) bad.add(id(b) + " minable with a shovel");
        }
        for (String o : List.of("iridium_ore", "deepslate_iridium_ore", "end_sheldonite_ore", "end_olivine_ore")) tier(bad, o, Items.IRON_PICKAXE, Items.DIAMOND_PICKAXE);
        for (String o : List.of("tetrahedrite_ore", "ruby_ore", "ilmenite_ore", "end_tungstate_ore")) tier(bad, o, Items.STONE_PICKAXE, Items.IRON_PICKAXE);
        for (String o : List.of("chalcopyrite_ore", "magnetite_ore", "nether_pyrite_ore")) tier(bad, o, Items.WOODEN_PICKAXE, Items.STONE_PICKAXE);
        checkEmpty("T-TOOL-1", "tool type and tier", bad);
    }

    private static void tier(List<String> bad, String ore, Item tooLow, Item enough) {
        BlockState s = BuiltInRegistries.BLOCK.get(Platform.rl("geolosys:" + ore)).defaultBlockState();
        if (new ItemStack(tooLow).isCorrectToolForDrops(s)) bad.add(ore + " minable too early");
        if (!new ItemStack(enough).isCorrectToolForDrops(s)) bad.add(ore + " needs too high a tier");
    }

    // T-LOOT: plain, Fortune, Silk Touch, samples, experience
    private static void drops(ServerLevel level) throws Exception {
        ItemStack plain = new ItemStack(Items.NETHERITE_PICKAXE);
        ItemStack fortune = Platform.enchanted(level, "fortune", 3), silk = Platform.enchanted(level, "silk_touch", 1);
        List<String> none = new ArrayList<>(), silkBad = new ArrayList<>(), fortuneBad = new ArrayList<>(), xp = new ArrayList<>();
        Map<String, Map<String, Integer>> table = new TreeMap<>();
        for (Block b : blocks(p -> p.endsWith("_ore"))) {
            var p = roll(level, b, plain);
            var f = roll(level, b, fortune);
            var s = roll(level, b, silk);
            table.put(id(b), p);
            if (p.isEmpty()) none.add(id(b));
            if (s.size() != 1 || total(s) != 1000 || !s.keySet().iterator().next().matches(".*(_ore|ancient_debris)")) silkBad.add(id(b) + s);
            if (total(f) <= total(p) && !id(b).contains("ancient_debris")) fortuneBad.add(id(b) + p + f);
            if (Platform.experience(level, b, silk) != 0) xp.add(id(b));
        }
        for (Block b : blocks(p -> p.endsWith("_sample"))) {
            var p = roll(level, b, ItemStack.EMPTY);
            table.put(id(b), p);
            if (p.isEmpty()) none.add(id(b));
        }
        checkEmpty("T-LOOT-1", table.size() + " ores and samples drop something", none);
        checkEmpty("T-LOOT-2", "Silk Touch gives exactly the ore", silkBad);
        checkEmpty("T-LOOT-3", "Fortune increases drops", fortuneBad);
        checkEmpty("T-LOOT-4", "no experience with Silk Touch", xp);
        check("T-LOOT-5", Platform.experience(level, BuiltInRegistries.BLOCK.get(Platform.rl("geolosys:ruby_ore")), plain) == 5, "ruby ore gives 5 experience");
        // the by-product table is a gameplay contract shared by all versions; 1000 rolls, so allow noise
        List<String> bad = new ArrayList<>();
        int rows = 0;
        try (var in = Verify.class.getResourceAsStream("/expected-drops.txt")) {
            for (String line : new String(Objects.requireNonNull(in).readAllBytes(), StandardCharsets.UTF_8).lines().filter(x -> !x.isBlank()).toList()) {
                rows++;
                String[] w = line.split(" ");
                Map<String, Integer> got = table.getOrDefault(w[0], Map.of());
                if (got.size() != w.length - 1) bad.add(w[0] + got);
                for (int i = 1; i < w.length; i++) {
                    String[] kv = w[i].split("=");
                    int want = Integer.parseInt(kv[1]), have = got.getOrDefault(kv[0], 0);
                    if (Math.abs(want - have) > (want == 1000 ? 0 : 80)) bad.add(w[0] + " " + kv[0] + " expected about " + want + " got " + have);
                }
            }
        }
        checkEmpty("T-LOOT-6", rows + " drop tables match the contract", bad);
    }

    static Map<String, Integer> fuels() {
        return new TreeMap<>(Map.of("anthracite_coal", 4000, "bituminous_coal", 3200, "lignite_coal", 2400, "peat_coal", 1200, "bituminous_coal_coke", 6400, "lignite_coal_coke", 4800));
    }

    static int total(Map<String, Integer> m) {
        return m.values().stream().mapToInt(i -> i).sum();
    }

    private static Map<String, Integer> roll(ServerLevel level, Block b, ItemStack tool) {
        Map<String, Integer> m = new TreeMap<>();
        for (int i = 0; i < 1000; i++)
            for (ItemStack s : Block.getDrops(b.defaultBlockState(), level, BlockPos.ZERO, null, null, tool))
                m.merge(BuiltInRegistries.ITEM.getKey(s.getItem()).toString(), s.getCount(), Integer::sum);
        return m;
    }

    // T-REC: every bundled recipe that should load has loaded, and clusters smelt to the right thing
    private static void recipes(MinecraftServer server) throws Exception {
        Set<String> loaded = Platform.recipeIds(server), missing = new TreeSet<>();
        int expected = 0;
        for (String folder : List.of("smelting", "blasting", "crafting")) {
            for (var r : server.getResourceManager().listResources(Platform.RECIPES + "/" + folder, x -> x.getPath().endsWith(".json")).keySet()) {
                if (!r.getNamespace().equals("geolosys") || r.getPath().contains("field_manual") && !Platform.modLoaded("patchouli")) continue;
                expected++;
                String key = "geolosys:" + r.getPath().substring(Platform.RECIPES.length() + 1).replace(".json", "");
                if (!loaded.contains(key)) missing.add(key);
            }
        }
        check("T-REC-1", expected > 0 && missing.isEmpty(), expected + " recipes, not loaded " + missing);
        List<String> bad = new ArrayList<>();
        Set<String> blastOnly = Set.of("chromium", "iridium", "molybdenum", "tantalum", "titanium", "tungsten", "vanadium");
        for (Item i : BuiltInRegistries.ITEM) {
            ResourceLocation k = BuiltInRegistries.ITEM.getKey(i);
            if (!k.getNamespace().equals("geolosys") || !k.getPath().endsWith("_cluster")) continue;
            String m = k.getPath().replace("_cluster", "");
            if (m.equals("osmium") || m.equals("uranium")) continue; // left to other mods, as upstream does
            if (m.equals("nether_gold")) m = "gold";
            String want = m.equals("ancient_debris") ? "netherite_scrap" : m + "_ingot";
            String blast = Platform.cook(server, new ItemStack(i), true), smelt = Platform.cook(server, new ItemStack(i), false);
            if (!blast.endsWith(":" + want) && !k.getPath().equals("nether_gold_cluster")) bad.add(k + " blasts to " + blast);
            if (blastOnly.contains(m) ? !smelt.isEmpty() : !smelt.endsWith(":" + want) && !k.getPath().equals("nether_gold_cluster")) bad.add(k + " smelts to " + smelt);
        }
        checkEmpty("T-REC-2", "cluster smelting", bad);
    }

    // T-TAG: the common tags other mods rely on
    private static void tags() {
        List<String> bad = new ArrayList<>();
        String[][] items = {{"raw_materials/titanium", "titanium_cluster"}, {"raw_materials/chrome", "chromium_cluster"}, {"raw_materials", "lead_cluster"}, {"raw_materials", "tungsten_cluster"},
                {"ingots/tungsten", "tungsten_ingot"}, {"ingots", "titanium_ingot"}, {"ingots/aluminum", "aluminum_ingot"}, {"nuggets/cobalt", "cobalt_nugget"}, {"gems/ruby", "ruby"}, {"gems/peridot", "olivine"},
                {"dusts/sulfur", "sulfur"}, {"ores/copper", "chalcopyrite_ore"}, {"ores/titanium", "deepslate_ilmenite_ore"}, {"ores/yellorium", "autunite_ore"}};
        for (String[] t : items)
            if (!stack("geolosys:" + t[1]).is(TagKey.create(Registries.ITEM, Platform.rl(Platform.COMMON + ":" + t[0])))) bad.add("item " + t[0] + " lacks " + t[1]);
        for (Block b : blocks(p -> p.endsWith("_ore")))
            if (!b.defaultBlockState().is(TagKey.create(Registries.BLOCK, Platform.rl(Platform.COMMON + ":ores")))) bad.add("ores lacks " + id(b));
        TagKey<Block> ground = TagKey.create(Registries.BLOCK, Platform.rl("geolosys:supports_sample"));
        for (Block b : List.of(Blocks.STONE, Blocks.GRASS_BLOCK, Blocks.SAND, Blocks.DEEPSLATE, Blocks.NETHERRACK, Blocks.CRIMSON_NYLIUM, Blocks.END_STONE))
            if (!b.defaultBlockState().is(ground)) bad.add("supports_sample lacks " + id(b));
        checkEmpty("T-TAG-1", "common tags", bad);
    }

    private static void deposits() {
        var all = GeolosysAPI.plutonRegistry.getOres();
        check("T-DEP-1", all.size() == 47, all.size() + " of 47 deposits loaded");
        List<String> bad = new ArrayList<>();
        var random = net.minecraft.util.RandomSource.create(1);
        for (AbstractDeposit d : all)
            for (Block rock : List.of(Blocks.STONE, Blocks.DEEPSLATE, Blocks.NETHERRACK, Blocks.END_STONE))
                for (int i = 0; i < 500; i++) {
                    BlockState o = d.getOre(rock.defaultBlockState(), random);
                    if (o != null && o.isAir()) {
                        bad.add(d + " in " + id(rock));
                        break;
                    }
                }
        checkEmpty("T-DEP-2", "no deposit places air", bad);
        Set<String> unused = new TreeSet<>(blocks(p -> p.endsWith("_sample")).stream().map(Verify::id).toList());
        all.forEach(d -> unused.removeAll(samples(d)));
        checkEmpty("T-DEP-3", "every sample block belongs to a deposit", unused);
    }

    private static Set<String> samples(AbstractDeposit d) {
        var random = net.minecraft.util.RandomSource.create(1);
        Set<String> out = new TreeSet<>();
        for (int i = 0; i < 500; i++) {
            BlockState s = d.getSample(random);
            if (s != null && id(s.getBlock()).startsWith("geolosys:")) out.add(id(s.getBlock()));
        }
        return out;
    }

    // T-BAD: broken datapacks are skipped instead of crashing or carving holes
    private static void malformed() {
        String ok = "{'blocks':{'default':[{'block':'geolosys:ruby_ore','chance':1.0}]},'samples':[],'yMin':0,'yMax':20,'size':10,'spread':4,'radius':4,'depth':2,'baseRadius':4,'chance':0.5,'generationWeight':1,'biomeTag':'#minecraft:is_overworld'}";
        List<String> bad = new ArrayList<>();
        if (dense(ok) == null) bad.add("valid deposit rejected");
        if (dense(ok.replace("'yMax':20", "'yMax':0")) != null) bad.add("empty height range accepted");
        if (dense(ok.replace("'chance':1.0", "'chance':0.7")) != null) bad.add("weights below 1 accepted");
        if (dense(ok.replace("'default'", "'minecraft:stone'")) != null) bad.add("missing default accepted");
        if (dense(ok.replace(",'size':10", "")) != null) bad.add("missing size accepted");
        if (DikeDeposit.deserialize(JsonParser.parseString(ok.replace("'yMax':20", "'yMax':3")).getAsJsonObject()) != null) bad.add("dike too short accepted");
        if (SparseDeposit.deserialize(JsonParser.parseString(ok.replace("'spread':4", "'spread':0")).getAsJsonObject()) != null) bad.add("zero spread accepted");
        AbstractDeposit unknown = dense(ok.replace("geolosys:ruby_ore", "nomod:missing"));
        if (unknown == null || unknown.getAllOres().stream().anyMatch(Objects::nonNull)) bad.add("unknown block not ignored");
        checkEmpty("T-BAD-1", "malformed deposits", bad);
    }

    private static AbstractDeposit dense(String json) {
        return DenseDeposit.deserialize(JsonParser.parseString(json).getAsJsonObject());
    }

    // T-USE: prospector's pick and samples, used by a real server-side player
    private static void interactions(ServerLevel level) {
        BlockPos base = new BlockPos(8, 100, 8);
        level.getChunk(base);
        ServerPlayer player = Platform.player(level);
        player.setPos(8.5, 102, 8.5);
        ItemStack pick = stack("geolosys:prospectors_pick");
        player.setItemInHand(InteractionHand.MAIN_HAND, pick);
        level.setBlock(base, Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(base.below(3), BuiltInRegistries.BLOCK.get(Platform.rl("geolosys:ruby_ore")).defaultBlockState(), 3);
        Platform.MESSAGES.clear();
        pick.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(base), Direction.UP, base, false)));
        check("T-USE-1", Platform.sawProspecting(player, "ruby_ore"), "pick reports ruby ore 3 blocks down: " + Platform.MESSAGES);

        BlockPos s = base.east(3);
        BlockState sample = BuiltInRegistries.BLOCK.get(Platform.rl("geolosys:ruby_ore_sample")).defaultBlockState();
        level.setBlock(s.below(), Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(s, sample, 3);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        Platform.rightClick(player, level, s);
        check("T-USE-2", level.getBlockState(s).isAir(), "right-click collects a sample");
        level.setBlock(s, sample, 3);
        level.setBlock(s.below(), Blocks.AIR.defaultBlockState(), 3);
        check("T-USE-3", level.getBlockState(s).isAir(), "sample breaks without support");
        level.setBlock(s.below(), Blocks.WATER.defaultBlockState(), 3);
        level.setBlock(base, Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(base.below(3), Blocks.AIR.defaultBlockState(), 3);
    }

    // T-GEN: real chunks. Coverage forces a deposit in every chunk; density uses the shipped defaults
    private static void generation(MinecraftServer server) {
        double skip = CommonConfig.CHUNK_SKIP_CHANCE.get();
        check("T-GEN-0", skip == 0.84, "default chunkSkipChance " + skip);
        Map<String, Integer> seen = new TreeMap<>();
        CommonConfig.CHUNK_SKIP_CHANCE.set(0.0);
        try {
            for (String d : List.of("plains", "meadow", "snowy_taiga", "savanna", "desert", "ocean", "swamp")) count(server, "geolosys_verify:" + d, 8, 0).forEach((k, v) -> seen.merge(k, v, Integer::sum));
            count(server, "minecraft:the_nether", 8, 0).forEach((k, v) -> seen.merge(k, v, Integer::sum));
            count(server, "minecraft:the_end", 10, 100).forEach((k, v) -> seen.merge(k, v, Integer::sum));
        } finally {
            CommonConfig.CHUNK_SKIP_CHANCE.set(skip);
        }
        List<String> never = new ArrayList<>(), noSample = new ArrayList<>();
        for (AbstractDeposit d : GeolosysAPI.plutonRegistry.getOres()) {
            Set<String> ores = d.getAllOres().stream().filter(Objects::nonNull).map(x -> id(x.getBlock())).filter(x -> x.startsWith("geolosys")).collect(Collectors.toCollection(TreeSet::new));
            if (!ores.isEmpty() && ores.stream().noneMatch(seen::containsKey)) never.add(ores.toString());
            Set<String> samples = samples(d);
            if (!samples.isEmpty() && samples.stream().noneMatch(seen::containsKey)) noSample.add(samples.toString());
        }
        Set<String> single = new TreeSet<>();
        for (Block b : blocks(p -> p.endsWith("_ore") && !p.startsWith("deepslate_"))) {
            String k = id(b), deep = k.replace("geolosys:", "geolosys:deepslate_");
            if (!seen.containsKey(k) && !seen.containsKey(deep)) single.add(k);
        }
        checkEmpty("T-GEN-1", "every deposit generates", never);
        checkEmpty("T-GEN-2", "every ore generates", single);
        checkEmpty("T-GEN-3", "every deposit leaves samples on the surface", noSample);
        for (String[] w : new String[][]{{"geolosys_verify:overworld", "14", "20", "25", "160"}, {"minecraft:the_nether", "14", "200", "5", "50"}, {"minecraft:the_end", "14", "200", "3", "50"}}) {
            int r = Integer.parseInt(w[1]);
            var c = count(server, w[0], r, Integer.parseInt(w[2]));
            int ores = c.entrySet().stream().filter(e -> e.getKey().endsWith("_ore")).mapToInt(Map.Entry::getValue).sum();
            int chunks = (2 * r - 2) * (2 * r - 2);
            double per = (double) ores / chunks;
            check("T-GEN-4", per >= Integer.parseInt(w[3]) && per <= Integer.parseInt(w[4]), String.format(Locale.ROOT, "%s %.1f ore per chunk over %d chunks", w[0], per, chunks));
            note("DATA " + w[0] + " " + c);
        }
    }

    private static Map<String, Integer> count(MinecraftServer server, String dim, int r, int offset) {
        ServerLevel level = server.getLevel(net.minecraft.resources.ResourceKey.create(Registries.DIMENSION, Platform.rl(dim)));
        for (int x = -r; x < r; x++) for (int z = -r; z < r; z++) level.getChunk(offset + x, z);
        Map<String, Integer> c = new TreeMap<>();
        for (int x = -r + 1; x < r - 1; x++)
            for (int z = -r + 1; z < r - 1; z++)
                for (var section : level.getChunk(offset + x, z).getSections())
                    if (!section.hasOnlyAir()) section.getStates().count((s, n) -> {
                        String k = id(s.getBlock());
                        if (k.startsWith("geolosys")) c.merge(k, n, Integer::sum);
                    });
        return c;
    }
}
