package com.maltezld.eyelaser;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

public class EyeLaser extends JavaPlugin implements CommandExecutor {
    private final Map<UUID, Long> cooldowns = new HashMap<UUID, Long>();
    private static final long COOLDOWN_MS = 2000L;
    private static final double RANGE = 30.0;
    private static final double DAMAGE = 6.0;

    @Override
    public void onEnable() {
        getCommand("laser").setExecutor(this);
        getLogger().info("EyeLaser enabled for Paper 1.12.2!");
    }

    @Override
    public void onDisable() {
        cooldowns.clear();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("This command can only be used in game.");
            return true;
        }
        Player player = (Player) sender;
        if (!player.hasPermission("eyelaser.use")) {
            player.sendMessage(ChatColor.RED + "You do not have permission.");
            return true;
        }
        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            player.sendMessage(ChatColor.GOLD + "EyeLaser commands:");
            player.sendMessage(ChatColor.YELLOW + "/laser fire " + ChatColor.GRAY + "- Shoot a laser from your eyes");
            player.sendMessage(ChatColor.YELLOW + "/laser " + ChatColor.GRAY + "- Same as /laser fire");
            return true;
        }
        if (!args[0].equalsIgnoreCase("fire") && !args[0].equalsIgnoreCase("shoot")) {
            player.sendMessage(ChatColor.RED + "Use /laser fire or /laser help.");
            return true;
        }

        long now = System.currentTimeMillis();
        Long last = cooldowns.get(player.getUniqueId());
        if (last != null && now - last.longValue() < COOLDOWN_MS) {
            long seconds = (COOLDOWN_MS - (now - last.longValue()) + 999L) / 1000L;
            player.sendMessage(ChatColor.RED + "Wait " + seconds + " second(s) before firing again.");
            return true;
        }
        cooldowns.put(player.getUniqueId(), now);
        fireLaser(player);
        return true;
    }

    private void fireLaser(Player shooter) {
        Location eye = shooter.getEyeLocation().clone();
        Vector direction = eye.getDirection().normalize();
        World world = shooter.getWorld();
        Set<UUID> hitEntities = new HashSet<UUID>();
        shooter.getWorld().playSound(eye, Sound.ENTITY_GHAST_SHOOT, 0.8f, 1.6f);

        for (double distance = 0.5; distance <= RANGE; distance += 0.35) {
            Location point = eye.clone().add(direction.clone().multiply(distance));
            Block block = point.getBlock();
            if (block.getType().isSolid()) {
                world.spawnParticle(Particle.FLAME, point, 5, 0.08, 0.08, 0.08, 0.01);
                break;
            }

            world.spawnParticle(Particle.REDSTONE, point, 2, 0.02, 0.02, 0.02, 0.0);
            world.spawnParticle(Particle.FLAME, point, 1, 0.03, 0.03, 0.03, 0.0);

            for (Entity entity : world.getNearbyEntities(point, 0.45, 0.45, 0.45)) {
                if (!(entity instanceof LivingEntity) || entity.getUniqueId().equals(shooter.getUniqueId())) {
                    continue;
                }
                if (hitEntities.add(entity.getUniqueId())) {
                    LivingEntity target = (LivingEntity) entity;
                    target.damage(DAMAGE, shooter);
                    target.setFireTicks(40);
                    target.setVelocity(target.getVelocity().add(direction.clone().multiply(0.25)));
                    world.playSound(point, Sound.ENTITY_BLAZE_HURT, 0.6f, 1.4f);
                }
            }
        }
        shooter.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "Pew! " + ChatColor.GRAY + "You fired your eye laser.");
    }
}
