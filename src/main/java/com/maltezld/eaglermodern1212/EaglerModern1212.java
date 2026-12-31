package com.maltezld.eaglermodern1212;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

public class EaglerModern1212 extends JavaPlugin {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getLogger().info("EaglerModern1212 activado para Minecraft 1.12.2.");
    }

    @Override
    public void onDisable() {
        getLogger().info("EaglerModern1212 desactivado.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("em1212")) {
            return false;
        }

        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("eaglermodern.admin")) {
                sender.sendMessage(color(getConfig().getString("messages.no-permission", "&cNo tienes permiso.")));
                return true;
            }
            reloadConfig();
            sender.sendMessage(color(getConfig().getString("messages.reloaded", "&aConfiguracion recargada.")));
            return true;
        }

        sender.sendMessage(color(getConfig().getString("messages.prefix", "&8[&bEaglerModern&8] ")
                + getConfig().getString("messages.help", "&bUsa /em1212 reload para recargar la configuracion.")));
        return true;
    }

    private String color(String message) {
        return ChatColor.translateAlternateColorCodes('&', message == null ? "" : message);
    }
}