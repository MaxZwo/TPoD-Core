package de.maxzwo.tpodcore;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class ChatPatch {
   private static volatile boolean registered;
   private static Object moduleRef;
   private static Object pluginRef;
   private static Object listenerProxy;
   private static final String GUI_TITLE = "                §e§lChats";
   private static final String TRADE_OFF_TAG = "tpodcore_tradechat_off";
   private static final Map<UUID, Long> lastGeneral = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> lastTrade = new ConcurrentHashMap<>();
   private static final Map<UUID, Map<String, Long>> recentMessages = new ConcurrentHashMap<>();

   private ChatPatch() {
   }

   public static synchronized void ensureRegistered(Object var0) {
      if (!registered && var0 != null) {
         try {
            moduleRef = var0;
            pluginRef = getFieldValue(var0, "plugin");
            registerCommand("chat", ChatPatch::handleChatCommand);
            registerCommand("handelchat", ChatPatch::handleTradeCommand);
            registerCommand("command", ChatPatch::handleCommandsCommand);
            registerCommand("fly", ChatPatch::handleFlyCommand);
            registerEvents();
            registered = true;
         } catch (Throwable var2) {
         }
      }
   }

   private static void registerCommand(String var0, ChatPatch.CommandHandler var1) throws Exception {
      Object var2 = call(pluginRef, "getCommand", var0);
      if (var2 != null) {
         Class var3 = Class.forName("org.bukkit.command.CommandExecutor");
         Object var4 = SafeProxy329.newProxyInstance(var3.getClassLoader(), new Class[]{var3}, (var1x, var2x, var3x) -> {
            if (var2x.getDeclaringClass() == Object.class) {
               return objectMethod(var1x, var2x, var3x);
            } else if ("onCommand".equals(var2x.getName()) && var3x != null && var3x.length >= 4) {
               Object var4x = var3x[0];
               Object[] var5 = var3x[3] instanceof Object[] ? (Object[])var3x[3] : new Object[0];
               return var1.handle(var4x, var5);
            } else {
               return false;
            }
         });
         call(var2, "setExecutor", var4);
      }
   }

   private static boolean handleChatCommand(Object var0, Object[] var1) throws Exception {
      if (!isPlayer(var0)) {
         send(var0, "§cDieser Befehl ist nur für Spieler.");
         return true;
      } else {
         openChatMenu(var0);
         return true;
      }
   }

   private static boolean handleTradeCommand(Object var0, Object[] var1) throws Exception {
      if (!isPlayer(var0)) {
         send(var0, "§cDieser Befehl ist nur für Spieler.");
         return true;
      }

      if (!tradeEnabled(var0)) {
         sendTradeDisabled(var0);
         return true;
      }

      if (var1.length == 0) {
         send(var0, "§cBenutze: §7'/handelchat <Nachricht>'");
         return true;
      }

      String var2 = joinArgs(var1, 0).trim();
      if (var2.isEmpty()) {
         return true;
      }

      if (!canSend(var0, var2, true)) {
         return true;
      }

      broadcastTrade(var0, var2);
      rememberMessage(var0, var2, true);
      return true;
   }

   private static boolean handleCommandsCommand(Object var0, Object[] var1) throws Exception {
      Object var2 = call(moduleRef, "openCommandsBook", var0);
      return !(var2 instanceof Boolean) || (Boolean)var2;
   }

   private static boolean handleFlyCommand(Object var0, Object[] var1) throws Exception {
      if (!isPlayer(var0)) {
         send(var0, "§cDieser Befehl ist nur für Spieler.");
         return true;
      } else {
         String var2 = configString("chat.permissions.fly", "tpodcore.fly");
         if (!hasPermission(var0, var2)) {
            send(var0, "§cDazu hast du keine Berechtigung.");
            return true;
         } else {
            boolean var3 = !Boolean.TRUE.equals(call(var0, "getAllowFlight"));
            call(var0, "setAllowFlight", var3);
            call(var0, "setFlying", var3);
            sendActionBar(var0, var3 ? "§eFlugmodus §8» §a§oAktiviert" : "§eFlugmodus §8» §c§oDeaktiviert");
            return true;
         }
      }
   }

   private static void registerEvents() throws Exception {
      Class var0 = Class.forName("org.bukkit.event.Listener");
      listenerProxy = SafeProxy329.newProxyInstance(var0.getClassLoader(), new Class[]{var0}, (var0x, var1, var2x) -> objectMethod(var0x, var1, var2x));
      registerEvent("org.bukkit.event.inventory.InventoryClickEvent", ChatPatch::onInventoryClick);

      try {
         Class.forName("io.papermc.paper.event.player.AsyncChatEvent");
         registerEvent("io.papermc.paper.event.player.AsyncChatEvent", ChatPatch::onModernChat);
      } catch (ClassNotFoundException var2) {
         registerEvent("org.bukkit.event.player.AsyncPlayerChatEvent", ChatPatch::onLegacyChat);
      }
   }

   private static void registerEvent(String var0, ChatPatch.EventHandler var1) throws Exception {
      Class var2 = Class.forName(var0);
      Class var3 = Class.forName("org.bukkit.event.EventPriority");
      Enum var4 = Enum.valueOf(var3.asSubclass(Enum.class), "HIGHEST");
      Class var5 = Class.forName("org.bukkit.plugin.EventExecutor");
      Object var6 = SafeProxy329.newProxyInstance(var5.getClassLoader(), new Class[]{var5}, (var1x, var2x, var3x) -> {
         if (var2x.getDeclaringClass() == Object.class) {
            return objectMethod(var1x, var2x, var3x);
         }

         if (var3x != null && var3x.length >= 2) {
            var1.handle(var3x[1]);
         }

         return null;
      });
      Object var7 = call(pluginRef, "getServer");
      Object var8 = call(var7, "getPluginManager");
      Method var9 = null;

      for (Method var13 : var8.getClass().getMethods()) {
         if (var13.getName().equals("registerEvent") && var13.getParameterCount() == 6) {
            var9 = var13;
            break;
         }
      }

      if (var9 == null) {
         throw new NoSuchMethodException("registerEvent");
      }

      GuiSkin490.invoke(var9, var8, new Object[]{var2, listenerProxy, var4, var6, pluginRef, false});
   }

   private static void onInventoryClick(Object var0) throws Exception {
      Object var1 = call(var0, "getView");
      String var2 = String.valueOf(call(var1, "getTitle"));
      if ("                §e§lChats".equals(var2)) {
         call(var0, "setCancelled", true);
         int var3 = ((Number)call(var0, "getRawSlot")).intValue();
         if (var3 == 3) {
            Object var4 = call(var0, "getClick");
            String var5 = var4 == null ? "" : String.valueOf(var4);
            if (var5.contains("LEFT") || var5.contains("RIGHT")) {
               Object var6 = call(var0, "getWhoClicked");
               boolean var7 = !tradeEnabled(var6);
               setTradeEnabled(var6, var7);
               playToggleSounds(var6, var7);
               openChatMenu(var6);
            }
         }
      }
   }

   private static void onModernChat(Object var0) throws Exception {
      Object var1 = call(var0, "getPlayer");
      String var2 = plainText(call(var0, "message"));
      call(var0, "setCancelled", true);
      scheduleSync(() -> {
         try {
            handleChatMessage(var1, var2 == null ? "" : var2);
         } catch (Throwable var3) {
         }
      });
   }

   private static void onLegacyChat(Object var0) throws Exception {
      Object var1 = call(var0, "getPlayer");
      String var2 = String.valueOf(call(var0, "getMessage"));
      call(var0, "setCancelled", true);
      scheduleSync(() -> {
         try {
            handleChatMessage(var1, var2);
         } catch (Throwable var3) {
         }
      });
   }

   private static void handleChatMessage(Object var0, String var1) throws Exception {
      if (var1 == null) {
         var1 = "";
      }

      if (var1.startsWith("$")) {
         if (!tradeEnabled(var0)) {
            sendTradeDisabled(var0);
         } else {
            String var3 = var1.substring(1).stripLeading();
            if (var3.isEmpty()) {
               send(var0, "§cBenutze: §7'$<Nachricht>'");
            } else if (canSend(var0, var3, true)) {
               broadcastTrade(var0, var3);
               rememberMessage(var0, var3, true);
            }
         }
      } else if (canSend(var0, var1, false)) {
         String var2 = rankColoredName(var0);
         broadcastAll(var2 + " §8» §f" + var1);
         rememberMessage(var0, var1, false);
      }
   }

   private static boolean canSend(Object var0, String var1, boolean var2) {
      if (!ChatPolish504.content(var0, var1)) {
         return false;
      }

      try {
         UUID var3 = (UUID)call(var0, "getUniqueId");
         long var4 = System.currentTimeMillis();
         long var6 = configLong("chat.duplicate-window-minutes", 15L) * 60000L;
         String var8 = (var2 ? "T:" : "G:") + normalize(var1);
         Map var9 = recentMessages.computeIfAbsent(var3, var0x -> new ConcurrentHashMap<>());
         var9.entrySet().removeIf(var4x -> var4 - (Long)var4x.getValue() >= var6);
         Long var10 = (Long)var9.get(var8);
         String var11 = configString("chat.permissions.bypass-duplicate", "tpodcore.chat.bypass.duplicate");
         if (!hasPermission(var0, var11) && var10 != null && var4 - var10 < var6) {
            send(var0, "§cWiederhole dich bitte nicht!");
            return false;
         } else {
            long var12 = configLong(var2 ? "chat.trade-cooldown-seconds" : "chat.general-cooldown-seconds", var2 ? 5L : 2L) * 1000L;
            String var14 = configString(
               var2 ? "chat.permissions.bypass-trade-cooldown" : "chat.permissions.bypass-general-cooldown",
               var2 ? "tpodcore.chat.bypass.tradecooldown" : "tpodcore.chat.bypass.generalcooldown"
            );
            Map var15 = var2 ? lastTrade : lastGeneral;
            Long var16 = (Long)var15.get(var3);
            if (!hasPermission(var0, var14) && var16 != null && var4 - var16 < var12) {
               send(var0, "§cDu musst kurz warten, bevor du erneut eine Nachricht senden darfst!");
               return false;
            } else {
               var15.put(var3, var4);
               return true;
            }
         }
      } catch (Throwable var17) {
         return true;
      }
   }

   private static void rememberMessage(Object var0, String var1, boolean var2) {
      try {
         UUID var3 = (UUID)call(var0, "getUniqueId");
         recentMessages.computeIfAbsent(var3, var0x -> new ConcurrentHashMap<>()).put((var2 ? "T:" : "G:") + normalize(var1), System.currentTimeMillis());
      } catch (Throwable var4) {
      }
   }

   private static String normalize(String var0) {
      return var0 == null ? "" : var0.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
   }

   private static void broadcastTrade(Object var0, String var1) throws Exception {
      Settings503.tradeChat(var0, var1);
   }

   private static void broadcastAll(String var0) throws Exception {
      Object var1 = call(pluginRef, "getServer");
      Object var2 = call(var1, "getOnlinePlayers");
      if (var2 instanceof Iterable) {
         for (Object var4 : (Iterable)var2) {
            send(var4, var0);
         }
      }

      try {
         send(call(var1, "getConsoleSender"), stripColor(var0));
      } catch (Throwable var5) {
      }
   }

   private static void openChatMenu(Object var0) throws Exception {
      Class var1 = Class.forName("org.bukkit.event.inventory.InventoryType");
      Enum var2 = Enum.valueOf(var1.asSubclass(Enum.class), "HOPPER");
      Object var3 = callStatic(Class.forName("org.bukkit.Bukkit"), "createInventory", null, var2, "                §e§lChats");
      List var4 = Arrays.asList(
         "§8• §fDer normale Chat über beliebige",
         "  §fThemen im Bezug auf §2CityBuild§f.",
         "",
         "§8• §fDieser Chat kann von allen §2CityBuild",
         "  §fSpielern gelesen werden."
      );
      Object var5 = makeItem("NETHER_STAR", "§eAllgemeiner Chat", var4, false);
      boolean var6 = tradeEnabled(var0);
      ArrayList var7 = new ArrayList();
      var7.add("§8• §fHier kann man Shops bewerben,");
      var7.add("  §fseine Items verkaufen oder");
      var7.add("  §fPreisanfragen machen.");
      var7.add("");
      var7.add("§8• §fDieser Chat kann von allen §2CityBuild");
      var7.add("  §fSpielern gelesen werden.");
      var7.add("");
      var7.add("§eAktiviert: " + (var6 ? "§a✔" : "§c✖"));
      var7.add("§8• §7§oKlicke, um diesen Chat");
      var7.add(var6 ? "  §7§ozu §c§odeaktivieren§7§o." : "  §7§ozu §a§oaktivieren§7§o.");
      var7.add("");
      var7.add("§8• §7Befehl: §6/handelchat <Nachricht>");
      var7.add("§8• §7Chat-Shortcut: §6$<Nachricht>");
      Object var8 = makeItem("GOLD_INGOT", "§6Handels Chat", var7, var6);
      call(var3, "setItem", 1, var5);
      call(var3, "setItem", 3, var8);
      call(var0, "openInventory", var3);
   }

   private static Object makeItem(String var0, String var1, List<String> var2, boolean var3) throws Exception {
      Class var4 = Class.forName("org.bukkit.Material");
      Enum var5 = Enum.valueOf(var4.asSubclass(Enum.class), var0);
      Class var6 = Class.forName("org.bukkit.inventory.ItemStack");
      Object var7 = var6.getConstructor(var4).newInstance(var5);
      Object var8 = call(var7, "getItemMeta");
      call(var8, "setDisplayName", var1);
      call(var8, "setLore", var2);
      if (var3) {
         try {
            call(var8, "setEnchantmentGlintOverride", Boolean.TRUE);
         } catch (Throwable var10) {
         }
      }

      call(var7, "setItemMeta", var8);
      return GuiSkin490.icon(var7, "de/maxzwo/tpodcore/ChatPatch", -1);
   }

   private static boolean tradeEnabled(Object var0) {
      return Settings503.trade(var0);
   }

   private static void setTradeEnabled(Object var0, boolean var1) {
      Settings503.trade(var0, var1);
   }

   private static void sendTradeDisabled(Object var0) {
      send(var0, "§cDu hast den §6Handels Chat §cdeaktiviert!");
      send(var0, "§cÜber den §e§o**/chat** §cBefehl kannst du diesen aktivieren.");
   }

   private static void playToggleSounds(Object var0, boolean var1) {
      try {
         Object var2 = call(var0, "getLocation");
         call(var0, "playSound", var2, "ui.button.click", 1.0F, 1.0F);
      } catch (Throwable var3) {
      }
   }

   private static String rankColoredName(Object var0) {
      try {
         Object var1 = call(pluginRef, "rankColoredName", var0);
         if (var1 != null) {
            return String.valueOf(var1);
         }
      } catch (Throwable var3) {
      }

      try {
         return String.valueOf(call(var0, "getName"));
      } catch (Throwable var2) {
         return "Spieler";
      }
   }

   private static String plainText(Object var0) {
      if (var0 == null) {
         return "";
      }

      try {
         Class var1 = Class.forName("net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer");
         Object var2 = callStatic(var1, "plainText");
         return String.valueOf(call(var2, "serialize", var0));
      } catch (Throwable var3) {
         return String.valueOf(var0);
      }
   }

   private static void scheduleSync(Runnable var0) {
      try {
         Object var1 = call(pluginRef, "getServer");
         Object var2 = call(var1, "getScheduler");
         call(var2, "runTask", pluginRef, var0);
      } catch (Throwable var3) {
         var0.run();
      }
   }

   private static void sendActionBar(Object var0, String var1) {
      try {
         Class var10 = Class.forName("net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer");
         Object var11 = callStatic(var10, "legacySection");
         Object var12 = call(var11, "deserialize", var1);
         call(var0, "sendActionBar", var12);
      } catch (Throwable var9) {
         try {
            call(var0, "sendActionBar", var1);
         } catch (Throwable var8) {
            try {
               Object var2 = call(var0, "spigot");
               Class var3 = Class.forName("net.md_5.bungee.api.ChatMessageType");
               Enum var4 = Enum.valueOf(var3.asSubclass(Enum.class), "ACTION_BAR");
               Class var5 = Class.forName("net.md_5.bungee.api.chat.TextComponent");
               Object var6 = callStatic(var5, "fromLegacyText", var1);
               call(var2, "sendMessage", var4, var6);
            } catch (Throwable var7) {
            }
         }
      }
   }

   private static boolean hasPermission(Object var0, String var1) {
      if (var1 != null && !var1.isBlank()) {
         try {
            return Boolean.TRUE.equals(call(var0, "hasPermission", var1));
         } catch (Throwable var3) {
            return false;
         }
      } else {
         return false;
      }
   }

   private static String configString(String var0, String var1) {
      try {
         Object var2 = call(pluginRef, "getConfig");
         Object var3 = call(var2, "getString", var0, var1);
         return var3 == null ? var1 : String.valueOf(var3);
      } catch (Throwable var4) {
         return var1;
      }
   }

   private static long configLong(String var0, long var1) {
      try {
         Object var3 = call(pluginRef, "getConfig");
         Object var4 = call(var3, "getLong", var0, var1);
         return var4 instanceof Number ? ((Number)var4).longValue() : var1;
      } catch (Throwable var5) {
         return var1;
      }
   }

   private static boolean isPlayer(Object var0) {
      if (var0 == null) {
         return false;
      }

      try {
         return Class.forName("org.bukkit.entity.Player").isInstance(var0);
      } catch (Throwable var2) {
         return false;
      }
   }

   private static String joinArgs(Object[] var0, int var1) {
      StringBuilder var2 = new StringBuilder();

      for (int var3 = var1; var3 < var0.length; var3++) {
         if (var3 > var1) {
            var2.append(' ');
         }

         var2.append(String.valueOf(var0[var3]));
      }

      return var2.toString();
   }

   private static void send(Object var0, String var1) {
      if (var0 != null) {
         try {
            call(var0, "sendMessage", var1);
         } catch (Throwable var3) {
         }
      }
   }

   private static String stripColor(String var0) {
      return var0 == null ? "" : var0.replaceAll("§[0-9A-FK-ORa-fk-or]", "");
   }

   private static Object getFieldValue(Object var0, String var1) throws Exception {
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

   private static Object callStatic(Class<?> var0, String var1, Object... var2) throws Exception {
      Method var3 = findMethod(var0, var1, var2, true);
      if (var3 == null) {
         throw new NoSuchMethodException(var0.getName() + "." + var1);
      }

      var3.setAccessible(true);
      return GuiSkin490.invoke(var3, null, var2);
   }

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      Method var3 = findMethod(var0.getClass(), var1, var2, false);
      if (var3 == null) {
         throw new NoSuchMethodException(var0.getClass().getName() + "." + var1);
      }

      var3.setAccessible(true);
      return GuiSkin490.invoke(var3, var0, var2);
   }

   private static Method findMethod(Class<?> var0, String var1, Object[] var2, boolean var3) {
      for (Class var4 = var0; var4 != null; var4 = var4.getSuperclass()) {
         for (Method var8 : var4.getDeclaredMethods()) {
            if (var8.getName().equals(var1) && Modifier.isStatic(var8.getModifiers()) == var3 && compatible(var8.getParameterTypes(), var2)) {
               return var8;
            }
         }
      }

      for (Method var12 : var0.getMethods()) {
         if (var12.getName().equals(var1) && Modifier.isStatic(var12.getModifiers()) == var3 && compatible(var12.getParameterTypes(), var2)) {
            return var12;
         }
      }

      return null;
   }

   private static boolean compatible(Class<?>[] var0, Object[] var1) {
      if (var0.length != var1.length) {
         return false;
      }

      for (int var2 = 0; var2 < var0.length; var2++) {
         if (var1[var2] == null) {
            if (var0[var2].isPrimitive()) {
               return false;
            }
         } else if (!wrap(var0[var2]).isAssignableFrom(var1[var2].getClass())) {
            return false;
         }
      }

      return true;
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

   private static Object objectMethod(Object var0, Method var1, Object[] var2) {
      String var3 = var1.getName();
      if ("toString".equals(var3)) {
         return "TPoD-Core ChatPatch Proxy";
      } else if ("hashCode".equals(var3)) {
         return System.identityHashCode(var0);
      } else {
         return "equals".equals(var3) ? var0 == (var2 == null ? null : var2[0]) : null;
      }
   }

   private interface CommandHandler {
      boolean handle(Object var1, Object[] var2) throws Exception;
   }

   private interface EventHandler {
      void handle(Object var1) throws Exception;
   }
}
