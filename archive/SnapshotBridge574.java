package de.maxzwo.tpodcore;
import java.nio.file.*;import java.io.*;import java.util.*;import java.security.*;
/** Keeps legacy snapshots intact; converts only dimension payload and keeps shared player storage outside the transaction. */
public final class SnapshotBridge574 {
 static Path modern(Path snapshot){return snapshot.resolveSibling(snapshot.getFileName()+".paper26");}
 public static boolean exists(Path s){return WorldSnapshotStore458.exists(s)||WorldSnapshotStore458.exists(modern(s));}
 public static void recoverSnapshot(Path s)throws IOException{WorldSnapshotStore458.recoverSnapshot(s);WorldSnapshotStore458.recoverSnapshot(modern(s));}
 public static void capture(Path world,Path snapshot)throws IOException{Path active=WorldPaths574.dimension(world)?modern(snapshot):snapshot;WorldSnapshotStore458.capture(world,active);SnapshotRetention588.after(world,snapshot,active);}
 public static void restore(Path world,Path snapshot)throws IOException{
  if(!WorldPaths574.dimension(world)){WorldSnapshotStore458.restore(world,snapshot);SnapshotRetention588.after(world,snapshot,snapshot);return;}
  Path target=modern(snapshot);WorldSnapshotStore458.recoverSnapshot(target);
  if(!WorldSnapshotStore458.exists(target)){
   if(Files.exists(target))throw new IOException("Unvollständige Dimensionsvorlage wird nicht überschrieben: "+target);
   verify(snapshot);Path stage=Files.createTempDirectory(snapshot.getParent(),".migration26-");
   try{
    // Dimension metadata is already migrated by Paper. Never copy legacy level.dat/player files into it.
    copy(world.resolve("data"),stage.resolve("data"));
    for(String part:List.of("region","entities","poi"))copy(snapshot.resolve("content").resolve(part),stage.resolve(part));
    WorldSnapshotStore458.capture(stage,target);
   }finally{remove(stage);}
  }
  WorldSnapshotStore458.restore(world,target);SnapshotRetention588.after(world,snapshot,target);
 }
 static void verify(Path snapshot)throws IOException{
  if(!WorldSnapshotStore458.exists(snapshot))throw new IOException("Alte Weltvorlage fehlt: "+snapshot);
  Properties expected=WorldSnapshotStore458.properties(snapshot.resolve("manifest.properties"));Set<String> actual=new HashSet<>();Path content=snapshot.resolve("content");WorldPaths574.safe(content);
  try(var files=Files.walk(content)){for(Path p:files.toList()){WorldPaths574.safe(p);if(Files.isDirectory(p))continue;String key=content.relativize(p).toString().replace(File.separatorChar,'/');actual.add(key);try{MessageDigest hash=MessageDigest.getInstance("SHA-256");try(var in=Files.newInputStream(p)){byte[] buf=new byte[65536];for(int n;(n=in.read(buf))!=-1;)hash.update(buf,0,n);}if(!HexFormat.of().formatHex(hash.digest()).equals(expected.getProperty(key)))throw new IOException("Alte Snapshot-Prüfsumme falsch: "+key);}catch(NoSuchAlgorithmException e){throw new IOException(e);}}}
  if(!actual.equals(expected.stringPropertyNames()))throw new IOException("Alte Snapshot-Dateiliste stimmt nicht überein");
 }
 static void copy(Path from,Path to)throws IOException{if(!Files.exists(from,LinkOption.NOFOLLOW_LINKS))return;WorldPaths574.safe(from);try(var files=Files.walk(from)){for(Path p:files.toList()){WorldPaths574.safe(p);Path dest=to.resolve(from.relativize(p));if(Files.isDirectory(p))Files.createDirectories(dest);else{if(!Files.isRegularFile(p))throw new IOException("Ungültige Weltdatei: "+p);Files.createDirectories(dest.getParent());Files.copy(p,dest);}}}}
 static void remove(Path p)throws IOException{if(!Files.exists(p,LinkOption.NOFOLLOW_LINKS))return;try(var files=Files.walk(p)){for(Path q:files.sorted(Comparator.reverseOrder()).toList())Files.delete(q);}}
}
