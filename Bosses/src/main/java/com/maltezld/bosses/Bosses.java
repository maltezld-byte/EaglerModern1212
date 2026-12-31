package com.maltezld.bosses;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class Bosses extends JavaPlugin implements Listener {
    @Override public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("Bosses activado - Java 8 / 1.12.2");
    }

    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("bosses")) return false;
        if (!sender.hasPermission("bosses.use")) {
            sender.sendMessage(ChatColor.RED + "No tienes permiso.");
            return true;
        }
        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            sender.sendMessage(ChatColor.GOLD + "===== JEFES =====");
            sender.sendMessage(ChatColor.YELLOW + "/bosses list");
            sender.sendMessage(ChatColor.YELLOW + "/bosses spawn wither|titan|brute");
            sender.sendMessage(ChatColor.GRAY + "Todos tienen mas de 100 puntos de vida.");
            return true;
        }
        if (args[0].equalsIgnoreCase("list")) {
            sender.sendMessage(ChatColor.GOLD + "Jefes: " + ChatColor.LIGHT_PURPLE + "wither (500 HP), Titan (300 HP), Bruto (200 HP)");
            return true;
        }
        if (args[0].equalsIgnoreCase("spawn")) {
            if (!(sender instanceof Player)) {
                sender.sendMessage("Este comando debe usarlo un jugador.");
                return true;
            }
            if (args.length < 2) {
                sender.sendMessage(ChatColor.RED + "Uso: /bosses spawn wither|titan|brute");
                return true;
            }
            Player player = (Player) sender;
            String kind = args[1].toLowerCase();
            EntityType type;
            String name;
            double hp;
            if (kind.equals("wither")) {
                type = EntityType.WITHER; name = ChatColor.DARK_PURPLE + "Wither Supremo"; hp = 500.0;
            } else if (kind.equals("titan")) {
                type = EntityType.IRON_GOLEM; name = ChatColor.RED + "Titan de Hierro"; hp = 300.0;
            } else if (kind.equals("brute")) {
                type = EntityType.ZOMBIE; name = ChatColor.DARK_RED + "Bruto de las Sombras"; hp = 200.0;
            } else {
                player.sendMessage(ChatColor.RED + "Jefe desconocido. Usa /bosses list");
                return true;
            }
            Location at = player.getLocation().add(player.getLocation().getDirection().multiply(3));
            World world = player.getWorld();
            Entity entity = world.spawnEntity(at, type);
            if (!(entity instanceof LivingEntity)) {
                entity.remove();
                player.sendMessage(ChatColor.RED + "No se pudo crear el jefe.");
                return true;
            }
            LivingEntity boss = (LivingEntity) entity;
            boss.getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(hp);
            boss.setHealth(hp);
            boss.setCustomName(name + ChatColor.RED + " [" + (int) hp + " HP]");
            boss.setCustomNameVisible(true);
            if (kind.equals("titan")) {
                boss.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, Integer.MAX_VALUE, 1));
                boss.addPotionEffect(new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, Integer.MAX_VALUE, 0));
            } else if (kind.equals("brute")) {
                boss.addPotionEffect(new PotionEffect(PotionEffectType.INCREASE_DAMAGE, Integer.MAX_VALUE, 1));
                boss.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 0));
            }
            player.sendMessage(ChatColor.GREEN + "¡Has invocado a " + name + ChatColor.GREEN + "!");
            world.strikeLightningEffect(at);
            return true;
        }
        sender.sendMessage(ChatColor.RED + "Usa /bosses help");
        return true;
    }

    @EventHandler public void onBossDeath(EntityDeathEvent event) {
        LivingEntity dead = event.getEntity();
        String name = dead.getCustomName();
        if (name == null) return;
        if (name.contains("Wither Supremo") || name.contains("Titan de Hierro") || name.contains("Bruto de las Sombras")) {
            event.getDrops().clear();
            event.setDroppedExp(150);
            dead.getWorld().dropItemNaturally(dead.getLocation(), new org.bukkit.inventory.ItemStack(org.bukkit.Material.DIAMOND, 8));
            Bukkit.broadcastMessage(ChatColor.GOLD + "¡El jefe " + name + ChatColor.GOLD + " ha sido derrotado!");
        }
    }
}