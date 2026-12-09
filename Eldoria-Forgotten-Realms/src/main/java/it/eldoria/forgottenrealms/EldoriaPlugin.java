package it.eldoria.forgottenrealms;

import it.eldoria.forgottenrealms.ambience.AmbienceService;
import it.eldoria.forgottenrealms.biome.BiomeCatalog;
import it.eldoria.forgottenrealms.boss.BossService;
import it.eldoria.forgottenrealms.command.EldoriaCommand;
import it.eldoria.forgottenrealms.world.BiomeRegionSelector;
import it.eldoria.forgottenrealms.world.EldoriaWorldListener;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Set;
import java.util.logging.Level;
import java.util.stream.Collectors;

public final class EldoriaPlugin extends JavaPlugin implements Listener {
    private BiomeCatalog biomes;
    private BiomeRegionSelector selector;
    private BossService bosses;
    private Set<String> enabledWorlds;

    @Override public void onLoad() {
        saveDefaultConfig();
        biomes = new BiomeCatalog(this);
        try {
            biomes.registerAll();
        } catch (Throwable throwable) {
            getLogger().log(Level.SEVERE, "Eldoria could not register its custom biomes. Server startup is stopped to protect world data.", throwable);
            getServer().shutdown();
        }
    }

    @Override public void onEnable() {
        reloadConfig();
        enabledWorlds = getConfig().getStringList("worlds.enabled").stream().collect(Collectors.toUnmodifiableSet());
        int regionSize = Math.max(8, getConfig().getInt("worldgen.region-size-chunks", 28));
        selector = new BiomeRegionSelector(0x454C444F524941L, regionSize, biomes.definitions());
        bosses = new BossService(this);
        Bukkit.getPluginManager().registerEvents(new EldoriaWorldListener(this, selector, enabledWorlds), this);
        Bukkit.getPluginManager().registerEvents(this, this);
        EldoriaCommand executor = new EldoriaCommand(this);
        getCommand("eldoria").setExecutor(executor);
        getCommand("eldoria").setTabCompleter(executor);
        long interval = Math.max(20, getConfig().getLong("ambience.interval-ticks", 100));
        Bukkit.getScheduler().runTaskTimer(this, new AmbienceService(this, enabledWorlds), interval, interval);
        long eventInterval = Math.max(1, getConfig().getLong("events.interval-minutes", 35)) * 60L * 20L;
        Bukkit.getScheduler().runTaskTimer(this, this::triggerWorldEvent, eventInterval, eventInterval);
        getLogger().info("Eldoria enabled. Biomes: " + biomes.size() + "; enabled worlds: " + enabledWorlds);
    }

    private void triggerWorldEvent() {
        if (!getConfig().getBoolean("events.enabled", true)) return;
        var worlds = Bukkit.getWorlds().stream().filter(w -> enabledWorlds.contains(w.getName())).toList();
        if (worlds.isEmpty()) return;
        var world = worlds.get((int) (Math.random() * worlds.size()));
        boolean eclipse = Math.random() < 0.5;
        if (eclipse) {
            world.setStorm(true); world.setThundering(true); world.setWeatherDuration(20 * 60 * 4);
            world.strikeLightningEffect(world.getSpawnLocation().clone().add(0, 20, 0));
        } else {
            world.setStorm(false); world.setThundering(false);
            world.setTime(18000);
        }
        if (getConfig().getBoolean("events.announce", true)) {
            String message = eclipse ? "§5☾ §dUn'Eclissi Oscura avvolge " + world.getName() + "..." : "§b✧ §fUn'Aurora Arcana illumina " + world.getName() + "...";
            Bukkit.broadcastMessage(message);
        }
    }

    @EventHandler public void onJoin(PlayerJoinEvent event) {
        if (!getConfig().getBoolean("resource-pack.enabled", false)) return;
        String url = getConfig().getString("resource-pack.url", "");
        String hash = getConfig().getString("resource-pack.sha1", "");
        if (url == null || url.isBlank() || hash == null || !hash.matches("[a-f0-9]{40}")) {
            getLogger().warning("Resource pack enabled but URL/SHA-1 are missing or invalid; skipping pack request.");
            return;
        }
        boolean required = getConfig().getBoolean("resource-pack.required", false);
        event.getPlayer().setResourcePack(url, hash, required, Component.text("Eldoria: Forgotten Realms — texture e atmosfera fantasy"));
    }

    @EventHandler public void onBossDeath(EntityDeathEvent event) { if (bosses != null) bosses.handleDeath(event); }

    public BiomeCatalog getBiomes() { return biomes; }
    public BiomeRegionSelector getSelector() { return selector; }
    public BossService getBosses() { return bosses; }
}
