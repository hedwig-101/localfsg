package me.localfsg;

import net.minecraft.util.Identifier;
import net.minecraft.util.registry.BuiltinRegistries;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.MultiNoiseBiomeSource;
import net.minecraft.world.biome.source.VanillaLayeredBiomeSource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Local filtered-seed finder.
 *  - ONE overworld structure (village / desert temple / ruined portal / buried treasure) near spawn
 *  - optionally a fortress and/or bastion near where you'd enter the Nether
 * Radii are in chunks (1 chunk = 16 blocks) around the world origin (very close to real spawn).
 */
public final class SeedFinder {
    static final int VILLAGE_R = 8, TEMPLE_R = 10, PORTAL_R = 8, BT_R = 10;
    // Nether radii are in NETHER chunks around (overworld structure / 8).
    static final int NETHER_BOTH_R = 12;  // 192 nether blocks
    static final int NETHER_ANY_R = 8;    // 128 nether blocks

    private static final Set<String> VILLAGE_BIOMES = new HashSet<>(Arrays.asList(
            "plains", "sunflower_plains", "desert", "desert_hills", "desert_lakes",
            "savanna", "savanna_plateau", "shattered_savanna", "taiga", "taiga_hills",
            "taiga_mountains", "snowy_tundra", "snowy_taiga", "snowy_taiga_hills", "snowy_taiga_mountains"));
    private static final Set<String> BEACH_BIOMES = new HashSet<>(Arrays.asList("beach", "snowy_beach"));
    private static final Set<String> DESERT_BIOMES = new HashSet<>(Arrays.asList("desert", "desert_hills", "desert_lakes"));
    private static final Set<String> NETHER_STRUCT_BIOMES = new HashSet<>(Arrays.asList(
            "nether_wastes", "soul_sand_valley", "crimson_forest", "warped_forest"));

    private static final SeedType[] CONCRETE = {
            SeedType.VILLAGE, SeedType.DESERT_TEMPLE, SeedType.RUINED_PORTAL, SeedType.BURIED_TREASURE};

    private SeedFinder() {}

    /** Blocks until a seed is found (or cancelled -> null). */
    public static Long find(SeedType type, NetherMode nether, AtomicInteger tested, AtomicBoolean cancel) {
        Random rng = new Random();
        SeedType t = type == SeedType.RANDOM ? CONCRETE[rng.nextInt(CONCRETE.length)] : type;
        while (!cancel.get()) {
            long seed = rng.nextLong();
            tested.incrementAndGet();
            if (isGood(seed, t, nether)) return seed;
        }
        return null;
    }

    public static boolean isGood(long seed, SeedType t, NetherMode nm) {
        // 1) cheap pure-math candidates
        List<int[]> anchors = anchors(seed, t);
        if (anchors.isEmpty()) return false;

        // 2) cheap nether pre-check (positions only, no biomes)
        if (nm != NetherMode.OFF) {
            List<int[]> keep = new ArrayList<>();
            for (int[] a : anchors) if (netherPre(seed, a, nm)) keep.add(a);
            anchors = keep;
            if (anchors.isEmpty()) return false;
        }

        // 3) overworld biome checks
        VanillaLayeredBiomeSource ow = source(seed);
        if (badSpawn(ow)) return false;
        List<int[]> valid = new ArrayList<>();
        for (int[] a : anchors) {
            if (overworldBiomeOk(t, biome(ow, a[0] * 16 + 8, a[1] * 16 + 8))) valid.add(a);
        }
        if (valid.isEmpty()) return false;
        if (nm == NetherMode.OFF) return true;

        // 4) nether biome checks
        MultiNoiseBiomeSource ns = netherSource(seed);
        for (int[] a : valid) if (netherOk(seed, ns, a, nm)) return true;
        return false;
    }

    // ---- overworld structure candidates ----

    private static List<int[]> anchors(long seed, SeedType t) {
        switch (t) {
            case VILLAGE: return linear(seed, 32, 8, 10387312L, VILLAGE_R);
            case DESERT_TEMPLE: return linear(seed, 32, 8, 14357617L, TEMPLE_R);
            case RUINED_PORTAL: return linear(seed, 25, 10, 34222645L, PORTAL_R);
            case BURIED_TREASURE: return buried(seed, BT_R);
            default: return new ArrayList<>();
        }
    }

    private static boolean overworldBiomeOk(SeedType t, String b) {
        switch (t) {
            case VILLAGE: return VILLAGE_BIOMES.contains(b);
            case DESERT_TEMPLE: return DESERT_BIOMES.contains(b);
            case BURIED_TREASURE: return BEACH_BIOMES.contains(b);
            case RUINED_PORTAL: return !b.contains("ocean") && !b.contains("river"); // skip underwater portals
            default: return false;
        }
    }

    // ---- nether structures ----

    private static int netherRadius(NetherMode nm) { return nm == NetherMode.BOTH ? NETHER_BOTH_R : NETHER_ANY_R; }

    /** Positions only: is a fortress / bastion start near this anchor's Nether position? */
    private static boolean netherPre(long seed, int[] anchor, NetherMode nm) {
        int ncx = Math.floorDiv(anchor[0], 8), ncz = Math.floorDiv(anchor[1], 8);
        boolean f = false, b = false;
        for (int[] st : netherStarts(seed, ncx, ncz, netherRadius(nm))) { if (st[2] == 1) b = true; else f = true; }
        return nm == NetherMode.BOTH ? (f && b) : (f || b);
    }

    private static boolean netherOk(long seed, MultiNoiseBiomeSource ns, int[] anchor, NetherMode nm) {
        int ncx = Math.floorDiv(anchor[0], 8), ncz = Math.floorDiv(anchor[1], 8);
        boolean f = false, b = false;
        for (int[] st : netherStarts(seed, ncx, ncz, netherRadius(nm))) {
            String nb = biomeN(ns, (st[0] << 2) + 2, (st[1] << 2) + 2);
            if (!NETHER_STRUCT_BIOMES.contains(nb)) continue;
            if (st[2] == 1) b = true; else f = true;
        }
        return nm == NetherMode.BOTH ? (f && b) : (f || b);
    }

    /**
     * Fortress/bastion starts within `radius` nether chunks of (cx0, cz0): {chunkX, chunkZ, isBastion}.
     * They share one grid (27 / 4 / salt 30084232); nextInt(5) after the position picks the type
     * (<2 fortress, >=2 bastion).
     */
    private static List<int[]> netherStarts(long worldSeed, int cx0, int cz0, int radius) {
        final int spacing = 27, separation = 4;
        final long salt = 30084232L;
        List<int[]> out = new ArrayList<>();
        for (int rx = Math.floorDiv(cx0 - radius, spacing); rx <= Math.floorDiv(cx0 + radius, spacing); rx++) {
            for (int rz = Math.floorDiv(cz0 - radius, spacing); rz <= Math.floorDiv(cz0 + radius, spacing); rz++) {
                Random r = new Random((long) rx * 341873128712L + (long) rz * 132897987541L + worldSeed + salt);
                int cx = rx * spacing + r.nextInt(spacing - separation);
                int cz = rz * spacing + r.nextInt(spacing - separation);
                int roll = r.nextInt(5);
                if (Math.abs(cx - cx0) <= radius && Math.abs(cz - cz0) <= radius) {
                    out.add(new int[]{cx, cz, roll >= 2 ? 1 : 0});
                }
            }
        }
        return out;
    }

    /** 1.16.1 API. In 1.16.2+ this becomes getBiomeSource(BuiltinRegistries.BIOME, seed). */
    private static MultiNoiseBiomeSource netherSource(long seed) {
        return MultiNoiseBiomeSource.Preset.NETHER.getBiomeSource(seed);
    }

    private static String biomeN(MultiNoiseBiomeSource src, int qx, int qz) {
        Biome b = src.getBiomeForNoiseGen(qx, 0, qz);
        Identifier id = BuiltinRegistries.BIOME.getId(b);
        return id == null ? "" : id.getPath();
    }

    // ---- helpers ----

    private static VanillaLayeredBiomeSource source(long seed) {
        return new VanillaLayeredBiomeSource(seed, false, false, BuiltinRegistries.BIOME);
    }

    private static boolean badSpawn(VanillaLayeredBiomeSource src) {
        String b = biome(src, 0, 0);
        return b.contains("ocean") || b.contains("river");
    }

    private static String biome(VanillaLayeredBiomeSource src, int x, int z) {
        Biome b = src.getBiomeForNoiseGen(x >> 2, 0, z >> 2);
        Identifier id = BuiltinRegistries.BIOME.getId(b);
        return id == null ? "" : id.getPath();
    }

    /** Linear-spread structure starts (village, portal, temple) within `radius` chunks of 0,0. */
    private static List<int[]> linear(long worldSeed, int spacing, int separation, long salt, int radius) {
        List<int[]> out = new ArrayList<>();
        int minR = Math.floorDiv(-radius, spacing), maxR = Math.floorDiv(radius, spacing);
        for (int rx = minR; rx <= maxR; rx++) {
            for (int rz = minR; rz <= maxR; rz++) {
                Random r = new Random((long) rx * 341873128712L + (long) rz * 132897987541L + worldSeed + salt);
                int cx = rx * spacing + r.nextInt(spacing - separation);
                int cz = rz * spacing + r.nextInt(spacing - separation);
                if (Math.abs(cx) <= radius && Math.abs(cz) <= radius) out.add(new int[]{cx, cz});
            }
        }
        return out;
    }

    /** Buried treasure: 1% chance per chunk (region seed salt 10387320). */
    private static List<int[]> buried(long worldSeed, int radius) {
        List<int[]> out = new ArrayList<>();
        for (int cx = -radius; cx <= radius; cx++) {
            for (int cz = -radius; cz <= radius; cz++) {
                Random r = new Random((long) cx * 341873128712L + (long) cz * 132897987541L + worldSeed + 10387320L);
                if (r.nextFloat() < 0.01F) out.add(new int[]{cx, cz});
            }
        }
        return out;
    }
}
