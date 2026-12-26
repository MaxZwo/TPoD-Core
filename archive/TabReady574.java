package de.maxzwo.tpodcore;
public final class TabReady574 {
 public static boolean ready(){try{org.bukkit.plugin.Plugin tab=org.bukkit.Bukkit.getPluginManager().getPlugin("TAB");if(tab==null||!tab.isEnabled())return false;return instance(Class.forName("me.neznamy.tab.api.TabAPI",true,tab.getClass().getClassLoader()))!=null;}catch(Exception e){if(!unavailable(e))org.bukkit.Bukkit.getLogger().log(java.util.logging.Level.FINE,"TAB-Anbindung noch nicht verfügbar",e);return false;}}
 public static Object instance(Class<?> api)throws Exception{try{return api.getMethod("getInstance").invoke(null);}catch(java.lang.reflect.InvocationTargetException e){if(unavailable(e))return null;throw e;}}
 public static boolean unavailable(Throwable t){java.util.Set<Throwable> seen=java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());for(;t!=null&&seen.add(t);t=t.getCause())if(t instanceof IllegalStateException&&t.getMessage()!=null&&(t.getMessage().contains("API instance is null")||t.getMessage().contains("This player is not loaded yet")))return true;return false;}
}
