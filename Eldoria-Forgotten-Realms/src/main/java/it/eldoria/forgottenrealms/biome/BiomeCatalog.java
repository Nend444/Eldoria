package it.eldoria.forgottenrealms.biome;

import dev.wyck.biome.CustomBiome;
import dev.wyck.keys.ResourceKey;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;
import java.util.logging.Level;

/** Registers all Eldoria biome keys before worlds/chunks are loaded. */
public final class BiomeCatalog {
    private final JavaPlugin plugin;
    private final Map<String, CustomBiome> registered = new LinkedHashMap<>();
    private final List<BiomeDefinition> definitions = List.of(
            b("ancient_woodlands", "Foresta degli Antichi", "#68766C", "#9AAE9A", "#426F65", "#263F3B", "#607D55", "#476C4B"),
            b("cursed_wastes", "Terre della Maledizione", "#4A3438", "#6B4549", "#4B2528", "#24171B", "#554B43", "#3E3434"),
            b("crystal_highlands", "Montagne di Cristallo", "#A4C8D8", "#9CC8E5", "#3F8DAE", "#28516F", "#9EB6A9", "#769A9C"),
            b("soulwood_grove", "Bosco delle Anime", "#B99A65", "#E7C78B", "#7F987A", "#435C50", "#B7A45C", "#8E9A55"),
            b("venomfen_marsh", "Paludi del Veleno", "#53634B", "#758A62", "#344F3B", "#1C3027", "#687B3D", "#526B36"),
            b("celestial_isles", "Isole Celestiali", "#B4C9E9", "#B7D6F4", "#6CADD0", "#3E718E", "#91B9A5", "#7DAF9A"),
            b("eternal_frost", "Gelo Eterno", "#A5C9E2", "#C4E3F7", "#4B8DB8", "#234B70", "#A6C8CE", "#8DAFBC"),
            b("lost_kings_desert", "Deserto dei Re Perduti", "#C89B70", "#E8BD83", "#4F9B9A", "#285D64", "#BFA06D", "#A78A59"),
            b("ashen_tundra", "Tundra Cinerea", "#777A80", "#A9ADB5", "#566B79", "#303D4A", "#777F79", "#656D68"),
            b("moonlit_coast", "Costa Lunare", "#667C9C", "#879FC4", "#315F83", "#1D354E", "#718C7A", "#527A71"),
            b("emberwood", "Foresta di Brace", "#765044", "#B46A49", "#69443B", "#38251F", "#8B5941", "#9A5037"),
            b("whispering_canyon", "Canyon Sussurrante", "#B18B79", "#D3AD91", "#527D88", "#2E4C58", "#9A8B70", "#81765F"),
            b("hollow_mountains", "Montagne Cave", "#68717C", "#929EAD", "#426277", "#263A4C", "#6F7D72", "#5E6D67"),
            b("starlit_meadow", "Prateria Stellata", "#8B91B8", "#B3B7DF", "#648AA2", "#334E69", "#8E9D65", "#81965A"),
            b("blackthorn_heath", "Brughiera del Biancospino Nero", "#5D4C5F", "#8B718C", "#51405D", "#2B2236", "#6C6650", "#51465B"),
            b("sunken_reaches", "Distese Sommerse", "#477E83", "#78AEB0", "#286C7C", "#17424E", "#5C8B75", "#3D786B"),
            b("giant_mushroom_wilds", "Selva dei Funghi Giganti", "#75627D", "#AA91B7", "#5C667E", "#30374D", "#777A54", "#986B91"),
            b("stormscar_peaks", "Cime Sfregiate dalla Tempesta", "#687887", "#8C9DAF", "#466477", "#263A4D", "#747F7A", "#5B6E73"),
            b("verdant_ruins", "Rovine Verdeggianti", "#637D66", "#9BB79A", "#47776D", "#28483F", "#6C985B", "#52845B"),
            b("blood_moon_barrens", "Brulle della Luna Rossa", "#75494D", "#A66B70", "#653B43", "#342329", "#80604F", "#75434A"),
            b("fae_mist_vale", "Valle della Nebbia Fatata", "#A3A0BD", "#C8C1E3", "#668C9A", "#344E64", "#83A47B", "#789D8D"),
            b("obsidian_rift", "Fenditura di Ossidiana", "#45434C", "#77717D", "#343443", "#171720", "#55545B", "#393941"),
            b("golden_autumn_realm", "Regno dell'Autunno Dorato", "#A68B60", "#D5B77D", "#668A82", "#344E4C", "#A58A45", "#B28A3F"),
            b("frostfire_basin", "Conca del Fuocoghiaccio", "#8A8EAA", "#B5B8D5", "#4D829A", "#273E58", "#8C9B9A", "#708D91"),
            b("forgotten_crownlands", "Terre della Corona Dimenticata", "#777B70", "#A9B49B", "#4E7770", "#293F3C", "#858A64", "#687D58"),
            b("dragonbone_steppe", "Steppa delle Ossa di Drago", "#A28C78", "#C8B39A", "#587D82", "#304B52", "#8D8A6C", "#77745B")
    );

    public BiomeCatalog(JavaPlugin plugin) { this.plugin = plugin; }

    public void registerAll() {
        for (BiomeDefinition d : definitions) {
            CustomBiome biome = CustomBiome.builder()
                    .resourceKey(ResourceKey.of("eldoria", d.id()))
                    .fogColor(d.fog()).skyColor(d.sky()).waterColor(d.water())
                    .waterFogColor(d.waterFog()).grassColor(d.grass()).foliageColor(d.foliage())
                    .build();
            biome.register();
            registered.put(d.id(), biome);
        }
        plugin.getLogger().info("Registered " + registered.size() + " Eldoria custom biomes with Wyck.");
    }

    public CustomBiome get(String id) { return registered.get(id); }
    public List<BiomeDefinition> definitions() { return definitions; }
    public int size() { return registered.size(); }

    public BiomeDefinition byId(String id) {
        return definitions.stream().filter(d -> d.id().equalsIgnoreCase(id)).findFirst().orElse(null);
    }

    private static BiomeDefinition b(String id, String name, String fog, String sky, String water, String waterFog, String grass, String foliage) {
        return new BiomeDefinition(id, name, fog, sky, water, waterFog, grass, foliage);
    }
}
