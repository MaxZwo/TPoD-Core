package de.maxzwo.tpodcore;
import java.nio.file.*;import java.io.*;import java.util.*;
public final class WorldPaths574 {
 public static void safe(Path p)throws IOException{for(Path q=p.toAbsolutePath();q!=null;q=q.getParent())if(Files.isSymbolicLink(q))throw new IOException("Symbolischer Weltpfad nicht erlaubt: "+q);}
 public static Path resolve(Path root,String name)throws IOException{
  Properties props=new Properties();Path cfg=root.resolve("server.properties");if(Files.isRegularFile(cfg))try(var in=Files.newInputStream(cfg)){props.load(in);}
  Path level=root.resolve(props.getProperty("level-name","world")).normalize();safe(level);
  List<Path> hits=new ArrayList<>();find(root,name,hits);find(level.resolve("dimensions/minecraft"),name,hits);
  if(hits.size()>1)throw new IOException("Mehrere Weltordner passen zu "+name+": "+hits);
  return hits.isEmpty()?null:hits.get(0);
 }
 static void find(Path dir,String name,List<Path> hits)throws IOException{if(!Files.isDirectory(dir))return;safe(dir);try(var files=Files.list(dir)){for(Path p:files.filter(x->x.getFileName().toString().equalsIgnoreCase(name)).toList()){safe(p);if(!Files.isDirectory(p))throw new IOException("Ungültiger Weltordner: "+p);if(!hits.contains(p))hits.add(p);}}}
 public static boolean dimension(Path p){Path ns=p.toAbsolutePath().normalize().getParent();return ns!=null&&ns.getParent()!=null&&ns.getParent().getFileName().toString().equals("dimensions");}
 public static boolean valid(Path p){return Files.isRegularFile(p.resolve("level.dat"))||Files.isRegularFile(p.resolve("data/paper/metadata.dat"))||Files.isRegularFile(p.resolve("data/minecraft/world_gen_settings.dat"));}
 public static void validate(Path p)throws IOException{safe(p);if(!valid(p))throw new IOException("Weltmetadaten fehlen: "+p);}
 public static boolean exists(Path p){return Files.isRegularFile(p.resolve("manifest.properties"))&&valid(p.resolve("content"));}
}
