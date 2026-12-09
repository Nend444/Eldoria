package it.eldoria.forgottenrealms.boss;

import it.eldoria.forgottenrealms.EldoriaPlugin;
import net.kyori.adventure.text.Component;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.event.entity.EntityDeathEvent;
import java.util.List;

public final class BossService {
    private final EldoriaPlugin plugin;
    private final NamespacedKey bossKey;

    public BossService(EldoriaPlugin plugin) {
        this.plugin = plugin;
        this.bossKey = new NamespacedKey(plugin, "boss_id");
    }

    public LivingEntity summon(Location location, String id) {
        String key = id.toLowerCase();
        EntityType type;
        String name;
        double health;
        switch (key) {
            case "dreadknight" -> { type = EntityType.WITHER_SKELETON; name = "Cavaliere Senza Alba"; health = 180; }
            case "frostbound" -> { type = EntityType.STRAY; name = "Araldo del Gelo Eterno"; health = 130; }
            case "mire_abomination" -> { type = EntityType.RAVAGER; name = "Abominio delle Paludi"; health = 260; }
            case "wraith_dragon" -> { type = EntityType.PHANTOM; name = "Drago Spettrale"; health = 150; }
            default -> { return null; }
        }
        Entity spawned = location.getWorld().spawnEntity(location, type);
        if (!(spawned instanceof LivingEntity boss)) { spawned.remove(); return null; }
        boss.customName(Component.text("§5✦ §d" + name + " §5✦"));
        boss.setCustomNameVisible(true);
        boss.setRemoveWhenFarAway(false);
        boss.getPersistentDataContainer().set(bossKey, PersistentDataType.STRING, key);
        var maxHealth = boss.getAttribute(Attribute.MAX_HEALTH);
        if (maxHealth != null) { maxHealth.setBaseValue(health); boss.setHealth(health); }
        var damage = boss.getAttribute(Attribute.ATTACK_DAMAGE);
        if (damage != null) damage.setBaseValue(key.equals("mire_abomination") ? 18 : 12);
        if (boss instanceof Mob mob) mob.setAware(true);
        if (key.equals("dreadknight") && boss.getEquipment() != null) {
            boss.getEquipment().setHelmet(new ItemStack(Material.NETHERITE_HELMET));
            boss.getEquipment().setChestplate(new ItemStack(Material.NETHERITE_CHESTPLATE));
            boss.getEquipment().setLeggings(new ItemStack(Material.NETHERITE_LEGGINGS));
            boss.getEquipment().setBoots(new ItemStack(Material.NETHERITE_BOOTS));
            boss.getEquipment().setItemInMainHand(new ItemStack(Material.NETHERITE_SWORD));
            boss.getEquipment().setDropChance(EquipmentSlot.HAND, 0f);
        }
        location.getWorld().playSound(location, Sound.ENTITY_WITHER_SPAWN, 1.4f, 0.75f);
        location.getWorld().spawnParticle(Particle.SOUL, location.clone().add(0, 1, 0), 45, 1.1, 1.2, 1.1, 0.04);
        return boss;
    }

    public void handleDeath(EntityDeathEvent event) {
        if (!plugin.getConfig().getBoolean("bosses.drops-enabled", true)) return;
        String id = event.getEntity().getPersistentDataContainer().get(bossKey, PersistentDataType.STRING);
        if (id == null) return;
        event.getDrops().clear();
        event.getDrops().add(relicFor(id));
        event.setDroppedExp(Math.max(event.getDroppedExp(), 120));
        event.getEntity().getWorld().playSound(event.getEntity().getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1f, 0.8f);
    }

    private ItemStack relicFor(String id) {
        Material material = switch (id) {
            case "dreadknight" -> Material.NETHERITE_SWORD;
            case "frostbound" -> Material.HEART_OF_THE_SEA;
            case "mire_abomination" -> Material.TOTEM_OF_UNDYING;
            default -> Material.DRAGON_BREATH;
        };
        String name = switch (id) {
            case "dreadknight" -> "Lama del Giuramento Spezzato";
            case "frostbound" -> "Cuore del Gelo Eterno";
            case "mire_abomination" -> "Nucleo della Palude";
            default -> "Essenza del Drago Spettrale";
        };
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text("§d✦ " + name + " ✦"));
        meta.lore(List.of(Component.text("§7Reliquia leggendaria di Eldoria"), Component.text("§8Ottenuta sconfiggendo un boss antico.")));
        item.setItemMeta(meta);
        return item;
    }
}
