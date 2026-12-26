package de.maxzwo.tpodcore;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public final class RuntimeFix99 {
   private static Object plugin;
   private static final Map<String, RuntimeFix99.Request> requests = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> clickCd = new ConcurrentHashMap<>();
   private static final List<Object> keep = new CopyOnWriteArrayList<>();
   private static final Map<UUID, UUID> lastMsg = new ConcurrentHashMap<>();
   private static Object auctionModule;

   private RuntimeFix99() {
   }

   public static void start(Object var0) {
      plugin = var0;
      safe("detach old chat", RuntimeFix99::detachOldChat);
      safe("bug", RuntimeFix99::installBug);
      safe("tpa", RuntimeFix99::installTpa);
      safe("auction", RuntimeFix99::installAuction);
      safe("chat", RuntimeFix99::installChat);
      safe("msg", RuntimeFix99::installMsg);
      safe("collision", RuntimeFix99::installCollision);
      log("RuntimeFix 1.0.99 aktiv.");
   }

   private static void installBug() throws Exception {
      setExecutor("bug", (var0, var1) -> {
         send(var0, "&7");
         send(var0, "&c&lBUG MELDEN");
         send(var0, "&7");
         send(var0, "       &fDann melde ihn bitte bei uns!");
         send(var0, "   &7Erstelle dafür ein &eSupport-Ticket &7auf unserem");
         send(var0, "                     &9Discord&7.");
         send(var0, "&7");
         send(var0, " &cSchwerwiegende Bugs bitte nicht öffentlich teilen,");
         send(var0, "              &csondern privat melden.");
         send(var0, "&7");
         send(var0, "      &aVielen Dank für deine Hilfe! ^-^");
         send(var0, "   &9https://discord.gg/GSz9UwSCjU");
         return true;
      });
   }

   private static void installTpa() throws Exception {
      setExecutor("tpa", (var0, var1) -> request(var0, var1, false));
      setExecutor("tpahere", (var0, var1) -> request(var0, var1, true));
      setExecutor("tpaccept", RuntimeFix99::accept);
   }

   private static boolean request(Object var0, String[] var1, boolean var2) throws Exception {
      if (!isPlayer(var0)) {
         return true;
      } else if (var1.length != 1) {
         send(var0, var2 ? "&cBenutze: &7'/tpahere (Spieler)'" : "&cBenutze: &7'/tpa (Spieler)'");
         return true;
      } else {
         Object var3 = getPlayerExact(var1[0]);
         if (var3 == null) {
            send(var0, "&cDieser Spieler ist nicht online!");
            return true;
         } else {
            UUID var4 = uuid(var0);
            UUID var5 = uuid(var3);
            if (var4.equals(var5)) {
               send(var0, "&cDas ergibt doch kein Sinn..");
               return true;
            } else if (!isAfk(var0) && !isAfk(var3)) {
               String var6 = var2 ? "TPAHERE" : "TPA";
               RuntimeFix99.Request var7 = new RuntimeFix99.Request(var4, var5, var6, System.currentTimeMillis(), name(var0), name(var3));
               requests.put(key(var4, var5, var6), var7);
               String var8 = coloredName(var3);
               String var9 = coloredName(var0);
               String var10 = worldDisplay(var0);
               send(var0, "&8<&e" + var6 + "&8> &eErfolgreich eine " + (var2 ? "Tpahere" : "Tpa") + "-Anfrage an " + var8 + " &egesendet.");
               send(
                  var3, "&8<&e" + var6 + "&8> &eDer Spieler " + var9 + " &8<" + var10 + "&8> &emöchte sich " + (var2 ? "zu dir" : "zu dir") + " teleportieren."
               );
               sendButtons(var3, var7);
               return true;
            } else {
               send(var0, "&cDer Spieler befindet sich aktuell nicht auf dem CityBuild!");
               return true;
            }
         }
      }
   }

   private static boolean accept(Object var0, String[] var1) throws Exception {
      if (!isPlayer(var0)) {
         return true;
      } else {
         UUID var2 = uuid(var0);
         long var3 = System.currentTimeMillis();
         Long var5 = clickCd.get(var2);
         if (var5 != null && var3 - var5 < 500L) {
            return true;
         } else {
            clickCd.put(var2, var3);
            boolean var6 = var1.length >= 2 && "deny".equalsIgnoreCase(var1[1]);
            String var7 = var1.length >= 1 ? var1[0] : null;
            RuntimeFix99.Request var8 = var7 == null ? newest(var2) : find(var2, var7);
            if (var8 == null) {
               String var16 = var7 == null ? "" : var7;
               Object var17 = var7 == null ? null : getPlayerExact(var7);
               String var18 = var17 == null ? var16 : coloredName(var17);
               send(
                  var0,
                  var7 == null ? "&cDu hast keine offene Tpa oder Tpahere-Anfrage!" : "&cDu hast keine offene Tpa oder Tpahere-Anfrage von " + var18 + "&c!"
               );
               return true;
            } else {
               requests.remove(key(var8.requester, var8.target, var8.type));
               Object var9 = getPlayer(var8.requester);
               if (var9 == null) {
                  send(var0, "&cDer Spieler ist nicht mehr online.");
                  return true;
               } else {
                  String var10 = coloredName(var9);
                  String var11 = coloredName(var0);
                  String var12 = "TPAHERE".equals(var8.type) ? "Tpahere" : "Tpa";
                  if (var6) {
                     send(var0, "&aErfolgreich die " + var12 + "-Anfrage von " + var10 + " &aabgelehnt.");
                     send(var9, "&8<&e" + var8.type + "&8> " + var11 + " &chat deine Teleportanfrage abgelehnt.");
                     return true;
                  } else {
                     send(var0, "&aErfolgreich die " + var12 + "-Anfrage von " + var10 + " &aangenommen.");
                     send(var9, "&8<&e" + var8.type + "&8> " + var11 + " &ahat deine Teleportanfrage angenommen.");
                     Object var13 = "TPAHERE".equals(var8.type) ? var9 : var0;
                     Object var14 = "TPAHERE".equals(var8.type) ? var0 : var9;
                     Object var15 = invoke0(var14, "getLocation");
                     invokeCompatible(var13, "teleport", var15);
                     return true;
                  }
               }
            }
         }
      }
   }

   private static void sendButtons(Object var0, RuntimeFix99.Request var1) throws Exception {
      String var2 = "/tpaccept " + var1.requesterName;
      String var3 = "/tpaccept " + var1.requesterName + " deny";
      String var4 = "[{\"text\":\"  »  <\",\"color\":\"dark_gray\"},{\"text\":\"ANNEHMEN\",\"color\":\"green\",\"click_event\":{\"action\":\"run_command\",\"command\":\""
         + esc(var2)
         + "\"},\"hover_event\":{\"action\":\"show_text\",\"value\":{\"text\":\"Klicke hier, um die Teleportanfrage anzunehmen\",\"color\":\"aqua\",\"italic\":true}}},{\"text\":\">  <\",\"color\":\"dark_gray\"},{\"text\":\"ABLEHNEN\",\"color\":\"red\",\"click_event\":{\"action\":\"run_command\",\"command\":\""
         + esc(var3)
         + "\"},\"hover_event\":{\"action\":\"show_text\",\"value\":{\"text\":\"Klicke hier, um die Teleportanfrage abzulehnen\",\"color\":\"aqua\",\"italic\":true}}},{\"text\":\">\",\"color\":\"dark_gray\"}]";
      dispatchConsole("minecraft:tellraw " + name(var0) + " " + var4);
   }

   private static void installAuction() throws Exception {
      ClassLoader var0 = plugin.getClass().getClassLoader();
      Class var1 = Class.forName("de.maxzwo.tpodcore.AuctionModule", true, var0);
      Constructor var2 = var1.getDeclaredConstructor(Class.forName("org.bukkit.plugin.java.JavaPlugin", true, var0));
      var2.setAccessible(true);
      auctionModule = var2.newInstance(plugin);
      Class var3 = Class.forName("org.bukkit.command.CommandExecutor", true, var0);
      Object var4 = SafeProxy329.newProxyInstance(
         var0,
         new Class[]{var3},
         (var2x, var3x, var4x) -> {
            if (var3x.getName().equals("onCommand")) {
               Object var5x = var4x[0];
               String[] var6x = (String[])var4x[3];
               if (var6x.length == 0 && isPlayer(var5x)) {
                  Method var8x = var1.getDeclaredMethod("openMain", Class.forName("org.bukkit.entity.Player", true, var0));
                  var8x.setAccessible(true);
                  GuiSkin490.invoke(var8x, auctionModule, new Object[]{var5x});
                  return true;
               } else {
                  Method var7x = var1.getMethod(
                     "onCommand",
                     Class.forName("org.bukkit.command.CommandSender", true, var0),
                     Class.forName("org.bukkit.command.Command", true, var0),
                     String.class,
                     String[].class
                  );
                  return GuiSkin490.invoke(var7x, auctionModule, var4x);
               }
            } else {
               return objectMethod(var2x, var3x, var4x);
            }
         }
      );
      Object var5 = invoke(plugin, "getCommand", "auction");
      invokeCompatible(var5, "setExecutor", var4);
      Object var6 = invoke0(invoke0(plugin, "getServer"), "getPluginManager");
      Class var7 = Class.forName("org.bukkit.event.Listener", true, var0);
      Class var8 = Class.forName("org.bukkit.plugin.Plugin", true, var0);
      Method var9 = var6.getClass().getMethod("registerEvents", var7, var8);
      GuiSkin490.invoke(var9, var6, new Object[]{auctionModule, plugin});
      keep.add(var4);
      keep.add(auctionModule);
      log("Auktionshaus 1.0.99 registriert.");
   }

   private static void installChat() throws Exception {
      try {
         Class.forName("io.papermc.paper.event.player.AsyncChatEvent", true, plugin.getClass().getClassLoader());
         registerEvent("io.papermc.paper.event.player.AsyncChatEvent", "LOWEST", false, RuntimeFix99::onModernChat);
      } catch (Throwable var1) {
         registerEvent("org.bukkit.event.player.AsyncPlayerChatEvent", "LOWEST", false, RuntimeFix99::onLegacyChat);
      }
   }

   private static void onModernChat(Object var0) throws Exception {
      Object var1 = invoke0(var0, "getPlayer");
      setCancelled(var0, true);
      if (!isAfk(var1)) {
         Object var2 = invoke0(var0, "message");
         String var3 = plain(var2);
         schedule(() -> broadcastNormal(var1, var3));
      }
   }

   private static void onLegacyChat(Object var0) throws Exception {
      Object var1 = invoke0(var0, "getPlayer");
      setCancelled(var0, true);
      if (!isAfk(var1)) {
         String var2 = String.valueOf(invoke0(var0, "getMessage"));
         schedule(() -> broadcastNormal(var1, var2));
      }
   }

   private static void broadcastNormal(Object var0, String var1) {
      try {
         String var2 = coloredName(var0) + " &8» &7" + var1;

         for (Object var4 : onlinePlayers()) {
            if (!isAfk(var4)) {
               send(var4, var2);
            }
         }
      } catch (Throwable var5) {
      }
   }

   private static void installMsg() throws Exception {
      setExecutor("msg", (var0, var1) -> {
         if (!isPlayer(var0)) {
            return true;
         } else if (var1.length < 2) {
            send(var0, "&cBenutze: &7/msg <Spieler> <Nachricht>");
            return true;
         } else {
            Object var2 = getPlayerExact(var1[0]);
            if (var2 == null) {
               send(var0, "&cDieser Spieler ist nicht online!");
               return true;
            } else {
               String var3 = String.join(" ", Arrays.copyOfRange(var1, 1, var1.length));
               lastMsg.put(uuid(var0), uuid(var2));
               lastMsg.put(uuid(var2), uuid(var0));
               boolean var4 = isAfk(var2);
               boolean var5 = isAfk(var0);
               String var6 = var5 ? "&8<&e&lMSG&8>" : (var4 ? "&8<&c&lAFK-MSG&8>" : "&8<&e&lMSG&8>");
               String var7 = var4 ? "&8<&e&lMSG&8>" : (var5 ? "&8<&c&lAFK-MSG&8>" : "&8<&e&lMSG&8>");
               send(var0, var6 + " &7Du &8» " + coloredName(var2) + " &8» &r" + var3);
               send(var2, var7 + " " + coloredName(var0) + " &8» &7Dir &8» &r" + var3);
               return true;
            }
         }
      });
      setExecutor("reply", (var0, var1) -> {
         if (!isPlayer(var0)) {
            return true;
         } else {
            UUID var2 = lastMsg.get(uuid(var0));
            if (var2 == null) {
               send(var0, "&cDu hast niemanden, dem du antworten kannst!");
               return true;
            } else {
               Object var3 = getPlayer(var2);
               if (var3 == null) {
                  send(var0, "&cDieser Spieler ist nicht online!");
                  return true;
               } else if (var1.length < 1) {
                  send(var0, "&cBenutze: &7/r <Nachricht>");
                  return true;
               } else {
                  String var4 = String.join(" ", var1);
                  lastMsg.put(uuid(var0), uuid(var3));
                  lastMsg.put(uuid(var3), uuid(var0));
                  boolean var5 = isAfk(var3);
                  boolean var6 = isAfk(var0);
                  String var7 = var6 ? "&8<&e&lMSG&8>" : (var5 ? "&8<&c&lAFK-MSG&8>" : "&8<&e&lMSG&8>");
                  String var8 = var5 ? "&8<&e&lMSG&8>" : (var6 ? "&8<&c&lAFK-MSG&8>" : "&8<&e&lMSG&8>");
                  send(var0, var7 + " &7Du &8» " + coloredName(var3) + " &8» &r" + var4);
                  send(var3, var8 + " " + coloredName(var0) + " &8» &7Dir &8» &r" + var4);
                  return true;
               }
            }
         }
      });
   }

   private static void installCollision() throws Exception {
      for (Object var1 : onlinePlayers()) {
         setCollidable(var1, false);
      }

      refreshTabIsolation();
      registerEvent("org.bukkit.event.player.PlayerJoinEvent", "MONITOR", false, var0 -> {
         Object var1x = invoke0(var0, "getPlayer");
         setCollidable(var1x, false);
         schedule(RuntimeFix99::refreshTabIsolation);
      });
      registerEvent("org.bukkit.event.player.PlayerChangedWorldEvent", "MONITOR", false, var0 -> {
         Object var1x = invoke0(var0, "getPlayer");
         setCollidable(var1x, false);
         schedule(RuntimeFix99::refreshTabIsolation);
      });
      registerEvent("org.bukkit.event.player.PlayerQuitEvent", "MONITOR", false, var0 -> schedule(RuntimeFix99::refreshTabIsolation));
   }

   private static void setCollidable(Object var0, boolean var1) {
      try {
         invokeCompatible(var0, "setCollidable", var1);
      } catch (Throwable var3) {
      }
   }

   private static void refreshTabIsolation() {
      try {
         List var0 = onlinePlayers();

         for (Object var2 : var0) {
            for (Object var4 : var0) {
               if (var2 != var4) {
                  if (!isAfk(var2) && !isAfk(var4)) {
                     invokeCompatible(var2, "showPlayer", plugin, var4);
                  } else {
                     invokeCompatible(var2, "hidePlayer", plugin, var4);
                  }
               }
            }
         }
      } catch (Throwable var5) {
      }
   }

   private static void detachOldChat() {
      try {
         Class var0 = Class.forName("de.maxzwo.tpodcore.ChatPatch", true, plugin.getClass().getClassLoader());
         Field var1 = var0.getDeclaredField("listenerProxy");
         var1.setAccessible(true);
         Object var2 = var1.get(null);
         if (var2 == null) {
            return;
         }

         Class var3 = Class.forName("org.bukkit.event.HandlerList", true, plugin.getClass().getClassLoader());
         Class var4 = Class.forName("org.bukkit.event.Listener", true, plugin.getClass().getClassLoader());
         GuiSkin490.invoke(var3.getMethod("unregisterAll", var4), null, new Object[]{var2});
      } catch (Throwable var5) {
      }
   }

   private static void setExecutor(String var0, RuntimeFix99.Cmd var1) throws Exception {
      Object var2 = invoke(plugin, "getCommand", var0);
      if (var2 != null) {
         ClassLoader var3 = plugin.getClass().getClassLoader();
         Class var4 = Class.forName("org.bukkit.command.CommandExecutor", true, var3);
         Object var5 = SafeProxy329.newProxyInstance(
            var3,
            new Class[]{var4},
            (var1x, var2x, var3x) -> var2x.getName().equals("onCommand") ? var1.run(var3x[0], (String[])var3x[3]) : objectMethod(var1x, var2x, var3x)
         );
         invokeCompatible(var2, "setExecutor", var5);
         keep.add(var5);
      }
   }

   private static void registerEvent(String var0, String var1, boolean var2, RuntimeFix99.EH var3) throws Exception {
      ClassLoader var4 = plugin.getClass().getClassLoader();
      Class var5 = Class.forName(var0, true, var4);
      Class var6 = Class.forName("org.bukkit.event.Listener", true, var4);
      Class var7 = Class.forName("org.bukkit.plugin.EventExecutor", true, var4);
      Class var8 = Class.forName("org.bukkit.event.EventPriority", true, var4);
      Class var9 = Class.forName("org.bukkit.plugin.Plugin", true, var4);
      Object var10 = SafeProxy329.newProxyInstance(var4, new Class[]{var6}, (var0x, var1x, var2x) -> objectMethod(var0x, var1x, var2x));
      Object var11 = SafeProxy329.newProxyInstance(var4, new Class[]{var7}, (var1x, var2x, var3x) -> {
         if (var2x.getName().equals("execute")) {
            try {
               var3.run(var3x[1]);
            } catch (Throwable var5x) {
               var5x.printStackTrace();
            }

            return null;
         } else {
            return objectMethod(var1x, var2x, var3x);
         }
      });
      Enum var12 = Enum.valueOf(var8.asSubclass(Enum.class), var1);
      Object var13 = invoke0(invoke0(plugin, "getServer"), "getPluginManager");
      Method var14 = var13.getClass().getMethod("registerEvent", Class.class, var6, var8, var7, var9, boolean.class);
      GuiSkin490.invoke(var14, var13, new Object[]{var5, var10, var12, var11, plugin, var2});
      keep.add(var10);
      keep.add(var11);
   }

   private static void setCancelled(Object var0, boolean var1) {
      try {
         invokeCompatible(var0, "setCancelled", var1);
      } catch (Throwable var3) {
      }
   }

   private static String plain(Object var0) {
      try {
         Class var1 = Class.forName("net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer");
         Object var2 = GuiSkin490.invoke(var1.getMethod("plainText"), null, new Object[0]);
         return String.valueOf(invokeCompatible(var2, "serialize", var0));
      } catch (Throwable var3) {
         return String.valueOf(var0);
      }
   }

   private static void schedule(Runnable var0) {
      try {
         Object var1 = invoke0(Class.forName("org.bukkit.Bukkit"), "getScheduler");
      } catch (Throwable var4) {
         var0.run();
         return;
      }

      try {
         Object var5 = invoke0(plugin, "getServer");
         Object var2 = invoke0(var5, "getScheduler");
         invokeCompatible(var2, "runTask", plugin, var0);
      } catch (Throwable var3) {
         var0.run();
      }
   }

   private static List<Object> onlinePlayers() {
      try {
         Object var0 = invoke0(invoke0(plugin, "getServer"), "getOnlinePlayers");
         return new ArrayList<>((Collection<? extends Object>)var0);
      } catch (Throwable var1) {
         return Collections.emptyList();
      }
   }

   private static boolean isAfk(Object var0) {
      try {
         Object var1 = invoke0(var0, "getWorld");
         return "afk".equalsIgnoreCase(String.valueOf(invoke0(var1, "getName")));
      } catch (Throwable var2) {
         return false;
      }
   }

   private static String coloredName(Object var0) {
      try {
         Object var1 = invoke(plugin, "tabColoredName", var0);
         if (var1 != null) {
            return String.valueOf(var1);
         }
      } catch (Throwable var2) {
      }

      return name(var0);
   }

   private static String worldDisplay(Object var0) {
      try {
         String var1 = String.valueOf(invoke0(invoke0(var0, "getWorld"), "getName"));
         if (var1.equalsIgnoreCase("Lobby") || var1.equalsIgnoreCase("Ikea")) {
            return "&9Spawn";
         } else if (var1.equalsIgnoreCase("CBSMALL")) {
            return "&2Plot Aqua Klein";
         } else if (var1.equalsIgnoreCase("CBBIG")) {
            return "&ePlot Aqua Groß";
         } else if (var1.toLowerCase(Locale.ROOT).startsWith("farmwelt")) {
            return "&eFarmwelt";
         } else if (var1.equalsIgnoreCase("PVP")) {
            return "&4PvP";
         } else {
            return var1.toLowerCase(Locale.ROOT).startsWith("survivalwelt") ? "&2Survival" : "&f" + var1;
         }
      } catch (Throwable var2) {
         return "&f?";
      }
   }

   private static String key(UUID var0, UUID var1, String var2) {
      return var0 + ":" + var1 + ":" + var2;
   }

   private static RuntimeFix99.Request newest(UUID var0) {
      RuntimeFix99.Request var1 = null;

      for (RuntimeFix99.Request var3 : requests.values()) {
         if (var3.target.equals(var0) && (var1 == null || var3.created > var1.created)) {
            var1 = var3;
         }
      }

      return var1;
   }

   private static RuntimeFix99.Request find(UUID var0, String var1) {
      for (RuntimeFix99.Request var3 : requests.values()) {
         if (var3.target.equals(var0) && var3.requesterName.equalsIgnoreCase(var1)) {
            return var3;
         }
      }

      return null;
   }

   private static Object getPlayerExact(String var0) throws Exception {
      return invoke(invoke0(plugin, "getServer"), "getPlayerExact", var0);
   }

   private static Object getPlayer(UUID var0) throws Exception {
      return invoke(invoke0(plugin, "getServer"), "getPlayer", var0);
   }

   private static UUID uuid(Object var0) throws Exception {
      return (UUID)invoke0(var0, "getUniqueId");
   }

   private static String name(Object var0) {
      try {
         return String.valueOf(invoke0(var0, "getName"));
      } catch (Throwable var2) {
         return "?";
      }
   }

   private static boolean isPlayer(Object var0) {
      return var0 != null && hasMethod(var0.getClass(), "getUniqueId", 0) && hasMethod(var0.getClass(), "getWorld", 0);
   }

   private static void send(Object var0, String var1) {
      try {
         invokeCompatible(var0, "sendMessage", color(var1));
      } catch (Throwable var3) {
      }
   }

   private static String color(String var0) {
      return var0.replace('&', '§');
   }

   private static void dispatchConsole(String var0) throws Exception {
      Object var1 = invoke0(plugin, "getServer");
      Object var2 = invoke0(var1, "getConsoleSender");
      invokeCompatible(var1, "dispatchCommand", var2, var0);
   }

   private static String esc(String var0) {
      return var0.replace("\\", "\\\\").replace("\"", "\\\"");
   }

   private static void log(String var0) {
      try {
         Object var1 = invoke0(plugin, "getLogger");
         invoke(var1, "info", var0);
      } catch (Throwable var2) {
      }
   }

   private static void safe(String var0, RuntimeFix99.Throwing var1) {
      try {
         var1.run();
      } catch (Throwable var5) {
         Throwable var2 = var5;

         try {
            Object var3 = invoke0(plugin, "getLogger");
            invoke(var3, "warning", var0 + ": " + var2);
         } catch (Throwable var4) {
         }
      }
   }

   private static Object invoke0(Object var0, String var1) throws Exception {
      return invoke(var0, var1);
   }

   private static Object invoke(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      return invokeCompatible(var0, var1, var2);
   }

   private static Object invokeCompatible(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      Class var3 = var0 instanceof Class ? (Class)var0 : var0.getClass();

      for (Method var7 : var3.getMethods()) {
         if (var7.getName().equals(var1) && var7.getParameterCount() == var2.length && compat(var7.getParameterTypes(), var2)) {
            var7.setAccessible(true);
            return GuiSkin490.invoke(var7, var0 instanceof Class ? null : var0, var2);
         }
      }

      for (Method var12 : var3.getDeclaredMethods()) {
         if (var12.getName().equals(var1) && var12.getParameterCount() == var2.length && compat(var12.getParameterTypes(), var2)) {
            var12.setAccessible(true);
            return GuiSkin490.invoke(var12, var0 instanceof Class ? null : var0, var2);
         }
      }

      throw new NoSuchMethodException(var3 + "." + var1);
   }

   private static boolean compat(Class<?>[] var0, Object[] var1) {
      for (int var2 = 0; var2 < var0.length; var2++) {
         if (var1[var2] != null) {
            Class var3 = wrap(var0[var2]);
            if (!var3.isAssignableFrom(var1[var2].getClass())) {
               return false;
            }
         }
      }

      return true;
   }

   private static Class<?> wrap(Class<?> var0) {
      if (!var0.isPrimitive()) {
         return var0;
      } else if (var0 == boolean.class) {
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

   private static boolean hasMethod(Class<?> var0, String var1, int var2) {
      for (Method var6 : var0.getMethods()) {
         if (var6.getName().equals(var1) && var6.getParameterCount() == var2) {
            return true;
         }
      }

      return false;
   }

   private static Object objectMethod(Object var0, Method var1, Object[] var2) {
      String var3 = var1.getName();
      if (var3.equals("toString")) {
         return "TPoDProxy";
      } else if (var3.equals("hashCode")) {
         return System.identityHashCode(var0);
      } else {
         return var3.equals("equals") ? var0 == var2[0] : null;
      }
   }

   private interface Cmd {
      boolean run(Object var1, String[] var2) throws Exception;
   }

   private interface EH {
      void run(Object var1) throws Exception;
   }

   private static final class Request {
      final UUID requester;
      final UUID target;
      final String type;
      final long created;
      final String requesterName;
      final String targetName;

      Request(UUID var1, UUID var2, String var3, long var4, String var6, String var7) {
         this.requester = var1;
         this.target = var2;
         this.type = var3;
         this.created = var4;
         this.requesterName = var6;
         this.targetName = var7;
      }
   }

   private interface Throwing {
      void run() throws Exception;
   }
}
