package com.maltezld.modern1212;

import java.util.*;
import org.bukkit.*;
import org.bukkit.command.*;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

public class Modern1212 extends JavaPlugin implements Listener {
    private final Map<UUID, Long> maceFall = new HashMap<UUID, Long>();

    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("Modern1212 activado para Java 8 / Paper 1.12.2");
    }

    private ItemStack item(Material material, String name, String lore, int amount) {
        ItemStack stack = new ItemStack(material, amount);
        ItemMeta meta = stack.getItemMeta();
        meta.setDisplayName(ChatColor.LIGHT_PURPLE + name);
        meta.setLore(Arrays.asList(ChatColor.GRAY + lore, ChatColor.DARK_GRAY + "Modern 1.21.2 - Eagler"));
        stack.setItemMeta(meta);
        return stack;
    }

    private List<ItemStack> items() {
        List<ItemStack> list = new ArrayList<ItemStack>();
        list.add(item(Material.IRON_AXE, "Mazo", "Golpea desde el aire para causar daño extra.", 1));
        list.add(item(Material.SNOWBALL, "Carga de viento", "Lanzala para empujar entidades.", 16));
        list.add(item(Material.BLAZE_ROD, "Vara de brisa", "Objeto inspirado en la brisa.", 1));
        list.add(item(Material.TRIPWIRE_HOOK, "Llave de prueba", "Llave decorativa de las camaras.", 1));
        list.add(item(Material.DIAMOND_HELMET, "Casco de netherita", "Proteccion moderna simulada.", 1));
        list.add(item(Material.DIAMOND_CHESTPLATE, "Pechera de netherita", "Armadura moderna simulada.", 1));
        list.add(item(Material.DIAMOND_LEGGINGS, "Pantalones de netherita", "Armadura moderna simulada.", 1));
        list.add(item(Material.DIAMOND_BOOTS, "Botas de netherita", "Armadura moderna simulada.", 1));
        list.add(item(Material.DIAMOND_SWORD, "Espada de netherita", "Arma moderna simulada.", 1));
        list.add(item(Material.DIAMOND_PICKAXE, "Pico de netherita", "Herramienta moderna simulada.", 1));
        list.add(item(Material.DIAMOND_AXE, "Hacha de netherita", "Herramienta moderna simulada.", 1));
        list.add(item(Material.DIAMOND_SHOVEL, "Pala de netherita", "Herramienta moderna simulada.", 1));
        list.add(item(Material.DIAMOND_HOE, "Azada de netherita", "Herramienta moderna simulada.", 1));
        list.add(item(Material.PINK_WOOL, "Cerezo - hojas", "Bloque decorativo rosa.", 32));
        list.add(item(Material.LOG_2, "Madera de cerezo", "Tronco decorativo.", 32));
        list.add(item(Material.PINK_WOOL, "Petalos rosas", "Decoracion inspirada en el cerezo.", 32));
        list.add(item(Material.COPPER_BLOCK, "Bloque de cobre", "Bloque decorativo inspirado en cobre.", 32));
        list.add(item(Material.AMETHYST_BLOCK, "Bloque amatista", "Cristal decorativo.", 32));
        list.add(item(Material.PRISMARINE_CRYSTALS, "Fragmento de amatista", "Cristal brillante decorativo.", 16));
        list.add(item(Material.GLOWSTONE_DUST, "Polvo luminoso", "Ingrediente decorativo.", 16));
        list.add(item(Material.SHIELD, "Escudo reforzado", "Escudo con nombre moderno.", 1));
        list.add(item(Material.CROSSBOW, "Ballesta", "Arma de distancia decorativa.", 1));
        list.add(item(Material.FIREWORK_ROCKET, "Cohete", "Cohete de celebracion.", 16));
        list.add(item(Material.TURTLE_HELMET, "Casco de tortuga", "Casco especial.", 1));
        list.add(item(Material.GOLDEN_APPLE, "Manzana dorada mejorada", "Comida especial.", 4));
        list.add(item(Material.ENDER_PEARL, "Perla de teletransporte", "Teletransporte clasico.", 8));
        list.add(item(Material.ELYTRA, "Alas", "Alas decorativas; vuelo depende del cliente.", 1));
        list.add(item(Material.SEA_LANTERN, "Lampara marina", "Bloque luminoso.", 16));
        list.add(item(Material.OBSERVER, "Observador", "Bloque tecnico.", 16));
        list.add(item(Material.PURPUR_BLOCK, "Bloque purpur", "Construccion moderna.", 32));
        list.add(item(Material.PRISMARINE, "Prismarina", "Bloque decorativo.", 32));
        return list;
    }

    private ItemStack named(ItemStack stack, String display) {
        ItemMeta meta = stack.getItemMeta();
        meta.setDisplayName(ChatColor.LIGHT_PURPLE + display);
        meta.setLore(Arrays.asList(ChatColor.GRAY + "Objeto Modern 1.21.2 simulado", ChatColor.DARK_GRAY + "Compatible Paper 1.12.2"));
        if (stack.getType().name().contains("DIAMOND") || stack.getType() == Material.IRON_AXE) {
            meta.addEnchant(Enchantment.DURABILITY, 3, true);
        }
        stack.setItemMeta(meta);
        return stack;
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("modern")) return false;
        if (!(sender instanceof Player)) {
            sender.sendMessage("Este comando debe usarlo un jugador.");
            return true;
        }
        Player player = (Player) sender;
        if (!player.hasPermission("modern1212.use")) {
            player.sendMessage(ChatColor.RED + "No tienes permiso.");
            return true;
        }
        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            player.sendMessage(ChatColor.GOLD + "=== MODERN 1.21.2 ===");
            player.sendMessage(ChatColor.YELLOW + "/modern giveall - Recibir todos los objetos");
            player.sendMessage(ChatColor.YELLOW + "/modern mace - Recibir el mazo");
            player.sendMessage(ChatColor.YELLOW + "/modern wind - Recibir cargas de viento");
            player.sendMessage(ChatColor.YELLOW + "/modern netherite - Recibir set de netherita");
            player.sendMessage(ChatColor.YELLOW + "/modern blocks - Recibir bloques decorativos");
            return true;
        }
        if (!player.hasPermission("modern1212.admin")) {
            player.sendMessage(ChatColor.RED + "Necesitas ser OP para entregar objetos.");
            return true;
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        if (sub.equals("giveall")) {
            for (ItemStack stack : items()) give(player, stack);
            player.sendMessage(ChatColor.GREEN + "Has recibido el paquete Modern 1.21.2.");
        } else if (sub.equals("mace")) {
            give(player, item(Material.IRON_AXE, "Mazo", "Salta y golpea para causar daño extra.", 1));
        } else if (sub.equals("wind")) {
            give(player, item(Material.SNOWBALL, "Carga de viento", "Lanzala para empujar entidades.", 16));
        } else if (sub.equals("netherite")) {
            Material[] mats = {Material.DIAMOND_HELMET, Material.DIAMOND_CHESTPLATE, Material.DIAMOND_LEGGINGS, Material.DIAMOND_BOOTS, Material.DIAMOND_SWORD, Material.DIAMOND_PICKAXE, Material.DIAMOND_AXE, Material.DIAMOND_SHOVEL, Material.DIAMOND_HOE};
            String[] names = {"Casco de netherita","Pechera de netherita","Pantalones de netherita","Botas de netherita","Espada de netherita","Pico de netherita","Hacha de netherita","Pala de netherita","Azada de netherita"};
            for (int i=0;i<mats.length;i++) give(player, named(new ItemStack(mats[i]), names[i]));
        } else if (sub.equals("blocks")) {
            for (ItemStack stack : items()) if (stack.getType().isBlock()) give(player, stack);
        } else {
            player.sendMessage(ChatColor.RED + "Subcomando desconocido. Usa /modern help");
        }
        return true;
    }

    private void give(Player player, ItemStack stack) {
        HashMap<Integer, ItemStack> left = player.getInventory().addItem(stack);
        for (ItemStack extra : left.values()) player.getWorld().dropItemNaturally(player.getLocation(), extra);
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        ItemStack hand = event.getItem();
        if (hand == null || !hand.hasItemMeta() || !hand.getItemMeta().hasDisplayName()) return;
        String name = ChatColor.stripColor(hand.getItemMeta().getDisplayName());
        Player player = event.getPlayer();
        if (name.equalsIgnoreCase("Carga de viento")) {
            if (hand.getType() != Material.SNOWBALL) return;
            Snowball ball = player.launchProjectile(Snowball.class);
            ball.setVelocity(player.getLocation().getDirection().multiply(1.7));
            ball.setCustomName("MODERN_WIND");
            ball.setCustomNameVisible(false);
            if (hand.getAmount() <= 1) player.getInventory().setItemInHand(null); else hand.setAmount(hand.getAmount()-1);
            event.setCancelled(true);
        } else if (name.equalsIgnoreCase("Mazo")) {
            maceFall.put(player.getUniqueId(), System.currentTimeMillis());
            player.sendMessage(ChatColor.GRAY + "Mazo preparado: golpea mientras caes.");
        }
    }

    @EventHandler
    public void onProjectileHit(org.bukkit.event.entity.ProjectileHitEvent event) {
        if (!(event.getEntity() instanceof Snowball)) return;
        Snowball ball = (Snowball) event.getEntity();
        if (!"MODERN_WIND".equals(ball.getCustomName())) return;
        for (Entity entity : ball.getNearbyEntities(4, 3, 4)) {
            if (entity instanceof LivingEntity && entity != ball.getShooter()) {
                Vector push = entity.getLocation().toVector().subtract(ball.getLocation().toVector()).normalize().multiply(1.8).setY(0.8);
                entity.setVelocity(push);
            }
        }
        ball.getWorld().playEffect(ball.getLocation(), Effect.EXPLOSION_LARGE, 0);
    }

    @EventHandler
    public void onDamage(org.bukkit.event.entity.EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player)) return;
        Player player = (Player) event.getDamager();
        ItemStack hand = player.getItemInHand();
        if (hand == null || !hand.hasItemMeta() || !hand.getItemMeta().hasDisplayName()) return;
        if (!"Mazo".equals(ChatColor.stripColor(hand.getItemMeta().getDisplayName()))) return;
        if (player.getFallDistance() > 2.0f) {
            event.setDamage(event.getDamage() + Math.min(18.0, player.getFallDistance() * 2.5));
            player.getWorld().playEffect(event.getEntity().getLocation(), Effect.EXPLOSION, 0);
            player.setFallDistance(0);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) { maceFall.remove(event.getPlayer().getUniqueId()); }
}