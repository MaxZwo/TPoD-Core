package de.maxzwo.tpodcore;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class RuntimeFix217 {
   private static Object plugin;
   private static final List<Object> KEEP = new ArrayList<>();
   private static final Map<UUID, UUID> REPLY = new ConcurrentHashMap<>();
   private static int animStep = 0;
   private static int animHold = 0;

   private RuntimeFix217() {
   }

   public static synchronized void start(Object var0) {
      if (var0 != null && plugin == null) {
         plugin = var0;

         try {
            patchConfig();
         } catch (Throwable var6) {
            log("config", var6);
         }

         try {
            patchHolograms();
         } catch (Throwable var5) {
            log("holograms", var5);
         }

         try {
            installMsgCommands();
         } catch (Throwable var4) {
            log("msg", var4);
         }

         try {
            installTradeToggle();
         } catch (Throwable var3) {
            log("trade-toggle", var3);
         }

         try {
            startCommunityAnimation();
         } catch (Throwable var2) {
            log("community-animation", var2);
         }

         info("[217] Auction-Demo aus, Inhaber-Slots/MSG/Handelschat/Hologramme aktualisiert.");
      }
   }

   private static void patchConfig() throws Exception {
      Object var0 = Reflect168.call(plugin, "getConfig");

      for (String var4 : new String[]{
         "internal.demo.expired_177_shown", "internal.demo.expired_178_shown", "internal.demo.expired_180_shown", "internal.demo.expired_182_shown"
      }) {
         try {
            Reflect168.call(var0, "set", var4, Boolean.TRUE);
         } catch (Throwable var7) {
         }
      }

      Reflect168.call(var0, "set", "auction.rank-slots.op", 100);

      try {
         Reflect168.call(plugin, "saveConfig");
      } catch (Throwable var6) {
      }
   }

   private static void patchHolograms() throws Exception {
      File var0 = (File)Reflect168.call(plugin, "getDataFolder");
      File var1 = new File(var0, "holograms.yml");
      if (var1.isFile()) {
         ArrayList var2 = new ArrayList<>(Files.readAllLines(var1.toPath(), StandardCharsets.UTF_8));
         patchSection(
            var2,
            "Community_Chest",
            "64.3625",
            Arrays.asList("&eCommunity Kiste", "&fIn diese Kiste können Spieler", "&fihre Items legen, die sie", "&fverschenken möchten.")
         );
         patchSection(var2, "Community_Chest_name", "64.50", Arrays.asList("&e&lCOMMUNITY KISTE", "&7&o**RECHTSKLICK**"));
         patchSection(var2, "Endertruhe", "64.3125", Arrays.asList("&5&lEndertruhe", "&7&o**RECHTSKLICK**"));
         Files.write(var1.toPath(), var2, StandardCharsets.UTF_8);
         reloadHolograms();
      }
   }

   private static void patchSection(List<String> var0, String var1, String var2, List<String> var3) {
      int var4 = -1;
      int var5 = var0.size();

      for (int var6 = 0; var6 < var0.size(); var6++) {
         String var7 = (String)var0.get(var6);
         String var8 = var7.trim();
         if (!var7.startsWith(" ") && var8.equals(var1 + ":")) {
            var4 = var6;
            break;
         }
      }

      if (var4 >= 0) {
         for (int var12 = var4 + 1; var12 < var0.size(); var12++) {
            String var14 = (String)var0.get(var12);
            String var16 = var14.trim();
            if (!var14.startsWith(" ") && var16.endsWith(":")) {
               var5 = var12;
               break;
            }
         }

         int var13 = -1;
         int var15 = var5;

         for (int var17 = var4 + 1; var17 < var5; var17++) {
            String var9 = (String)var0.get(var17);
            String var10 = var9.trim();
            if (var10.startsWith("Loc:")) {
               String[] var11 = var10.substring(4).trim().split(";", -1);
               if (var11.length >= 4) {
                  var11[2] = var2;
                  var0.set(var17, "  Loc: " + String.join(";", var11));
               }
            }

            if (var10.equals("Lines:")) {
               var13 = var17;
               var15 = var17 + 1;

               while (var15 < var5 && ((String)var0.get(var15)).startsWith("  -")) {
                  var15++;
               }
               break;
            }
         }

         if (var13 >= 0) {
            for (int var18 = var15 - 1; var18 > var13; var18--) {
               var0.remove(var18);
            }

            int var19 = var13 + 1;

            for (String var21 : var3) {
               var0.add(var19++, "  - '" + var21.replace("'", "''") + "'");
            }
         }
      }
   }

   private static void reloadHolograms() {
      try {
         Field var0 = findField(plugin.getClass(), "holograms");
         if (var0 == null) {
            return;
         }

         var0.setAccessible(true);
         Object var1 = var0.get(plugin);
         if (var1 != null) {
            Reflect168.call(var1, "reload");
         }
      } catch (Throwable var2) {
      }
   }

   private static void installMsgCommands() throws Exception {
      Object var0 = SafeProxy329.newProxyInstance(
         plugin.getClass().getClassLoader(),
         new Class[]{Class.forName("org.bukkit.command.CommandExecutor", true, plugin.getClass().getClassLoader())},
         (var0x, var1, var2) -> {
            if (var1.getDeclaringClass() == Object.class) {
               return objectMethod(var0x, var1, var2);
            }

            if (!var1.getName().equals("onCommand")) {
               return Boolean.FALSE;
            }

            Object var3 = var2[0];
            String var4x = String.valueOf(var2[2]).toLowerCase(Locale.ROOT);
            String[] var5x = (String[])var2[3];

            try {
               return !var4x.equals("r") && !var4x.equals("reply") ? handleMsg(var3, var5x) : handleReply(var3, var5x);
            } catch (Throwable var7) {
               log("msg-command", var7);
               return Boolean.TRUE;
            }
         }
      );

      for (String var4 : new String[]{"msg", "reply"}) {
         Object var5 = Reflect168.call(plugin, "getCommand", var4);
         if (var5 != null) {
            Reflect168.call(var5, "setExecutor", var0);
         }
      }

      KEEP.add(var0);
   }

   private static boolean handleMsg(Object var0, String[] var1) throws Exception {
      if (!isPlayer(var0)) {
         send(var0, "&cNur für Spieler!");
         return true;
      } else if (!hasPerm(var0, "tpodcore.msg")) {
         send(var0, "&cDazu hast du keine Berechtigung.");
         return true;
      } else if (var1.length < 2) {
         send(var0, "&cBenutze: &7'/msg (Spieler) (Nachricht)'");
         return true;
      } else {
         Object var2 = getPlayerExact(var1[0]);
         if (var2 == null) {
            send(var0, "&cDieser Spieler ist nicht online!");
            return true;
         } else if (uuid(var0).equals(uuid(var2))) {
            send(var0, "&cSuch logic, much wow!");
            return true;
         } else {
            String var3 = join(var1, 1);
            deliverMsg(var0, var2, var3);
            return true;
         }
      }
   }

   private static boolean handleReply(Object var0, String[] var1) throws Exception {
      if (!isPlayer(var0)) {
         send(var0, "&cNur für Spieler!");
         return true;
      } else if (var1.length < 1) {
         send(var0, "&cBenutze: &7/r (Nachricht)");
         return true;
      } else {
         UUID var2 = REPLY.get(uuid(var0));
         if (var2 == null) {
            send(var0, "&cDu hast niemanden, dem du antworten kannst!");
            return true;
         } else {
            Object var3 = getPlayer(var2);
            if (var3 == null) {
               send(var0, "&cDieser Spieler ist nicht mehr online!");
               return true;
            } else {
               deliverMsg(var0, var3, join(var1, 0));
               return true;
            }
         }
      }
   }

   private static void deliverMsg(Object var0, Object var1, String var2) throws Exception {
      String var3 = rankName(var0);
      String var4 = rankName(var1);
      boolean var5 = isAfk(var1);
      String var6 = var5 ? "&8<&c&lAFK-MSG&8>" : "&8<&e&lMSG&8>";
      String var7 = var6 + " &7Du &8» " + var4 + "&f: " + var2;
      String var8 = "&8<&e&lMSG&8> " + var3 + " &8» &7Dir&f: " + var2;
      sendClickable(var0, var7, "/msg " + name(var1) + " ");
      sendClickable(var1, var8, "/msg " + name(var0) + " ");
      REPLY.put(uuid(var0), uuid(var1));
      REPLY.put(uuid(var1), uuid(var0));
   }

   private static boolean isAfk(Object var0) {
      try {
         Object var1 = Reflect168.call(var0, "getWorld");
         return "afk".equalsIgnoreCase(String.valueOf(Reflect168.call(var1, "getName")));
      } catch (Throwable var2) {
         return false;
      }
   }

   private static void sendClickable(Object var0, String var1, String var2) {
      try {
         ClassLoader var3 = plugin.getClass().getClassLoader();
         Class var4 = Class.forName("net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer", true, var3);
         Object var5 = Reflect168.callStatic(var4, "legacyAmpersand");
         Object var6 = Reflect168.call(var5, "deserialize", var1);
         Class var7 = Class.forName("net.kyori.adventure.text.event.ClickEvent", true, var3);
         Object var8 = Reflect168.callStatic(var7, "suggestCommand", var2);
         var6 = Reflect168.call(var6, "clickEvent", var8);
         Reflect168.call(var0, "sendMessage", var6);
      } catch (Throwable var9) {
         send(var0, var1);
      }
   }

   private static void installTradeToggle() throws Exception {
      registerEvent("org.bukkit.event.inventory.InventoryClickEvent", "MONITOR", var0 -> {
         Object var1 = Reflect168.call(var0, "getView");
         String var2 = String.valueOf(Reflect168.call(var1, "getTitle"));
         var2 = strip(var2).trim();
         if (var2.endsWith("Chats")) {
            int var3 = ((Number)Reflect168.call(var0, "getRawSlot")).intValue();
            if (var3 == 3) {
               Reflect168.call(var0, "setCancelled", Boolean.TRUE);
               Object var4 = Reflect168.call(var0, "getWhoClicked");
               boolean var5 = tradeEnabled(var4);
               boolean var6 = !var5;
               schedule(1L, () -> {
                  try {
                     setTradeEnabled(var4, var6);
                     playToggle(var4, var6);
                     reopenChatMenu(var4);
                  } catch (Throwable var3x) {
                     log("trade-toggle-run", var3x);
                  }
               });
            }
         }
      });
   }

   private static boolean tradeEnabled(Object var0) {
      try {
         Object var1 = Reflect168.call(var0, "getScoreboardTags");
         return !(var1 instanceof Set) || !((Set)var1).contains("tpodcore_tradechat_off");
      } catch (Throwable var2) {
         return true;
      }
   }

   private static void setTradeEnabled(Object var0, boolean var1) {
      try {
         Reflect168.call(var0, var1 ? "removeScoreboardTag" : "addScoreboardTag", "tpodcore_tradechat_off");
      } catch (Throwable var3) {
      }
   }

   private static void playToggle(Object var0, boolean var1) {
      try {
         Method var2 = ChatPatch.class.getDeclaredMethod("playToggleSoundX", Object.class, boolean.class);
         var2.setAccessible(true);
         GuiSkin490.invoke(var2, null, new Object[]{var0, var1});
      } catch (Throwable var3) {
      }
   }

   private static void reopenChatMenu(Object var0) {
      try {
         Method var1 = ChatPatch.class.getDeclaredMethod("openChatMenu", Object.class);
         var1.setAccessible(true);
         GuiSkin490.invoke(var1, null, new Object[]{var0});
      } catch (Throwable var2) {
      }
   }

   private static void startCommunityAnimation() throws Exception {
      scheduleTimer(20L, 4L, () -> {
         try {
            Object var0 = getHologramManager();
            if (var0 == null) {
               return;
            }

            Field var1 = findField(var0.getClass(), "spawned");
            if (var1 == null) {
               return;
            }

            var1.setAccessible(true);
            Object var2 = var1.get(var0);
            if (!(var2 instanceof Map)) {
               return;
            }

            Object var3 = ((Map)var2).get("Community_Chest_name");
            if (!(var3 instanceof List) || ((List)var3).isEmpty()) {
               return;
            }

            Object var4 = ((List)var3).get(0);
            String var5 = "COMMUNITY KISTE";
            if (animHold > 0) {
               animHold--;
               if (animHold == 0) {
                  animStep = 0;
               }
            } else {
               animStep++;
               if (animStep >= var5.length()) {
                  animStep = var5.length();
                  animHold = 12;
               }
            }

            String var6 = var5.substring(0, Math.max(1, animStep));
            ClassLoader var7 = plugin.getClass().getClassLoader();
            Class var8 = Class.forName("net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer", true, var7);
            Object var9 = Reflect168.callStatic(var8, "legacyAmpersand");
            Object var10 = Reflect168.call(var9, "deserialize", "&e&l" + var6);
            Reflect168.call(var4, "text", var10);
         } catch (Throwable var11) {
         }
      });
   }

   private static Object getHologramManager() {
      try {
         Field var0 = findField(plugin.getClass(), "holograms");
         if (var0 == null) {
            return null;
         }

         var0.setAccessible(true);
         return var0.get(plugin);
      } catch (Throwable var1) {
         return null;
      }
   }

   private static void registerEvent(String var0, String var1, RuntimeFix217.EH var2) throws Exception {
      ClassLoader var3 = plugin.getClass().getClassLoader();
      Class var4 = Class.forName("org.bukkit.event.Listener", true, var3);
      Class var5 = Class.forName("org.bukkit.plugin.EventExecutor", true, var3);
      Class var6 = Class.forName(var0, true, var3);
      Class var7 = Class.forName("org.bukkit.event.EventPriority", true, var3);
      Object var8 = SafeProxy329.newProxyInstance(var3, new Class[]{var4}, (var0x, var1x, var2x) -> objectMethod(var0x, var1x, var2x));
      Object var9 = SafeProxy329.newProxyInstance(var3, new Class[]{var5}, (var1x, var2x, var3x) -> {
         if (var2x.getDeclaringClass() == Object.class) {
            return objectMethod(var1x, var2x, var3x);
         }

         if (var2x.getName().equals("execute")) {
            try {
               var2.run(var3x[1]);
            } catch (Throwable var5x) {
               log("event", var5x);
            }
         }

         return null;
      });
      Object var10 = GuiSkin490.invoke(Class.forName("org.bukkit.Bukkit", true, var3).getMethod("getPluginManager"), null, new Object[0]);
      Enum var11 = Enum.valueOf(var7.asSubclass(Enum.class), var1);
      Method var12 = var10.getClass()
         .getMethod("registerEvent", Class.class, var4, var7, var5, Class.forName("org.bukkit.plugin.Plugin", true, var3), boolean.class);
      GuiSkin490.invoke(var12, var10, new Object[]{var6, var8, var11, var9, plugin, false});
      KEEP.add(var8);
      KEEP.add(var9);
   }

   private static void schedule(long var0, Runnable var2) {
      SchedulerCompat.runTaskLater(plugin, var2, var0);
   }

   private static void scheduleTimer(long var0, long var2, Runnable var4) {
      SchedulerCompat.runTaskTimer(plugin, var4, var0, var2);
   }

   private static Method findScheduler(Class<?> var0, String var1, int var2) throws Exception {
      for (Method var6 : var0.getMethods()) {
         if (var6.getName().equals(var1) && var6.getParameterCount() == var2 && Runnable.class.isAssignableFrom(var6.getParameterTypes()[1])) {
            return var6;
         }
      }

      throw new NoSuchMethodException(var1);
   }

   private static Object getPlayerExact(String var0) throws Exception {
      return GuiSkin490.invoke(Class.forName("org.bukkit.Bukkit").getMethod("getPlayerExact", String.class), null, new Object[]{var0});
   }

   private static Object getPlayer(UUID var0) throws Exception {
      return GuiSkin490.invoke(Class.forName("org.bukkit.Bukkit").getMethod("getPlayer", UUID.class), null, new Object[]{var0});
   }

   private static boolean isPlayer(Object var0) {
      try {
         return Class.forName("org.bukkit.entity.Player").isInstance(var0);
      } catch (Throwable var2) {
         return false;
      }
   }

   private static boolean hasPerm(Object var0, String var1) {
      try {
         return Boolean.TRUE.equals(Reflect168.call(var0, "hasPermission", var1));
      } catch (Throwable var3) {
         return false;
      }
   }

   private static UUID uuid(Object var0) {
      return Reflect168.uuid(var0);
   }

   private static String name(Object var0) {
      return Reflect168.name(var0);
   }

   private static String rankName(Object var0) {
      return TagPrefix320.format(var0);
   }

   private static String join(String[] var0, int var1) {
      StringBuilder var2 = new StringBuilder();

      for (int var3 = var1; var3 < var0.length; var3++) {
         if (var3 > var1) {
            var2.append(' ');
         }

         var2.append(var0[var3]);
      }

      return var2.toString();
   }

   private static void send(Object var0, String var1) {
      Reflect168.send(var0, var1);
   }

   private static String strip(String var0) {
      return var0 == null ? "" : var0.replaceAll("(?i)§[0-9A-FK-ORX]", "").replaceAll("(?i)&[0-9A-FK-ORX]", "");
   }

   private static Field findField(Class<?> var0, String var1) {
      while (var0 != null) {
         try {
            return var0.getDeclaredField(var1);
         } catch (Throwable var3) {
            var0 = var0.getSuperclass();
         }
      }

      return null;
   }

   private static Object objectMethod(Object var0, Method var1, Object[] var2) {
      switch (var1.getName()) {
         case "toString":
            return "TPoD217Proxy";
         case "hashCode":
            return System.identityHashCode(var0);
         case "equals":
            return var0 == (var2 == null ? null : var2[0]);
         default:
            return null;
      }
   }

   private static void info(String var0) {
      try {
         Object var1 = Reflect168.call(plugin, "getLogger");
         Reflect168.call(var1, "info", var0);
      } catch (Throwable var2) {
      }
   }

   private static void log(String var0, Throwable var1) {
      info("[217] " + var0 + ": " + root(var1));
   }

   private static String root(Throwable var0) {
      Throwable var1 = var0;

      while (var1.getCause() != null) {
         var1 = var1.getCause();
      }

      return var1.getClass().getSimpleName() + ": " + var1.getMessage();
   }

   private interface EH {
      void run(Object var1) throws Exception;
   }
}
