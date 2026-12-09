package it.eldoria.forgottenrealms.command;

import it.eldoria.forgottenrealms.EldoriaPlugin;
import it.eldoria.forgottenrealms.biome.BiomeDefinition;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import java.util.List;

public final class EldoriaCommand implements CommandExecutor, TabCompleter {
    private final EldoriaPlugin plugin;
    public EldoriaCommand(EldoriaPlugin plugin) { this.plugin = plugin; }

    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            sender.sendMessage("§5§lEldoria §8— §dForgotten Realms §7v" + plugin.getPluginMeta().getVersion());
            sender.sendMessage("§d/eldoria biomes §7- elenco dei 26 biomi registrati");
            sender.sendMessage("§d/eldoria locate §7- mostra il bioma Eldoria della zona");
            sender.sendMessage("§d/eldoria boss summon <dreadknight|frostbound|mire_abomination|wraith_dragon>");
            sender.sendMessage("§d/eldoria reload §7- ricarica la configurazione");
            return true;
        }
        switch (args[0].toLowerCase()) {
            case "biomes" -> {
                sender.sendMessage("§5§lBiomi Eldoria §7(" + plugin.getBiomes().size() + ")");
                for (BiomeDefinition biome : plugin.getBiomes().definitions()) sender.sendMessage("§d• §f" + biome.displayName() + " §8(§7" + biome.id() + "§8)");
                return true;
            }
            case "locate" -> {
                if (!(sender instanceof Player player)) { sender.sendMessage("Solo un giocatore può usare questo comando."); return true; }
                BiomeDefinition biome = plugin.getSelector().select(player.getLocation().getChunk().getX(), player.getLocation().getChunk().getZ());
                sender.sendMessage("§5✦ §dTi trovi nella regione: §f" + biome.displayName());
                return true;
            }
            case "boss" -> {
                if (!sender.hasPermission("eldoria.boss")) { sender.sendMessage("§cNon hai il permesso."); return true; }
                if (!(sender instanceof Player player)) { sender.sendMessage("Solo un giocatore può evocare un boss."); return true; }
                if (args.length < 3 || !args[1].equalsIgnoreCase("summon")) { sender.sendMessage("§cUso: /eldoria boss summon <dreadknight|frostbound|mire_abomination|wraith_dragon>"); return true; }
                var boss = plugin.getBosses().summon(player.getLocation().add(player.getLocation().getDirection().multiply(4)), args[2]);
                sender.sendMessage(boss == null ? "§cBoss sconosciuto." : "§dUn'antica presenza si è risvegliata...");
                return true;
            }
            case "reload" -> {
                if (!sender.hasPermission("eldoria.admin")) { sender.sendMessage("§cNon hai il permesso."); return true; }
                plugin.reloadConfig(); sender.sendMessage("§aConfigurazione Eldoria ricaricata."); return true;
            }
            default -> { sender.sendMessage("§cComando sconosciuto. Usa /eldoria help."); return true; }
        }
    }

    @Override public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) return List.of("help", "biomes", "locate", "boss", "reload");
        if (args.length == 2 && args[0].equalsIgnoreCase("boss")) return List.of("summon");
        if (args.length == 3 && args[0].equalsIgnoreCase("boss")) return List.of("dreadknight", "frostbound", "mire_abomination", "wraith_dragon");
        return List.of();
    }
}
