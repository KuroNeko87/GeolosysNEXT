package geolosys.verify;

import com.google.gson.JsonParser;
import com.oitsjustjose.geolosys.api.GeolosysAPI;
import com.oitsjustjose.geolosys.api.world.AbstractDeposit;
import com.oitsjustjose.geolosys.api.world.deposits.*;
import com.oitsjustjose.geolosys.common.config.CommonConfig;
import com.oitsjustjose.geolosys.common.data.WorldGenDataLoader;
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
    /** Vanilla ores seen in all generated chunks. */
    private static final Map<String, Integer> VANILLA = new TreeMap<>();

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
            picks(server.overworld());
            Platform.extraChecks(server);
            growth(server.overworld());
            datapacks(server);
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
        note("DATA drops " + table);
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
        List<String> count = new ArrayList<>();
        for (AbstractDeposit d : all) {
            int n = d instanceof DenseDeposit x ? x.getSampleCount() : d instanceof SparseDeposit x ? x.getSampleCount() : d instanceof DikeDeposit x ? x.getSampleCount() : d instanceof LayerDeposit x ? x.getSampleCount() : 3;
            if (n < 3 || n > 30) count.add(d + " leaves " + n);
            if (samples(d).contains("geolosys:nickel_ore_sample") && n != 8) count.add("nickel leaves " + n);
            if (samples(d).contains("geolosys:sheldonite_ore_sample") && n != 4) count.add("sheldonite leaves " + n);
        }
        checkEmpty("T-DEP-4", "sample counts follow deposit size", count);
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

    // T-DATA: what a pack maker does: install the example, make mistakes, take everything out again
    private static void datapacks(MinecraftServer server) throws Exception {
        Path packs = server.getWorldPath(net.minecraft.world.level.storage.LevelResource.DATAPACK_DIR);
        Files.createDirectories(packs);
        Path example;
        try (var list = Files.list(Path.of("../../examples"))) {
            example = list.filter(p -> p.toString().endsWith(".zip")).findFirst().orElseThrow();
        }
        String zip = example.getFileName().toString();
        Files.copy(example, packs.resolve(zip), StandardCopyOption.REPLACE_EXISTING);
        List<String> bad = new ArrayList<>();

        String log = reload(server, zip);
        var loaded = WorldGenDataLoader.getLoaded();
        if (loaded.size() != 47) bad.add(loaded.size() + " deposits, expected 47 - 1 + 1");
        if (!loaded.containsKey(Platform.rl("example:frozen_sapphire"))) bad.add("new deposit missing");
        if (loaded.containsKey(Platform.rl("geolosys:stone/diorite"))) bad.add("diorite not turned off");
        if (loaded.containsKey(Platform.rl("example:create_zinc"))) bad.add("deposit for a missing mod loaded");
        if (loaded.get(Platform.rl("geolosys:ore/titanium")).getGenerationWeight() != 4) bad.add("titanium not changed");
        if (!log.contains("Loaded 47 deposits, 2 turned off, 0 skipped")) bad.add("summary missing in " + log);
        if (log.contains("never generates") || log.contains("Skipped deposit")) bad.add("unexpected warning: " + log);
        checkEmpty("T-DATA-1", "example pack: change, add, turn off, optional mod", bad);

        double skip = CommonConfig.CHUNK_SKIP_CHANCE.get();
        CommonConfig.CHUNK_SKIP_CHANCE.set(0.0);
        Map<String, Integer> cold = count(server, "geolosys_verify:snowy_taiga", 6, 300);
        CommonConfig.CHUNK_SKIP_CHANCE.set(skip);
        check("T-DATA-2", cold.getOrDefault("geolosys:sapphire_ore", 0) + cold.getOrDefault("geolosys:deepslate_sapphire_ore", 0) > 0 && cold.containsKey("geolosys:sapphire_ore_sample"), "the example's new deposit generates with samples in snowy taiga");

        bad.clear();
        String ok = "{'type':'geolosys:deposit_dense','config':{'blocks':{'default':[{'block':'geolosys:ruby_ore','chance':1.0}]},'samples':[],'yMin':0,'yMax':20,'size':10,'generationWeight':1,'biomeTag':'#minecraft:is_overworld'}}";
        // file name, content, what the log must say next to the file name
        String[][] files = {
                {"no_size", ok.replace("'size':10,", ""), "\"size\" is missing"},
                {"word_size", ok.replace("'size':10", "'size':'big'"), "\"size\" must be a whole number, but is \"big\""},
                {"chances", ok.replace("1.0", "0.7"), "must add up to 1, but add up to 0.7"},
                {"height", ok.replace("'yMax':20", "'yMax':0"), "\"yMax\" (0) must be at least 1 above \"yMin\" (0)"},
                {"weight", ok.replace("'generationWeight':1", "'generationWeight':-1"), "\"generationWeight\" must be 0 or more"},
                {"type", ok.replace("deposit_dense", "deposit_big"), "unknown \"type\" geolosys:deposit_big"},
                {"list", "[1]", "must be one {...} block"},
                {"no_config", "{'type':'geolosys:deposit_dense'}", "\"config\" is missing"},
                {"enabled", "{'enabled':'nope'}", "\"enabled\" must be true or false"},
                {"unknown_block", ok.replace("ruby_ore", "rubby_ore"), "Ignoring unknown block geolosys:rubby_ore in deposit broken:unknown_block"},
                {"biome", ok.replace("is_overworld", "is_overwold"), "never generates: no biome has the tag #minecraft:is_overwold"},
                {"rounding", ok.replace("[{'block':'geolosys:ruby_ore','chance':1.0}]", "[{'block':'geolosys:ruby_ore','chance':0.1},{'block':'geolosys:topaz_x','chance':0.2},{'block':null,'chance':0.7}]").replace("geolosys:topaz_x", "geolosys:sapphire_ore"), null},
                {"short_key", ok.replace("'default'", "'deepslate':[{'block':'geolosys:sapphire_ore','chance':1.0}],'default'"), null}};
        Path broken = packs.resolve("broken");
        Files.createDirectories(broken.resolve("data/broken/deposits"));
        Files.writeString(broken.resolve("pack.mcmeta"), "{\"pack\":{\"description\":\"broken\",\"pack_format\":" + Platform.PACK_FORMAT + "}}");
        for (String[] f : files) Files.writeString(broken.resolve("data/broken/deposits/" + f[0] + ".json"), f[1].replace('\'', '"'));
        log = reload(server, "broken");
        loaded = WorldGenDataLoader.getLoaded();
        for (String[] f : files) {
            if (f[2] == null ? log.contains("broken:" + f[0]) : log.lines().noneMatch(l -> l.contains("broken:" + f[0]) && l.contains(f[2]))) bad.add(f[0]);
        }
        if (loaded.size() != 47 + 4) bad.add(loaded.size() + " deposits, expected 47 + 4 usable ones");
        AbstractDeposit key = loaded.get(Platform.rl("broken:short_key"));
        if (key == null || !id(key.getOre(Blocks.DEEPSLATE.defaultBlockState(), net.minecraft.util.RandomSource.create(1)).getBlock()).endsWith("sapphire_ore")) bad.add("short rock name ignored");
        checkEmpty("T-DATA-3", files.length - 2 + " mistakes are named with file and field, nothing else is affected", bad.isEmpty() ? bad : List.of(bad, log));

        log = reload(server);
        loaded = WorldGenDataLoader.getLoaded();
        check("T-DATA-4", loaded.size() == 47 && loaded.get(Platform.rl("geolosys:ore/titanium")).getGenerationWeight() == 1 && log.contains("Loaded 47 deposits, 0 turned off, 0 skipped"), "removing the packs restores the defaults");
    }

    /** Does what /reload does with exactly these packs added, and returns this mod's log lines. */
    private static String reload(MinecraftServer server, String... packs) {
        List<String> lines = Collections.synchronizedList(new ArrayList<>());
        var logger = (org.apache.logging.log4j.core.Logger) org.apache.logging.log4j.LogManager.getRootLogger();
        var appender = new org.apache.logging.log4j.core.appender.AbstractAppender("verify", null, null, true, org.apache.logging.log4j.core.config.Property.EMPTY_ARRAY) {
            @Override
            public void append(org.apache.logging.log4j.core.LogEvent e) {
                // what a pack maker sees in latest.log, not the debug messages of a development run
                if (e.getLoggerName().contains("geolosys") && e.getLevel().isMoreSpecificThan(org.apache.logging.log4j.Level.INFO)) lines.add(e.getMessage().getFormattedMessage());
            }
        };
        appender.start();
        logger.addAppender(appender);
        try {
            var repository = server.getPackRepository();
            repository.reload();
            List<String> selected = new ArrayList<>(repository.getSelectedIds());
            selected.removeIf(p -> p.startsWith("file/"));
            for (String p : packs) selected.add("file/" + p);
            var done = server.reloadResources(selected);
            server.managedBlock(done::isDone);
            done.join();
        } finally {
            logger.removeAppender(appender);
        }
        return String.join("\n", lines);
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

    // T-PICK: the three picks: uses, reach, chunk signal, repair and enchantments
    private static void picks(ServerLevel level) {
        ItemStack copper = stack("geolosys:copper_prospectors_pick"), iron = stack("geolosys:prospectors_pick"), gold = stack("geolosys:golden_prospectors_pick");
        check("T-PICK-1", copper.getMaxDamage() == 190 && iron.getMaxDamage() == 250 && gold.getMaxDamage() == 32, "uses " + copper.getMaxDamage() + ", " + iron.getMaxDamage() + ", " + gold.getMaxDamage());

        ServerPlayer player = Platform.player(level);
        // far from other checks, in the middle of a chunk
        BlockPos rock = new BlockPos(1000 * 16 + 8, 60, 1000 * 16 + 8);
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) level.getChunk(1000 + x, 1000 + z);
        // no natural ore may disturb the measurements
        for (int x = -2; x <= 2; x++)
            for (int z = -2; z <= 2; z++)
                for (var section : level.getChunk(1000 + x, 1000 + z).getSections())
                    if (section.maybeHas(b -> id(b.getBlock()).startsWith("geolosys:")))
                        for (int i = 0; i < 4096; i++)
                            if (id(section.getBlockState(i & 15, i >> 8, i >> 4 & 15).getBlock()).startsWith("geolosys:")) section.setBlockState(i & 15, i >> 8, i >> 4 & 15, Blocks.STONE.defaultBlockState());
        level.setBlock(rock, Blocks.STONE.defaultBlockState(), 2);
        List<String> bad = new ArrayList<>();
        // straight down: copper reaches 8, iron and gold 12
        near(bad, player, level, rock, copper, rock.below(8), true);
        near(bad, player, level, rock, copper, rock.below(9), false);
        near(bad, player, level, rock, iron, rock.below(12), true);
        near(bad, player, level, rock, iron, rock.below(13), false);
        near(bad, player, level, rock, gold, rock.below(12), true);
        // to the side: 5 wide is 2 each way, 9 wide is 4 each way
        near(bad, player, level, rock, iron, rock.offset(2, -3, 0), true);
        near(bad, player, level, rock, iron, rock.offset(3, -3, 0), false);
        near(bad, player, level, rock, gold, rock.offset(-4, -3, 4), true);
        near(bad, player, level, rock, gold, rock.offset(5, -3, 0), false);
        near(bad, player, level, rock, iron, rock.above(1), false);
        checkEmpty("T-PICK-2", "close scan reach", bad);

        bad.clear();
        expect(bad, use(player, level, rock, gold), "nonefound_surface");
        ore(level, rock.offset(4, -40, 4), 10, true);
        expect(bad, use(player, level, rock, iron), "signal.here", "strength.faint", "depth.below");
        ore(level, rock.offset(4, -40, 4), 10, false);
        ore(level, rock.offset(4, -110, 4), 40, true);
        expect(bad, use(player, level, rock, copper), "signal.here", "strength.moderate", "depth.deep");
        // more ore one chunk to the north-east: only gold notices
        ore(level, rock.offset(16, -40, -16), 100, true);
        expect(bad, use(player, level, rock, iron), "signal.here", "strength.moderate");
        expect(bad, use(player, level, rock, gold), "signal.away", "strength.strong", "direction.northeast", "depth.below");
        ore(level, rock.offset(16, -40, -16), 100, false);
        // two chunks away is out of reach
        ore(level, rock.offset(4, -110, 4), 40, false);
        ore(level, rock.offset(32, -40, 0), 100, true);
        expect(bad, use(player, level, rock, gold), "nonefound_surface");
        ore(level, rock.offset(32, -40, 0), 100, false);
        ore(level, rock.offset(4, -40, 4), 10, true);
        // writing the file makes the loader read it again in the background, which can undo the change once
        String named = "signal";
        for (int i = 0; i < 20 && named.contains("signal"); i++) {
            CommonConfig.CHUNK_SCAN_NAMES_ORES.set(true);
            named = use(player, level, rock, iron);
        }
        CommonConfig.CHUNK_SCAN_NAMES_ORES.set(false);
        if (named.contains("signal")) bad.add("chunkScanNamesOres ignored: " + named);
        ore(level, rock.offset(4, -40, 4), 10, false);
        checkEmpty("T-PICK-3", "chunk signal: strength, depth, direction, reach, never the name", bad);

        gold = stack("geolosys:golden_prospectors_pick");
        for (int i = 0; i < 31; i++) use(player, level, rock, gold);
        boolean lasted = !gold.isEmpty() && gold.getDamageValue() == 31;
        use(player, level, rock, gold);
        check("T-PICK-4", lasted && gold.isEmpty(), "a gold pick breaks on use 32");

        bad.clear();
        for (String[] r : new String[][]{{"copper_prospectors_pick", "minecraft:copper_ingot"}, {"prospectors_pick", "minecraft:iron_ingot"}, {"golden_prospectors_pick", "minecraft:gold_ingot"}}) {
            ItemStack p = stack("geolosys:" + r[0]);
            if (!p.getItem().isValidRepairItem(p, stack(r[1]))) bad.add(r[0] + " not repaired by " + r[1]);
            if (p.getItem().isValidRepairItem(p, new ItemStack(Items.DIAMOND))) bad.add(r[0] + " repaired by diamond");
            if (!Platform.canEnchant(level, p, "unbreaking")) bad.add(r[0] + " refuses Unbreaking");
            if (Platform.canEnchant(level, p, "mending") == r[0].startsWith("golden")) bad.add(r[0] + " Mending is wrong");
        }
        checkEmpty("T-PICK-5", "repair, Unbreaking and Mending", bad);
    }

    private static void near(List<String> bad, ServerPlayer player, ServerLevel level, BlockPos rock, ItemStack pick, BlockPos ore, boolean found) {
        level.setBlock(ore, BuiltInRegistries.BLOCK.get(Platform.rl("geolosys:ruby_ore")).defaultBlockState(), 2);
        String m = use(player, level, rock, pick);
        // a hit in the close scan is a named report, a miss falls back to the chunk signal
        if (m.contains("signal") == found) bad.add(pick.getItem() + " ore at " + ore.subtract(rock) + ": " + m);
        level.setBlock(ore, Blocks.AIR.defaultBlockState(), 2);
    }

    /** Fills or clears a block of ore, 4 wide and long. */
    private static void ore(ServerLevel level, BlockPos from, int count, boolean place) {
        BlockState s = place ? BuiltInRegistries.BLOCK.get(Platform.rl("geolosys:ruby_ore")).defaultBlockState() : Blocks.AIR.defaultBlockState();
        for (int i = 0; i < count; i++) level.setBlock(from.offset(i % 2, i / 4, i / 2 % 2), s, 2);
    }

    private static void expect(List<String> bad, String message, String... parts) {
        for (String p : parts) if (!message.contains(p)) bad.add("expected " + p + " in " + message);
        if (message.contains("ruby")) bad.add("names the ore: " + message);
    }

    private static String use(ServerPlayer player, ServerLevel level, BlockPos rock, ItemStack pick) {
        Platform.MESSAGES.clear();
        player.setItemInHand(InteractionHand.MAIN_HAND, pick);
        pick.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(rock), Direction.UP, rock, false)));
        return Platform.MESSAGES.toString();
    }

    /** A message the player saw, written as translation keys. */
    static String keys(net.minecraft.network.chat.Component c) {
        if (c.getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents t) {
            StringBuilder b = new StringBuilder(t.getKey());
            for (Object o : t.getArgs()) b.append(' ').append(o instanceof net.minecraft.network.chat.Component x ? keys(x) : o);
            return b.toString();
        }
        return c.getString();
    }

    // T-GROW: rhododendron spreads on peat, and only there
    private static void growth(ServerLevel level) {
        BlockPos middle = new BlockPos(2000 * 16 + 8, 200, 8);
        level.getChunk(middle);
        BlockState peat = BuiltInRegistries.BLOCK.get(Platform.rl("geolosys:peat")).defaultBlockState();
        BlockState plant = BuiltInRegistries.BLOCK.get(Platform.rl("geolosys:rhododendron")).defaultBlockState();
        int[] plants = new int[2];
        for (int run = 0; run < 2; run++) {
            for (BlockPos p : BlockPos.betweenClosed(middle.offset(-1, -1, -1), middle.offset(1, -1, 1))) level.setBlock(p, run == 0 ? peat : Blocks.DIRT.defaultBlockState(), 3);
            level.setBlock(middle, plant, 3);
            for (int i = 0; i < 400; i++) level.getBlockState(middle).randomTick(level, middle, level.random);
            for (BlockPos p : BlockPos.betweenClosed(middle.offset(-1, 0, -1), middle.offset(1, 0, 1))) if (level.getBlockState(p).is(plant.getBlock())) plants[run]++;
            for (BlockPos p : BlockPos.betweenClosed(middle.offset(-1, 0, -1), middle.offset(1, 0, 1))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
        }
        check("T-GROW-1", plants[0] == 9 && plants[1] == 1, "rhododendron spreads on peat and not on dirt: " + plants[0] + " and " + plants[1] + " plants");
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
        // fossils contain a few vanilla ores, which Geolosys never touched. Vanilla itself would place tens of thousands
        Set<String> fossil = Set.of("minecraft:coal_ore", "minecraft:deepslate_diamond_ore");
        int stray = VANILLA.entrySet().stream().filter(e -> !fossil.contains(e.getKey())).mapToInt(Map.Entry::getValue).sum();
        check("T-VAN-1", stray == 0 && VANILLA.values().stream().mapToInt(i -> i).sum() < 1000, "no vanilla ores generate, except in fossils: " + VANILLA);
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
                        if (k.startsWith("minecraft:") && (k.endsWith("_ore") || k.endsWith("ancient_debris") || k.startsWith("minecraft:raw_"))) VANILLA.merge(k, n, Integer::sum);
                    });
        return c;
    }
}
