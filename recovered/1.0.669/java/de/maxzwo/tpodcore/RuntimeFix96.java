package de.maxzwo.tpodcore;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class RuntimeFix96 {
   private static Object plugin;
   private static final Map<String, RuntimeFix96.Request> REQUESTS = new ConcurrentHashMap<>();
   private static final Map<UUID, UUID> LAST_MSG = new ConcurrentHashMap<>();
   private static final List<Object> LISTENERS = new ArrayList<>();

   private RuntimeFix96() {
   }

   public static void start(Object var0) {
      plugin = var0;
      safe("Bug", RuntimeFix96::installBug);
      safe("TPA", RuntimeFix96::installTpa);
      safe("MSG", RuntimeFix96::installMessages);
      safe("Auction", RuntimeFix96::installAuction);
      safe("AFK", RuntimeFix96::installAfkIsolation);
      safe("TAB", RuntimeFix96::refreshVisibility);
      logInfo("RuntimeFix 1.0.97 aktiv.");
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
      setExecutor("tpa", (var0, var1, var2, var3) -> handleRequest(var0, var3, false));
      setExecutor("tpahere", (var0, var1, var2, var3) -> handleRequest(var0, var3, true));
      setExecutor("tpaccept", (var0, var1, var2, var3) -> handleAccept(var0, var3));
   }

   private static boolean handleRequest(Object var0, String[] var1, boolean var2) throws Exception {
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

      if (isAfk(var3)) {
         send(var0, "&cDer Spieler befindet sich aktuell nicht auf dem CityBuild!");
         return true;
      }

      if (isAfk(var0)) {
         send(var0, "&cDer Spieler befindet sich aktuell nicht auf dem CityBuild!");
         return true;
      }

      purgeRequests();
      String var6 = var2 ? "TPAHERE" : "TPA";
      String var7 = reqKey(var4, var5, var6);
      RuntimeFix96.Request var8 = REQUESTS.get(var7);
      long var9 = System.currentTimeMillis();
      if (var8 != null && var9 - var8.created < 60000L) {
         send(var0, "&cDu hast diesem Spieler bereits eine Anfrage gesendet!");
         return true;
      }

      RuntimeFix96.Request var11 = new RuntimeFix96.Request(var4, var5, var6, var9, name(var0));
      REQUESTS.put(var7, var11);
      String var12 = coloredName(var3);
      String var13 = coloredName(var0);
      send(var0, "&8<&eTPA&8> &eErfolgreich an " + var12 + " &eeine Anfrage gesendet.");
      if (var2) {
         send(var3, "&8<&eTPA&8> &eDer Spieler " + var13 + " " + worldDisplay(var0) + " &emöchte dich zu sich teleportieren.");
      } else {
         send(var3, "&8<&eTPA&8> &eDer Spieler " + var13 + " " + worldDisplay(var0) + " &emöchte sich zu dir teleportieren.");
      }

      sendTpaButtons(var3, var11);
      return true;
   }

   private static boolean handleAccept(Object var0, String[] var1) throws Exception {
      if (!isPlayer(var0)) {
         send(var0, "&cNur für Spieler!");
         return true;
      }

      purgeRequests();
      Object var2 = null;
      boolean var3 = false;
      if (var1.length >= 1) {
         String var4 = var1[0];
         var3 = var1.length >= 2 && "deny".equalsIgnoreCase(var1[1]);
         var2 = findRequest(uuid(var0), var4);
         if (var2 == null) {
            Object var5 = getPlayerExact(var4);
            String var6 = var5 != null ? coloredName(var5) : var4;
            send(var0, "&cDu hast keine offene Tpa oder Tpahere-Anfrage von " + var6 + "&c!");
            return true;
         }
      } else {
         var2 = newestForTarget(uuid(var0));
         if (var2 == null) {
            send(var0, "&cDu hast keine offene Tpa oder Tpahere-Anfrage!");
            return true;
         }
      }

      REQUESTS.remove(reqKey(((RuntimeFix96.Request)var2).requester, ((RuntimeFix96.Request)var2).target, ((RuntimeFix96.Request)var2).type));
      Object var9 = getPlayer(((RuntimeFix96.Request)var2).requester);
      if (var9 == null) {
         send(var0, "&cDer Spieler ist nicht mehr online.");
         return true;
      } else if (var3) {
         send(var0, "&8<&eTPA&8> &cDu hast die Anfrage abgelehnt.");
         send(var9, "&8<&eTPA&8> " + coloredName(var0) + " &chat deine Anfrage abgelehnt.");
         return true;
      } else if (!isAfk(var0) && !isAfk(var9)) {
         send(var0, "&8<&eTPA&8> &aDu hast die Anfrage angenommen.");
         send(var9, "&8<&eTPA&8> " + coloredName(var0) + " &ahat deine Anfrage angenommen.");
         Object var10 = "TPAHERE".equals(((RuntimeFix96.Request)var2).type) ? var0 : var9;
         Object var11 = "TPAHERE".equals(((RuntimeFix96.Request)var2).type) ? var9 : var0;
         Object var7 = invoke(var10, "getLocation");
         send(var10, "&8<&eTPA&8> &eTeleportation in &63 Sekunden&e...");
         scheduleLater(60L, () -> {
            try {
               if (!isOnline(var10) || !isOnline(var11) || isAfk(var10) || isAfk(var11)) {
                  return;
               }

               Object var3x = invoke(var10, "getLocation");
               if (distanceSquared(var7, var3x) > 0.04) {
                  send(var10, "&8<&eTPA&8> &cTeleportation abgebrochen, da du dich bewegt hast.");
                  return;
               }

               Object var4x = invoke(var11, "getLocation");
               invokeBest(var10, "teleport", var4x);
            } catch (Throwable var5x) {
               log("TPA teleport", var5x);
            }
         });
         return true;
      } else {
         send(var0, "&cDer Spieler befindet sich aktuell nicht auf dem CityBuild!");
         return true;
      }
   }

   private static void sendTpaButtons(Object var0, RuntimeFix96.Request var1) {
      try {
         String var2 = var1.requesterName;
         String var3 = "[{text:'    '},{text:'»',color:'dark_gray'},{text:'  '},{text:'<',color:'dark_gray'},"
            + snbtButton("ANNEHMEN", "green", "tpaccept " + var2, "Klicke hier, um die Teleportanfrage anzunehmen")
            + ",{text:'>',color:'dark_gray'},{text:'  '},{text:'<',color:'dark_gray'},"
            + snbtButton("ABLEHNEN", "red", "tpaccept " + var2 + " deny", "Klicke hier, um die Teleportanfrage abzulehnen")
            + ",{text:'>',color:'dark_gray'}]";
         dispatchConsole("minecraft:tellraw " + name(var0) + " " + var3);
      } catch (Throwable var4) {
         log("TPA buttons", var4);
         send(var0, "    &8»  &8<&aANNEHMEN&8>  &8<&cABLEHNEN&8>");
      }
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

   private static void installMessages() throws Exception {
      setExecutor("msg", (var0, var1, var2, var3) -> handleMsg(var0, var3, null));
      setExecutor("reply", (var0, var1, var2, var3) -> {
         if (!isPlayer(var0)) {
            send(var0, "&cNur für Spieler!");
            return true;
         } else {
            UUID var4 = LAST_MSG.get(uuid(var0));
            if (var4 == null) {
               send(var0, "&cDu hast niemanden, dem du antworten kannst.");
               return true;
            } else {
               Object var5 = getPlayer(var4);
               if (var5 == null) {
                  send(var0, "&cDieser Spieler ist nicht online!");
                  return true;
               } else {
                  return handleMsg(var0, var3, var5);
               }
            }
         }
      });
   }

   private static boolean handleMsg(Object var0, String[] var1, Object var2) throws Exception {
      if (!isPlayer(var0)) {
         send(var0, "&cNur für Spieler!");
         return true;
      }

      Object var3 = var2;
      byte var4;
      if (var3 == null) {
         if (var1.length < 2) {
            send(var0, "&cBenutze: &7'/msg (Spieler) (Nachricht)'");
            return true;
         }

         var3 = getPlayerExact(var1[0]);
         var4 = 1;
      } else {
         if (var1.length < 1) {
            send(var0, "&cBenutze: &7'/r (Nachricht)'");
            return true;
         }

         var4 = 0;
      }

      if (var3 == null) {
         send(var0, "&cDieser Spieler ist nicht online!");
         return true;
      }

      String var5 = join(var1, var4);
      if (var5.isBlank()) {
         return true;
      }

      boolean var6 = isAfk(var0);
      boolean var7 = isAfk(var3);
      String var8 = "&8<&e&lMSG&8>";
      String var9 = "&8<&c&lAFK-MSG&8>";
      String var10 = var6 ? var8 : (var7 ? var9 : var8);
      String var11 = var7 ? var8 : (var6 ? var9 : var8);
      send(var0, var10 + " &7Du &8» " + coloredName(var3) + " &8» &r" + var5);
      send(var3, var11 + " " + coloredName(var0) + " &8» &7Dir &8» &r" + var5);
      LAST_MSG.put(uuid(var0), uuid(var3));
      LAST_MSG.put(uuid(var3), uuid(var0));
      return true;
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
      Object var11 = var2.newInstance(plugin);
      Class var12 = Class.forName("org.bukkit.command.CommandExecutor", true, var0);
      Class var13 = Class.forName("org.bukkit.command.TabCompleter", true, var0);
      Object var14 = SafeProxy329.newProxyInstance(var0, new Class[]{var12}, (var2x, var3, var4) -> {
         if (!"onCommand".equals(var3.getName())) {
            return defaultValue(var3.getReturnType());
         }

         Object var5 = var4[0];
         String[] var6x = (String[])var4[3];

         try {
            if (!isPlayer(var5)) {
               send(var5, "&cNur für Spieler!");
               return true;
            }

            if (var6x.length == 0) {
               invokePrivate(var11, "openMain", var5);
               return true;
            }

            if ("search".equalsIgnoreCase(var6x[0])) {
               String var12x = var6x.length > 1 ? join(var6x, 1) : "";
               invokePrivate(var11, "openSearch", var5, var12x);
               return true;
            }

            if ("create".equalsIgnoreCase(var6x[0])) {
               if (var6x.length < 2) {
                  send(var5, "&cBenutze: &7/auction create <Preis>");
                  return true;
               } else {
                  long var7x = ((Number)invokePrivateStatic(var1, "parsePrice", var6x[1])).longValue();
                  if (var7x <= 0L) {
                     send(var5, "&cBitte gib einen gültigen Preis an.");
                     return true;
                  } else {
                     Field var9x = var1.getDeclaredField("pendingPrice");
                     var9x.setAccessible(true);
                     Map var10x = (Map)var9x.get(var11);
                     var10x.put(uuid(var5), var7x);
                     invokePrivate(var11, "openDuration", var5, var7x);
                     return true;
                  }
               }
            } else {
               invokePrivate(var11, "openMain", var5);
               return true;
            }
         } catch (Throwable var11x) {
            log("Auction command", var11x);
            send(var5, "&cAuktionshaus-Fehler: " + var11x.getClass().getSimpleName());
            return true;
         }
      });
      Object var7 = invoke(plugin, "getCommand", "auction");
      if (var7 == null) {
         throw new IllegalStateException("auction command fehlt in plugin.yml");
      }

      GuiSkin490.invoke(var7.getClass().getMethod("setExecutor", var12), var7, new Object[]{var14});
      GuiSkin490.invoke(var7.getClass().getMethod("setTabCompleter", var13), var7, new Object[]{var11});
      Class var8 = Class.forName("org.bukkit.event.Listener", true, var0);
      Class var9 = Class.forName("org.bukkit.plugin.Plugin", true, var0);
      Object var10 = invoke(invoke(plugin, "getServer"), "getPluginManager");
      GuiSkin490.invoke(var10.getClass().getMethod("registerEvents", var8, var9), var10, new Object[]{var11, plugin});
      LISTENERS.add(var14);
      LISTENERS.add(var11);
      logInfo("Auktionshaus 1.0.97 erfolgreich registriert.");
   }

   private static void installAfkIsolation() throws Exception {
      detachOldChatListener();
      registerEvent("org.bukkit.event.inventory.InventoryClickEvent", var0x -> {
         try {
            invokePrivateStatic(Class.forName("de.maxzwo.tpodcore.ChatPatch", true, plugin.getClass().getClassLoader()), "onInventoryClick", var0x);
         } catch (Throwable var2x) {
         }
      }, false);
      boolean var0 = false;

      try {
         Class.forName("io.papermc.paper.event.player.AsyncChatEvent", true, plugin.getClass().getClassLoader());
         registerEvent("io.papermc.paper.event.player.AsyncChatEvent", var0x -> {
            Object var1 = invoke(var0x, "getPlayer");
            invoke(var0x, "setCancelled", true);
            if (!isAfk(var1)) {
               String var2x = plainMessage(invoke(var0x, "message"));
               scheduleLater(0L, () -> processGlobalChat(var1, var2x));
            }
         }, false);
         var0 = true;
      } catch (ClassNotFoundException var2) {
      }

      if (!var0) {
         registerEvent("org.bukkit.event.player.AsyncPlayerChatEvent", var0x -> {
            Object var1 = invoke(var0x, "getPlayer");
            invoke(var0x, "setCancelled", true);
            if (!isAfk(var1)) {
               String var2x = String.valueOf(invoke(var0x, "getMessage"));
               scheduleLater(0L, () -> processGlobalChat(var1, var2x));
            }
         }, false);
      }

      setExecutor("handelchat", (var0x, var1, var2x, var3) -> {
         if (!isPlayer(var0x)) {
            send(var0x, "&cNur für Spieler!");
            return true;
         } else if (isAfk(var0x)) {
            return true;
         } else if (var3.length == 0) {
            send(var0x, "&cBenutze: &7'/handelchat <Nachricht>'");
            return true;
         } else {
            processTrade(var0x, join(var3, 0));
            return true;
         }
      });
      registerEvent("org.bukkit.event.player.PlayerChangedWorldEvent", var0x -> scheduleLater(1L, RuntimeFix96::refreshVisibility), false);
      registerEvent("org.bukkit.event.player.PlayerJoinEvent", var0x -> scheduleLater(1L, RuntimeFix96::refreshVisibility), false);
      registerEvent("org.bukkit.event.player.PlayerQuitEvent", var0x -> scheduleLater(1L, RuntimeFix96::refreshVisibility), false);
   }

   private static void detachOldChatListener() {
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
         log("detach ChatPatch", var5);
      }
   }

   private static String plainMessage(Object var0) {
      try {
         Class var1 = Class.forName("net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer", true, plugin.getClass().getClassLoader());
         Object var2 = GuiSkin490.invoke(var1.getMethod("plainText"), null, new Object[0]);

         for (Method var6 : var1.getMethods()) {
            if (var6.getName().equals("serialize") && var6.getParameterCount() == 1) {
               return String.valueOf(GuiSkin490.invoke(var6, var2, new Object[]{var0}));
            }
         }
      } catch (Throwable var7) {
      }

      return String.valueOf(var0);
   }

   private static void processGlobalChat(Object var0, String var1) {
      try {
         if (isAfk(var0) || var1 == null) {
            return;
         }

         if (var1.startsWith("$")) {
            String var6 = var1.substring(1).stripLeading();
            if (!var6.isEmpty()) {
               processTrade(var0, var6);
            }

            return;
         }

         if (!chatCanSend(var0, var1, false)) {
            return;
         }

         String var2 = coloredName(var0) + " &8» &f" + var1;

         for (Object var4 : onlinePlayers()) {
            if (!isAfk(var4)) {
               send(var4, var2);
            }
         }

         chatRemember(var0, var1, false);
      } catch (Throwable var5) {
         log("global chat", var5);
      }
   }

   private static void processTrade(Object var0, String var1) {
      try {
         if (isAfk(var0)) {
            return;
         }

         if (!chatTradeEnabled(var0)) {
            chatPrivateStatic("sendTradeDisabled", var0);
            return;
         }

         if (!chatCanSend(var0, var1, true)) {
            return;
         }

         String var2 = "&8[&6⛂&8] " + coloredName(var0) + " &8» &f" + var1;

         for (Object var4 : onlinePlayers()) {
            if (!isAfk(var4) && chatTradeEnabled(var4)) {
               send(var4, var2);
            }
         }

         chatRemember(var0, var1, true);
      } catch (Throwable var5) {
         log("trade chat", var5);
      }
   }

   private static boolean chatCanSend(Object var0, String var1, boolean var2) {
      try {
         return Boolean.TRUE.equals(chatPrivateStatic("canSend", var0, var1, var2));
      } catch (Throwable var4) {
         return true;
      }
   }

   private static void chatRemember(Object var0, String var1, boolean var2) {
      try {
         chatPrivateStatic("rememberMessage", var0, var1, var2);
      } catch (Throwable var4) {
      }
   }

   private static boolean chatTradeEnabled(Object var0) {
      try {
         return Boolean.TRUE.equals(chatPrivateStatic("tradeEnabled", var0));
      } catch (Throwable var2) {
         return true;
      }
   }

   private static Object chatPrivateStatic(String var0, Object... var1) throws Exception {
      Class var2 = Class.forName("de.maxzwo.tpodcore.ChatPatch", true, plugin.getClass().getClassLoader());
      return invokePrivateStatic(var2, var0, var1);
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

   private static void refreshVisibility() {
      try {
         List var0 = onlinePlayers();
         ClassLoader var1 = plugin.getClass().getClassLoader();
         Class var2 = Class.forName("org.bukkit.plugin.Plugin", true, var1);
         Class var3 = Class.forName("org.bukkit.entity.Player", true, var1);

         for (Object var5 : var0) {
            boolean var6 = isAfk(var5);

            for (Object var8 : var0) {
               if (var5 != var8) {
                  boolean var9 = isAfk(var8);
                  boolean var10 = var6 || var9;

                  try {
                     Method var11 = var5.getClass().getMethod(var10 ? "hidePlayer" : "showPlayer", var2, var3);
                     GuiSkin490.invoke(var11, var5, new Object[]{plugin, var8});
                  } catch (Throwable var12) {
                  }
               }
            }
         }
      } catch (Throwable var13) {
         log("TAB visibility", var13);
      }
   }

   private static String worldDisplay(Object var0) {
      try {
         Object var1 = invoke(var0, "getWorld");
         String var2 = String.valueOf(invoke(var1, "getName"));

         return switch (var2.toLowerCase(Locale.ROOT)) {
            case "lobby", "ikea" -> "&9<Spawn>";
            case "cbsmall" -> "&2<Plot Aqua Klein>";
            case "cbbig" -> "&e<Plot Aqua Groß>";
            case "farmwelt", "farmwelt_nether", "farmwelt_the_end" -> "&e<Farmwelt>";
            case "survivalwelt" -> "&2<Survival>";
            case "survivalwelt_nether" -> "&c<Nether>";
            case "survivalwelt_the_end" -> "&f<Ende>";
            case "pvp" -> "&4<PVP>";
            default -> "&f<" + var2 + ">";
         };
      } catch (Throwable var5) {
         return "&f<?>";
      }
   }

   private static boolean isAfk(Object var0) {
      if (!isPlayer(var0)) {
         return false;
      }

      try {
         Object var1 = invoke(var0, "getWorld");
         String var2 = String.valueOf(invoke(var1, "getName"));
         return "afk".equalsIgnoreCase(var2);
      } catch (Throwable var3) {
         return false;
      }
   }

   private static String coloredName(Object var0) {
      String var1 = name(var0);

      try {
         String var2 = placeholder(var0, "%tpodcore_rankcolor%");
         if (var2 != null && !var2.isBlank() && !var2.contains("%tpodcore_rankcolor%")) {
            return var2 + var1;
         }
      } catch (Throwable var6) {
      }

      try {
         String var7 = placeholder(var0, "%luckperms_prefix%");
         String var3 = lastColor(var7);
         if (!var3.isEmpty()) {
            return var3 + var1;
         }
      } catch (Throwable var5) {
      }

      try {
         String var8 = String.valueOf(invoke(var0, "getDisplayName"));
         String var9 = lastColor(var8);
         if (!var9.isEmpty()) {
            return var9 + var1;
         }
      } catch (Throwable var4) {
      }

      return "&f" + var1;
   }

   private static String placeholder(Object var0, String var1) throws Exception {
      Class var2 = Class.forName("me.clip.placeholderapi.PlaceholderAPI", true, plugin.getClass().getClassLoader());
      Class var3 = Class.forName("org.bukkit.OfflinePlayer", true, plugin.getClass().getClassLoader());
      Method var4 = var2.getMethod("setPlaceholders", var3, String.class);
      return String.valueOf(GuiSkin490.invoke(var4, null, new Object[]{var0, var1}));
   }

   private static String lastColor(String var0) {
      if (var0 == null) {
         return "";
      }

      String var1 = "";

      for (int var2 = 0; var2 + 1 < var0.length(); var2++) {
         char var3 = var0.charAt(var2);
         if ((var3 == '&' || var3 == 167) && "0123456789abcdefABCDEF".indexOf(var0.charAt(var2 + 1)) >= 0) {
            var1 = "&" + Character.toLowerCase(var0.charAt(var2 + 1));
         }
      }

      return var1;
   }

   private static void setExecutor(String var0, RuntimeFix96.CommandHandler var1) throws Exception {
      Object var2 = invoke(plugin, "getCommand", var0);
      if (var2 != null) {
         ClassLoader var3 = plugin.getClass().getClassLoader();
         Class var4 = Class.forName("org.bukkit.command.CommandExecutor", true, var3);
         Object var5 = SafeProxy329.newProxyInstance(var3, new Class[]{var4}, (var2x, var3x, var4x) -> {
            if ("onCommand".equals(var3x.getName())) {
               try {
                  return var1.handle(var4x[0], var4x[1], String.valueOf(var4x[2]), (String[])var4x[3]);
               } catch (Throwable var6) {
                  log(var0, var6);
                  send(var4x[0], "&cBeim Ausführen des Befehls ist ein Fehler aufgetreten.");
                  return true;
               }
            } else {
               return defaultValue(var3x.getReturnType());
            }
         });
         GuiSkin490.invoke(var2.getClass().getMethod("setExecutor", var4), var2, new Object[]{var5});
      }
   }

   private static void registerEvent(String var0, RuntimeFix96.EventHandler var1, boolean var2) throws Exception {
      ClassLoader var3 = plugin.getClass().getClassLoader();
      Class var4 = Class.forName(var0, true, var3);
      Class var5 = Class.forName("org.bukkit.event.Listener", true, var3);
      Class var6 = Class.forName("org.bukkit.plugin.EventExecutor", true, var3);
      Class var7 = Class.forName("org.bukkit.event.EventPriority", true, var3);
      Class var8 = Class.forName("org.bukkit.plugin.Plugin", true, var3);
      Object var9 = SafeProxy329.newProxyInstance(var3, new Class[]{var5}, (var0x, var1x, var2x) -> defaultValue(var1x.getReturnType()));
      Object var10 = SafeProxy329.newProxyInstance(var3, new Class[]{var6}, (var2x, var3x, var4x) -> {
         if ("execute".equals(var3x.getName())) {
            try {
               var1.handle(var4x[1]);
            } catch (Throwable var6x) {
               log(var0, var6x);
            }
         }

         return null;
      });
      LISTENERS.add(var9);
      LISTENERS.add(var10);
      Enum var11 = Enum.valueOf(var7.asSubclass(Enum.class), "HIGHEST");
      Object var12 = invoke(invoke(plugin, "getServer"), "getPluginManager");
      Method var13 = var12.getClass().getMethod("registerEvent", Class.class, var5, var7, var6, var8, boolean.class);
      GuiSkin490.invoke(var13, var12, new Object[]{var4, var9, var11, var10, plugin, var2});
   }

   private static void scheduleLater(long var0, Runnable var2) throws Exception {
      Object var3 = invoke(plugin, "getServer");
      Object var4 = invoke(var3, "getScheduler");
      Class var5 = Class.forName("org.bukkit.plugin.Plugin", true, plugin.getClass().getClassLoader());
      Method var6 = var4.getClass().getMethod("runTaskLater", var5, Runnable.class, long.class);
      GuiSkin490.invoke(var6, var4, new Object[]{plugin, var2, var0});
   }

   private static void dispatchConsole(String var0) throws Exception {
      Class var1 = Class.forName("org.bukkit.Bukkit", true, plugin.getClass().getClassLoader());
      Object var2 = GuiSkin490.invoke(var1.getMethod("getConsoleSender"), null, new Object[0]);
      Class var3 = Class.forName("org.bukkit.command.CommandSender", true, plugin.getClass().getClassLoader());
      GuiSkin490.invoke(var1.getMethod("dispatchCommand", var3, String.class), null, new Object[]{var2, var0});
   }

   private static Object getPlayerExact(String var0) throws Exception {
      Class var1 = Class.forName("org.bukkit.Bukkit", true, plugin.getClass().getClassLoader());
      return GuiSkin490.invoke(var1.getMethod("getPlayerExact", String.class), null, new Object[]{var0});
   }

   private static Object getPlayer(UUID var0) throws Exception {
      Class var1 = Class.forName("org.bukkit.Bukkit", true, plugin.getClass().getClassLoader());
      return GuiSkin490.invoke(var1.getMethod("getPlayer", UUID.class), null, new Object[]{var0});
   }

   private static List<Object> onlinePlayers() throws Exception {
      Class var0 = Class.forName("org.bukkit.Bukkit", true, plugin.getClass().getClassLoader());
      Object var1 = GuiSkin490.invoke(var0.getMethod("getOnlinePlayers"), null, new Object[0]);
      ArrayList var2 = new ArrayList();
      if (var1 instanceof Collection var3) {
         var2.addAll(var3);
      }

      return var2;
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

   private static boolean isOnline(Object var0) {
      try {
         return Boolean.TRUE.equals(invoke(var0, "isOnline"));
      } catch (Throwable var2) {
         return false;
      }
   }

   private static UUID uuid(Object var0) throws Exception {
      return (UUID)invoke(var0, "getUniqueId");
   }

   private static String name(Object var0) {
      try {
         return String.valueOf(invoke(var0, "getName"));
      } catch (Throwable var2) {
         return "Spieler";
      }
   }

   private static Object invoke(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      if (var0 == null) {
         throw new NullPointerException(var1);
      }

      Method var3 = null;

      label55:
      for (Method var7 : var0.getClass().getMethods()) {
         if (var7.getName().equals(var1) && var7.getParameterCount() == var2.length) {
            Class[] var8 = var7.getParameterTypes();

            for (int var9 = 0; var9 < var8.length; var9++) {
               if (var2[var9] != null) {
                  Class var10 = wrap(var8[var9]);
                  if (!var10.isAssignableFrom(var2[var9].getClass())) {
                     continue label55;
                  }
               }
            }

            var3 = var7;
            break;
         }
      }

      if (var3 == null) {
         throw new NoSuchMethodException(var0.getClass().getName() + "." + var1 + "/" + var2.length);
      }

      try {
         return GuiSkin490.invoke(var3, var0, var2);
      } catch (InvocationTargetException var11) {
         Throwable var13 = var11.getCause();
         if (var13 instanceof Exception var15) {
            throw var15;
         } else if (var13 instanceof Error var14) {
            throw var14;
         } else {
            throw var11;
         }
      }
   }

   private static Object invokeBest(Object var0, String var1, Object var2) throws Exception {
      return invoke(var0, var1, var2);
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

   private static Object defaultValue(Class<?> var0) {
      if (!var0.isPrimitive()) {
         return null;
      } else if (var0 == boolean.class) {
         return false;
      } else {
         return var0 == char.class ? '\u0000' : 0;
      }
   }

   private static void send(Object var0, String var1) {
      try {
         invoke(var0, "sendMessage", color(var1));
      } catch (Throwable var3) {
         log("send", var3);
      }
   }

   private static String color(String var0) {
      return var0 == null ? "" : var0.replace('&', '§');
   }

   private static String json(String var0) {
      return var0.replace("\\", "\\\\").replace("\"", "\\\"");
   }

   private static String join(String[] var0, int var1) {
      StringBuilder var2 = new StringBuilder();

      for (int var3 = var1; var3 < var0.length; var3++) {
         if (var2.length() > 0) {
            var2.append(' ');
         }

         var2.append(var0[var3]);
      }

      return var2.toString();
   }

   private static String reqKey(UUID var0, UUID var1, String var2) {
      return var0 + ":" + var1 + ":" + var2;
   }

   private static void purgeRequests() {
      long var0 = System.currentTimeMillis();
      REQUESTS.entrySet().removeIf(var2 -> var0 - var2.getValue().created > 60000L);
   }

   private static RuntimeFix96.Request findRequest(UUID var0, String var1) {
      RuntimeFix96.Request var2 = null;

      for (RuntimeFix96.Request var4 : REQUESTS.values()) {
         if (var4.target.equals(var0) && var4.requesterName.equalsIgnoreCase(var1) && (var2 == null || var4.created > var2.created)) {
            var2 = var4;
         }
      }

      return var2;
   }

   private static RuntimeFix96.Request newestForTarget(UUID var0) {
      RuntimeFix96.Request var1 = null;

      for (RuntimeFix96.Request var3 : REQUESTS.values()) {
         if (var3.target.equals(var0) && (var1 == null || var3.created > var1.created)) {
            var1 = var3;
         }
      }

      return var1;
   }

   private static double distanceSquared(Object var0, Object var1) {
      try {
         double var2 = ((Number)invoke(var0, "getX")).doubleValue();
         double var4 = ((Number)invoke(var0, "getY")).doubleValue();
         double var6 = ((Number)invoke(var0, "getZ")).doubleValue();
         double var8 = ((Number)invoke(var1, "getX")).doubleValue();
         double var10 = ((Number)invoke(var1, "getY")).doubleValue();
         double var12 = ((Number)invoke(var1, "getZ")).doubleValue();
         double var14 = var2 - var8;
         double var16 = var4 - var10;
         double var18 = var6 - var12;
         return var14 * var14 + var16 * var16 + var18 * var18;
      } catch (Throwable var20) {
         return 0.0;
      }
   }

   private static String snbt(String var0) {
      return var0.replace("\\", "\\\\").replace("'", "\\'");
   }

   private static Object invokePrivate(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      Method var3 = findDeclared(var0.getClass(), var1, var2);
      var3.setAccessible(true);

      try {
         return GuiSkin490.invoke(var3, var0, var2);
      } catch (InvocationTargetException var7) {
         Throwable var5 = var7.getCause();
         if (var5 instanceof Exception var9) {
            throw var9;
         } else if (var5 instanceof Error var6) {
            throw var6;
         } else {
            throw var7;
         }
      }
   }

   private static Object invokePrivateStatic(Class<?> var0, String var1, Object... var2) throws Exception {
      Method var3 = findDeclared(var0, var1, var2);
      var3.setAccessible(true);

      try {
         return GuiSkin490.invoke(var3, null, var2);
      } catch (InvocationTargetException var7) {
         Throwable var5 = var7.getCause();
         if (var5 instanceof Exception var8) {
            throw var8;
         } else if (var5 instanceof Error var6) {
            throw var6;
         } else {
            throw var7;
         }
      }
   }

   private static Method findDeclared(Class<?> var0, String var1, Object[] var2) throws NoSuchMethodException {
      for (Method var6 : var0.getDeclaredMethods()) {
         if (var6.getName().equals(var1) && var6.getParameterCount() == var2.length) {
            Class[] var7 = var6.getParameterTypes();
            boolean var8 = true;

            for (int var9 = 0; var9 < var7.length; var9++) {
               if (var2[var9] != null && !wrap(var7[var9]).isAssignableFrom(var2[var9].getClass())) {
                  var8 = false;
                  break;
               }
            }

            if (var8) {
               return var6;
            }
         }
      }

      throw new NoSuchMethodException(var0.getName() + "." + var1 + "/" + var2.length);
   }

   private static void safe(String var0, RuntimeFix96.ThrowingRunnable var1) {
      try {
         var1.run();
      } catch (Throwable var3) {
         log(var0, var3);
      }
   }

   private static void log(String var0, Throwable var1) {
      try {
         Object var2 = invoke(plugin, "getLogger");
         invoke(var2, "warning", "[RuntimeFix97/" + var0 + "] " + var1);
      } catch (Throwable var3) {
      }
   }

   private static void logInfo(String var0) {
      try {
         Object var1 = invoke(plugin, "getLogger");
         invoke(var1, "info", var0);
      } catch (Throwable var2) {
      }
   }

   private interface CommandHandler {
      boolean handle(Object var1, Object var2, String var3, String[] var4) throws Exception;
   }

   private interface EventHandler {
      void handle(Object var1) throws Exception;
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

   private interface ThrowingRunnable {
      void run() throws Exception;
   }
}
