package com.maltezld.cherrytrees;

import java.util.Random;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class CherryTrees extends JavaPlugin {
    private final Random random = new Random();

    @Override public void onEnable() {
        saveDefaultConfig();
        getLogger().info("CherryTrees activado para Paper 1.12.2.");
    }

    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Este comando debe ejecutarlo un jugador.");
            return true;
        }
        Player player = (Player) sender;
        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            player.sendMessage(ChatColor.LIGHT_PURPLE + "CherryTrees: /cherry create | /cherry grove [cantidad]");
            return true;
        }
        if (args[0].equalsIgnoreCase("create")) {
            if (!player.hasPermission("cherrytrees.create")) {
                player.sendMessage(ChatColor.RED + "No tienes permiso.");
                return true;
            }
            Location base = player.getLocation().getBlock().getLocation();
            base.setY(base.getBlockY() - 1);
            if (makeTree(base)) player.sendMessage(ChatColor.LIGHT_PURPLE + "Arbol de cerezo creado.");
            else player.sendMessage(ChatColor.RED + "No hay espacio suficiente para crear el arbol.");
            return true;
        }
        if (args[0].equalsIgnoreCase("grove")) {
            if (!player.hasPermission("cherrytrees.grove")) {
                player.sendMessage(ChatColor.RED + "No tienes permiso.");
                return true;
            }
            int amount = 6;
            if (args.length > 1) {
                try { amount = Integer.parseInt(args[1]); }
                catch (NumberFormatException ex) { player.sendMessage(ChatColor.RED + "Uso: /cherry grove [1-12]"); return true; }
            }
            int max = getConfig().getInt("max-grove-trees", 12);
            amount = Math.max(1, Math.min(amount, max));
            int radius = Math.max(3, getConfig().getInt("grove-radius", 12));
            Location center = player.getLocation();
            int made = 0;
            for (int i = 0; i < amount * 12 && made < amount; i++) {
                double angle = random.nextDouble() * Math.PI * 2.0;
                double distance = 3 + random.nextDouble() * Math.max(1, radius - 3);
                int x = center.getBlockX() + (int)Math.round(Math.cos(angle) * distance);
                int z = center.getBlockZ() + (int)Math.round(Math.sin(angle) * distance);
                int y = center.getWorld().getHighestBlockYAt(x, z);
                if (makeTree(new Location(center.getWorld(), x, y, z))) made++;
            }
            player.sendMessage(ChatColor.LIGHT_PURPLE + "Bosquecillo creado: " + made + " arbol(es).");
            return true;
        }
        player.sendMessage(ChatColor.YELLOW + "Usa /cherry help.");
        return true;
    }

    private boolean makeTree(Location ground) {
        World world = ground.getWorld();
        int x = ground.getBlockX(), y = ground.getBlockY(), z = ground.getBlockZ();
        if (y < 1 || y + 7 >= world.getMaxHeight()) return false;
        Block floor = world.getBlockAt(x, y, z);
        if (floor.getType() == Material.AIR) return false;
        boolean onlyAir = getConfig().getBoolean("only-air", true);
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++)
            for (int dy = 1; dy <= 7; dy++) {
                Block b = world.getBlockAt(x + dx, y + dy, z + dz);
                if (onlyAir && b.getType() != Material.AIR) return false;
            }

        // Tronco de roble como sustituto compatible con 1.12.2.
        for (int dy = 1; dy <= 5; dy++) world.getBlockAt(x, y + dy, z).setType(Material.LOG);
        // Copa rosa: lana rosa (data 6) y hojas para dar volumen.
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
            for (int dy = 4; dy <= 6; dy++) {
                int manhattan = Math.abs(dx) + Math.abs(dz);
                if (manhattan <= 3 && !(dx == 0 && dz == 0 && dy <= 5)) {
                    Block b = world.getBlockAt(x + dx, y + dy, z + dz);
                    if (b.getType() == Material.AIR) {
                        if (random.nextBoolean()) { b.setType(Material.WOOL); b.setData((byte)6); }
                        else b.setType(Material.LEAVES);
                    }
                }
            }
        }
        // Dos ramas bajas para una silueta mas natural.
        for (int side : new int[]{-1, 1}) {
            Block branch = world.getBlockAt(x + side, y + 4, z);
            if (branch.getType() == Material.AIR) branch.setType(Material.LOG);
        }
        return true;
    }
}