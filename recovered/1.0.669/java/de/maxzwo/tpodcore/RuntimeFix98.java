package de.maxzwo.tpodcore;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class RuntimeFix98 {
   private static Object plugin;
   private static final Map<String, RuntimeFix98.Request> REQUESTS = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> CLICK_COOLDOWN = new ConcurrentHashMap<>();
   private static final List<Object> KEEP = new ArrayList<>();
   private static Object auctionModule;

   private RuntimeFix98() {
   }

   public static void start(Object var0) {
      plugin = var0;
      safe("Bug", RuntimeFix98::installBug);
      safe("TPA", RuntimeFix98::installTpa);
      safe("Auction", RuntimeFix98::installAuction);
      safe("AFK chat", RuntimeFix98::installAfkChatGuard);
      log("RuntimeFix 1.0.98 aktiv.");
   }

   private static void installBug() throws Exception {
      setExecutor("bug", (var0, var1, var2, var3) -> {
         send(var0, "     &eDu hast einen Bug gefunden?");
         send(var0, "       &fDann melde ihn bitte bei uns!");
         send(var0, "   &7Erstelle dafür ein &eSupport-Ticket &7auf unserem");
         send(var0, "                     &9Discord&7.");
         send(var0, " &cSchwerwiegende Bugs bitte nicht öffentlich teilen,");
         send(var0, "              &csondern privat melden.");
         send(var0, "     &aVielen Dank für deine Hilfe! ^-^");
         send(var0, "   &9https://discord.gg/GSz9UwSCjU");
         return true;
      });
   }

   private static void installTpa() throws Exception {
      setExecutor("tpa", (var0, var1, var2, var3) -> request(var0, var3, false));
      setExecutor("tpahere", (var0, var1, var2, var3) -> request(var0, var3, true));
      setExecutor("tpaccept", (var0, var1, var2, var3) -> accept(var0, var3));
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

      Object var3 = getPlayerExact(var1[0]);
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

      if (!isAfk(var0) && !isAfk(var3)) {
         purge();
         String var6 = var2 ? "TPAHERE" : "TPA";
         String var7 = key(var4, var5, var6);
         RuntimeFix98.Request var8 = REQUESTS.get(var7);
         long var9 = System.currentTimeMillis();
         if (var8 != null && var9 - var8.created < 60000L) {
            send(var0, "&cDu hast diesem Spieler bereits eine Anfrage gesendet!");
            return true;
         }

         RuntimeFix98.Request var11 = new RuntimeFix98.Request(var4, var5, var6, var9, name(var0));
         REQUESTS.put(var7, var11);
         String var12 = coloredName(var3);
         String var13 = coloredName(var0);
         send(var0, "&8<&eTPA&8> &eErfolgreich an " + var12 + " &eeine Anfrage gesendet.");
         String var14 = worldDisplay(var0);
         if (var2) {
            send(var3, "&8<&eTPA&8> &eDer Spieler " + var13 + " " + var14 + " &emöchte dich zu sich teleportieren.");
         } else {
            send(var3, "&8<&eTPA&8> &eDer Spieler " + var13 + " " + var14 + " &emöchte sich zu dir teleportieren.");
         }

         sendButtons(var3, var11);
         return true;
      } else {
         send(var0, "&cDer Spieler befindet sich aktuell nicht auf dem CityBuild!");
         return true;
      }
   }

   private static boolean accept(Object var0, String[] var1) throws Exception {
      if (!isPlayer(var0)) {
         send(var0, "&cNur für Spieler!");
         return true;
      }

      UUID var2 = uuid(var0);
      long var3 = System.currentTimeMillis();
      Long var5 = CLICK_COOLDOWN.get(var2);
      if (var5 != null && var3 - var5 < 500L) {
         return true;
      }

      CLICK_COOLDOWN.put(var2, var3);
      purge();
      boolean var6 = var1.length >= 2 && "deny".equalsIgnoreCase(var1[1]);
      Object var7 = null;
      String var8 = var1.length >= 1 ? var1[0] : null;
      if (var8 != null) {
         var7 = findRequest(var2, var8);
      } else {
         var7 = newestForTarget(var2);
      }

      if (var7 == null) {
         if (var8 != null) {
            Object var14 = getPlayerExact(var8);
            String var15 = var14 != null ? coloredName(var14) : var8;
            send(var0, "&cDu hast keine offene Tpa oder Tpahere-Anfrage von " + var15 + "&c!");
         } else {
            send(var0, "&cDu hast keine offene Tpa oder Tpahere-Anfrage!");
         }

         return true;
      } else {
         REQUESTS.remove(key(((RuntimeFix98.Request)var7).requester, ((RuntimeFix98.Request)var7).target, ((RuntimeFix98.Request)var7).type));
         Object var9 = getPlayer(((RuntimeFix98.Request)var7).requester);
         if (var9 == null) {
            send(var0, "&cDer Spieler ist nicht mehr online.");
            return true;
         } else if (isAfk(var0) || isAfk(var9)) {
            send(var0, "&cDer Spieler befindet sich aktuell nicht auf dem CityBuild!");
            return true;
         } else if (var6) {
            send(var0, "&8<&eTPA&8> &cDu hast die Anfrage abgelehnt.");
            send(var9, "&8<&eTPA&8> " + coloredName(var0) + " &chat deine Anfrage abgelehnt.");
            return true;
         } else {
            send(var0, "&8<&eTPA&8> &aDu hast die Anfrage angenommen.");
            send(var9, "&8<&eTPA&8> " + coloredName(var0) + " &ahat deine Anfrage angenommen.");
            Object var10 = "TPAHERE".equals(((RuntimeFix98.Request)var7).type) ? var0 : var9;
            Object var11 = "TPAHERE".equals(((RuntimeFix98.Request)var7).type) ? var9 : var0;
            Object var12 = invoke0(var11, "getLocation");
            invokeCompatible(var10, "teleport", var12);
            return true;
         }
      }
   }

   private static void sendButtons(Object var0, RuntimeFix98.Request var1) throws Exception {
      String var2 = var1.requesterName;
      String var3 = snbtButton("ANNEHMEN", "green", "/tpaccept " + var2, "Klicke hier, um die Teleportanfrage anzunehmen");
      String var4 = snbtButton("ABLEHNEN", "red", "/tpaccept " + var2 + " deny", "Klicke hier, um die Teleportanfrage abzulehnen");
      String var5 = "[{text:'    '},{text:'»',color:'dark_gray'},{text:'  '},{text:'<',color:'dark_gray'},"
         + var3
         + ",{text:'>',color:'dark_gray'},{text:'  '},{text:'<',color:'dark_gray'},"
         + var4
         + ",{text:'>',color:'dark_gray'}]";
      dispatchConsole("minecraft:tellraw " + name(var0) + " " + var5);
   }

   private static String snbtButton(String var0, String var1, String var2, String var3) {
      return "{text:'"
         + snbt(var0)
         + "',color:'"
         + var1
         + "',click_event:{action:'run_command',command:'"
         + snbt(var2)
         + "'},hover_event:{action:'show_text',value:{text:'"
         + snbt(var3)
         + "',color:'aqua',italic:1b}}}";
   }

   private static String snbt(String var0) {
      return var0.replace("\\", "\\\\").replace("'", "\\'");
   }

   private static void installAuction() throws Exception {
      ClassLoader var0 = plugin.getClass().getClassLoader();
      Class var1 = Class.forName("de.maxzwo.tpodcore.AuctionModule", true, var0);
      Constructor var2 = null;

      for (Constructor var6 : var1.getDeclaredConstructors()) {
         if (var6.getParameterCount() == 1) {
            var2 = var6;
            break;
         }
      }

      if (var2 == null) {
         throw new NoSuchMethodException("AuctionModule(JavaPlugin)");
      }

      var2.setAccessible(true);
      auctionModule = var2.newInstance(plugin);
      Class var7 = Class.forName("org.bukkit.event.Listener", true, var0);
      Class var8 = Class.forName("org.bukkit.plugin.Plugin", true, var0);
      Object var9 = invoke0(invoke0(plugin, "getServer"), "getPluginManager");
      Method var10 = var9.getClass().getMethod("registerEvents", var7, var8);
      GuiSkin490.invoke(var10, var9, new Object[]{auctionModule, plugin});
      KEEP.add(auctionModule);
      setExecutor("auction", (var2x, var3, var4, var5) -> {
         try {
            if (!isPlayer(var2x)) {
               send(var2x, "&cNur für Spieler!");
               return true;
            }

            if (var5.length == 0) {
               Class var13 = Class.forName("org.bukkit.entity.Player", true, var0);
               Method var15 = var1.getDeclaredMethod("openMain", var13);
               var15.setAccessible(true);
               GuiSkin490.invoke(var15, auctionModule, new Object[]{var2x});
               return true;
            }

            for (Method var9x : var1.getMethods()) {
               if (var9x.getName().equals("onCommand") && var9x.getParameterCount() == 4) {
                  Object var10x = GuiSkin490.invoke(var9x, auctionModule, new Object[]{var2x, var3, var4, var5});
                  return !(var10x instanceof Boolean) || (Boolean)var10x;
               }
            }

            return true;
         } catch (InvocationTargetException var11) {
            Throwable var7x = var11.getTargetException();
            log("Auction command", var7x);
            send(var2x, "&cDas Auktionshaus konnte nicht geöffnet werden. Siehe Konsole.");
            return true;
         } catch (Throwable var12) {
            log("Auction command", var12);
            send(var2x, "&cDas Auktionshaus konnte nicht geöffnet werden. Siehe Konsole.");
            return true;
         }
      });
      log("Auktionshaus 1.0.98 direkt registriert.");
   }

   private static void installAfkChatGuard() throws Exception {
      try {
         registerEvent("io.papermc.paper.event.player.AsyncChatEvent", "LOWEST", RuntimeFix98::guardChat, false);
      } catch (Throwable var2) {
      }

      try {
         registerEvent("org.bukkit.event.player.AsyncPlayerChatEvent", "LOWEST", RuntimeFix98::guardChat, false);
      } catch (Throwable var1) {
      }
   }

   private static void guardChat(Object var0) throws Exception {
      Object var1 = tryInvoke0(var0, "getPlayer");
      if (var1 == null) {
         var1 = tryInvoke0(var0, "player");
      }

      if (var1 != null) {
         if (isAfk(var1)) {
            tryInvoke(var0, "setCancelled", Boolean.TRUE);
         } else {
            Object var2 = tryInvoke0(var0, "viewers");
            if (var2 instanceof Collection) {
               removeAfk((Collection)var2);
            }

            Object var3 = tryInvoke0(var0, "getRecipients");
            if (var3 instanceof Collection) {
               removeAfk((Collection)var3);
            }
         }
      }
   }

   private static void removeAfk(Collection var0) {
      try {
         Iterator var1 = var0.iterator();

         while (var1.hasNext()) {
            Object var2 = var1.next();
            if (isPlayer(var2) && isAfk(var2)) {
               var1.remove();
            }
         }
      } catch (Throwable var3) {
      }
   }

   private static String coloredName(Object var0) {
      try {
         for (Method var4 : plugin.getClass().getMethods()) {
            if (var4.getName().equals("tabColoredName") && var4.getParameterCount() == 1) {
               Object var5 = GuiSkin490.invoke(var4, plugin, new Object[]{var0});
               if (var5 != null && !String.valueOf(var5).isBlank()) {
                  return String.valueOf(var5);
               }
            }
         }
      } catch (Throwable var8) {
      }

      try {
         String var9 = null;

         for (Method var13 : plugin.getClass().getMethods()) {
            if (var13.getName().equals("tabRankColor") && var13.getParameterCount() == 1) {
               Object var6 = GuiSkin490.invoke(var13, plugin, new Object[]{var0});
               if (var6 != null) {
                  var9 = String.valueOf(var6);
               }
               break;
            }
         }

         if (var9 != null && !var9.isBlank()) {
            return var9 + name(var0);
         }
      } catch (Throwable var7) {
      }

      return "&f" + name(var0);
   }

   private static String worldDisplay(Object var0) {
      try {
         Object var1 = invoke0(var0, "getWorld");
         String var2 = String.valueOf(invoke0(var1, "getName"));
         if (var2.equalsIgnoreCase("Lobby") || var2.equalsIgnoreCase("Ikea")) {
            return "&8<&9Spawn&8>";
         } else if (var2.equalsIgnoreCase("CBSMALL")) {
            return "&8<&2Plot Aqua Klein&8>";
         } else if (var2.equalsIgnoreCase("CBBIG")) {
            return "&8<&ePlot Aqua Groß&8>";
         } else if (var2.equalsIgnoreCase("Farmwelt") || var2.equalsIgnoreCase("Farmwelt_nether") || var2.equalsIgnoreCase("Farmwelt_the_end")) {
            return "&8<&eFarmwelt&8>";
         } else if (var2.equalsIgnoreCase("SurvivalWelt")) {
            return "&8<&2Survival&8>";
         } else if (var2.equalsIgnoreCase("SurvivalWelt_nether")) {
            return "&8<&cNether&8>";
         } else if (var2.equalsIgnoreCase("SurvivalWelt_the_end")) {
            return "&8<&#E6DDACEnde&8>";
         } else {
            return var2.equalsIgnoreCase("PVP") ? "&8<&4PvP&8>" : "&8<&f" + var2 + "&8>";
         }
      } catch (Throwable var3) {
         return "&8<&f?&8>";
      }
   }

   private static boolean isAfk(Object var0) {
      try {
         if (!isPlayer(var0)) {
            return false;
         }

         Object var1 = invoke0(var0, "getWorld");
         return "afk".equalsIgnoreCase(String.valueOf(invoke0(var1, "getName")));
      } catch (Throwable var2) {
         return false;
      }
   }

   private static void purge() {
      long var0 = System.currentTimeMillis();
      REQUESTS.entrySet().removeIf(var2 -> var0 - var2.getValue().created >= 60000L);
   }

   private static RuntimeFix98.Request findRequest(UUID var0, String var1) {
      for (RuntimeFix98.Request var3 : REQUESTS.values()) {
         if (var3.target.equals(var0) && var3.requesterName.equalsIgnoreCase(var1)) {
            return var3;
         }
      }

      return null;
   }

   private static RuntimeFix98.Request newestForTarget(UUID var0) {
      RuntimeFix98.Request var1 = null;

      for (RuntimeFix98.Request var3 : REQUESTS.values()) {
         if (var3.target.equals(var0) && (var1 == null || var3.created > var1.created)) {
            var1 = var3;
         }
      }

      return var1;
   }

   private static String key(UUID var0, UUID var1, String var2) {
      return var0 + ":" + var1 + ":" + var2;
   }

   private static void setExecutor(String var0, RuntimeFix98.Cmd var1) throws Exception {
      Object var2 = invoke(plugin, "getCommand", var0);
      if (var2 == null) {
         throw new IllegalStateException(var0 + " command fehlt");
      }

      ClassLoader var3 = plugin.getClass().getClassLoader();
      Class var4 = Class.forName("org.bukkit.command.CommandExecutor", true, var3);
      Object var5 = SafeProxy329.newProxyInstance(var3, new Class[]{var4}, (var2x, var3x, var4x) -> {
         if (var3x.getName().equals("onCommand")) {
            try {
               return var1.run(var4x[0], var4x[1], String.valueOf(var4x[2]), (String[])var4x[3]);
            } catch (Throwable var6x) {
               log(var0 + " command", var6x);
               return true;
            }
         } else {
            return var3x.getName().equals("toString") ? "RuntimeFix98-" + var0 : null;
         }
      });
      KEEP.add(var5);
      Method var6 = var2.getClass().getMethod("setExecutor", var4);
      GuiSkin490.invoke(var6, var2, new Object[]{var5});
   }

   private static void registerEvent(String var0, String var1, RuntimeFix98.Ev var2, boolean var3) throws Exception {
      ClassLoader var4 = plugin.getClass().getClassLoader();
      Class var5 = Class.forName(var0, true, var4);
      Class var6 = Class.forName("org.bukkit.event.Listener", true, var4);
      Class var7 = Class.forName("org.bukkit.plugin.EventExecutor", true, var4);
      Class var8 = Class.forName("org.bukkit.event.EventPriority", true, var4);
      Class var9 = Class.forName("org.bukkit.plugin.Plugin", true, var4);
      Object var10 = SafeProxy329.newProxyInstance(var4, new Class[]{var6}, (var0x, var1x, var2x) -> null);
      Object var11 = SafeProxy329.newProxyInstance(var4, new Class[]{var7}, (var2x, var3x, var4x) -> {
         if (var3x.getName().equals("execute")) {
            try {
               var2.run(var4x[1]);
            } catch (Throwable var6x) {
               log(var0, var6x);
            }
         }

         return null;
      });
      KEEP.add(var10);
      KEEP.add(var11);
      Enum var12 = Enum.valueOf(var8.asSubclass(Enum.class), var1);
      Object var13 = invoke0(invoke0(plugin, "getServer"), "getPluginManager");
      Method var14 = var13.getClass().getMethod("registerEvent", Class.class, var6, var8, var7, var9, boolean.class);
      GuiSkin490.invoke(var14, var13, new Object[]{var5, var10, var12, var11, plugin, var3});
   }

   private static Object invoke(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      return invokeCompatible(var0, var1, var2);
   }

   private static Object invoke0(Object var0, String var1) throws Exception {
      return invokeCompatible(var0, var1);
   }

   private static Object tryInvoke0(Object var0, String var1) {
      try {
         return invokeCompatible(var0, var1);
      } catch (Throwable var3) {
         return null;
      }
   }

   private static Object tryInvoke(Object var0, String var1, Object... var2) {
      var2 = FriendChat482.before(var0, var1, var2);

      try {
         return invokeCompatible(var0, var1, var2);
      } catch (Throwable var4) {
         return null;
      }
   }

   private static Object invokeCompatible(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      Method var3 = null;

      for (Method var7 : var0.getClass().getMethods()) {
         if (var7.getName().equals(var1) && var7.getParameterCount() == var2.length) {
            Class[] var8 = var7.getParameterTypes();
            boolean var9 = true;

            for (int var10 = 0; var10 < var8.length; var10++) {
               if (var2[var10] != null) {
                  Class var11 = var8[var10].isPrimitive() ? box(var8[var10]) : var8[var10];
                  if (!var11.isAssignableFrom(var2[var10].getClass())) {
                     var9 = false;
                     break;
                  }
               }
            }

            if (var9) {
               var3 = var7;
               break;
            }
         }
      }

      if (var3 == null) {
         for (Method var18 : var0.getClass().getDeclaredMethods()) {
            if (var18.getName().equals(var1) && var18.getParameterCount() == var2.length) {
               var3 = var18;
               break;
            }
         }
      }

      if (var3 == null) {
         throw new NoSuchMethodException(var0.getClass().getName() + "." + var1);
      }

      var3.setAccessible(true);

      try {
         return GuiSkin490.invoke(var3, var0, var2);
      } catch (InvocationTargetException var12) {
         Throwable var16 = var12.getTargetException();
         if (var16 instanceof Exception) {
            throw (Exception)var16;
         } else {
            throw var12;
         }
      }
   }

   private static Class<?> box(Class<?> var0) {
      if (var0 == boolean.class) {
         return Boolean.class;
      } else if (var0 == int.class) {
         return Integer.class;
      } else if (var0 == long.class) {
         return Long.class;
      } else if (var0 == double.class) {
         return Double.class;
      } else if (var0 == float.class) {
         return Float.class;
      } else if (var0 == short.class) {
         return Short.class;
      } else if (var0 == byte.class) {
         return Byte.class;
      } else {
         return var0 == char.class ? Character.class : var0;
      }
   }

   private static boolean isPlayer(Object var0) {
      if (var0 == null) {
         return false;
      }

      try {
         return Class.forName("org.bukkit.entity.Player", true, plugin.getClass().getClassLoader()).isInstance(var0);
      } catch (Throwable var2) {
         return false;
      }
   }

   private static String name(Object var0) {
      try {
         return String.valueOf(invoke0(var0, "getName"));
      } catch (Throwable var2) {
         return "?";
      }
   }

   private static UUID uuid(Object var0) throws Exception {
      return (UUID)invoke0(var0, "getUniqueId");
   }

   private static Object getPlayerExact(String var0) throws Exception {
      Class var1 = Class.forName("org.bukkit.Bukkit", true, plugin.getClass().getClassLoader());
      return GuiSkin490.invoke(var1.getMethod("getPlayerExact", String.class), null, new Object[]{var0});
   }

   private static Object getPlayer(UUID var0) throws Exception {
      Class var1 = Class.forName("org.bukkit.Bukkit", true, plugin.getClass().getClassLoader());
      return GuiSkin490.invoke(var1.getMethod("getPlayer", UUID.class), null, new Object[]{var0});
   }

   private static void dispatchConsole(String var0) throws Exception {
      Class var1 = Class.forName("org.bukkit.Bukkit", true, plugin.getClass().getClassLoader());
      Object var2 = GuiSkin490.invoke(var1.getMethod("getConsoleSender"), null, new Object[0]);
      Class var3 = Class.forName("org.bukkit.command.CommandSender", true, plugin.getClass().getClassLoader());
      GuiSkin490.invoke(var1.getMethod("dispatchCommand", var3, String.class), null, new Object[]{var2, var0});
   }

   private static void send(Object var0, String var1) {
      try {
         invokeCompatible(var0, "sendMessage", color(var1));
      } catch (Throwable var3) {
      }
   }

   private static String color(String var0) {
      StringBuilder var1 = new StringBuilder();

      for (int var2 = 0; var2 < var0.length(); var2++) {
         char var3 = var0.charAt(var2);
         if (var3 == '&' && var2 + 1 < var0.length()) {
            var1.append('§');
            var1.append(var0.charAt(++var2));
         } else {
            var1.append(var3);
         }
      }

      return var1.toString();
   }

   private static void safe(String var0, RuntimeFix98.Throwing var1) {
      try {
         var1.run();
      } catch (Throwable var3) {
         log(var0, var3);
      }
   }

   private static void log(String var0) {
      try {
         Object var1 = invoke0(plugin, "getLogger");
         invokeCompatible(var1, "info", "[TPoD-Core] " + var0);
      } catch (Throwable var2) {
      }
   }

   private static void log(String var0, Throwable var1) {
      try {
         Object var2 = invoke0(plugin, "getLogger");
         invokeCompatible(var2, "warning", "[TPoD-Core] " + var0 + ": " + var1);
      } catch (Throwable var3) {
      }
   }

   private interface Cmd {
      boolean run(Object var1, Object var2, String var3, String[] var4) throws Exception;
   }

   private interface Ev {
      void run(Object var1) throws Exception;
   }

   private static final class Request {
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

   private interface Throwing {
      void run() throws Exception;
   }
}
