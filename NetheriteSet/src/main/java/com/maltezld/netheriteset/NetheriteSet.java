package com.maltezld.netheriteset;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

public class NetheriteSet extends JavaPlugin {
    private static final String PREFIX = ChatColor.DARK_GRAY + "[" + ChatColor.GOLD + "Netherite" + ChatColor.DARK_GRAY + "] " + ChatColor.GRAY;

    @Override
    public void onEnable() {
        getLogger().info("NetheriteSet enabled for 1.12.2 / Java 8.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("This command can only be used in-game.");
            return true;
        }
        if (!sender.hasPermission("netheriteset.give")) {
            sender.sendMessage(PREFIX + ChatColor.RED + "No tienes permiso.");
            return true;
        }
        if (args.length == 0 || !args[0].equalsIgnoreCase("give")) {
            sender.sendMessage(PREFIX + "Usa " + ChatColor.YELLOW + "/netherite give");
            return true;
        }

        Player player = (Player) sender;
        ItemStack[] kit = new ItemStack[] {
            make(Material.DIAMOND_HELMET, "Casco de Netherite", Enchantment.PROTECTION_ENVIRONMENTAL, 4, Enchantment.DURABILITY, 3),
            make(Material.DIAMOND_CHESTPLATE, "Pechera de Netherite", Enchantment.PROTECTION_ENVIRONMENTAL, 4, Enchantment.DURABILITY, 3),
            make(Material.DIAMOND_LEGGINGS, "Pantalones de Netherite", Enchantment.PROTECTION_ENVIRONMENTAL, 4, Enchantment.DURABILITY, 3),
            make(Material.DIAMOND_BOOTS, "Botas de Netherite", Enchantment.PROTECTION_ENVIRONMENTAL, 4, Enchantment.PROTECTION_FALL, 4, Enchantment.DURABILITY, 3),
            make(Material.DIAMOND_SWORD, "Espada de Netherite", Enchantment.DAMAGE_ALL, 5, Enchantment.FIRE_ASPECT, 2, Enchantment.DURABILITY, 3),
            make(Material.DIAMOND_PICKAXE, "Pico de Netherite", Enchantment.DIG_SPEED, 5, Enchantment.LOOT_BONUS_BLOCKS, 3, Enchantment.DURABILITY, 3),
            make(Material.DIAMOND_AXE, "Hacha de Netherite", Enchantment.DIG_SPEED, 5, Enchantment.DAMAGE_ALL, 5, Enchantment.DURABILITY, 3),
            make(Material.DIAMOND_SPADE, "Pala de Netherite", Enchantment.DIG_SPEED, 5, Enchantment.DURABILITY, 3),
            make(Material.DIAMOND_HOE, "Azada de Netherite", Enchantment.DIG_SPEED, 5, Enchantment.DURABILITY, 3)
        };
        for (ItemStack item : kit) {
            java.util.Map<Integer, ItemStack> leftovers = player.getInventory().addItem(item);
            for (ItemStack leftover : leftovers.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), leftover);
            }
        }
        player.sendMessage(PREFIX + ChatColor.GREEN + "¡Has recibido el conjunto completo de Netherite!");
        player.sendMessage(ChatColor.GRAY + "Adaptación visual para Minecraft 1.12.2: los objetos usan materiales de diamante.");
        return true;
    }

    private ItemStack make(Material material, String name, Object... enchantments) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.DARK_GRAY + "" + ChatColor.BOLD + name);
        List<String> lore = new ArrayList<String>();
        lore.add(ChatColor.GRAY + "Conjunto Netherite");
        lore.add(ChatColor.DARK_PURPLE + "Adaptado para 1.12.2");
        meta.setLore(lore);
        for (int i = 0; i + 1 < enchantments.length; i += 2) {
            meta.addEnchant((Enchantment) enchantments[i], (Integer) enchantments[i + 1], true);
        }
        item.setItemMeta(meta);
        return item;
    }
}