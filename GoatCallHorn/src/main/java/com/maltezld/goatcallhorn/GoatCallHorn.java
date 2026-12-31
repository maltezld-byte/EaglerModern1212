package com.maltezld.goatcallhorn;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

public class GoatCallHorn extends JavaPlugin implements Listener {
    private final Map<UUID, Long> cooldowns = new HashMap<UUID, Long>();
    private long cooldownSeconds;
    private double radius;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadSettings();
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("GoatCallHorn activado para Paper 1.12.2 / Java 8.");
    }

    private void loadSettings() {
        cooldownSeconds = Math.max(1L, getConfig().getLong("cooldown-seconds", 15L));
        radius = Math.max(1.0D, getConfig().getDouble("sound-radius", 48.0D));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("callhorn")) return false;
        if (args.length == 1 && args[0].equalsIgnoreCase("give")) {
            if (!(sender instanceof Player)) {
                sender.sendMessage(color("&cEste comando solo puede usarlo un jugador."));
                return true;
            }
            if (!sender.hasPermission("goatcallhorn.give")) {
                sender.sendMessage(color("&cNo tienes permiso."));
                return true;
            }
            Player player = (Player) sender;
            player.getInventory().addItem(createHorn());
            player.sendMessage(color("&aHas recibido el &6Goat Call Horn&a."));
            return true;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("goatcallhorn.give")) {
                sender.sendMessage(color("&cNo tienes permiso."));
                return true;
            }
            reloadConfig();
            loadSettings();
            sender.sendMessage(color("&aConfiguracion recargada."));
            return true;
        }
        sender.sendMessage(color("&eUso: /callhorn give"));
        sender.sendMessage(color("&7Haz clic derecho con el cuerno para emitir la llamada."));
        return true;
    }

    private ItemStack createHorn() {
        ItemStack item = new ItemStack(Material.BLAZE_ROD, 1);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(color("&6&lGoat Call Horn"));
        java.util.List<String> lore = new java.util.ArrayList<String>();
        lore.add(color("&7Cuerno de llamada de cabra"));
        lore.add(color("&eClic derecho &7para llamar."));
        lore.add(color("&8GCH_CALL_HORN"));
        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }

    private boolean isCallHorn(ItemStack item) {
        if (item == null || item.getType() != Material.BLAZE_ROD || !item.hasItemMeta()) return false;
        ItemMeta meta = item.getItemMeta();
        if (!meta.hasLore() || meta.getLore().isEmpty()) return false;
        for (String line : meta.getLore()) {
            if (line != null && ChatColor.stripColor(line).equals("GCH_CALL_HORN")) return true;
        }
        return false;
    }

    @EventHandler
    public void onUse(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (!isCallHorn(event.getItem())) return;
        event.setCancelled(true);
        Player player = event.getPlayer();
        if (!player.hasPermission("goatcallhorn.use")) {
            player.sendMessage(color("&cNo tienes permiso para utilizar este cuerno."));
            return;
        }

        long now = System.currentTimeMillis();
        Long last = cooldowns.get(player.getUniqueId());
        long remaining = last == null ? 0L : cooldownSeconds - ((now - last.longValue()) / 1000L);
        if (remaining > 0L) {
            player.sendMessage(color("&eEl cuerno se esta recargando. Espera &f" + remaining + "s&e."));
            return;
        }
        cooldowns.put(player.getUniqueId(), Long.valueOf(now));
        Location location = player.getLocation();
        player.getWorld().playSound(location, Sound.ENTITY_ENDERDRAGON_GROWL, 1.4F, 1.15F);
        player.getWorld().playSound(location, Sound.BLOCK_NOTE_HARP, 1.2F, 0.55F);
        player.getWorld().spawnParticle(Particle.SPELL_WITCH, location.clone().add(0.0D, 1.0D, 0.0D), 35, 0.7D, 0.8D, 0.7D, 0.02D);

        double maxDistanceSquared = radius * radius;
        for (Player nearby : player.getWorld().getPlayers()) {
            if (nearby.getLocation().distanceSquared(location) <= maxDistanceSquared) {
                nearby.sendMessage(color("&6&l[P R O O O O] &e" + player.getName() + " ha hecho sonar el Call Horn."));
            }
        }
        player.sendMessage(color("&a¡Has hecho sonar el Goat Call Horn!"));
    }

    private String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text == null ? "" : text);
    }
}