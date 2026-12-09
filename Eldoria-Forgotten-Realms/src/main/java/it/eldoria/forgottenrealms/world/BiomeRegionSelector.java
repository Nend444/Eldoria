package it.eldoria.forgottenrealms.world;

import it.eldoria.forgottenrealms.biome.BiomeDefinition;
import java.util.List;

/** Deterministic Voronoi-like regions: neighbouring chunks share broad biome areas. */
public final class BiomeRegionSelector {
    private final long seed;
    private final int cellSize;
    private final List<BiomeDefinition> biomes;

    public BiomeRegionSelector(long seed, int cellSize, List<BiomeDefinition> biomes) {
        this.seed = seed;
        this.cellSize = Math.max(8, cellSize);
        this.biomes = biomes;
    }

    public BiomeDefinition select(int chunkX, int chunkZ) {
        int gx = Math.floorDiv(chunkX, cellSize);
        int gz = Math.floorDiv(chunkZ, cellSize);
        double best = Double.MAX_VALUE;
        long bestHash = 0;
        for (int x = gx - 1; x <= gx + 1; x++) {
            for (int z = gz - 1; z <= gz + 1; z++) {
                long h = hash(x, z);
                double ox = unit(h) * 0.65 + 0.175;
                double oz = unit(mix(h)) * 0.65 + 0.175;
                double cx = (x + ox) * cellSize;
                double cz = (z + oz) * cellSize;
                double dx = chunkX - cx;
                double dz = chunkZ - cz;
                double dist = dx * dx + dz * dz;
                if (dist < best) { best = dist; bestHash = h; }
            }
        }
        int index = Math.floorMod((int) (bestHash ^ (bestHash >>> 32)), biomes.size());
        return biomes.get(index);
    }

    private long hash(long x, long z) {
        long h = seed ^ (x * 0x9E3779B97F4A7C15L) ^ (z * 0xC2B2AE3D27D4EB4FL);
        return mix(h);
    }
    private static long mix(long z) { z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L; z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL; return z ^ (z >>> 31); }
    private static double unit(long x) { return (x >>> 11) * 0x1.0p-53; }
}
