package de.maxzwo.tpodcore;
import java.lang.reflect.*;import java.util.*;
/** Uses the hash actually offered to the player instead of a release-specific allowlist. */
public final class Pack550 {
 static Object field(String name)throws Exception{Field f=Vote550.cls("de.maxzwo.tpodcore.ResourcePack490").getDeclaredField(name);f.setAccessible(true);return f.get(null);}
 public static String bullets(String text){return text==null?null:text.replace('▪','•').replace('·','•');}
 public static boolean matches(String offered,String configured){return offered!=null&&configured!=null&&offered.matches("(?i)[0-9a-f]{40}")&&offered.equalsIgnoreCase(configured.trim());}
 public static boolean currentPack(Object player){try{if(!Boolean.TRUE.equals(Vote550.core("ResourcePack490","enabled")))return false;UUID uid=Vote550.id(player);if(!((Set<?>)field("loaded")).contains(uid))return false;String requested=(String)((Map<?,?>)field("requestedHashes")).get(uid);String configured=String.valueOf(Vote550.core("ResourcePack490","value","sha1",""));return matches(requested,configured);}catch(Exception ignored){return false;}}
}
