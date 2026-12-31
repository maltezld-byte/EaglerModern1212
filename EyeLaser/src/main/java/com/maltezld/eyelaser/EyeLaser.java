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
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

public class EyeLaser extends JavaPlugin implements CommandExecutor {
    private final Map<UUID, BukkitTask> activeLasers = new HashMap<UUID, BukkitTask>();
    private final Map<UUID, Long> lastDamage = new HashMap<UUID, Long>();
    private static final double RANGE = 30.0;
    private static final double DAMAGE = 6.0;
    private static final long DAMAGE_INTERVAL_MS = 1000L;

    @Override
    public void onEnable() {
        getCommand("laser").setExecutor(this);
        getLogger().info("EyeLaser persistent beam enabled for Paper 1.12.2!");
    }

    @Override
    public void onDisable() {
        for (BukkitTask task : activeLasers.values()) {
            task.cancel();
        }
        activeLasers.clear();
        lastDamage.clear();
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

        if (args.length == 0 || args[0].equalsIgnoreCase("toggle")) {
            toggleLaser(player);
            return true;
        }

        String action = args[0].toLowerCase();
        if (action.equals("on") || action.equals("fire") || action.equals("shoot")) {
            startLaser(player);
        } else if (action.equals("off") || action.equals("stop")) {
            stopLaser(player);
        } else if (action.equals("help")) {
            player.sendMessage(ChatColor.GOLD + "EyeLaser commands:");
            player.sendMessage(ChatColor.YELLOW + "/laser on " + ChatColor.GRAY + "- Keep the large eye beam on");
            player.sendMessage(ChatColor.YELLOW + "/laser off " + ChatColor.GRAY + "- Turn the beam off");
            player.sendMessage(ChatColor.YELLOW + "/laser " + ChatColor.GRAY + "- Toggle the beam");
        } else {
            player.sendMessage(ChatColor.RED + "Use /laser on, /laser off or /laser help.");
        }
        return true;
    }

    private void toggleLaser(Player player) {
        if (activeLasers.containsKey(player.getUniqueId())) {
            stopLaser(player);
        } else {
            startLaser(player);
        }
    }

    private void startLaser(final Player player) {
        UUID id = player.getUniqueId();
        if (activeLasers.containsKey(id)) {
            player.sendMessage(ChatColor.RED + "Your eye laser is already on. Use /laser off to stop it.");
            return;
        }

        player.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + "EYE LASER ACTIVATED!");
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_GHAST_SHOOT, 0.8f, 1.5f);

        BukkitTask task = new BukkitRunnable() {
            @Override
            public void run() {
                if (!player.isOnline() || !player.isValid()) {
                    stopLaser(player);
                    return;
                }
                renderBeam(player);
            }
        }.runTaskTimer(this, 0L, 2L);

        activeLasers.put(id, task);
    }

    private void stopLaser(Player player) {
        BukkitTask task = activeLasers.remove(player.getUniqueId());
        if (task != null) {
            task.cancel();
            player.sendMessage(ChatColor.GRAY + "Your eye laser is now OFF.");
            player.getWorld().playSound(player.getLocation(), Sound.BLOCK_FIRE_EXTINGUISH, 0.7f, 1.2f);
        } else {
            player.sendMessage(ChatColor.YELLOW + "Your eye laser is already off.");
        }
    }

    private void renderBeam(Player shooter) {
        Location eye = shooter.getEyeLocation().clone();
        Vector direction = eye.getDirection().normalize();
        Vector side = direction.clone().crossProduct(new Vector(0, 1, 0));
        if (side.lengthSquared() < 0.0001) {
            side = direction.clone().crossProduct(new Vector(1, 0, 0));
        }
        side.normalize().multiply(0.20);
        Vector vertical = direction.clone().crossProduct(side).normalize().multiply(0.20);
        World world = shooter.getWorld();
        Set<UUID> hitThisPass = new HashSet<UUID>();

        for (double distance = 0.35; distance <= RANGE; distance += 0.40) {
            Location point = eye.clone().add(direction.clone().multiply(distance));
            Block block = point.getBlock();
            if (block.getType().isSolid()) {
                world.spawnParticle(Particle.FLAME, point, 8, 0.12, 0.12, 0.12, 0.01);
                world.spawnParticle(Particle.REDSTONE, point, 5, 0.10, 0.10, 0.10, 0.0);
                break;
            }

            // A broad, bright beam made from a thick red core and a fiery outer glow.
            world.spawnParticle(Particle.REDSTONE, point, 4, 0.045, 0.045, 0.045, 0.0);
            world.spawnParticle(Particle.FLAME, point, 2, 0.07, 0.07, 0.07, 0.0);
            world.spawnParticle(Particle.REDSTONE, point.clone().add(side), 2, 0.025, 0.025, 0.025, 0.0);
            world.spawnParticle(Particle.REDSTONE, point.clone().subtract(side), 2, 0.025, 0.025, 0.025, 0.0);
            world.spawnParticle(Particle.REDSTONE, point.clone().add(vertical), 2, 0.025, 0.025, 0.025, 0.0);
            world.spawnParticle(Particle.REDSTONE, point.clone().subtract(vertical), 2, 0.025, 0.025, 0.025, 0.0);

            for (Entity entity : world.getNearbyEntities(point, 0.55, 0.55, 0.55)) {
                if (!(entity instanceof LivingEntity) || entity.getUniqueId().equals(shooter.getUniqueId())) {
                    continue;
                }
                UUID targetId = entity.getUniqueId();
                if (hitThisPass.add(targetId)) {
                    Long previous = lastDamage.get(targetId);
                    long now = System.currentTimeMillis();
                    if (previous == null || now - previous.longValue() >= DAMAGE_INTERVAL_MS) {
                        LivingEntity target = (LivingEntity) entity;
                        target.damage(DAMAGE, shooter);
                        target.setFireTicks(40);
                        target.setVelocity(target.getVelocity().add(direction.clone().multiply(0.20)));
                        lastDamage.put(targetId, now);
                        world.playSound(point, Sound.ENTITY_BLAZE_HURT, 0.45f, 1.5f);
                    }
                }
            }
        }
    }
}
