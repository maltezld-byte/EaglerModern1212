package com.maltezld.eyelaser;
import java.util.*;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.command.*;
import org.bukkit.entity.*;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.*;
import org.bukkit.util.Vector;

public class EyeLaser extends JavaPlugin implements CommandExecutor {
 private final Map<UUID,BukkitTask> activeLasers=new HashMap<UUID,BukkitTask>();
 private final Map<UUID,Long> lastDamage=new HashMap<UUID,Long>();
 // Airplane-scale beam: 70 blocks long and 20 blocks across.
 private static final double RANGE=70.0, DAMAGE=6.0, BEAM_RADIUS=10.0;
 private static final long DAMAGE_INTERVAL_MS=1000L;
 public void onEnable(){getCommand("laser").setExecutor(this);getLogger().info("Airplane-size EyeLaser enabled for Java 8 / Paper 1.12.2");}
 public void onDisable(){for(BukkitTask t:activeLasers.values())t.cancel();activeLasers.clear();lastDamage.clear();}
 public boolean onCommand(CommandSender s,Command c,String l,String[] a){
  if(!(s instanceof Player)){s.sendMessage("Only players can use this.");return true;}
  Player p=(Player)s;
  if(!p.hasPermission("eyelaser.use")){p.sendMessage(ChatColor.RED+"No permission.");return true;}
  if(a.length==0||a[0].equalsIgnoreCase("toggle")){toggle(p);return true;}
  String x=a[0].toLowerCase();
  if(x.equals("on")||x.equals("fire")||x.equals("shoot"))start(p);
  else if(x.equals("off")||x.equals("stop"))stop(p);
  else if(x.equals("help")){p.sendMessage(ChatColor.GOLD+"AIRPLANE-SIZE EYE LASER");p.sendMessage(ChatColor.YELLOW+"/laser on - activate");p.sendMessage(ChatColor.YELLOW+"/laser off - deactivate");p.sendMessage(ChatColor.YELLOW+"/laser - toggle");}
  else p.sendMessage(ChatColor.RED+"Use /laser on, /laser off or /laser help.");
  return true;
 }
 private void toggle(Player p){if(activeLasers.containsKey(p.getUniqueId()))stop(p);else start(p);}
 private void start(final Player p){
  final UUID id=p.getUniqueId();
  if(activeLasers.containsKey(id)){p.sendMessage(ChatColor.RED+"Laser already on. Use /laser off.");return;}
  p.sendMessage(ChatColor.RED.toString()+ChatColor.BOLD+"AIRPLANE-SIZE EYE LASER ACTIVATED!");
  p.getWorld().playSound(p.getLocation(),Sound.ENTITY_GHAST_SHOOT,1.0f,0.8f);
  BukkitTask task=new BukkitRunnable(){public void run(){
   if(!p.isOnline()||!p.isValid()){activeLasers.remove(id);cancel();return;}
   renderBeam(p);
  }}.runTaskTimer(this,0L,4L);
  activeLasers.put(id,task);
 }
 private void stop(Player p){
  BukkitTask t=activeLasers.remove(p.getUniqueId());
  if(t!=null){t.cancel();p.sendMessage(ChatColor.GRAY+"Giant laser OFF.");p.getWorld().playSound(p.getLocation(),Sound.BLOCK_FIRE_EXTINGUISH,0.8f,0.8f);}
  else p.sendMessage(ChatColor.YELLOW+"Laser is already off.");
 }
 private void renderBeam(Player shooter){
  Location eye=shooter.getEyeLocation().clone(); Vector dir=eye.getDirection().normalize();
  Vector side=dir.clone().crossProduct(new Vector(0,1,0));
  if(side.lengthSquared()<0.0001)side=dir.clone().crossProduct(new Vector(1,0,0));
  side.normalize(); Vector vertical=dir.clone().crossProduct(side).normalize();
  World world=shooter.getWorld(); Set<UUID> hit=new HashSet<UUID>();
  // 70-block length, 20-block diameter. A bright outer shell plus inner rings
  // makes the beam look broad without flooding a 1.12.2/Eagler server with particles.
  for(double d=0.5;d<=RANGE;d+=1.5){
   Location point=eye.clone().add(dir.clone().multiply(d)); Block b=point.getBlock();
   if(b.getType().isSolid()){world.spawnParticle(Particle.FLAME,point,50,1.5,1.5,1.5,0.04);world.spawnParticle(Particle.REDSTONE,point,35,1.5,1.5,1.5,0.0);break;}
   world.spawnParticle(Particle.REDSTONE,point,10,0.25,0.25,0.25,0.0);
   world.spawnParticle(Particle.FLAME,point,5,0.3,0.3,0.3,0.01);
   for(int ring=1;ring<=3;ring++){
    double radius=BEAM_RADIUS*ring/3.0;
    int points=ring*12;
    for(int i=0;i<points;i++){
     double angle=Math.PI*2.0*i/points;
     Vector off=side.clone().multiply(Math.cos(angle)*radius).add(vertical.clone().multiply(Math.sin(angle)*radius));
     Location edge=point.clone().add(off);
     world.spawnParticle(Particle.REDSTONE,edge,1,0.08,0.08,0.08,0.0);
     if(ring==3)world.spawnParticle(Particle.FLAME,edge,1,0.05,0.05,0.05,0.0);
    }
   }
   for(Entity e:world.getNearbyEntities(point,BEAM_RADIUS,BEAM_RADIUS,BEAM_RADIUS)){
    if(!(e instanceof LivingEntity)||e.getUniqueId().equals(shooter.getUniqueId()))continue;
    UUID target=e.getUniqueId();
    if(hit.add(target)){
     Long prev=lastDamage.get(target);long now=System.currentTimeMillis();
     if(prev==null||now-prev.longValue()>=DAMAGE_INTERVAL_MS){
      LivingEntity living=(LivingEntity)e;living.damage(DAMAGE,shooter);living.setFireTicks(40);
      living.setVelocity(living.getVelocity().add(dir.clone().multiply(0.25)));
      lastDamage.put(target,now);world.playSound(point,Sound.ENTITY_BLAZE_HURT,0.35f,0.8f);
     }
    }
   }
  }
 }
}