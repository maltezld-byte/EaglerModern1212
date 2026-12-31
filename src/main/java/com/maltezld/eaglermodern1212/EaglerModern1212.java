package com.maltezld.eaglermodern1212;

import java.util.Arrays;
import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.EntityEquipment;

public class EaglerModern1212 extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        saveResourceIfMissing("items.yml");
        saveResourceIfMissing("mobs.yml");
        saveResourceIfMissing("arenas.yml");
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("EaglerModern1212 activado para Paper 1.12.2 / Java 8.");
    }

    private void saveResourceIfMissing(String name) {
        if (!getDataFolder().exists()) getDataFolder().mkdirs();
        if (!new java.io.File(getDataFolder(), name).exists()) saveResource(name, false);
    }

    @Override
    public void onDisable() {
        getLogger().info("EaglerModern1212 desactivado.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("em1212")) return false;

        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            help(sender);
            return true;
        }

        if (args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("eaglermodern.admin")) {
                sender.sendMessage(color("&cNo tienes permiso."));
                return true;
            }
            reloadConfig();
            reloadConfigFile("items.yml");
            reloadConfigFile("mobs.yml");
            reloadConfigFile("arenas.yml");
            sender.sendMessage(color("&aConfiguracion recargada."));
            return true;
        }

        if (args[0].equalsIgnoreCase("give")) {
            if (!sender.hasPermission("eaglermodern.admin")) {
                sender.sendMessage(color("&cNo tienes permiso."));
                return true;
            }
            if (!(sender instanceof Player) || args.length < 2) {
                sender.sendMessage(color("&cUso: /em1212 give espada|martillo|arco"));
                return true;
            }
            Player player = (Player) sender;
            ItemStack item = createItem(args[1].toLowerCase());
            if (item == null) {
                sender.sendMessage(color("&cObjeto desconocido. Usa espada, martillo o arco."));
                return true;
            }
            player.getInventory().addItem(item);
            player.sendMessage(color("&aHas recibido: &f" + item.getItemMeta().getDisplayName()));
            return true;
        }

        if (args[0].equalsIgnoreCase("spawn")) {
            if (!sender.hasPermission("eaglermodern.admin")) {
                sender.sendMessage(color("&cNo tienes permiso."));
                return true;
            }
            if (!(sender instanceof Player) || args.length < 2) {
                sender.sendMessage(color("&cUso: /em1212 spawn guardian|bruto"));
                return true;
            }
            Player player = (Player) sender;
            boolean spawned = spawnCreature(player.getLocation(), args[1].toLowerCase());
            if (!spawned) player.sendMessage(color("&cCriatura desconocida. Usa guardian, bruto o caballero."));
            return true;
        }

        if (args[0].equalsIgnoreCase("boss")) {
            if (!sender.hasPermission("eaglermodern.admin")) { sender.sendMessage(color("&cNo tienes permiso.")); return true; }
            if (!(sender instanceof Player) || args.length < 2) { sender.sendMessage(color("&cUso: /em1212 boss guardian|caballero")); return true; }
            boolean ok = spawnCreature(((Player) sender).getLocation(), args[1].toLowerCase());
            if (!ok) sender.sendMessage(color("&cJefe desconocido. Usa guardian o caballero."));
            return true;
        }

        if (args[0].equalsIgnoreCase("arena")) {
            if (!(sender instanceof Player)) {
                sender.sendMessage(color("&cEste comando solo puede usarlo un jugador."));
                return true;
            }
            Player player = (Player) sender;
            if (args.length >= 2 && args[1].equalsIgnoreCase("setspawn")) {
                if (!player.hasPermission("eaglermodern.admin")) {
                    player.sendMessage(color("&cNo tienes permiso."));
                    return true;
                }
                getConfig().set("arena.spawn.world", player.getWorld().getName());
                getConfig().set("arena.spawn.x", player.getLocation().getX());
                getConfig().set("arena.spawn.y", player.getLocation().getY());
                getConfig().set("arena.spawn.z", player.getLocation().getZ());
                saveConfig();
                player.sendMessage(color("&aPunto de arena guardado."));
                return true;
            }
            if (args.length >= 2 && args[1].equalsIgnoreCase("join")) {
                String world = getConfig().getString("arena.spawn.world", "");
                if (world.isEmpty() || getServer().getWorld(world) == null) {
                    player.sendMessage(color("&cUn administrador debe configurar la arena con /em1212 arena setspawn."));
                    return true;
                }
                double x = getConfig().getDouble("arena.spawn.x");
                double y = getConfig().getDouble("arena.spawn.y");
                double z = getConfig().getDouble("arena.spawn.z");
                player.teleport(new Location(getServer().getWorld(world), x, y, z));
                player.sendMessage(color("&aHas entrado en la arena."));
                return true;
            }
        }

        help(sender);
        return true;
    }

    private void reloadConfigFile(String name) {
        // Los archivos separados se cargan desde disco al reiniciar; config.yml se recarga aqui.
    }

    private ItemStack createItem(String key) {
        Material material;
        String title;
        List<String> lore;
        if (key.equals("espada")) {
            material = Material.DIAMOND_SWORD;
            title = "&bEspada del Vacio";
            lore = Arrays.asList("&7Arma especial de EaglerModern", "&8ID: em1212_espada");
        } else if (key.equals("martillo")) {
            material = Material.IRON_AXE;
            title = "&6Martillo del Guardian";
            lore = Arrays.asList("&7Un arma pesada para la arena", "&8ID: em1212_martillo");
        } else if (key.equals("arco")) {
            material = Material.BOW;
            title = "&dArco Estelar";
            lore = Arrays.asList("&7Arco especial", "&8ID: em1212_arco");
        } else {
            return null;
        }
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(color(title));
        java.util.ArrayList<String> colored = new java.util.ArrayList<String>();
        for (String line : lore) colored.add(color(line));
        meta.setLore(colored);
        item.setItemMeta(meta);
        return item;
    }

    private boolean spawnCreature(Location location, String type) {
        EntityType entityType;
        String name;
        double health;
        boolean boss = false;
        if (type.equals("guardian") || type.equals("jefe")) {
            entityType = EntityType.IRON_GOLEM; name = "&bGuardian Ancestral"; health = 100.0; boss = true;
        } else if (type.equals("bruto")) {
            entityType = EntityType.ZOMBIE; name = "&cBruto de la Arena"; health = 40.0;
        } else if (type.equals("caballero")) {
            entityType = EntityType.WITHER_SKELETON; name = "&5Caballero Oscuro"; health = 80.0; boss = true;
        } else { return false; }
        Entity entity = location.getWorld().spawnEntity(location, entityType);
        if (!(entity instanceof LivingEntity)) return false;
        LivingEntity living = (LivingEntity) entity;
        living.setCustomName(color(name)); living.setCustomNameVisible(true);
        if (living.getAttribute(Attribute.GENERIC_MAX_HEALTH) != null) { living.setMaxHealth(health); living.setHealth(health); }
        if (boss) {
            living.setMetadata("em1212_boss", new FixedMetadataValue(this, type));
            living.setRemoveWhenFarAway(false);
            if (entityType == EntityType.WITHER_SKELETON) {
                EntityEquipment equipment = living.getEquipment();
                if (equipment != null) { equipment.setItemInHand(new ItemStack(Material.DIAMOND_SWORD)); equipment.setHelmet(new ItemStack(Material.IRON_HELMET)); }
            }
            location.getWorld().strikeLightningEffect(location);
            for (Player online : location.getWorld().getPlayers()) {
                if (online.getLocation().distanceSquared(location) <= 2500.0) online.sendMessage(color("&c&l¡Ha aparecido un jefe: " + name + "&c&l!"));
            }
        }
        return true;
    }

    @EventHandler
    public void onBossDeath(EntityDeathEvent event) {
        LivingEntity dead = event.getEntity();
        if (!dead.hasMetadata("em1212_boss")) return;
        event.setDroppedExp(event.getDroppedExp() + 100);
        Player killer = dead.getKiller();
        if (killer != null) {
            killer.getInventory().addItem(new ItemStack(Material.DIAMOND, 5));
            killer.sendMessage(color("&6¡Jefe derrotado! &eHas recibido 5 diamantes y experiencia extra."));
        }
        dead.getWorld().strikeLightningEffect(dead.getLocation());
    }

    private void help(CommandSender sender) {
        sender.sendMessage(color("&8&m-----------------------------"));
        sender.sendMessage(color("&bEaglerModern1212 &7- comandos"));
        sender.sendMessage(color("&f/em1212 give <espada|martillo|arco>"));
        sender.sendMessage(color("&f/em1212 spawn <guardian|bruto|caballero>"));
        sender.sendMessage(color("&f/em1212 boss <guardian|caballero> &7(ADMIN)"));
        sender.sendMessage(color("&f/em1212 arena setspawn &7(ADMIN)"));
        sender.sendMessage(color("&f/em1212 arena join"));
        sender.sendMessage(color("&f/em1212 reload &7(ADMIN)"));
        sender.sendMessage(color("&8&m-----------------------------"));
    }

    private String color(String message) {
        return ChatColor.translateAlternateColorCodes('&', message == null ? "" : message);
    }
}