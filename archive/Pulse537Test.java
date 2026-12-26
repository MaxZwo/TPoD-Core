package de.maxzwo.tpodcore;
import java.util.*;import java.nio.file.*;import java.io.*;import org.bukkit.Material;
public class Pulse537Test {
 static boolean enabled;static final Object NONE=new Object();static World world=new World();static Scheduler scheduler=new Scheduler();static int checks;static void ok(boolean b,String label){if(!b)throw new AssertionError(label);checks++;}
 public static class BD {String value;BD(String v){value=v;}public String getAsString(){return value;}}
 public static class Face {public Face getOppositeFace(){return this;}}
 public static class WD extends BD implements org.bukkit.block.data.type.WallSign {WD(){super("wall_sign");}public Face getFacing(){return new Face();}}
 public static class Block {Material type=Material.STONE;BD data=new BD("minecraft:stone");int changes;public Material getType(){return type;}public Object getState(){return new Object();}public BD getBlockData(){return data;}public World getWorld(){return world;}public int getX(){return 1;}public int getY(){return 64;}public int getZ(){return 2;}public void setType(Material type,boolean physics){this.type=type;changes++;}public void setBlockData(BD d,boolean physics){data=d;type=Material.STONE;changes++;}}
 public static class SignBlock {Block attached;String kind="OAK_WALL_SIGN";Object face;SignBlock(Block b){attached=b;}public String getType(){return kind;}public WD getBlockData(){return new WD();}public Block getRelative(Object f){face=f;return attached;}}
 public static class Sign {SignBlock b;Sign(Block b){this.b=new SignBlock(b);}public SignBlock getBlock(){return b;}}
 public static class World {UUID uid=UUID.randomUUID();Block block;public UUID getUID(){return uid;}public Block getBlockAt(int x,int y,int z){return block;}}
 public static class Scheduler {List<Runnable>tasks=new ArrayList<>();List<Long>ticks=new ArrayList<>();public Object runTaskLater(Object p,Runnable r,long ticks){tasks.add(r);this.ticks.add(ticks);return null;}}
 public static class Core {File folder;Core(File f){folder=f;}public File getDataFolder(){return folder;}}
 static Object route(String type,String name,Object[]a){if(type.equals("org.bukkit.Bukkit")){if(name.equals("getScheduler"))return scheduler;if(name.equals("getWorld"))return world;if(name.equals("createBlockData"))return new BD(a[0].toString());}return NONE;}
 public static void main(String[]args)throws Exception {enabled=true;Path folder=Files.createTempDirectory("signal537-");Block block=new Block();world.block=block;Sign sign=new Sign(block);Pulse537.install(new Core(folder.toFile()));
  ok(Pulse537.valid(sign),"attached ordinary solid block valid");ok(Pulse537.pulse(sign),"pulse begins");ok(block.type==Material.REDSTONE_BLOCK&&block.changes==1,"attached block becomes source without new block behind");ok(scheduler.ticks.equals(List.of(30L)),"1.5 seconds is 30 ticks");ok(Pulse537.journal.size()==1&&Files.exists(folder.resolve("signal-pulses.properties")),"restore journal saved");scheduler.tasks.get(0).run();ok(block.type==Material.STONE&&block.data.value.equals("minecraft:stone"),"source restored");ok(Pulse537.active.isEmpty()&&Pulse537.journal.isEmpty(),"journal cleared after restore");
  Pulse537.pulse(sign);Pulse537.pulse(sign);scheduler.tasks.get(1).run();ok(block.type==Material.REDSTONE_BLOCK,"overlapping pulse keeps source powered");scheduler.tasks.get(2).run();ok(block.type==Material.STONE,"latest pulse restores original");
  Pulse537.pulse(sign);Pulse537.shutdown();ok(block.type==Material.STONE&&Pulse537.journal.isEmpty(),"shutdown restores active source");
  block.type=Material.REDSTONE_BLOCK;Pulse537.journal.setProperty(Pulse537.key(block),"minecraft:stone");Pulse537.recover();ok(block.type==Material.STONE,"crash journal recovery");
  for(String kind:List.of("OAK_SIGN","OAK_HANGING_SIGN","OAK_WALL_HANGING_SIGN")){sign.b.kind=kind;ok(Pulse537.valid(sign),"support resolved for "+kind);ok(Pulse537.pulse(sign),"pulse starts for "+kind);if(kind.equals("OAK_SIGN"))ok(sign.b.face==org.bukkit.block.BlockFace.DOWN,"standing sign uses support below");else if(kind.equals("OAK_HANGING_SIGN"))ok(sign.b.face==org.bukkit.block.BlockFace.UP,"hanging sign uses support above");scheduler.tasks.get(scheduler.tasks.size()-1).run();ok(block.type==Material.STONE,"source restored for "+kind);}
  block.type=Material.AIR;ok(!Pulse537.valid(sign)&&!Pulse537.pulse(sign),"invalid support never changed");
  System.out.println("PASS "+checks+" attached-block pulse and restoration checks");
 }
}
