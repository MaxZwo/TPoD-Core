package de.maxzwo.tpodcore;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class RuntimeFixOld {
   private static Object plugin;
   private static final List<Object> KEEP = new CopyOnWriteArrayList<>();
   private static final Map<UUID, RuntimeFixOld.Request> REQUESTS = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> CLICK_CD = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> LAST_GENERAL = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> LAST_TRADE = new ConcurrentHashMap<>();
   private static final Map<UUID, Map<String, Long>> RECENT = new ConcurrentHashMap<>();
   private static final Pattern HEX = Pattern.compile("(?i)#([0-9a-f]{6})");

   private RuntimeFixOld() {
   }

   public static void start(Object var0) {
      plugin = var0;
      safe("chat", RuntimeFixOld::installChat);
      safe("tpa", RuntimeFixOld::installTpa);
      safe("bug", RuntimeFixOld::installBug);
      safe("collision", RuntimeFixOld::installCollision);
      safe("holograms", RuntimeFixOld::installHologramAdjustments);
      log("RuntimeFix 1.0.102 aktiv.");
   }

   private static void installChat() throws Exception {
      try {
         Object var0 = field(plugin, "befehleRegeln");
         Class var1 = cls("de.maxzwo.tpodcore.ChatPatch");
         Method var2 = var1.getDeclaredMethod("ensureRegistered", Object.class);
         var2.setAccessible(true);
         GuiSkin490.invoke(var2, null, new Object[]{var0});
         Field var3 = var1.getDeclaredField("listenerProxy");
         var3.setAccessible(true);
         Object var4 = var3.get(null);
         if (var4 != null) {
            unregisterListener(var4);
         }
      } catch (Throwable var6) {
         log("ChatPatch Vorbereitung: " + root(var6));
      }

      setExecutor("handelchat", (var0x, var1x) -> {
         if (!isPlayer(var0x)) {
            return true;
         }

         if (isAfk(var0x)) {
            return true;
         }

         if (var1x.length == 0) {
            send(var0x, "&cBenutze: &7'/handelchat <Nachricht>'");
            return true;
         }

         if (!tradeEnabled(var0x)) {
            sendTradeDisabled(var0x);
            return true;
         }

         String var2x = String.join(" ", var1x).trim();
         if (var2x.isEmpty()) {
            return true;
         }

         if (!canSend(var0x, var2x, true)) {
            return true;
         }

         broadcast(var0x, var2x, true);
         remember(var0x, var2x, true);
         return true;
      });
      String var7 = "io.papermc.paper.event.player.AsyncChatEvent";

      try {
         cls(var7);
         registerEvent(var7, "LOWEST", false, RuntimeFixOld::onModernChat);
      } catch (Throwable var5) {
         registerEvent("org.bukkit.event.player.AsyncPlayerChatEvent", "LOWEST", false, RuntimeFixOld::onLegacyChat);
      }
   }

   private static void onModernChat(Object var0) throws Exception {
      Object var1 = call0(var0, "getPlayer");
      setCancelled(var0, true);
      if (var1 != null && !isAfk(var1)) {
         Object var2 = call0(var0, "message");
         String var3 = plain(var2);
         schedule(() -> processChat(var1, var3));
      }
   }

   private static void onLegacyChat(Object var0) throws Exception {
      Object var1 = call0(var0, "getPlayer");
      setCancelled(var0, true);
      if (var1 != null && !isAfk(var1)) {
         String var2 = String.valueOf(call0(var0, "getMessage"));
         schedule(() -> processChat(var1, var2));
      }
   }

   private static void processChat(Object var0, String var1) {
      try {
         if (var0 == null || isAfk(var0) || var1 == null) {
            return;
         }

         String var2 = var1.trim();
         if (var2.isEmpty()) {
            return;
         }

         boolean var3 = var2.startsWith("$");
         if (var3) {
            if (!tradeEnabled(var0)) {
               sendTradeDisabled(var0);
               return;
            }

            var2 = var2.substring(1).stripLeading();
            if (var2.isEmpty()) {
               return;
            }
         }

         if (!canSend(var0, var2, var3)) {
            return;
         }

         broadcast(var0, var2, var3);
         remember(var0, var2, var3);
      } catch (Throwable var4) {
         log("Chat: " + root(var4));
      }
   }

   private static void broadcast(Object var0, String var1, boolean var2) throws Exception {
      String var3 = rankColoredName(var0);
      String var4 = (var2 ? "&8[&6⛂&8] " : "") + var3 + " &8» &r" + var1;

      for (Object var6 : onlinePlayers()) {
         if (!isAfk(var6)) {
            send(var6, var4);
         }
      }
   }

   private static boolean canSend(Object var0, String var1, boolean var2) throws Exception {
      UUID var3 = uuid(var0);
      long var4 = System.currentTimeMillis();
      long var6 = var2 ? 5000L : 2000L;
      String var8 = var2 ? "tpodcore.chat.bypass.tradecooldown" : "tpodcore.chat.bypass.generalcooldown";
      Map var9 = var2 ? LAST_TRADE : LAST_GENERAL;
      if (!hasPerm(var0, var8)) {
         Long var10 = (Long)var9.get(var3);
         if (var10 != null && var4 - var10 < var6) {
            send(var0, "&cDu musst kurz warten, bevor du erneut eine Nachricht senden darfst!");
            return false;
         }
      }

      if (!hasPerm(var0, "tpodcore.chat.bypass.duplicate")) {
         Map var13 = RECENT.computeIfAbsent(var3, var0x -> new ConcurrentHashMap<>());
         var13.entrySet().removeIf(var2x -> var4 - (Long)var2x.getValue() > 900000L);
         String var11 = (var2 ? "T:" : "G:") + normalize(var1);
         Long var12 = (Long)var13.get(var11);
         if (var12 != null && var4 - var12 <= 900000L) {
            send(var0, "&cWiederhole dich bitte nicht!");
            return false;
         }
      }

      return true;
   }

   private static void remember(Object var0, String var1, boolean var2) throws Exception {
      UUID var3 = uuid(var0);
      long var4 = System.currentTimeMillis();
      (var2 ? LAST_TRADE : LAST_GENERAL).put(var3, var4);
      RECENT.computeIfAbsent(var3, var0x -> new ConcurrentHashMap<>()).put((var2 ? "T:" : "G:") + normalize(var1), var4);
   }

   private static String normalize(String var0) {
      return var0 == null ? "" : var0.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
   }

   private static boolean tradeEnabled(Object var0) {
      try {
         return !(call0(var0, "getScoreboardTags") instanceof Set var2 && var2.contains("tpodcore_tradechat_off"));
      } catch (Throwable var3) {
         return true;
      }
   }

   private static void sendTradeDisabled(Object var0) {
      send(var0, "&cDu hast den &6Handels Chat &cdeaktiviert!");
      send(var0, "&cÜber den &e&o*/chat* &cBefehl kannst du diesen aktivieren.");
   }

   private static void installTpa() throws Exception {
      setExecutor("tpa", (var0, var1) -> request(var0, var1, false));
      setExecutor("tpahere", (var0, var1) -> request(var0, var1, true));
      setExecutor("tpaccept", RuntimeFixOld::acceptCommand);
   }

   private static boolean request(Object var0, String[] var1, boolean var2) throws Exception {
      if (!isPlayer(var0)) {
         return true;
      }

      if (isAfk(var0)) {
         send(var0, "&cDu bist aktuell nicht im CityBuild!");
         return true;
      }

      if (var1.length < 1) {
         send(var0, var2 ? "&cBenutze: &7/tpahere <Spieler>" : "&cBenutze: &7/tpa <Spieler>");
         return true;
      }

      Object var3 = playerExact(var1[0]);
      if (var3 == null) {
         send(var0, "&cDieser Spieler ist aktuell nicht online!");
         return true;
      }

      if (uuid(var0).equals(uuid(var3))) {
         send(var0, "&cDas ergibt doch kein Sinn..");
         return true;
      }

      if (isAfk(var3)) {
         send(var0, "&cDer Spieler befindet sich aktuell nicht auf dem CityBuild!");
         return true;
      }

      RuntimeFixOld.Request var4 = new RuntimeFixOld.Request(uuid(var0), uuid(var3), playerName(var0), var2, System.currentTimeMillis());
      REQUESTS.put(uuid(var3), var4);
      String var5 = var2 ? "&8<&eTPAHERE&8> " : "&8<&eTPA&8> ";
      send(var0, var5 + "&eErfolgreich eine Anfrage an " + rankColoredName(var3) + " &egesendet.");
      if (var2) {
         send(var3, var5 + rankColoredName(var0) + " " + worldDisplay(var0) + " &emöchte dich zu sich teleportieren.");
      } else {
         send(var3, var5 + rankColoredName(var0) + " &emöchte sich zu dir teleportieren.");
      }

      sendRequestButtons(var3, var4);
      return true;
   }

   private static void sendRequestButtons(Object var0, RuntimeFixOld.Request var1) {
      try {
         String var2 = playerName(var0);
         String var3 = var1.requesterName.replace("\\", "\\\\").replace("'", "\\'");
         String var4 = "/tpaccept accept " + var3;
         String var5 = "/tpaccept deny " + var3;
         String var6 = "[{text:'    »     ',color:'dark_gray'},{text:'<',color:'dark_gray'},{text:'ANNEHMEN',color:'green',click_event:{action:'run_command',command:'"
            + var4
            + "'},hover_event:{action:'show_text',value:{text:'Klicke hier, um die Teleportanfrage anzunehmen',color:'aqua',italic:true}}},{text:'>',color:'dark_gray'},{text:'      '},{text:'<',color:'dark_gray'},{text:'ABLEHNEN',color:'red',click_event:{action:'run_command',command:'"
            + var5
            + "'},hover_event:{action:'show_text',value:{text:'Klicke hier, um die Teleportanfrage abzulehnen',color:'aqua',italic:true}}},{text:'>',color:'dark_gray'}]";
         Object var7 = call0(plugin, "getServer");
         call(var7, "dispatchCommand", call0(var7, "getConsoleSender"), "tellraw " + var2 + " " + var6);
      } catch (Throwable var8) {
         send(var0, "&8    »    <&aANNEHMEN&8>    <&cABLEHNEN&8>");
         log("TPA Buttons: " + root(var8));
      }
   }

   private static boolean acceptCommand(Object var0, String[] var1) throws Exception {
      if (!isPlayer(var0)) {
         return true;
      }

      UUID var2 = uuid(var0);
      long var3 = System.currentTimeMillis();
      Long var5 = CLICK_CD.get(var2);
      if (var5 != null && var3 - var5 < 500L) {
         return true;
      }

      CLICK_CD.put(var2, var3);
      String var6 = var1.length > 0 ? var1[0].toLowerCase(Locale.ROOT) : "accept";
      String var7 = var1.length > 1 ? var1[1] : (var1.length == 1 && !var6.equals("accept") && !var6.equals("deny") ? var1[0] : null);
      if (!var6.equals("deny") && !var6.equals("accept")) {
         var6 = "accept";
      }

      RuntimeFixOld.Request var8 = REQUESTS.get(var2);
      if (var8 == null || var3 - var8.created > 60000L || var7 != null && !var8.requesterName.equalsIgnoreCase(var7)) {
         String var11 = var7 == null ? "" : " von " + (playerExact(var7) != null ? rankColoredName(playerExact(var7)) : var7);
         send(var0, "&cDu hast keine offene Tpa oder Tpahere-Anfrage" + var11 + "&c!");
         if (var8 != null && var3 - var8.created > 60000L) {
            REQUESTS.remove(var2);
         }

         return true;
      } else {
         REQUESTS.remove(var2);
         Object var9 = playerByUuid(var8.requester);
         if (var9 == null) {
            send(var0, "&cDer Spieler ist nicht mehr online!");
            return true;
         }

         String var10 = var8.here ? "&8<&eTPAHERE&8> " : "&8<&eTPA&8> ";
         if (var6.equals("deny")) {
            send(var0, "&aErfolgreich die " + (var8.here ? "Tpahere" : "Tpa") + "-Anfrage von " + rankColoredName(var9) + " &aabgelehnt!");
            send(var9, var10 + rankColoredName(var0) + " &chat deine Teleportanfrage abgelehnt.");
            return true;
         }

         if (var8.here) {
            call(var0, "teleport", call0(var9, "getLocation"));
         } else {
            call(var9, "teleport", call0(var0, "getLocation"));
         }

         send(var0, "&aErfolgreich die " + (var8.here ? "Tpahere" : "Tpa") + "-Anfrage von " + rankColoredName(var9) + " &aangenommen!");
         send(var9, var10 + rankColoredName(var0) + " &ahat deine Teleportanfrage angenommen.");
         return true;
      }
   }

   private static void installAuction() throws Exception {
      Class var0 = cls("de.maxzwo.tpodcore.AuctionModule");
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
      log("Auktionshaus direkt über AuctionModule.start registriert.");
   }

   private static void installBug() throws Exception {
      setExecutor("bug", (var0, var1) -> {
         send(var0, "&c&lBUG MELDEN");
         send(var0, "       &fDann melde ihn bitte bei uns!");
         send(var0, "   &7Erstelle dafür ein &eSupport-Ticket &7auf unserem");
         send(var0, "                     &9Discord&7.");
         send(var0, " &cSchwerwiegende Bugs bitte nicht öffentlich teilen,");
         send(var0, "              &csondern privat melden.");
         send(var0, "      &aVielen Dank für deine Hilfe! ^-^");
         send(var0, "   &9https://discord.gg/GSz9UwSCjU");
         return true;
      });
   }

   private static void installCollision() throws Exception {
      for (Object var1 : onlinePlayers()) {
         setCollidable(var1, false);
      }

      registerEvent("org.bukkit.event.player.PlayerJoinEvent", "MONITOR", false, var0 -> {
         Object var1x = call0(var0, "getPlayer");
         setCollidable(var1x, false);
      });
      registerEvent("org.bukkit.event.player.PlayerChangedWorldEvent", "MONITOR", false, var0 -> {
         Object var1x = call0(var0, "getPlayer");
         setCollidable(var1x, false);
      });
   }

   private static void installHologramAdjustments() throws Exception {
      Object var0 = call0(plugin, "getConfig");
      call(var0, "set", "holograms.y-offsets.Community_Chest", 0.0625);
      call(var0, "set", "holograms.y-offsets.Community_Chest_name", -0.1875);
      call(var0, "set", "holograms.y-offsets.Farmwelt", 0.0);

      try {
         call0(plugin, "saveConfig");
      } catch (Throwable var2) {
      }

      scheduleLater(() -> {
         try {
            Object var0x = field(plugin, "holograms");
            if (var0x != null) {
               call0(var0x, "reload");
            }
         } catch (Throwable var1) {
            log("Hologram reload: " + root(var1));
         }
      }, 40L);
   }

   private static String worldDisplay(Object var0) throws Exception {
      String var1 = String.valueOf(call0(call0(var0, "getWorld"), "getName"));

      return switch (var1) {
         case "Lobby", "Ikea" -> "&8<&9Spawn&8>";
         case "CBSMALL" -> "&8<&2Plot Aqua Klein&8>";
         case "CBBIG" -> "&8<&ePlot Aqua Groß&8>";
         case "Farmwelt", "Farmwelt_nether", "Farmwelt_the_end" -> "&8<&eFarmwelt&8>";
         case "SurvivalWelt" -> "&8<&2Survival&8>";
         case "SurvivalWelt_nether" -> "&8<&cNether&8>";
         case "SurvivalWelt_the_end" -> "&8<&#E6DDACEnde&8>";
         case "PVP" -> "&8<&4PVP&8>";
         default -> "&8<&f" + var1 + "&8>";
      };
   }

   private static boolean isAfk(Object var0) {
      try {
         String var1 = String.valueOf(call0(call0(var0, "getWorld"), "getName"));
         return var1.equalsIgnoreCase("afk");
      } catch (Throwable var2) {
         return false;
      }
   }

   private static String rankColoredName(Object var0) {
      try {
         Object var1 = call(plugin, "rankColoredName", var0);
         if (var1 != null) {
            return String.valueOf(var1);
         }
      } catch (Throwable var3) {
      }

      try {
         return String.valueOf(call0(var0, "getName"));
      } catch (Throwable var2) {
         return "Spieler";
      }
   }

   private static boolean isPlayer(Object var0) {
      if (var0 == null) {
         return false;
      }

      try {
         return cls("org.bukkit.entity.Player").isInstance(var0);
      } catch (Throwable var2) {
         return false;
      }
   }

   private static String playerName(Object var0) throws Exception {
      return String.valueOf(call0(var0, "getName"));
   }

   private static UUID uuid(Object var0) throws Exception {
      return (UUID)call0(var0, "getUniqueId");
   }

   private static Object playerExact(String var0) {
      try {
         Class var1 = cls("org.bukkit.Bukkit");
         Method var2 = var1.getMethod("getPlayerExact", String.class);
         Object var3 = GuiSkin490.invoke(var2, null, new Object[]{var0});
         if (var3 != null) {
            return var3;
         }

         var2 = var1.getMethod("getPlayer", String.class);
         return GuiSkin490.invoke(var2, null, new Object[]{var0});
      } catch (Throwable var4) {
         return null;
      }
   }

   private static Object playerByUuid(UUID var0) {
      try {
         return GuiSkin490.invoke(cls("org.bukkit.Bukkit").getMethod("getPlayer", UUID.class), null, new Object[]{var0});
      } catch (Throwable var2) {
         return null;
      }
   }

   private static List<Object> onlinePlayers() {
      try {
         if (GuiSkin490.invoke(cls("org.bukkit.Bukkit").getMethod("getOnlinePlayers"), null, new Object[0]) instanceof Collection var1) {
            return new ArrayList<>(var1);
         }
      } catch (Throwable var2) {
      }

      return Collections.emptyList();
   }

   private static void setCollidable(Object var0, boolean var1) {
      try {
         call(var0, "setCollidable", var1);
      } catch (Throwable var3) {
      }
   }

   private static boolean hasPerm(Object var0, String var1) {
      try {
         return Boolean.TRUE.equals(call(var0, "hasPermission", var1));
      } catch (Throwable var3) {
         return false;
      }
   }

   private static void setCancelled(Object var0, boolean var1) {
      try {
         call(var0, "setCancelled", var1);
      } catch (Throwable var3) {
      }
   }

   private static String plain(Object var0) {
      if (var0 == null) {
         return "";
      }

      try {
         Class var1 = cls("net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer");
         Object var2 = GuiSkin490.invoke(var1.getMethod("plainText"), null, new Object[0]);

         for (Method var6 : var2.getClass().getMethods()) {
            if (var6.getName().equals("serialize") && var6.getParameterCount() == 1) {
               return String.valueOf(GuiSkin490.invoke(var6, var2, new Object[]{var0}));
            }
         }
      } catch (Throwable var7) {
      }

      return String.valueOf(var0);
   }

   private static void send(Object var0, String var1) {
      if (var0 != null) {
         try {
            call(var0, "sendMessage", color(var1));
         } catch (Throwable var3) {
         }
      }
   }

   private static String color(String var0) {
      if (var0 == null) {
         return "";
      }

      Matcher var1 = HEX.matcher(var0);
      StringBuffer var2 = new StringBuffer();

      while (var1.find()) {
         String var3 = var1.group(1);
         StringBuilder var4 = new StringBuilder("§x");

         for (char var8 : var3.toCharArray()) {
            var4.append('§').append(var8);
         }

         var1.appendReplacement(var2, Matcher.quoteReplacement(var4.toString()));
      }

      var1.appendTail(var2);
      String var9 = var2.toString();
      return var9.replaceAll("(?i)&([0-9A-FK-OR])", "§$1");
   }

   private static void setExecutor(String var0, RuntimeFixOld.Cmd var1) throws Exception {
      Object var2 = call(plugin, "getCommand", var0);
      if (var2 != null) {
         Class var3 = cls("org.bukkit.command.CommandExecutor");
         Object var4 = SafeProxy329.newProxyInstance(var3.getClassLoader(), new Class[]{var3}, (var2x, var3x, var4x) -> {
            if (var3x.getName().equals("onCommand")) {
               try {
                  return var1.run(var4x[0], (String[])var4x[3]);
               } catch (Throwable var6) {
                  log(var0 + ": " + root(var6));
                  return Boolean.TRUE;
               }
            } else {
               return objectMethod(var2x, var3x, var4x);
            }
         });
         call(var2, "setExecutor", var4);
         KEEP.add(var4);
      }
   }

   private static void registerEvent(String var0, String var1, boolean var2, RuntimeFixOld.EH var3) throws Exception {
      Class var4 = cls("org.bukkit.event.Listener");
      Class var5 = cls("org.bukkit.plugin.EventExecutor");
      Class var6 = cls(var0);
      Class var7 = cls("org.bukkit.event.EventPriority");
      Enum var8 = Enum.valueOf(var7.asSubclass(Enum.class), var1);
      Object var9 = SafeProxy329.newProxyInstance(var4.getClassLoader(), new Class[]{var4}, RuntimeFixOld::objectMethod);
      Object var10 = SafeProxy329.newProxyInstance(var5.getClassLoader(), new Class[]{var5}, (var2x, var3x, var4x) -> {
         if (var3x.getName().equals("execute") && var4x != null && var4x.length >= 2) {
            try {
               var3.run(var4x[1]);
            } catch (Throwable var6x) {
               log(var0 + ": " + root(var6x));
            }

            return null;
         } else {
            return objectMethod(var2x, var3x, var4x);
         }
      });
      KEEP.add(var9);
      KEEP.add(var10);
      Object var11 = call0(call0(plugin, "getServer"), "getPluginManager");
      Method var12 = null;

      for (Method var16 : var11.getClass().getMethods()) {
         if (var16.getName().equals("registerEvent") && var16.getParameterCount() == 6) {
            var12 = var16;
            break;
         }
      }

      if (var12 == null) {
         throw new NoSuchMethodException("registerEvent");
      }

      GuiSkin490.invoke(var12, var11, new Object[]{var6, var9, var8, var10, plugin, var2});
   }

   private static void unregisterListener(Object var0) throws Exception {
      Class var1 = cls("org.bukkit.event.Listener");
      Method var2 = cls("org.bukkit.event.HandlerList").getMethod("unregisterAll", var1);
      GuiSkin490.invoke(var2, null, new Object[]{var0});
   }

   private static void schedule(Runnable var0) {
      try {
         Object var1 = call0(call0(plugin, "getServer"), "getScheduler");
         call(var1, "runTask", plugin, var0);
      } catch (Throwable var2) {
         var0.run();
      }
   }

   private static void scheduleLater(Runnable var0, long var1) {
      try {
         Object var3 = call0(call0(plugin, "getServer"), "getScheduler");
         call(var3, "runTaskLater", plugin, var0, var1);
      } catch (Throwable var4) {
         var0.run();
      }
   }

   private static Object field(Object var0, String var1) throws Exception {
      for (Class var2 = var0.getClass(); var2 != null; var2 = var2.getSuperclass()) {
         try {
            Field var3 = var2.getDeclaredField(var1);
            var3.setAccessible(true);
            return var3.get(var0);
         } catch (NoSuchFieldException var4) {
         }
      }

      throw new NoSuchFieldException(var1);
   }

   private static Class<?> cls(String var0) throws ClassNotFoundException {
      return Class.forName(var0, true, plugin.getClass().getClassLoader());
   }

   private static Object call0(Object var0, String var1) throws Exception {
      return call(var0, var1);
   }

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      Method var3 = findCompatible(var0.getClass(), var1, var2);
      var3.setAccessible(true);
      return GuiSkin490.invoke(var3, var0, var2);
   }

   private static Method findCompatible(Class<?> var0, String var1, Object[] var2) throws NoSuchMethodException {
      for (Method var6 : var0.getMethods()) {
         if (compatible(var6, var1, var2)) {
            return var6;
         }
      }

      for (Class var8 = var0; var8 != null; var8 = var8.getSuperclass()) {
         for (Method var7 : var8.getDeclaredMethods()) {
            if (compatible(var7, var1, var2)) {
               return var7;
            }
         }
      }

      throw new NoSuchMethodException(var0.getName() + "." + var1 + "/" + var2.length);
   }

   private static boolean compatible(Method var0, String var1, Object[] var2) {
      if (var0.getName().equals(var1) && var0.getParameterCount() == var2.length) {
         Class[] var3 = var0.getParameterTypes();

         for (int var4 = 0; var4 < var3.length; var4++) {
            if (var2[var4] != null && !wrap(var3[var4]).isAssignableFrom(var2[var4].getClass())) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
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

   private static Object objectMethod(Object var0, Method var1, Object[] var2) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.RuntimeException: invalid constant type: Ljava/lang/Object; with value TPoD-Core RuntimeFix Proxy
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
      // 0c: lookupswitch 81 3 -1776922004 36 -1295482945 68 147696667 52
      // 30: aload 3
      // 31: ldc_w "toString"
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
      // 51: ldc_w "equals"
      // 54: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // 57: ifeq 5d
      // 5a: bipush 2
      // 5b: istore 4
      // 5d: iload 4
      // 5f: tableswitch 72 0 2 25 31 41
      // 78: ldc_w "TPoD-Core RuntimeFix Proxy"
      // 7b: goto ae
      // 7e: aload 0
      // 7f: invokestatic java/lang/System.identityHashCode (Ljava/lang/Object;)I
      // 82: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer;
      // 85: goto ae
      // 88: aload 0
      // 89: aload 2
      // 8a: ifnull 92
      // 8d: aload 2
      // 8e: arraylength
      // 8f: ifne 96
      // 92: aconst_null
      // 93: goto 99
      // 96: aload 2
      // 97: bipush 0
      // 98: aaload
      // 99: if_acmpne a0
      // 9c: bipush 1
      // 9d: goto a1
      // a0: bipush 0
      // a1: invokestatic java/lang/Boolean.valueOf (Z)Ljava/lang/Boolean;
      // a4: goto ae
      // a7: aload 1
      // a8: invokevirtual java/lang/reflect/Method.getReturnType ()Ljava/lang/Class;
      // ab: invokestatic de/maxzwo/tpodcore/RuntimeFixOld.defaultValue (Ljava/lang/Class;)Ljava/lang/Object;
      // ae: areturn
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

   private static void safe(String var0, RuntimeFixOld.Throwing var1) {
      try {
         var1.run();
      } catch (Throwable var3) {
         log(var0 + " konnte nicht geladen werden: " + root(var3));
      }
   }

   private static String root(Throwable var0) {
      Throwable var1 = var0;

      while (var1.getCause() != null && var1.getCause() != var1) {
         var1 = var1.getCause();
      }

      return var1.getClass().getSimpleName() + ": " + var1.getMessage();
   }

   private static void log(String var0) {
      try {
         Object var1 = call0(plugin, "getLogger");
         call(var1, "info", "[TPoD-Core] " + var0);
      } catch (Throwable var2) {
         LogBridge380.OUT.println("[TPoD-Core] " + var0);
      }
   }

   private interface Cmd {
      boolean run(Object var1, String[] var2) throws Exception;
   }

   private interface EH {
      void run(Object var1) throws Exception;
   }

   private record Request(UUID requester, UUID target, String requesterName, boolean here, long created) {
   }

   private interface Throwing {
      void run() throws Exception;
   }
}
