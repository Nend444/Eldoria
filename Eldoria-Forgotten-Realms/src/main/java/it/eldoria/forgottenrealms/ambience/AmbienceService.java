package it.eldoria.forgottenrealms.ambience;

import it.eldoria.forgottenrealms.EldoriaPlugin;
import it.eldoria.forgottenrealms.biome.BiomeDefinition;
import org.bukkit.*;
import org.bukkit.entity.Player;
import java.util.Set;

public final class AmbienceService implements Runnable {
    private final EldoriaPlugin plugin;
    private final Set<String> worlds;
    public AmbienceService(EldoriaPlugin plugin, Set<String> worlds) { this.plugin = plugin; this.worlds = worlds; }

    @Override public void run() {
        if (!plugin.getConfig().getBoolean("ambience.enabled", true)) return;
        int count = Math.max(0, plugin.getConfig().getInt("ambience.particles-per-player", 2));
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!worlds.contains(player.getWorld().getName())) continue;
            BiomeDefinition biome = plugin.getSelector().select(player.getLocation().getChunk().getX(), player.getLocation().getChunk().getZ());
            String id = biome.id();
            Particle particle = (id.contains("frost") || id.contains("crystal")) ? Particle.END_ROD
                    : (id.contains("cursed") || id.contains("obsidian") || id.contains("blood")) ? Particle.SOUL
                    : (id.contains("mushroom") || id.contains("venom") || id.contains("mist")) ? Particle.WITCH
                    : Particle.ASH;
            player.spawnParticle(particle, player.getLocation().add(0, 1.0, 0), count, 0.8, 0.6, 0.8, 0.005);
        }
    }
}
