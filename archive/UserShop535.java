package de.maxzwo.tpodcore;
import java.io.*;import java.nio.file.*;import java.util.*;
public final class UserShop535 {
 static Object owner,module;static boolean owned;
 static Object c(Object p,String m,Object...args)throws Exception{return Settings503.call(p,m,args);}
 public static boolean reloadAllowed(Object p){return !(p instanceof org.bukkit.entity.Player)||PlayerSystems479.rank(p)>=13;}
 public static void install(Object core){owner=core;try{Object scheduler=Settings503.stat("org.bukkit.Bukkit","getScheduler");c(scheduler,"runTask",core,(Runnable)()->{try{start();}catch(Exception e){PlayerSystems479.error(e);}});}catch(Exception e){PlayerSystems479.error(e);}}
 static void start()throws Exception{
  Object manager=Settings503.stat("org.bukkit.Bukkit","getPluginManager");module=c(manager,"getPlugin","UserShop");
  if(module!=null)throw new IOException("Bitte die separate UserShop-JAR aus dem plugins-Ordner entfernen; UserShop wird von TPoD-Core gestartet.");
  if(module==null){File folder=new File((File)c(owner,"getDataFolder"),"modules");Files.createDirectories(folder.toPath());File jar=new File(folder,"usershop-integrated.jar");
   try(InputStream in=(InputStream)c(owner,"getResource","modules/usershop-integrated.jar")){if(in==null)throw new IOException("Usershop-Modul fehlt");Path tmp=folder.toPath().resolve("usershop.tmp");Files.copy(in,tmp,StandardCopyOption.REPLACE_EXISTING);Files.move(tmp,jar.toPath(),StandardCopyOption.REPLACE_EXISTING);}
   module=c(manager,"loadPlugin",jar);if(module==null)throw new IOException("Usershop-Modul konnte nicht geladen werden");ModuleFolder538.bind(owner,module);owned=true;c(manager,"enablePlugin",module);
  }
  if(!Boolean.TRUE.equals(c(module,"isEnabled")))throw new IllegalStateException("UserShop ist nicht aktiviert; Vault-Anbindung prüfen");
  ModuleFolder538.ready(owner,module);
  Systems517.command(owner,"usershop",UserShop535::command);
 }
 public static boolean command(Object p,String[]args){try{
  if(args.length==1&&args[0].equalsIgnoreCase("reload")&&!reloadAllowed(p)){Format532.msg(p,"&cDazu hast du keine Berechtigung!");return true;}
  if(module==null){Format532.msg(p,"&cDas UserShop-System ist momentan nicht verfügbar.");return true;}
  c(module,"onCommand",p,c(owner,"getCommand","usershop"),"usershop",args);
 }catch(Exception e){PlayerSystems479.error(e);}return true;}
 public static void shutdown(){try{if(owned&&module!=null&&Boolean.TRUE.equals(c(module,"isEnabled")))c(Settings503.stat("org.bukkit.Bukkit","getPluginManager"),"disablePlugin",module);}catch(Exception e){PlayerSystems479.error(e);}finally{module=null;owned=false;}}
}
