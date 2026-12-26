package de.maxzwo.tpodcore;
import java.io.*;import java.nio.file.*;import java.nio.file.attribute.BasicFileAttributes;import java.lang.reflect.*;import java.time.Instant;import java.util.*;import java.util.logging.Logger;
public final class ModuleFolder538 {
 static final String MARKER="migration-complete.txt";
 static Object c(Object p,String m,Object...a)throws Exception{return Settings503.call(p,m,a);}
 static Field field(Object module,String name)throws Exception{
  for(Class<?> type=module.getClass();type!=null;type=type.getSuperclass())if(type.getName().equals("org.bukkit.plugin.java.JavaPlugin")){Field f=type.getDeclaredField(name);if(Modifier.isFinal(f.getModifiers()))throw new IOException("Der UserShop-Datenordner kann mit dieser Serverversion nicht umgestellt werden.");f.setAccessible(true);return f;}
  throw new IOException("UserShop ist kein JavaPlugin.");
 }
 static Path target(Object core)throws Exception{return ((File)c(core,"getDataFolder")).toPath().toAbsolutePath().normalize().resolve("usershop");}
 static void copy(Path from,Path to)throws IOException{
  if(Files.isSymbolicLink(from)||Files.isSymbolicLink(to))throw new IOException("UserShop-Migration: Verknüpfungen werden nicht übernommen: "+from);
  Files.createDirectories(to.getParent());
  if(Files.exists(to)){if(!Files.isRegularFile(to)||Files.mismatch(from,to)!=-1)throw new IOException("UserShop-Migration: Unterschiedliche Dateien unter "+from+" und "+to+". Die Originaldaten wurden nicht verändert.");return;}
  Path tmp=Files.createTempFile(to.getParent(),"usershop-migration-",".tmp");
  try{Files.copy(from,tmp,StandardCopyOption.REPLACE_EXISTING);if(Files.mismatch(from,tmp)!=-1)throw new IOException("UserShop-Migration: Dateiprüfung fehlgeschlagen: "+from);Files.move(tmp,to);}finally{Files.deleteIfExists(tmp);}
 }
 public static int migrate(Path destination,List<Path> sources)throws IOException{
  destination=destination.toAbsolutePath().normalize();if(Files.isSymbolicLink(destination))throw new IOException("UserShop-Ziel darf keine Verknüpfung sein.");Files.createDirectories(destination);
  if(Files.isRegularFile(destination.resolve(MARKER)))return 0;
  int[] count={0};Path target=destination;
  for(Path source:new LinkedHashSet<>(sources)){
   Path root=source.toAbsolutePath().normalize();if(root.equals(target)||!Files.exists(root))continue;if(Files.isSymbolicLink(root)||!Files.isDirectory(root))throw new IOException("Ungültiger UserShop-Datenordner: "+root);
   if(root.startsWith(target)||target.startsWith(root))throw new IOException("Die UserShop-Ordner dürfen nicht ineinander verschachtelt sein.");
   Files.walkFileTree(root,new SimpleFileVisitor<Path>(){
    public FileVisitResult preVisitDirectory(Path dir,BasicFileAttributes attrs)throws IOException{Path out=target.resolve(root.relativize(dir));if(Files.isSymbolicLink(out))throw new IOException("UserShop-Ziel enthält eine Verknüpfung.");Files.createDirectories(out);return FileVisitResult.CONTINUE;}
    public FileVisitResult visitFile(Path file,BasicFileAttributes attrs)throws IOException{if(!attrs.isRegularFile()||attrs.isSymbolicLink())throw new IOException("Ungültige UserShop-Datei: "+file);Path relative=root.relativize(file);if(relative.toString().equals(MARKER))return FileVisitResult.CONTINUE;copy(file,target.resolve(relative));count[0]++;return FileVisitResult.CONTINUE;}
   });
  }
  return count[0];
 }
 public static void bind(Object core,Object module)throws Exception{
  if(Boolean.TRUE.equals(c(module,"isEnabled")))throw new IOException("Der UserShop-Datenordner kann nur vor dem Aktivieren umgestellt werden.");
  Field folder=field(module,"dataFolder"),config=field(module,"configFile"),cache=field(module,"newConfig");
  Path target=target(core);Path coreFolder=((File)c(core,"getDataFolder")).toPath().toAbsolutePath().normalize();Path old=((File)c(module,"getDataFolder")).toPath().toAbsolutePath().normalize();List<Path> sources=new ArrayList<>();if(coreFolder.getParent()!=null)sources.add(coreFolder.getParent().resolve("UserShop"));sources.add(old);
  if(!Files.isRegularFile(target.resolve(MARKER))){
   Path conventional=coreFolder.getParent()==null?old:coreFolder.getParent().resolve("UserShop");
   boolean actualData=Files.isRegularFile(old.resolve("config.yml"))||Files.isRegularFile(old.resolve("offline-earnings.yml"))||Files.isRegularFile(old.resolve("signal-cooldowns.yml"));
   Path primary=actualData||!Files.isDirectory(conventional)?old:conventional;
   migrate(target,List.of(primary));
   for(Path secondary:new LinkedHashSet<>(sources))if(!secondary.equals(primary)&&!secondary.equals(target)&&Files.isDirectory(secondary)){
    String hash=java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(secondary.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8))).substring(0,12);
    migrate(target.resolve("legacy-backup").resolve(hash),List.of(secondary));
   }
  }
  folder.set(module,target.toFile());config.set(module,target.resolve("config.yml").toFile());cache.set(module,null);
  if(!((File)c(module,"getDataFolder")).toPath().toAbsolutePath().normalize().equals(target))throw new IOException("UserShop-Datenordner konnte nicht umgestellt werden.");
 }
 public static void ready(Object core,Object module)throws Exception{
  Path target=target(core);if(!Boolean.TRUE.equals(c(module,"isEnabled"))||!((File)c(module,"getDataFolder")).toPath().toAbsolutePath().normalize().equals(target)||c(module,"getOfflineEarningsManager")==null||c(module,"getSignalSignManager")==null)throw new IOException("UserShop konnte im neuen Datenordner nicht vollständig gestartet werden.");
  Path marker=target.resolve(MARKER);if(!Files.exists(marker)){Path tmp=Files.createTempFile(target,"migration-status-",".tmp");try{Files.writeString(tmp,"UserShop-Datenordner aktiv seit "+Instant.now()+"\nAlle weiteren Schreibzugriffe erfolgen in diesem Ordner.\n");Files.move(tmp,marker);}finally{Files.deleteIfExists(tmp);}}
  ((Logger)c(core,"getLogger")).info("UserShop-Daten aktiv unter TPoD-Core/usershop. Der alte Ordner plugins/UserShop wird nicht mehr verwendet.");
 }
}
