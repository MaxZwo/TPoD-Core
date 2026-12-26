package de.maxzwo.tpodcore;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class RuntimeFix90 {
   private static Object plugin;
   private static final long REQUEST_MS = 60000L;
   private static final Map<String, RuntimeFix90.Request> requests = new ConcurrentHashMap<>();
   private static Object auctionModule;

   private RuntimeFix90() {
   }

   public static void start(Object var0) {
      plugin = var0;

      try {
         installTpa();
      } catch (Throwable var4) {
         log("TPA-Fix konnte nicht geladen werden", var4);
      }

      try {
         installBug();
      } catch (Throwable var3) {
         log("Bug-Befehl konnte nicht geladen werden", var3);
      }

      try {
         installAuction();
      } catch (Throwable var2) {
         log("Auktionsmodul konnte nicht gestartet werden", var2);
      }
   }

   private static void installTpa() throws Exception {
      Class var0 = Class.forName("org.bukkit.command.CommandExecutor");
      Object var1 = SafeProxy329.newProxyInstance(var0.getClassLoader(), new Class[]{var0}, (var0x, var1x, var2) -> {
         if (!var1x.getName().equals("onCommand")) {
            return defaultValue(var1x.getReturnType());
         }

         Object var3 = var2[0];
         Object var4 = var2[1];
         String var5x = String.valueOf(call(var4, "getName")).toLowerCase(Locale.ROOT);
         String[] var6x = (String[])var2[3];

         try {
            if (var5x.equals("tpa")) {
               return request(var3, var6x, false);
            } else if (var5x.equals("tpahere")) {
               return request(var3, var6x, true);
            } else {
               return var5x.equals("tpaccept") ? accept(var3, var6x) : false;
            }
         } catch (Throwable var10) {
            log("TPA-Befehl fehlgeschlagen", var10);

            try {
               send(var3, "&cBeim TPA-System ist ein Fehler aufgetreten.");
            } catch (Throwable var9) {
            }

            return true;
         }
      });

      for (String var5 : new String[]{"tpa", "tpahere", "tpaccept"}) {
         Object var6 = call(plugin, "getCommand", var5);
         if (var6 != null) {
            invokeCompatible(var6, "setExecutor", var1);
         }
      }
   }

   private static boolean request(Object var0, String[] var1, boolean var2) throws Exception {
      if (!isPlayer(var0)) {
         send(var0, "&cNur für Spieler!");
         return true;
      }

      if (var1.length != 1) {
         send(var0, var2 ? "&cBenutze: &7'/tpahere (Spieler)'" : "&cBenutze: &7'/tpa (Spieler)'");
         return true;
      }

      Object var3 = bukkitPlayerExact(var1[0]);
      if (var3 == null) {
         send(var0, "&cDieser Spieler ist nicht online!");
         return true;
      }

      UUID var4 = uuid(var0);
      UUID var5 = uuid(var3);
      if (var4.equals(var5)) {
         send(var0, "&cDas ergibt doch kein Sinn..");
         return true;
      }

      String var6 = var2 ? "TPAHERE" : "TPA";
      long var7 = System.currentTimeMillis();
      String var9 = key(var4, var5, var6);
      RuntimeFix90.Request var10 = requests.get(var9);
      if (var10 != null && var7 - var10.created < 60000L) {
         send(var0, "&cDu hast diesem Spieler bereits eine Anfrage gesendet!");
         return true;
      }

      requests.put(var9, new RuntimeFix90.Request(var4, var5, var6, var7, playerName(var0)));
      String var11 = coloredName(var3);
      send(var0, "&8<&eTPA&8> &eErfolgreich an " + var11 + " &eeine Anfrage gesendet.");
      String var12 = coloredName(var0);
      String var13 = worldDisplay(var0);
      if (!var2) {
         send(var3, "&8<&eTPA&8> &eDer Spieler " + var12 + " &8<" + var13 + "&8> &emöchte sich zu dir teleportieren.");
      } else {
         send(var3, "&8<&eTPA&8> &eDer Spieler " + var12 + " &8<" + var13 + "&8> &emöchte dich zu sich teleportieren.");
      }

      sendButtons(var3, playerName(var0), var6);
      return true;
   }

   private static boolean accept(Object var0, String[] var1) throws Exception {
      if (!isPlayer(var0)) {
         send(var0, "&cNur für Spieler!");
         return true;
      }

      boolean var2 = var1.length > 0 && var1[0].equalsIgnoreCase("deny");
      int var3 = var2 ? 1 : 0;
      String var4 = var1.length > var3 ? var1[var3] : null;
      String var5 = var1.length > var3 + 1 ? normalizeType(var1[var3 + 1]) : null;
      RuntimeFix90.Request var6 = findRequest(var0, var4, var5);
      if (var6 != null && System.currentTimeMillis() - var6.created <= 60000L) {
         requests.remove(key(var6.requester, var6.target, var6.type));
         Object var7 = bukkitPlayer(var6.requester);
         if (var7 == null) {
            send(var0, "&cDer Spieler ist nicht mehr online.");
            return true;
         }

         String var8 = coloredName(var7);
         String var9 = coloredName(var0);
         if (var2) {
            send(var7, "&8<&eTPA&8> " + var9 + " &chat deine Teleport-Anfrage abgelehnt.");
            send(var0, "&8<&eTPA&8> &cDu hast die Teleportanfrage von " + var8 + " &cabgelehnt.");
            return true;
         }

         send(var7, "&8<&eTPA&8> " + var9 + " &ahat deine Teleport-Anfrage angenommen.");
         send(var0, "&8<&eTPA&8> &aDu hast die Teleportanfrage von " + var8 + " &aangenommen.");
         Object var10 = var6.type.equals("TPA") ? var7 : var0;
         Object var11 = var6.type.equals("TPA") ? var0 : var7;
         send(var10, "&8<&eTPA&8> &eTeleportation in &63 Sekunden&e...");
         Runnable var12 = () -> {
            try {
               Object var2x = call(var11, "getLocation");
               invokeCompatible(var10, "teleport", var2x);
            } catch (Throwable var3x) {
               log("TPA-Teleport fehlgeschlagen", var3x);
            }
         };

         try {
            Object var13 = call(plugin, "getServer");
            Object var14 = call(var13, "getScheduler");
            invokeCompatible(var14, "runTaskLater", plugin, var12, 60L);
         } catch (Throwable var15) {
            var12.run();
         }

         return true;
      } else {
         noOpen(var0, var4);
         return true;
      }
   }

   private static void sendButtons(Object var0, String var1, String var2) {
      try {
         Class var3 = Class.forName("net.md_5.bungee.api.chat.TextComponent");
         Class var4 = Class.forName("net.md_5.bungee.api.chat.BaseComponent");
         Class var5 = Class.forName("net.md_5.bungee.api.ChatColor");
         Class var6 = Class.forName("net.md_5.bungee.api.chat.ClickEvent");
         Class var7 = Class.forName("net.md_5.bungee.api.chat.ClickEvent$Action");
         Class var8 = Class.forName("net.md_5.bungee.api.chat.HoverEvent");
         Class var9 = Class.forName("net.md_5.bungee.api.chat.HoverEvent$Action");
         Enum var10 = Enum.valueOf(var5.asSubclass(Enum.class), "DARK_GRAY");
         Enum var11 = Enum.valueOf(var5.asSubclass(Enum.class), "GREEN");
         Enum var12 = Enum.valueOf(var5.asSubclass(Enum.class), "RED");
         Enum var13 = Enum.valueOf(var5.asSubclass(Enum.class), "AQUA");
         Enum var14 = Enum.valueOf(var7.asSubclass(Enum.class), "RUN_COMMAND");
         Enum var15 = Enum.valueOf(var9.asSubclass(Enum.class), "SHOW_TEXT");
         Object var16 = var3.getConstructor(String.class).newInstance("  » ");
         invokeCompatible(var16, "setColor", var10);
         Object var17 = var3.getConstructor(String.class).newInstance("<");
         invokeCompatible(var17, "setColor", var10);
         Object var18 = var3.getConstructor(String.class).newInstance("ANNEHMEN");
         invokeCompatible(var18, "setColor", var11);
         Object var19 = var3.getConstructor(String.class).newInstance(">  <");
         invokeCompatible(var19, "setColor", var10);
         Object var20 = var3.getConstructor(String.class).newInstance("ABLEHNEN");
         invokeCompatible(var20, "setColor", var12);
         Object var21 = var3.getConstructor(String.class).newInstance(">");
         invokeCompatible(var21, "setColor", var10);
         String var22 = var2.toLowerCase(Locale.ROOT);
         Object var23 = var6.getConstructor(var7, String.class).newInstance(var14, "/tpaccept " + var1 + " " + var22);
         Object var24 = var6.getConstructor(var7, String.class).newInstance(var14, "/tpaccept deny " + var1 + " " + var22);
         invokeCompatible(var18, "setClickEvent", var23);
         invokeCompatible(var20, "setClickEvent", var24);
         Object var25 = var3.getConstructor(String.class).newInstance("Klicke hier, um die Teleportanfrage anzunehmen");
         invokeCompatible(var25, "setColor", var13);
         invokeCompatible(var25, "setItalic", true);
         Object var26 = var3.getConstructor(String.class).newInstance("Klicke hier, um die Teleportanfrage abzulehnen");
         invokeCompatible(var26, "setColor", var13);
         invokeCompatible(var26, "setItalic", true);
         Object var27 = Array.newInstance(var4, 1);
         Array.set(var27, 0, var25);
         Object var28 = Array.newInstance(var4, 1);
         Array.set(var28, 0, var26);
         Object var29 = var8.getConstructor(var9, var27.getClass()).newInstance(var15, var27);
         Object var30 = var8.getConstructor(var9, var28.getClass()).newInstance(var15, var28);
         invokeCompatible(var18, "setHoverEvent", var29);
         invokeCompatible(var20, "setHoverEvent", var30);

         for (Object var34 : new Object[]{var17, var18, var19, var20, var21}) {
            invokeCompatible(var16, "addExtra", var34);
         }

         Object var40 = Array.newInstance(var4, 1);
         Array.set(var40, 0, var16);
         Object var41 = call(var0, "spigot");
         Method var42 = null;

         for (Method var37 : var41.getClass().getMethods()) {
            if (var37.getName().equals("sendMessage") && var37.getParameterCount() == 1 && var37.getParameterTypes()[0].isArray()) {
               var42 = var37;
               break;
            }
         }

         if (var42 == null) {
            throw new NoSuchMethodException("Player.Spigot#sendMessage(BaseComponent[])");
         }

         GuiSkin490.invoke(var42, var41, new Object[]{var40});
      } catch (Throwable var39) {
         log("TPA-Klickbuttons konnten nicht gesendet werden", var39);

         try {
            send(var0, "  &8» &8<&aANNEHMEN&8>  &8<&cABLEHNEN&8>");
         } catch (Throwable var38) {
         }
      }
   }

   private static void installBug() throws Exception {
      Object var0 = call(plugin, "getCommand", "bug");
      if (var0 != null) {
         Class var1 = Class.forName("org.bukkit.command.CommandExecutor");
         Object var2 = SafeProxy329.newProxyInstance(var1.getClassLoader(), new Class[]{var1}, (var0x, var1x, var2x) -> {
            if (!var1x.getName().equals("onCommand")) {
               return defaultValue(var1x.getReturnType());
            }

            Object var3 = var2x[0];
            send(var3, "     &eDu hast einen Bug gefunden?");
            send(var3, "       &fDann melde ihn bitte bei uns!");
            send(var3, "   &7Erstelle dafür ein &eSupport-Ticket &7auf unserem");
            send(var3, "                     &9Discord&7.");
            send(var3, " &cSchwerwiegende Bugs bitte nicht öffentlich teilen,");
            send(var3, "              &csondern privat melden.");
            send(var3, "     &aVielen Dank für deine Hilfe! ^-^");
            send(var3, "   &9https://discord.gg/GSz9UwSCjU");
            return true;
         });
         invokeCompatible(var0, "setExecutor", var2);
      }
   }

   private static void installAuction() throws Exception {
      Class var0 = Class.forName("de.maxzwo.tpodcore.AuctionModule");
      Class var1 = Class.forName("org.bukkit.plugin.java.JavaPlugin");
      Constructor var2 = var0.getDeclaredConstructor(var1);
      var2.setAccessible(true);
      auctionModule = var2.newInstance(plugin);
      Object var3 = call(plugin, "getCommand", "auction");
      if (var3 != null) {
         Class var4 = Class.forName("org.bukkit.command.CommandExecutor");
         Object var5 = SafeProxy329.newProxyInstance(
            var4.getClassLoader(),
            new Class[]{var4},
            (var1x, var2x, var3x) -> {
               if (!var2x.getName().equals("onCommand")) {
                  return defaultValue(var2x.getReturnType());
               }

               Object var4x = var3x[0];
               Object var5x = var3x[1];
               String var6 = (String)var3x[2];
               String[] var7x = (String[])var3x[3];

               try {
                  if (var7x.length == 0 && isPlayer(var4x)) {
                     Method var10x = var0.getDeclaredMethod("openMain", Class.forName("org.bukkit.entity.Player"));
                     var10x.setAccessible(true);
                     GuiSkin490.invoke(var10x, auctionModule, new Object[]{var4x});
                     return true;
                  } else {
                     Method var8x = var0.getMethod(
                        "onCommand",
                        Class.forName("org.bukkit.command.CommandSender"),
                        Class.forName("org.bukkit.command.Command"),
                        String.class,
                        String[].class
                     );
                     return GuiSkin490.invoke(var8x, auctionModule, new Object[]{var4x, var5x, var6, var7x});
                  }
               } catch (InvocationTargetException var9x) {
                  throw var9x.getCause();
               }
            }
         );
         invokeCompatible(var3, "setExecutor", var5);

         try {
            invokeCompatible(var3, "setTabCompleter", auctionModule);
         } catch (Throwable var8) {
         }
      }

      Object var9 = call(plugin, "getServer");
      Object var10 = call(var9, "getPluginManager");

      try {
         invokeCompatible(var10, "registerEvents", auctionModule, plugin);
      } catch (Throwable var7) {
         log("Auction Events konnten nicht registriert werden", var7);
      }
   }

   private static String coloredName(Object var0) throws Exception {
      String var1 = playerName(var0);

      try {
         String var2 = String.valueOf(call(var0, "getDisplayName"));
         int var3 = var2.lastIndexOf(var1);
         String var4 = var3 >= 0 ? var2.substring(0, var3) : var2;
         String var5 = lastColor(var4);
         if (var5 != null) {
            return var5 + var1;
         }
      } catch (Throwable var8) {
      }

      try {
         Class var9 = Class.forName("me.clip.placeholderapi.PlaceholderAPI");
         Method var11 = var9.getMethod("setPlaceholders", Class.forName("org.bukkit.OfflinePlayer"), String.class);
         String var13 = String.valueOf(GuiSkin490.invoke(var11, null, new Object[]{var0, "%luckperms_prefix%"}));
         String var15 = lastColor(var13);
         if (var15 != null) {
            return var15 + var1;
         }
      } catch (Throwable var7) {
      }

      try {
         Method var10 = plugin.getClass().getMethod("rankColoredName", Class.forName("org.bukkit.entity.Player"));
         Object var12 = GuiSkin490.invoke(var10, plugin, new Object[]{var0});
         if (var12 != null) {
            String var14 = String.valueOf(var12);
            String var16 = lastColor(var14);
            if (var16 != null) {
               return var16 + var1;
            }
         }
      } catch (Throwable var6) {
      }

      return "&f" + var1;
   }

   private static String lastColor(String var0) {
      if (var0 == null) {
         return null;
      }

      String var1 = null;

      for (int var2 = 0; var2 + 1 < var0.length(); var2++) {
         if ((var0.charAt(var2) == '&' || var0.charAt(var2) == 167) && "0123456789abcdefABCDEF".indexOf(var0.charAt(var2 + 1)) >= 0) {
            var1 = "&" + Character.toLowerCase(var0.charAt(var2 + 1));
         }
      }

      return var1;
   }

   private static String worldDisplay(Object var0) throws Exception {
      String var1 = String.valueOf(call(call(var0, "getWorld"), "getName"));
      String var2 = var1.toLowerCase(Locale.ROOT);

      return switch (var2) {
         case "lobby", "ikea" -> "&9Spawn";
         case "cbsmall" -> "&2Plot Aqua Klein";
         case "cbbig" -> "&ePlot Aqua Groß";
         case "farmwelt", "farmwelt_nether", "farmwelt_the_end" -> "&eFarmwelt";
         case "survivalwelt" -> "&2Survival";
         case "survivalwelt_nether" -> "&cNether";
         case "survivalwelt_the_end" -> "&eEnde";
         case "pvp" -> "&4PVP";
         default -> "&f" + var1;
      };
   }

   private static RuntimeFix90.Request findRequest(Object var0, String var1, String var2) throws Exception {
      UUID var3 = uuid(var0);
      long var4 = System.currentTimeMillis();
      RuntimeFix90.Request var6 = null;

      for (RuntimeFix90.Request var8 : new ArrayList<>(requests.values())) {
         if (var4 - var8.created > 60000L) {
            requests.remove(key(var8.requester, var8.target, var8.type));
         } else if (var8.target.equals(var3)
            && (var1 == null || var8.requesterName.equalsIgnoreCase(var1))
            && (var2 == null || var8.type.equals(var2))
            && (var6 == null || var8.created > var6.created)) {
            var6 = var8;
         }
      }

      return var6;
   }

   private static void noOpen(Object var0, String var1) throws Exception {
      if (var1 != null) {
         Object var2 = bukkitPlayerExact(var1);
         String var3 = var2 != null ? coloredName(var2) : "&7" + var1;
         send(var0, "&cDu hast keine offene Tpa oder Tpahere-Anfrage von " + var3 + "&c!");
      } else {
         send(var0, "&cDu hast keine offene Tpa oder Tpahere-Anfrage!");
      }
   }

   private static String normalizeType(String var0) {
      if (var0 == null) {
         return null;
      }

      var0 = var0.toUpperCase(Locale.ROOT);
      return var0.equals("TPAHERE") ? "TPAHERE" : (var0.equals("TPA") ? "TPA" : null);
   }

   private static String key(UUID var0, UUID var1, String var2) {
      return var0 + ":" + var1 + ":" + var2;
   }

   private static UUID uuid(Object var0) throws Exception {
      return (UUID)call(var0, "getUniqueId");
   }

   private static String playerName(Object var0) throws Exception {
      return String.valueOf(call(var0, "getName"));
   }

   private static boolean isPlayer(Object var0) {
      try {
         return Class.forName("org.bukkit.entity.Player").isInstance(var0);
      } catch (Throwable var2) {
         return false;
      }
   }

   private static Object bukkitPlayerExact(String var0) throws Exception {
      return staticCall("org.bukkit.Bukkit", "getPlayerExact", var0);
   }

   private static Object bukkitPlayer(UUID var0) throws Exception {
      return staticCall("org.bukkit.Bukkit", "getPlayer", var0);
   }

   private static void send(Object var0, String var1) throws Exception {
      invokeCompatible(var0, "sendMessage", color(var1));
   }

   private static String color(String var0) {
      try {
         return String.valueOf(staticCall("org.bukkit.ChatColor", "translateAlternateColorCodes", '&', var0));
      } catch (Throwable var2) {
         return var0;
      }
   }

   private static Object staticCall(String var0, String var1, Object... var2) throws Exception {
      Class var3 = Class.forName(var0);
      Method var4 = findCompatible(var3, var1, var2);
      return GuiSkin490.invoke(var4, null, var2);
   }

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      Method var3 = findCompatible(var0.getClass(), var1, var2);
      return GuiSkin490.invoke(var3, var0, var2);
   }

   private static Object invokeCompatible(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      Method var3 = findCompatible(var0.getClass(), var1, var2);
      return GuiSkin490.invoke(var3, var0, var2);
   }

   private static Method findCompatible(Class<?> var0, String var1, Object... var2) throws NoSuchMethodException {
      for (Method var6 : var0.getMethods()) {
         if (var6.getName().equals(var1) && var6.getParameterCount() == var2.length && compatible(var6.getParameterTypes(), var2)) {
            var6.setAccessible(true);
            return var6;
         }
      }

      for (Method var10 : var0.getDeclaredMethods()) {
         if (var10.getName().equals(var1) && var10.getParameterCount() == var2.length && compatible(var10.getParameterTypes(), var2)) {
            var10.setAccessible(true);
            return var10;
         }
      }

      throw new NoSuchMethodException(var0.getName() + "#" + var1 + "/" + var2.length);
   }

   private static boolean compatible(Class<?>[] var0, Object[] var1) {
      for (int var2 = 0; var2 < var0.length; var2++) {
         if (var1[var2] != null) {
            Class var3 = box(var0[var2]);
            if (!var3.isAssignableFrom(var1[var2].getClass())) {
               return false;
            }
         }
      }

      return true;
   }

   private static Class<?> box(Class<?> var0) {
      if (!var0.isPrimitive()) {
         return var0;
      } else if (var0 == boolean.class) {
         return Boolean.class;
      } else if (var0 == int.class) {
         return Integer.class;
      } else if (var0 == long.class) {
         return Long.class;
      } else if (var0 == char.class) {
         return Character.class;
      } else if (var0 == double.class) {
         return Double.class;
      } else if (var0 == float.class) {
         return Float.class;
      } else if (var0 == short.class) {
         return Short.class;
      } else {
         return var0 == byte.class ? Byte.class : var0;
      }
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

   private static void log(String var0, Throwable var1) {
      LogBridge380.ERR.println("[TPoD-Core] " + var0 + ": " + unwrap(var1));
   }

   private static Throwable unwrap(Throwable var0) {
      while (var0 instanceof InvocationTargetException && ((InvocationTargetException)var0).getCause() != null) {
         var0 = ((InvocationTargetException)var0).getCause();
      }

      return var0;
   }

   static final class Request {
      final UUID requester;
      final UUID target;
      final String type;
      final long created;
      final String requesterName;

      Request(UUID var1, UUID var2, String var3, long var4, String var6) {
         this.requester = var1;
         this.target = var2;
         this.type = var3;
         this.created = var4;
         this.requesterName = var6;
      }
   }
}
