package de.maxzwo.tpodcore;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public final class Patch281 {
   private static final List<Object> KEEP = new ArrayList<>();
   private static Object plugin;
   private static final Object NO = new Object();

   private Patch281() {
   }

   public static void sendShopClickable(Object var0) {
      Patch280.sendShopClickable(var0);
   }

   public static void broadcastPvp(boolean var0) {
      Patch280.broadcastPvp(var0);
   }

   public static void hideAllOpenPaneTooltips() {
      Patch280.hideAllOpenPaneTooltips();
   }

   public static void start(Object var0) {
      plugin = var0;

      try {
         Patch280.start(var0);
      } catch (Throwable var7) {
         log("[282] Patch280: " + root(var7));
      }

      try {
         applyHeadValues();
      } catch (Throwable var6) {
         log("[282] HeadValues sofort: " + root(var6));
      }

      try {
         schedule(20L, () -> {
            try {
               applyHeadValues();
            } catch (Throwable var1) {
            }
         });
      } catch (Throwable var5) {
      }

      try {
         ensureAutoMessages();
      } catch (Throwable var4) {
         log("[282] AutoMessages: " + root(var4));
      }

      try {
         register("org.bukkit.event.player.PlayerQuitEvent", "LOWEST", Patch281::onQuit);
      } catch (Throwable var3) {
         log("[282] AFK-Quit-Hook: " + root(var3));
      }

      try {
         register("org.bukkit.event.player.PlayerJoinEvent", "MONITOR", Patch281::onJoin);
      } catch (Throwable var2) {
         log("[282] AFK-Join-Hook: " + root(var2));
      }

      log("[282] HeadValues + volle Config + AFK-Logout-Rueckkehr aktiv.");
   }

   private static void applyHeadValues() throws Exception {
      Object var0 = call(plugin, "getConfig");
      LinkedHashMap var1 = new LinkedHashMap();
      var1.put(
         "black",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNzYyN2U5NjdmZWJlNTQ5YmFhOWE0M2ZlMGMyNDViNjA3MTAyZTk3YWI5MDdmNzUyMzZhOTZlNTc0MThlNjJmNCJ9fX0="
      );
      var1.put(
         "dark_blue",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvM2UyYjVkZTljNmUyYjVmYTIwYzgyYzBlODlhMTc3MmFhMGQwYzIyZjk4N2VhN2QwMzg4Y2Y5MDE1MDg1ODkzYSJ9fX0="
      );
      var1.put(
         "dark_green",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvN2U3MDIwODJhZmI4MDE2ZGUyZTE5MDE0MzYwNWEwOGJlMDVjNGU2NmI2YTE5ODM5MDVhYjgxOTAxZGVkNDQ2NiJ9fX0="
      );
      var1.put(
         "dark_aqua",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNDA2NjZlYTFjNzQ4OWE3ODVkNWIyNDY5ODM3MTc4NmFkMjBmNWFmYTJlNDQwYTk3NzE4NTk3MDQ1ZTUyNGFmOSJ9fX0="
      );
      var1.put(
         "dark_red",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZDNmN2I5YzljOTNkMDBhNGI5NzQwZDZiYzUyODdjYTRlOTRmYzdjZjM4MDI1NDdiM2VlYmE4MzVkMmQ2MGUxYSJ9fX0="
      );
      var1.put(
         "dark_purple",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNDE3Yjc2YjE4OTljMjZkNGRhMjcwN2ZkMGNkZjNmOGViYmRjNjMyMDliOGNlYWUzNmQ2OGM3YjI5NjVkNjFlMCJ9fX0="
      );
      var1.put(
         "gold",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNzg4OGQ1NTM3OTMxMmU5MDA1YmNkNDczMThmN2ZiZDM2OWVjMmRiN2FjMzA0ODY3OTQyZmNkMGRjYzg4MzA5In19fQ=="
      );
      var1.put(
         "gray",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOWY4NWVjY2Y5ZjU2ZDc3Y2Y4NWM2M2JiYWU4YTQwMDYwMzJmODhiNzJlZTYwN2RkMGM4NDdlZDRkMWE4YTIzYyJ9fX0="
      );
      var1.put(
         "dark_gray",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZWZiY2E3ODMzNDk4NjVkZDBkNjM5YTBiNTdlNGI3NzA3MDczOTk4M2U3ZDQ5ZjBjOWUxZTllYWY4NzExNDk3OCJ9fX0="
      );
      var1.put(
         "blue",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNThlODllODk5NTcwOGFlZGU2MWExMjYwODUwMTQyM2E5OTc3YzkxN2QyOGI3OTA0MGExMGZiZDk1MjliM2EwMSJ9fX0="
      );
      var1.put(
         "green",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvN2IzMTIzZjBjMDc1ZmRmMzNiNDZhNWU1MzQ1ZDA1M2Q3NTExZTI3MmRhMzM1MzYyNTJkYzU2NmU5Mjc2MzRmMCJ9fX0="
      );
      var1.put(
         "aqua",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMjM2Y2ExMTdlNDRlNzMwNTIzMmZlZmE3YmJiMjc3NmUxNTgyMGI2MGNlOWMwOWMwOGRjYzJiMmYxZjljMTNkZiJ9fX0="
      );
      var1.put(
         "red",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNWRlZDY5N2JjNzdkNTFkN2ZkYTVhNDQ1MTU2YzgwMWE4YjIyNzNhZmVlZGE0MDY2ZDQ5NWU0M2QwYzk0MTEyMSJ9fX0="
      );
      var1.put(
         "light_purple",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNGY0ZjQwZGU5YTEzYTRhODM0YWRlMWJlN2UxZmIwYWFmZWEyNjQ2ZWVhNzljNDBhMTM2ZGRiZWQwYmQ5ODRkNiJ9fX0="
      );
      var1.put(
         "yellow",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZjYxZThiNWExODY2ZDZjOGUyNDM4Y2E4NDAzZjZlYzc2Njg2ODFjMDFkYzdjNGNlNzMwZjhmZmY4Y2EyYThkZCJ9fX0="
      );
      var1.put(
         "white",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZjJmZTA0NzkwMzRkZjJhODYyMTZlZGY4NjUxNzNkN2U3MzhiNTRjZmQwZTQ5NDAyOTUyYTE5Mjg3NTZhYTBiYiJ9fX0="
      );
      var1.put(
         "l",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNmFkY2Y5NjEwNjYxM2EzM2QzZDJhNDY0YWRiMWIxYTVjNWUwY2IxMWRjZTcyOTI2YjU5OTk0M2UzNjNkZiJ9fX0="
      );
      var1.put(
         "m",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvN2Y4MzM0MTUxYzIzNGY0MTY0NzExM2JlM2VhZGYyODdkMTgxNzExNWJhYzk0NDVmZmJiYmU5Y2IyYjI4NGIwIn19fQ=="
      );
      var1.put(
         "n",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYmM0ZDc1Yjk5ZmFlYzVlMTJhZDJmOTJkYTYxYWM0OTI2MjZlNTA1YjZhODRmNmQ2OWJiZjI0OTllN2I4NDQyNyJ9fX0="
      );
      var1.put(
         "o",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvN2JmZjgyMTFlM2Q5ZDE2YjRjYTJjMjBjZDJhNmY5OWNjZThmZTRkOThlZjVjYTU1MTZmNTFmMjVjZjFjMzEifX19"
      );
      var1.put(
         "r",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzMzOTg4NmE5MTQ4MTkzNjQ4NTk4MzcwMjRjNGJjZmE4NTNkODZiZDgyYmU1NDE3ZDY4YzA1N2I4NDMzIn19"
      );
      var1.put(
         "g",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvODU3ODg0MTdhNzBhYmYzMGY3MjNhNWQzYWNjYTQzOTY0NDQ5ODAzOGUwYmZlNzJjZjdiOWRmOTQwY2Q0MDNmNiJ9fX0="
      );
      var1.put(
         "h",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvY2FiNjFmMjhiNTBjMWM2N2UwNTliNWU0NTcyYmE1YmRiMjg4MzI0N2JkODQ1MzllZTg0Y2Y4NDdmYzgxZTIzNiJ9fX0="
      );
      var1.put(
         "i",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZDhkNTVkODIzYzhiOWNmZjRiYTQwMmU2NDNjYjg0MTU2MWYzOThmNjk3MDcwZGZlZWQ0NzEyNGE1YTc2NGQwNiJ9fX0="
      );
      var1.put(
         "j",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNDYxYTU2OTFjMjNhOWIxZmE4ODhhYzgxNGNmZjA1MWFkYmRlOTNmZTMwYjVmYTAzZmZiZGRjYzQ0MmU2Nzc2In19fQ=="
      );
      var1.put(
         "p",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOGQ3YmRjNzRiYzkyNGRhN2FhYzYzNGQzN2YzOGRmNWQ1M2E5M2RkNDdiZmY5ZDBlZTQxYWVhZGEzMWQ2MGY1NiJ9fX0="
      );
      var1.put(
         "q",
         "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZDhhYTM2YzdhODk4MWRjODk5ZDZkN2RlZDFiMTBkYmNmYzBlNmNhNGU5YWVhMjFmZjk3OTFhMzMwYTNhZTkzMiJ9fX0="
      );

      for (Entry var3 : var1.entrySet()) {
         set(var0, "befehle-regeln.chatcolors.items." + (String)var3.getKey() + ".head-value", var3.getValue());
         set(var0, "befehle-regeln.chatcolors.items." + (String)var3.getKey() + ".texture-url", null);
      }

      call(plugin, "saveConfig");
      log("[282] 27 ChatColor-HeadValues aus den gelieferten Werten gesetzt.");
      ChatColors509.prepare(plugin);
   }

   private static void ensureAutoMessages() throws Exception {
      Object var0 = call(plugin, "getConfig");
      Object var1 = call(var0, "getStringList", "befehle-regeln.automessages.messages");
      ArrayList var2 = new ArrayList();
      if (var1 instanceof List) {
         for (Object var4 : (List)var1) {
            var2.add(String.valueOf(var4));
         }
      }

      replaceByMarker(
         var2, "/plot check", "&a⌂ &8| &fDu möchtest ein &besetztes Grundstück &fübernehmen? Prüfe, ob du es beanspruchen kannst &8» &a/plot check"
      );
      replaceByMarker(var2, "/plot merge", "&e❐ &8| &fDu möchtest deine &eGrundstücke vereinen&f? &8» &e/plot merge");
      addIfMissing(var2, "/wiki", "&b✎ &8| &fDu brauchst Hilfe? Antworten findest du in unserer &bWiki &8» &b/wiki");
      set(var0, "befehle-regeln.automessages.messages", var2);
      call(plugin, "saveConfig");
   }

   private static void addIfMissing(List<String> var0, String var1, String var2) {
      for (String var4 : var0) {
         if (var4 != null && var4.contains(var1)) {
            return;
         }
      }

      var0.add(var2);
   }

   private static void replaceByMarker(List<String> var0, String var1, String var2) {
      for (int var3 = 0; var3 < var0.size(); var3++) {
         String var4 = (String)var0.get(var3);
         if (var4 != null && var4.contains(var1)) {
            var0.set(var3, var2);
            return;
         }
      }

      var0.add(0, var2);
   }

   private static void onQuit(Object var0) throws Exception {
      Object var1 = call(var0, "getPlayer");
      if (isAfkWorld(var1)) {
         Object var2 = findAfkReturn(var1);
         if (var2 != null) {
            call(var1, "teleport", var2);
            log("[282] AFK-Logout: Rueckkehrort vor Logout wiederhergestellt fuer " + call(var1, "getName"));
         }
      }
   }

   private static void onJoin(Object var0) throws Exception {
      Object var1 = call(var0, "getPlayer");
      if (isAfkWorld(var1)) {
         Class var2 = Class.forName("org.bukkit.Bukkit", true, plugin.getClass().getClassLoader());
         Object var3 = invokeStatic(var2, "getWorld", "world");
         if (var3 != null) {
            Object var4 = call(var3, "getSpawnLocation");
            if (var4 != null) {
               call(var1, "teleport", var4);
            }
         }
      }
   }

   private static boolean isAfkWorld(Object var0) {
      try {
         Object var1 = call(plugin, "getConfig");
         String var2 = String.valueOf(call(var1, "getString", "afk.world", "afk"));
         Object var3 = call(var0, "getWorld");
         return var3 != null && var2.equalsIgnoreCase(String.valueOf(call(var3, "getName")));
      } catch (Throwable var4) {
         return false;
      }
   }

   private static Object findAfkReturn(Object var0) {
      try {
         Field var1 = findField(plugin.getClass(), "befehleRegeln");
         if (var1 == null) {
            return null;
         }

         var1.setAccessible(true);
         Object var2 = var1.get(plugin);
         if (var2 == null) {
            return null;
         }

         Field var3 = findField(var2.getClass(), "afkReturn");
         if (var3 == null) {
            return null;
         }

         var3.setAccessible(true);
         Object var4 = var3.get(var2);
         if (!(var4 instanceof Map)) {
            return null;
         }

         Object var5 = call(var0, "getUniqueId");
         return ((Map)var4).get(var5);
      } catch (Throwable var6) {
         return null;
      }
   }

   private static Field findField(Class<?> var0, String var1) {
      for (Class var2 = var0; var2 != null; var2 = var2.getSuperclass()) {
         try {
            return var2.getDeclaredField(var1);
         } catch (Throwable var4) {
         }
      }

      return null;
   }

   private static void register(String var0, String var1, Patch281.Fn var2) throws Exception {
      ClassLoader var3 = plugin.getClass().getClassLoader();
      Class var4 = Class.forName("org.bukkit.event.Listener", true, var3);
      Object var5 = SafeProxy329.newProxyInstance(var3, new Class[]{var4}, (var0x, var1x, var2x) -> objectMethod(var0x, var1x, var2x));
      Class var6 = Class.forName("org.bukkit.plugin.EventExecutor", true, var3);
      Object var7 = SafeProxy329.newProxyInstance(var3, new Class[]{var6}, (var1x, var2x, var3x) -> {
         Object var4x = objectMethod(var1x, var2x, var3x);
         if (var4x != NO) {
            return var4x;
         }

         if (var2x.getName().equals("execute") && var3x != null && var3x.length >= 2) {
            try {
               var2.run(var3x[1]);
            } catch (Throwable var6x) {
            }

            return null;
         } else {
            return defaultValue(var2x.getReturnType());
         }
      });
      Object var8 = invokeStatic(Class.forName("org.bukkit.Bukkit", true, var3), "getPluginManager");
      Class var9 = Class.forName(var0, true, var3);
      Class var10 = Class.forName("org.bukkit.event.EventPriority", true, var3);
      Enum var11 = Enum.valueOf(var10, var1);
      Class var12 = Class.forName("org.bukkit.plugin.Plugin", true, var3);
      Method var13 = var8.getClass().getMethod("registerEvent", Class.class, var4, var10, var6, var12, boolean.class);
      GuiSkin490.invoke(var13, var8, new Object[]{var9, var5, var11, var7, plugin, false});
      KEEP.add(var5);
      KEEP.add(var7);
   }

   private static void schedule(long var0, Runnable var2) throws Exception {
      ClassLoader var3 = plugin.getClass().getClassLoader();
      Object var4 = invokeStatic(Class.forName("org.bukkit.Bukkit", true, var3), "getScheduler");
      call(var4, "runTaskLater", plugin, var2, var0);
   }

   private static Object objectMethod(Object var0, Method var1, Object[] var2) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.RuntimeException: invalid constant type: Ljava/lang/Object; with value TPoD-Patch282-Proxy
      //   at org.jetbrains.java.decompiler.modules.decompiler.exps.ConstExprent.toJava(ConstExprent.java:364)
      //   at org.jetbrains.java.decompiler.modules.decompiler.exps.SwitchExprent.toJava(SwitchExprent.java:152)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.getCastedExprent(ExprProcessor.java:1054)
      //   at org.jetbrains.java.decompiler.modules.decompiler.exps.ExitExprent.toJava(ExitExprent.java:85)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.listToJava(ExprProcessor.java:925)
      //   at org.jetbrains.java.decompiler.modules.decompiler.stats.BasicBlockStatement.toJava(BasicBlockStatement.java:87)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.jmpWrapper(ExprProcessor.java:860)
      //   at org.jetbrains.java.decompiler.modules.decompiler.stats.SequenceStatement.toJava(SequenceStatement.java:107)
      //   at org.jetbrains.java.decompiler.modules.decompiler.stats.RootStatement.toJava(RootStatement.java:36)
      //   at org.jetbrains.java.decompiler.main.ClassWriter.writeMethod(ClassWriter.java:1351)
      //
      // Bytecode:
      // 00: aload 1
      // 01: invokevirtual java/lang/reflect/Method.getName ()Ljava/lang/String;
      // 04: astore 3
      // 05: bipush -1
      // 06: istore 4
      // 08: aload 3
      // 09: invokevirtual java/lang/String.hashCode ()I
      // 0c: lookupswitch 81 3 -1776922004 68 -1295482945 36 147696667 52
      // 30: aload 3
      // 31: ldc_w "equals"
      // 34: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // 37: ifeq 5d
      // 3a: bipush 0
      // 3b: istore 4
      // 3d: goto 5d
      // 40: aload 3
      // 41: ldc_w "hashCode"
      // 44: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // 47: ifeq 5d
      // 4a: bipush 1
      // 4b: istore 4
      // 4d: goto 5d
      // 50: aload 3
      // 51: ldc_w "toString"
      // 54: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // 57: ifeq 5d
      // 5a: bipush 2
      // 5b: istore 4
      // 5d: iload 4
      // 5f: tableswitch 69 0 2 25 53 63
      // 78: aload 2
      // 79: ifnull 8d
      // 7c: aload 2
      // 7d: arraylength
      // 7e: bipush 1
      // 7f: if_icmpne 8d
      // 82: aload 0
      // 83: aload 2
      // 84: bipush 0
      // 85: aaload
      // 86: if_acmpne 8d
      // 89: bipush 1
      // 8a: goto 8e
      // 8d: bipush 0
      // 8e: invokestatic java/lang/Boolean.valueOf (Z)Ljava/lang/Boolean;
      // 91: goto a7
      // 94: aload 0
      // 95: invokestatic java/lang/System.identityHashCode (Ljava/lang/Object;)I
      // 98: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer;
      // 9b: goto a7
      // 9e: ldc_w "TPoD-Patch282-Proxy"
      // a1: goto a7
      // a4: getstatic de/maxzwo/tpodcore/Patch281.NO Ljava/lang/Object;
      // a7: areturn
   }

   private static Object defaultValue(Class<?> var0) {
      if (!var0.isPrimitive()) {
         return null;
      } else if (var0 == boolean.class) {
         return false;
      } else if (var0 == char.class) {
         return '\u0000';
      } else if (var0 == byte.class) {
         return (byte)0;
      } else if (var0 == short.class) {
         return (short)0;
      } else if (var0 == int.class) {
         return 0;
      } else if (var0 == long.class) {
         return 0L;
      } else if (var0 == float.class) {
         return 0.0F;
      } else {
         return var0 == double.class ? 0.0 : null;
      }
   }

   private static void set(Object var0, String var1, Object var2) throws Exception {
      call(var0, "set", var1, var2);
   }

   private static Object invokeStatic(Class<?> var0, String var1, Object... var2) throws Exception {
      Method var3 = findCompatible(var0, var1, var2);
      if (var3 == null) {
         throw new NoSuchMethodException(var0 + "." + var1);
      }

      var3.setAccessible(true);
      return GuiSkin490.invoke(var3, null, var2);
   }

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      if (var0 == null) {
         throw new NullPointerException(var1);
      }

      Method var3 = findCompatible(var0.getClass(), var1, var2);
      if (var3 == null) {
         throw new NoSuchMethodException(var0.getClass() + "." + var1);
      }

      var3.setAccessible(true);
      return GuiSkin490.invoke(var3, var0, var2);
   }

   private static Method findCompatible(Class<?> var0, String var1, Object[] var2) {
      for (Class var3 = var0; var3 != null; var3 = var3.getSuperclass()) {
         for (Method var7 : var3.getDeclaredMethods()) {
            if (var7.getName().equals(var1) && var7.getParameterCount() == var2.length) {
               Class[] var8 = var7.getParameterTypes();
               boolean var9 = true;

               for (int var10 = 0; var10 < var8.length; var10++) {
                  if (var2[var10] != null && !wrap(var8[var10]).isAssignableFrom(var2[var10].getClass())) {
                     var9 = false;
                     break;
                  }
               }

               if (var9) {
                  return var7;
               }
            }
         }
      }

      for (Method var14 : var0.getMethods()) {
         if (var14.getName().equals(var1) && var14.getParameterCount() == var2.length) {
            Class[] var15 = var14.getParameterTypes();
            boolean var16 = true;

            for (int var17 = 0; var17 < var15.length; var17++) {
               if (var2[var17] != null && !wrap(var15[var17]).isAssignableFrom(var2[var17].getClass())) {
                  var16 = false;
                  break;
               }
            }

            if (var16) {
               return var14;
            }
         }
      }

      return null;
   }

   private static Class<?> wrap(Class<?> var0) {
      if (!var0.isPrimitive()) {
         return var0;
      } else if (var0 == boolean.class) {
         return Boolean.class;
      } else if (var0 == byte.class) {
         return Byte.class;
      } else if (var0 == short.class) {
         return Short.class;
      } else if (var0 == int.class) {
         return Integer.class;
      } else if (var0 == long.class) {
         return Long.class;
      } else if (var0 == float.class) {
         return Float.class;
      } else if (var0 == double.class) {
         return Double.class;
      } else {
         return var0 == char.class ? Character.class : var0;
      }
   }

   private static String root(Throwable var0) {
      while (var0.getCause() != null) {
         var0 = var0.getCause();
      }

      return var0.getClass().getSimpleName() + ": " + var0.getMessage();
   }

   private static void log(String var0) {
      try {
         Object var1 = call(plugin, "getLogger");
         call(var1, "info", var0);
      } catch (Throwable var2) {
         LogBridge380.OUT.println("[TPoD-Core] " + var0);
      }
   }

   private interface Fn {
      void run(Object var1) throws Exception;
   }
}
