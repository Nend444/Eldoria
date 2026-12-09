package it.eldoria.forgottenrealms.world;

import dev.wyck.biome.CustomBiome;
import dev.wyck.renderer.setter.BiomeSetter;
import it.eldoria.forgottenrealms.EldoriaPlugin;
import it.eldoria.forgottenrealms.biome.BiomeDefinition;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.world.ChunkLoadEvent;

import java.util.Set;

public final class EldoriaWorldListener implements Listener {
    private final EldoriaPlugin plugin;
    private final BiomeRegionSelector selector;
    private final Set<String> worlds;
    private final BiomeSetter setter = BiomeSetter.of();

    public EldoriaWorldListener(EldoriaPlugin plugin, BiomeRegionSelector selector, Set<String> worlds) {
        this.plugin = plugin; this.selector = selector; this.worlds = worlds;
    }

    @EventHandler
    public void onChunkLoad(ChunkLoadEvent event) {
        if (!plugin.getConfig().getBoolean("worldgen.enabled", true)) return;
        if (!worlds.contains(event.getWorld().getName())) return;
        if (plugin.getConfig().getBoolean("worldgen.new-chunks-only", true) && !event.isNewChunk()) return;
        var chunk = event.getChunk();
        BiomeDefinition definition = selector.select(chunk.getX(), chunk.getZ());
        CustomBiome biome = plugin.getBiomes().get(definition.id());
        if (biome == null) return;
        try {
            setter.setChunkBiome(chunk, biome);
        } catch (Throwable t) {
            plugin.getLogger().warning("Could not apply biome " + definition.id() + " to " + chunk.getX() + "," + chunk.getZ() + ": " + t.getMessage());
            return;
        }
        if (plugin.getConfig().getBoolean("worldgen.generate-ruins", true)) {
            long key = (((long) chunk.getX()) << 32) ^ (chunk.getZ() & 0xffffffffL) ^ event.getWorld().getSeed();
            int denominator = Math.max(1, plugin.getConfig().getInt("worldgen.ruin-chance-denominator", 115));
            if (Math.floorMod(mix(key), denominator) == 0) {
                Bukkit.getScheduler().runTask(plugin, () -> placeWaystone(chunk.getWorld(), chunk.getX(), chunk.getZ(), key));
            }
        }
    }

    private void placeWaystone(World world, int chunkX, int chunkZ, long seed) {
        int x = (chunkX << 4) + 8;
        int z = (chunkZ << 4) + 8;
        int y = world.getHighestBlockYAt(x, z);
        if (y < world.getMinHeight() + 2 || y > world.getMaxHeight() - 12) return;
        Material ground = world.getBlockAt(x, y, z).getType();
        if (ground == Material.WATER || ground == Material.LAVA || ground == Material.AIR) return;
        Material[] palette = {Material.MOSSY_STONE_BRICKS, Material.CRACKED_STONE_BRICKS, Material.STONE_BRICKS, Material.COBBLESTONE};
        Material base = palette[Math.floorMod((int) seed, palette.length)];
        // Compact point of interest, deliberately capped at a few dozen block writes.
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
            if (Math.abs(dx) == 2 || Math.abs(dz) == 2) world.getBlockAt(x + dx, y, z + dz).setType(base, false);
        }
        for (int h = 1; h <= 5; h++) world.getBlockAt(x, y + h, z).setType(h == 5 ? Material.CRYING_OBSIDIAN : base, false);
        world.getBlockAt(x + 1, y + 1, z).setType(Material.MOSS_BLOCK, false);
        world.getBlockAt(x - 1, y + 1, z).setType(Material.MOSS_BLOCK, false);
        world.getBlockAt(x, y + 1, z + 1).setType(Material.CANDLE, false);
        world.getBlockAt(x, y + 1, z - 1).setType(Material.CANDLE, false);
        world.spawnParticle(Particle.END_ROD, x + 0.5, y + 5.7, z + 0.5, 8, 0.25, 0.4, 0.25, 0.01);
    }

    private static long mix(long z) { z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L; z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL; return z ^ (z >>> 31); }
}
