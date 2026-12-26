package de.maxzwo.tpodcore;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class RuntimeFix118 {
   private static Object plugin;
   private static final List<Object> KEEP = new ArrayList<>();
   private static final Map<String, RuntimeFix118.Request> REQUESTS = new ConcurrentHashMap<>();

   private RuntimeFix118() {
   }

   public static void start(Object var0) {
      plugin = var0;
      safe("config", RuntimeFix118::copyDefaultsToDisk);

      try {
         RuntimeFix107.start(var0);
      } catch (Throwable var2) {
      }

      safe("bug", () -> installText("bug", "commands.bug"));
      safe("discord", () -> installText("discord", "commands.discord"));
      safe("onlineshop", () -> installText("onlineshop", "commands.onlineshop"));
      safe("regeln", () -> installText("regeln", "commands.regeln"));
      safe("tpa", RuntimeFix118::installTpa);
      safe("auction", RuntimeFix118::restartAuction);
      log("RuntimeFix 1.0.118 aktiv.");
   }

   private static void copyDefaultsToDisk() throws Exception {
      Object var0 = call(plugin, "getConfig");
      Object var1 = call(var0, "options");
      call(var1, "copyDefaults", true);
      call(plugin, "saveConfig");
      log("Fehlende Config-Einträge ergänzt.");
   }

   private static void installText(String var0, String var1) throws Exception {
      Object var2 = call(plugin, "getCommand", var0);
      if (var2 != null) {
         List var3 = list(var1 + ".aliases");
         if (!var3.isEmpty()) {
            try {
               call(var2, "setAliases", var3);
            } catch (Throwable var5) {
            }
         }

         Object var4 = commandExecutor((var1x, var2x) -> {
            String var3x = str(var1 + ".permission", "").trim();
            if (!var3x.isEmpty() && !boolCall(var1x, "hasPermission", var3x)) {
               send(var1x, str("commands.no-permission", "&cDazu hast du keine Berechtigung."));
               return true;
            }

            for (String var5x : list(var1 + ".lines")) {
               send(var1x, var5x);
            }

            return true;
         });
         KEEP.add(var4);
         call(var2, "setExecutor", var4);
      }
   }

   private static void installTpa() throws Exception {
      setExec("tpa", (var0, var1x) -> request(var0, var1x, false));
      setExec("tpahere", (var0, var1x) -> request(var0, var1x, true));
      setExec("tpaccept", RuntimeFix118::accept);

      try {
         setExec("tpdeny", RuntimeFix118::deny);
      } catch (Throwable var1) {
      }
   }

   private static boolean request(Object var0, String[] var1, boolean var2) throws Exception {
      if (!isPlayer(var0)) {
         return true;
      } else {
         String var3 = var2 ? "commands.tpahere" : "commands.tpa";
         if (isAfk(var0)) {
            send(var0, str(var3 + ".messages.not-citybuild", "&cDu bist aktuell nicht im CityBuild!"));
            return true;
         } else if (var1.length < 1) {
            send(var0, str(var3 + ".messages.usage", var2 ? "&cBenutze: &7/tpahere <Spieler>" : "&cBenutze: &7/tpa <Spieler>"));
            return true;
         } else {
            Object var4 = playerExact(var1[0]);
            if (var4 == null) {
               send(var0, str(var3 + ".messages.offline", "&cDieser Spieler ist aktuell nicht online!"));
               return true;
            } else {
               String var5 = name(var0);
               String var6 = name(var4);
               if (var5.equalsIgnoreCase(var6)) {
                  send(var0, str(var3 + ".messages.self", "&cDas ergibt doch kein Sinn.."));
                  return true;
               } else if (isAfk(var4)) {
                  send(var0, str(var3 + ".messages.target-not-citybuild", "&cDer Spieler befindet sich aktuell nicht auf dem CityBuild!"));
                  return true;
               } else {
                  REQUESTS.put(var6.toLowerCase(Locale.ROOT), new RuntimeFix118.Request(var5, var6, var2, System.currentTimeMillis()));
                  String var7 = str(var3 + ".prefix", var2 ? "&8<&eTPAHERE&8>" : "&8<&eTPA&8>");
                  String var8 = str(var3 + ".messages.sent", "%prefix% &7Anfrage an &f%target% &7gesendet.");
                  send(var0, repl(var8, var7, var5, var6, world(var0)));
                  String var9 = str(
                     var3 + ".messages.received",
                     var2
                        ? "%prefix% &f%player% &7möchte, dass du dich zu ihm teleportierst. &8<&7%world%&8>"
                        : "%prefix% &f%player% &7möchte sich zu dir teleportieren."
                  );
                  send(var4, repl(var9, var7, var5, var6, world(var0)));
                  sendButtons(var4, var3, var5);
                  return true;
               }
            }
         }
      }
   }

   private static void sendButtons(Object var0, String var1, String var2) {
      try {
         String var3 = str(var1 + ".buttons.prefix", "&8    »   ");
         String var4 = str(var1 + ".buttons.gap", "    ");
         String var5 = str(var1 + ".buttons.accept-text", "&aANNEHMEN");
         String var6 = str(var1 + ".buttons.deny-text", "&cABLEHNEN");
         String var7 = str(var1 + ".buttons.left-bracket", "&8<&a");
         String var8 = str(var1 + ".buttons.right-bracket", "&8>");
         String var9 = color(var3);
         String var10 = color(var7 + stripLeadingColor(var5) + var8);
         String var11 = color(str(var1 + ".buttons.left-deny-bracket", "&8<&c") + stripLeadingColor(var6) + var8);
         String var12 = "[\"\",{\"text\":\""
            + json(var9)
            + "\"},{\"text\":\""
            + json(var10)
            + "\",\"clickEvent\":{\"action\":\"run_command\",\"command\":\"/tpaccept "
            + json(var2)
            + "\"}},{\"text\":\""
            + json(var4)
            + "\"},{\"text\":\""
            + json(var11)
            + "\",\"clickEvent\":{\"action\":\"run_command\",\"command\":\"/tpdeny "
            + json(var2)
            + "\"}}]";
         Object var13 = call(plugin, "getServer");
         Object var14 = call(var13, "getConsoleSender");
         call(var13, "dispatchCommand", var14, "tellraw " + name(var0) + " " + var12);
      } catch (Throwable var15) {
         send(var0, str(var1 + ".buttons.fallback", "&8    »   <&aANNEHMEN&8>    <&cABLEHNEN&8>"));
      }
   }

   private static boolean accept(Object var0, String[] var1) throws Exception {
      if (!isPlayer(var0)) {
         return true;
      }

      RuntimeFix118.Request var2 = REQUESTS.remove(name(var0).toLowerCase(Locale.ROOT));
      if (var2 != null && System.currentTimeMillis() - var2.time <= 120000L) {
         Object var3 = playerExact(var2.requester);
         if (var3 == null) {
            send(var0, str("commands.tpaccept.messages.offline", "&cDer Spieler ist nicht mehr online."));
            return true;
         }

         if (var2.here) {
            call(var0, "teleport", call(var3, "getLocation"));
         } else {
            call(var3, "teleport", call(var0, "getLocation"));
         }

         send(var0, repl(str("commands.tpaccept.messages.accepted-target", "&aTeleport-Anfrage angenommen."), "", var2.requester, var2.target, world(var3)));
         send(
            var3,
            repl(
               str("commands.tpaccept.messages.accepted-requester", "&a%target% &7hat deine Teleport-Anfrage angenommen."),
               "",
               var2.requester,
               var2.target,
               world(var3)
            )
         );
         return true;
      } else {
         send(var0, str("commands.tpaccept.messages.none", "&cDu hast keine offene Teleport-Anfrage."));
         return true;
      }
   }

   private static boolean deny(Object var0, String[] var1) throws Exception {
      if (!isPlayer(var0)) {
         return true;
      }

      RuntimeFix118.Request var2 = REQUESTS.remove(name(var0).toLowerCase(Locale.ROOT));
      if (var2 == null) {
         send(var0, str("commands.tpdeny.messages.none", "&cDu hast keine offene Teleport-Anfrage."));
         return true;
      }

      Object var3 = playerExact(var2.requester);
      send(var0, str("commands.tpdeny.messages.denied-target", "&cTeleport-Anfrage abgelehnt."));
      if (var3 != null) {
         send(
            var3,
            repl(
               str("commands.tpdeny.messages.denied-requester", "&c%target% &7hat deine Teleport-Anfrage abgelehnt."),
               "",
               var2.requester,
               var2.target,
               world(var3)
            )
         );
      }

      return true;
   }

   private static void restartAuction() throws Exception {
      Class var0 = Class.forName("de.maxzwo.tpodcore.AuctionModule");
      Method var1 = null;

      for (Method var5 : var0.getDeclaredMethods()) {
         if (var5.getName().equals("start") && Modifier.isStatic(var5.getModifiers()) && var5.getParameterCount() == 1) {
            var1 = var5;
            break;
         }
      }

      if (var1 == null) {
         throw new NoSuchMethodException("AuctionModule.start");
      }

      var1.setAccessible(true);
      GuiSkin490.invoke(var1, null, new Object[]{plugin});
      log("Auktionshaus neu registriert.");
   }

   private static void setExec(String var0, RuntimeFix118.Cmd var1) throws Exception {
      Object var2 = call(plugin, "getCommand", var0);
      if (var2 != null) {
         Object var3 = commandExecutor(var1);
         KEEP.add(var3);
         call(var2, "setExecutor", var3);
      }
   }

   private static Object commandExecutor(RuntimeFix118.Cmd var0) throws Exception {
      Class var1 = Class.forName("org.bukkit.command.CommandExecutor");
      return SafeProxy329.newProxyInstance(var1.getClassLoader(), new Class[]{var1}, (var1x, var2, var3) -> {
         if (!var2.getName().equals("onCommand")) {
            return defaultValue(var2.getReturnType());
         }

         Object var4 = var3[0];
         String[] var5 = (String[])var3[3];

         try {
            return var0.run(var4, var5);
         } catch (Throwable var7) {
            log("Command-Fehler: " + root(var7));
            return true;
         }
      });
   }

   private static Object playerExact(String var0) throws Exception {
      Object var1 = call(plugin, "getServer");
      return call(var1, "getPlayerExact", var0);
   }

   private static boolean isPlayer(Object var0) {
      try {
         return Class.forName("org.bukkit.entity.Player").isInstance(var0);
      } catch (Throwable var2) {
         return false;
      }
   }

   private static boolean isAfk(Object var0) {
      try {
         return "afk".equalsIgnoreCase(String.valueOf(call(call(var0, "getWorld"), "getName")));
      } catch (Throwable var2) {
         return false;
      }
   }

   private static String world(Object var0) {
      try {
         return String.valueOf(call(call(var0, "getWorld"), "getName"));
      } catch (Throwable var2) {
         return "";
      }
   }

   private static String name(Object var0) {
      try {
         return String.valueOf(call(var0, "getName"));
      } catch (Throwable var2) {
         return "";
      }
   }

   private static String repl(String var0, String var1, String var2, String var3, String var4) {
      return var0.replace("%prefix%", var1).replace("%player%", var2).replace("%target%", var3).replace("%world%", var4);
   }

   private static String stripLeadingColor(String var0) {
      return var0 == null ? "" : var0.replaceFirst("^&[0-9a-fk-or]", "");
   }

   private static List<String> list(String var0) {
      try {
         Object var1 = call(plugin, "getConfig");
         Object var2 = call(var1, "getStringList", var0);
         if (var2 instanceof List) {
            return (List<String>)var2;
         }
      } catch (Throwable var3) {
      }

      return Collections.emptyList();
   }

   private static String str(String var0, String var1) {
      try {
         Object var2 = call(plugin, "getConfig");
         Object var3 = call(var2, "getString", var0, var1);
         return var3 == null ? var1 : String.valueOf(var3);
      } catch (Throwable var4) {
         return var1;
      }
   }

   private static void send(Object var0, String var1) {
      try {
         call(var0, "sendMessage", color(var1));
      } catch (Throwable var3) {
      }
   }

   private static String color(String var0) {
      return var0 == null ? "" : var0.replace('&', '§');
   }

   private static String json(String var0) {
      return var0.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
   }

   private static boolean boolCall(Object var0, String var1, Object var2) {
      try {
         Object var3 = call(var0, var1, var2);
         return var3 instanceof Boolean && (Boolean)var3;
      } catch (Throwable var4) {
         return false;
      }
   }

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      Method var3 = find(var0.getClass(), var1, var2.length);
      if (var3 == null) {
         throw new NoSuchMethodException(var1);
      }

      var3.setAccessible(true);

      try {
         return GuiSkin490.invoke(var3, var0, var2);
      } catch (InvocationTargetException var6) {
         Throwable var5 = var6.getCause();
         if (var5 instanceof Exception) {
            throw (Exception)var5;
         } else {
            throw var6;
         }
      }
   }

   private static Method find(Class<?> var0, String var1, int var2) {
      for (Class var3 = var0; var3 != null; var3 = var3.getSuperclass()) {
         for (Method var7 : var3.getDeclaredMethods()) {
            if (var7.getName().equals(var1) && var7.getParameterCount() == var2) {
               return var7;
            }
         }
      }

      for (Method var11 : var0.getMethods()) {
         if (var11.getName().equals(var1) && var11.getParameterCount() == var2) {
            return var11;
         }
      }

      return null;
   }

   private static Object defaultValue(Class<?> var0) {
      if (var0 == void.class || !var0.isPrimitive()) {
         return null;
      } else if (var0 == boolean.class) {
         return false;
      } else {
         return var0 == char.class ? '\u0000' : 0;
      }
   }

   private static void safe(String var0, RuntimeFix118.Throwing var1) {
      try {
         var1.run();
      } catch (Throwable var3) {
         log(var0 + " Fehler: " + root(var3));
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
         call(var1, "info", "[Fix118] " + var0);
      } catch (Throwable var2) {
      }
   }

   interface Cmd {
      boolean run(Object var1, String[] var2) throws Exception;
   }

   static final class Request {
      final String requester;
      final String target;
      final boolean here;
      final long time;

      Request(String var1, String var2, boolean var3, long var4) {
         this.requester = var1;
         this.target = var2;
         this.here = var3;
         this.time = var4;
      }
   }

   interface Throwing {
      void run() throws Exception;
   }
}
