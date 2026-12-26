package de.maxzwo.tpodcore;

import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

public final class RuntimeFix238 {
   private static Object pluginRefHolder;

   private RuntimeFix238() {
   }

   public static void start(Object var0) {
      AutoPatch265.start(var0);

      try {
         ChatColors249.start(var0);
         logInfo(var0, "[255] /chatcolores direkt aktiv - Config-HeadValues werden unveraendert verwendet.");
      } catch (Throwable var4) {
         log(var0, "[255] ChatColors start: " + root(var4));
      }

      try {
         Class var1 = Class.forName("de.maxzwo.tpodcore.RuntimeFix232");
         GuiSkin490.invoke(var1.getMethod("start", Object.class), null, new Object[]{var0});
      } catch (Throwable var3) {
         log(var0, "[241] Vorheriger RuntimeFix konnte nicht gestartet werden: " + root(var3));
      }

      try {
         ensureConfig(var0);
         installCommands(var0);
         schedulePvpAutoMessage(var0);
         logInfo(var0, "[257] PvP-AutoMessages aktiv; alter Plotwelt-Head-Scheduler deaktiviert.");
      } catch (Throwable var2) {
         log(var0, "[241] AutoMessage-System konnte nicht gestartet werden: " + root(var2));
      }
   }

   private static void ensureConfig(Object var0) {
      try {
         Object var1 = GuiSkin490.invoke(var0.getClass().getMethod("getConfig"), var0, new Object[0]);
         Method var2 = var1.getClass().getMethod("set", String.class, Object.class);
         List var3 = Arrays.asList(
            "&a\ud83c\udf37 &8| &fDu brauchst neue &aRessourcen &ffür deine Projekte? Ab in die Farmwelt &8» &a/farmwelt",
            "&b✦ &8| &fHol dir tägliche &bkostenlose Belohnungen &8» &b/vote",
            "&a↔ &8| &fHandle &asicher mit anderen Spielern &8» &a/trade (Spieler)",
            "&e⛂ &8| &fEröffne deinen eigenen &eItem-Shop &8» &e/wiki usershop",
            "&d⚒ &8| &fLevelt gemeinsam schneller in deinen &dJobs &8»   &d/booster",
            "&c❤ &8| &fKennst du schon unsere &cHaustiere&f? &8» &c/haustiere",
            "&c❌ &8| &fDir geht ein Spieler auf die Nerven? &8»  &c/ignore (Spieler)"
         );
         GuiSkin490.invoke(var2, var1, new Object[]{"befehle-regeln.automessages.messages", var3});
         GuiSkin490.invoke(var2, var1, new Object[]{"befehle-regeln.automessages.pvp.line-separator", "&8&m──────────────&r &e&l⚔ &8&m──────────────"});
         GuiSkin490.invoke(
            var2, var1, new Object[]{"befehle-regeln.automessages.pvp.line-1", "&eEine &cPvP &eRunde mit &6%players% Spielern &esucht Mitspieler!"}
         );
         GuiSkin490.invoke(var2, var1, new Object[]{"befehle-regeln.automessages.pvp.line-2-before", "         &8► &aDu willst mitspielen? &8["});
         GuiSkin490.invoke(var2, var1, new Object[]{"befehle-regeln.automessages.pvp.button", "&a&l*MITSPIELEN*"});
         GuiSkin490.invoke(var2, var1, new Object[]{"befehle-regeln.automessages.pvp.line-2-after", "&8]"});
         GuiSkin490.invoke(var2, var1, new Object[]{"befehle-regeln.automessages.pvp.hover", "&b&oKlicke, um dem Server zu beitreten!"});
         GuiSkin490.invoke(var2, var1, new Object[]{"befehle-regeln.automessages.pvp.command", "/tpodcorepvpjoin"});
         GuiSkin490.invoke(var2, var1, new Object[]{"config-version", 49});
         GuiSkin490.invoke(var0.getClass().getMethod("saveConfig"), var0, new Object[0]);
      } catch (Throwable var4) {
      }
   }

   private static void installCommands(Object var0) throws Exception {
      installExecutor(var0, "adminautomessage", (var1, var2) -> {
         if (!hasPermission(var1, "tpodcore.adminautomessage")) {
            send(var1, color("&cDazu hast du keine Berechtigung."));
            return true;
         } else if (var2.length == 0) {
            broadcastNextNormal(var0);
            send(var1, color("&aAutoMessage wurde gesendet."));
            return true;
         } else if (var2.length == 1 && var2[0].equalsIgnoreCase("pvp")) {
            broadcastPvp(var0, true);
            send(var1, color("&aPvP-AutoMessage wurde gesendet."));
            return true;
         } else {
            send(var1, color("&cVerwendung: /adminautomessage [PvP]"));
            return true;
         }
      }, true);
      installExecutor(var0, "tpodcorepvpjoin", (var1, var2) -> {
         if (!isPlayer(var1)) {
            return true;
         }

         teleportToPvpPortalTarget(var0, var1);
         return true;
      }, false);
   }

   private static void broadcastNextNormal(Object var0) throws Exception {
      Object var1 = GuiSkin490.invoke(var0.getClass().getMethod("getConfig"), var0, new Object[0]);
      List var2 = (List)GuiSkin490.invoke(var1.getClass().getMethod("getStringList", String.class), var1, new Object[]{"befehle-regeln.automessages.messages"});
      if (var2 != null && !var2.isEmpty()) {
         String var3 = (String)var2.get(ThreadLocalRandom.current().nextInt(var2.size()));
         Class var4 = Class.forName("org.bukkit.Bukkit");

         for (Object var7 : (Collection)GuiSkin490.invoke(var4.getMethod("getOnlinePlayers"), null, new Object[0])) {
            Features542.runtimeAuto(var7, color(var3));
         }
      }
   }

   private static void installExecutor(Object var0, String var1, RuntimeFix238.CmdHandler var2, boolean var3) throws Exception {
      Object var4 = GuiSkin490.invoke(var0.getClass().getMethod("getCommand", String.class), var0, new Object[]{var1});
      if (var4 == null) {
         throw new IllegalStateException("Command fehlt in plugin.yml: " + var1);
      }

      Class var5 = Class.forName("org.bukkit.command.CommandExecutor");
      Object var6 = SafeProxy329.newProxyInstance(RuntimeFix238.class.getClassLoader(), new Class[]{var5}, (var2x, var3x, var4x) -> {
         if (var3x.getName().equals("equals")) {
            return var2x == var4x[0];
         } else if (var3x.getName().equals("hashCode")) {
            return System.identityHashCode(var2x);
         } else if (var3x.getName().equals("toString")) {
            return "TPoDCommandExecutor(" + var1 + ")";
         } else {
            return var3x.getName().equals("onCommand") ? var2.handle(var4x[0], (String[])var4x[3]) : false;
         }
      });
      GuiSkin490.invoke(var4.getClass().getMethod("setExecutor", var5), var4, new Object[]{var6});
      if (var3) {
         Class var7 = Class.forName("org.bukkit.command.TabCompleter");
         Object var8 = SafeProxy329.newProxyInstance(RuntimeFix238.class.getClassLoader(), new Class[]{var7}, (var1x, var2x, var3x) -> {
            if (var2x.getName().equals("equals")) {
               return var1x == var3x[0];
            } else if (var2x.getName().equals("hashCode")) {
               return System.identityHashCode(var1x);
            } else if (var2x.getName().equals("toString")) {
               return "TPoDTabCompleter(" + var1 + ")";
            } else if (var2x.getName().equals("onTabComplete")) {
               String[] var4x = (String[])var3x[3];
               return var4x.length == 1 && "pvp".startsWith(var4x[0].toLowerCase(Locale.ROOT)) ? Collections.singletonList("PvP") : Collections.emptyList();
            } else {
               return Collections.emptyList();
            }
         });
         GuiSkin490.invoke(var4.getClass().getMethod("setTabCompleter", var7), var4, new Object[]{var8});
      }
   }

   private static void schedulePvpAutoMessage(Object var0) throws Exception {
      Class var1 = Class.forName("org.bukkit.Bukkit");
      Object var2 = GuiSkin490.invoke(var1.getMethod("getScheduler"), null, new Object[0]);
      Class var3 = Class.forName("org.bukkit.plugin.Plugin");
      Class var4 = Class.forName("org.bukkit.scheduler.BukkitScheduler");
      Runnable var5 = () -> {
         try {
            broadcastPvp(var0, false);
         } catch (Throwable var2x) {
            log(var0, "[241] PvP-AutoMessage Fehler: " + root(var2x));
         }
      };
      long var6 = cfgLong(var0, "befehle-regeln.automessages.pvp.interval-minutes", 60L);
      long var8 = Math.max(1L, var6) * 60L * 20L;
      Method var10 = var4.getMethod("runTaskTimer", var3, Runnable.class, long.class, long.class);
      GuiSkin490.invoke(var10, var2, new Object[]{var0, var5, var8, var8});
   }

   private static void broadcastPvp(Object var0, boolean var1) throws Exception {
      if (var1 || cfgBool(var0, "befehle-regeln.automessages.pvp.enabled", true)) {
         String var2 = cfgString(var0, "befehle-regeln.automessages.pvp.world", "PVP");
         Class var3 = Class.forName("org.bukkit.Bukkit");
         Object var4 = GuiSkin490.invoke(var3.getMethod("getWorld", String.class), null, new Object[]{var2});
         int var5 = 0;
         if (var4 != null) {
            List var6 = (List)GuiSkin490.invoke(var4.getClass().getMethod("getPlayers"), var4, new Object[0]);
            var5 = var6.size();
         }

         if (var1 || var5 >= 1) {
            String var16 = cfgString(var0, "befehle-regeln.automessages.pvp.line-separator", "&8&m──────────────&r &e&l⚔ &8&m──────────────");
            String var7 = cfgString(var0, "befehle-regeln.automessages.pvp.line-1", "&eEine &cPvP &eRunde mit &6%players% Spielern &esucht Mitspieler!")
               .replace("%players%", Integer.toString(var5));
            String var8 = cfgString(var0, "befehle-regeln.automessages.pvp.line-2-before", "         &8► &aDu willst mitspielen? &8[");
            String var9 = cfgString(var0, "befehle-regeln.automessages.pvp.button", "&a&l*MITSPIELEN*");
            String var10 = cfgString(var0, "befehle-regeln.automessages.pvp.line-2-after", "&8]");
            String var11 = cfgString(var0, "befehle-regeln.automessages.pvp.hover", "&b&oKlicke, um dem Server zu beitreten!");
            String var12 = "/tpodcorepvpjoin";

            for (Object var15 : (Collection)GuiSkin490.invoke(var3.getMethod("getOnlinePlayers"), null, new Object[0])) {
               Features542.runtimeAuto(var15, color(var16));
               Features542.runtimeAuto(var15, "");
               Features542.runtimeAuto(var15, color(var7));
               Features542.runtimeAuto(var15, "");
               if (!sendClickableTellrawLine(var15, var8, var9, var10, var11, var12)) {
                  Features542.runtimeAuto(var15, color(var8 + var9 + var10));
               }
            }
         }
      }
   }

   private static void teleportToPvpPortalTarget(Object var0, Object var1) throws Exception {
      File var2 = (File)GuiSkin490.invoke(var0.getClass().getMethod("getDataFolder"), var0, new Object[0]);
      File var3 = new File(var2, "portals.yml");
      Class var4 = Class.forName("org.bukkit.configuration.file.YamlConfiguration");
      Object var5 = GuiSkin490.invoke(var4.getMethod("loadConfiguration", File.class), null, new Object[]{var3});
      String var6 = (String)GuiSkin490.invoke(var5.getClass().getMethod("getString", String.class), var5, new Object[]{"Lobby.lobby_to_pvp.teleport"});
      if (var6 != null && !var6.isBlank()) {
         String[] var7 = var6.split(";");
         if (var7.length < 6) {
            throw new IllegalArgumentException("Ungueltiges PvP-Portalziel: " + var6);
         }

         Class var8 = Class.forName("org.bukkit.Bukkit");
         Class var9 = Class.forName("org.bukkit.World");
         Object var10 = GuiSkin490.invoke(var8.getMethod("getWorld", String.class), null, new Object[]{var7[0]});
         if (var10 == null) {
            send(var1, color("&cDie PvP-Welt ist aktuell nicht erreichbar."));
         } else {
            Class var11 = Class.forName("org.bukkit.Location");
            Constructor var12 = var11.getConstructor(var9, double.class, double.class, double.class, float.class, float.class);
            Object var13 = var12.newInstance(
               var10,
               Double.parseDouble(var7[1]),
               Double.parseDouble(var7[2]),
               Double.parseDouble(var7[3]),
               Float.parseFloat(var7[4]),
               Float.parseFloat(var7[5])
            );
            GuiSkin490.invoke(var1.getClass().getMethod("teleport", var11), var1, new Object[]{var13});
         }
      } else {
         send(var1, color("&cDas PvP-Portalziel konnte nicht gefunden werden."));
      }
   }

   private static boolean sendClickableTellrawLine(Object var0, String var1, String var2, String var3, String var4, String var5) {
      if (!Features542.allow(var0)) {
         return true;
      }

      try {
         String var6 = String.valueOf(GuiSkin490.invoke(var0.getClass().getMethod("getName"), var0, new Object[0]));
         String var7 = stripColor(color(var4));
         String var8 = "{\"text\":\"\",\"extra\":[{\"text\":\"     \"},{\"text\":\"► \",\"color\":\"dark_gray\"},{\"text\":\"Du willst mitspielen? \",\"color\":\"green\"},{\"text\":\"[\",\"color\":\"dark_gray\"},{\"text\":\"*MITSPIELEN*\",\"color\":\"green\",\"bold\":true,\"clickEvent\":{\"action\":\"run_command\",\"value\":\""
            + jsonEscape(var5)
            + "\"},\"hoverEvent\":{\"action\":\"show_text\",\"contents\":{\"text\":\""
            + jsonEscape(var7)
            + "\",\"color\":\"aqua\",\"italic\":true}}},{\"text\":\"]\",\"color\":\"dark_gray\"}]}";
         Class var9 = Class.forName("org.bukkit.Bukkit");
         Object var10 = GuiSkin490.invoke(var9.getMethod("getConsoleSender"), null, new Object[0]);
         Class var11 = Class.forName("org.bukkit.command.CommandSender");
         Object var12 = GuiSkin490.invoke(
            var9.getMethod("dispatchCommand", var11, String.class), null, new Object[]{var10, "minecraft:tellraw " + var6 + " " + var8}
         );
         return !(var12 instanceof Boolean) || (Boolean)var12;
      } catch (Throwable var13) {
         log(pluginRef(), "[247] PvP-Tellraw Fehler: " + root(var13));
         return false;
      }
   }

   private static boolean sendClickableAdventure(Object var0, String var1, String var2, String var3, String var4, String var5) {
      try {
         Class var6 = Class.forName("net.kyori.adventure.text.Component");
         Class var7 = Class.forName("net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer");
         Object var8 = GuiSkin490.invoke(var7.getMethod("legacyAmpersand"), null, new Object[0]);
         Method var9 = var8.getClass().getMethod("deserialize", String.class);
         Object var10 = GuiSkin490.invoke(var9, var8, new Object[]{var1});
         Object var11 = GuiSkin490.invoke(var9, var8, new Object[]{var2});
         Object var12 = GuiSkin490.invoke(var9, var8, new Object[]{var3});
         Object var13 = GuiSkin490.invoke(var9, var8, new Object[]{var4});
         Class var14 = Class.forName("net.kyori.adventure.text.event.ClickEvent");
         Object var15 = GuiSkin490.invoke(var14.getMethod("runCommand", String.class), null, new Object[]{var5});
         Class var16 = Class.forName("net.kyori.adventure.text.event.HoverEvent");
         Object var17 = GuiSkin490.invoke(var16.getMethod("showText", var6), null, new Object[]{var13});
         var11 = GuiSkin490.invoke(var11.getClass().getMethod("clickEvent", var14), var11, new Object[]{var15});
         var11 = GuiSkin490.invoke(var11.getClass().getMethod("hoverEvent", var16), var11, new Object[]{var17});
         var10 = GuiSkin490.invoke(var10.getClass().getMethod("append", var6), var10, new Object[]{var11});
         var10 = GuiSkin490.invoke(var10.getClass().getMethod("append", var6), var10, new Object[]{var12});
         GuiSkin490.invoke(var0.getClass().getMethod("sendMessage", var6), var0, new Object[]{var10});
         return true;
      } catch (Throwable var18) {
         return false;
      }
   }

   private static boolean sendClickableTellraw(Object var0, String var1, String var2) {
      try {
         String var3 = String.valueOf(GuiSkin490.invoke(var0.getClass().getMethod("getName"), var0, new Object[0]));
         String var4 = stripColor(color(var1));
         String var5 = "{\"text\":\"\",\"extra\":[{\"text\":\"     \"},{\"text\":\"► \",\"color\":\"dark_gray\"},{\"text\":\"Du willst mitspielen? \",\"color\":\"green\"},{\"text\":\"[\",\"color\":\"dark_gray\"},{\"text\":\"MITSPIELEN\",\"color\":\"green\",\"bold\":true,\"clickEvent\":{\"action\":\"run_command\",\"value\":\""
            + jsonEscape(var2)
            + "\"},\"hoverEvent\":{\"action\":\"show_text\",\"contents\":{\"text\":\""
            + jsonEscape(var4)
            + "\",\"color\":\"aqua\",\"italic\":true}}},{\"text\":\"]\",\"color\":\"dark_gray\"}]}";
         Class var6 = Class.forName("org.bukkit.Bukkit");
         Object var7 = GuiSkin490.invoke(var6.getMethod("getConsoleSender"), null, new Object[0]);
         Class var8 = Class.forName("org.bukkit.command.CommandSender");
         Object var9 = GuiSkin490.invoke(var6.getMethod("dispatchCommand", var8, String.class), null, new Object[]{var7, "tellraw " + var3 + " " + var5});
         return !(var9 instanceof Boolean) || (Boolean)var9;
      } catch (Throwable var10) {
         log(pluginRef(), "[244] PvP-Klicktext Fehler: " + root(var10));
         return false;
      }
   }

   private static Object pluginRef() {
      return pluginRefHolder;
   }

   private static void registerPlotweltHeadPatch(Object var0) throws Exception {
      pluginRefHolder = var0;
      Class var1 = Class.forName("org.bukkit.event.Listener");
      Object var2 = SafeProxy329.newProxyInstance(RuntimeFix238.class.getClassLoader(), new Class[]{var1}, (var0x, var1x, var2x) -> {
         if (var1x.getName().equals("equals")) {
            return var0x == var2x[0];
         } else if (var1x.getName().equals("hashCode")) {
            return System.identityHashCode(var0x);
         } else {
            return var1x.getName().equals("toString") ? "TPoD-PlotweltGrossHeadPatch" : null;
         }
      });
      Class var3 = Class.forName("org.bukkit.plugin.EventExecutor");
      Object var4 = SafeProxy329.newProxyInstance(RuntimeFix238.class.getClassLoader(), new Class[]{var3}, (var1x, var2x, var3x) -> {
         if (var2x.getName().equals("equals")) {
            return var1x == var3x[0];
         }

         if (var2x.getName().equals("hashCode")) {
            return System.identityHashCode(var1x);
         }

         if (var2x.getName().equals("toString")) {
            return "TPoD-PlotweltGrossHeadExecutor";
         }

         if (var2x.getName().equals("execute") && var3x != null && var3x.length >= 2) {
            schedulePlotweltBigHeadPatch(var0, var3x[1]);
         }

         return null;
      });
      Class var5 = Class.forName("org.bukkit.event.inventory.InventoryOpenEvent");
      Class var6 = Class.forName("org.bukkit.event.EventPriority");
      Enum var7 = Enum.valueOf(var6.asSubclass(Enum.class), "MONITOR");
      Class var8 = Class.forName("org.bukkit.plugin.Plugin");
      Object var9 = GuiSkin490.invoke(Class.forName("org.bukkit.Bukkit").getMethod("getPluginManager"), null, new Object[0]);
      GuiSkin490.invoke(
         var9.getClass().getMethod("registerEvent", Class.class, var1, var6, var3, var8, boolean.class),
         var9,
         new Object[]{var5, var2, var7, var4, var0, false}
      );
   }

   private static void schedulePlotweltBigHeadPatch(Object var0, Object var1) {
      try {
         patchPlotweltBigHeads(var1);
         Object var2 = GuiSkin490.invoke(var1.getClass().getMethod("getView"), var1, new Object[0]);
         Object var3 = GuiSkin490.invoke(var2.getClass().getMethod("getTopInventory"), var2, new Object[0]);
         Class var4 = Class.forName("org.bukkit.Bukkit");
         Object var5 = GuiSkin490.invoke(var4.getMethod("getScheduler"), null, new Object[0]);
         Class var6 = Class.forName("org.bukkit.plugin.Plugin");
         Runnable var7 = () -> {
            try {
               patchPlotweltInventory(var3);
            } catch (Throwable var3x) {
               log(var0, "[245] Plotwelt-Gross Delayed HeadValue Fehler: " + root(var3x));
            }
         };
         GuiSkin490.invoke(var5.getClass().getMethod("runTask", var6, Runnable.class), var5, new Object[]{var0, var7});
      } catch (Throwable var8) {
         log(var0, "[245] Plotwelt-Gross HeadValue Scheduler Fehler: " + root(var8));
      }
   }

   private static void patchPlotweltBigHeads(Object var0) {
      try {
         Class var1 = Class.forName("org.bukkit.event.inventory.InventoryOpenEvent");
         Object var2 = GuiSkin490.invoke(var1.getMethod("getView"), var0, new Object[0]);
         Class var3 = Class.forName("org.bukkit.inventory.InventoryView");
         Object var4 = GuiSkin490.invoke(var3.getMethod("getTopInventory"), var2, new Object[0]);
         Class var5 = Class.forName("org.bukkit.inventory.Inventory");
         Object var6 = GuiSkin490.invoke(var5.getMethod("getHolder"), var4, new Object[0]);
         String var7 = String.valueOf(GuiSkin490.invoke(var3.getMethod("getTitle"), var2, new Object[0]));
         String var8 = stripColor(var7);
         boolean var9 = var6 != null && var6.getClass().getName().contains("PlotweltMenu208$PlotHolder");
         boolean var10 = var8 != null && var8.toLowerCase(Locale.ROOT).contains("plotwelt");
         if (!var9 && !var10) {
            return;
         }

         patchPlotweltInventory(var4);
      } catch (Throwable var11) {
         log(pluginRef(), "[247] Plotwelt-Gross HeadValue Fehler: " + root(var11));
      }
   }

   private static void patchPlotweltInventory(Object var0) throws Exception {
      String var1 = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOWY2YmIzYWQ4ZGFmMGMxNDk5YjVlNDZkY2Y0MTc2YzgzNDU0MzU1M2ExYTgxODAwOWU3Njc1ZTg5NjI5NWUxYSJ9fX0=";
      Class var2 = Class.forName("de.maxzwo.tpodcore.HeadValueCompat", true, RuntimeFix238.class.getClassLoader());
      Method var3 = var2.getMethod("apply", Object.class, String.class);
      Class var4 = Class.forName("org.bukkit.inventory.Inventory");
      Class var5 = Class.forName("org.bukkit.inventory.ItemStack");
      Method var6 = var4.getMethod("getItem", int.class);
      Method var7 = var4.getMethod("setItem", int.class, var5);

      for (int var11 : new int[]{29, 30, 31, 32}) {
         Object var12 = GuiSkin490.invoke(var6, var0, new Object[]{var11});
         if (var12 != null) {
            GuiSkin490.invoke(var3, null, new Object[]{var12, var1});
            GuiSkin490.invoke(var7, var0, new Object[]{var11, var12});
         }
      }
   }

   private static String stripColor(String var0) {
      if (var0 == null) {
         return null;
      }

      try {
         return (String)GuiSkin490.invoke(Class.forName("org.bukkit.ChatColor").getMethod("stripColor", String.class), null, new Object[]{var0});
      } catch (Throwable var2) {
         return var0.replaceAll("(?i)§[0-9A-FK-ORX]", "");
      }
   }

   private static String jsonEscape(String var0) {
      return var0 == null ? "" : var0.replace("\\", "\\\\").replace("\"", "\\\"");
   }

   private static boolean isPlayer(Object var0) {
      try {
         return Class.forName("org.bukkit.entity.Player").isInstance(var0);
      } catch (Throwable var2) {
         return false;
      }
   }

   private static boolean hasPermission(Object var0, String var1) {
      try {
         return (Boolean)GuiSkin490.invoke(var0.getClass().getMethod("hasPermission", String.class), var0, new Object[]{var1});
      } catch (Throwable var3) {
         return false;
      }
   }

   private static void send(Object var0, String var1) {
      try {
         GuiSkin490.invoke(var0.getClass().getMethod("sendMessage", String.class), var0, new Object[]{var1});
      } catch (Throwable var3) {
      }
   }

   private static String color(String var0) {
      try {
         return (String)GuiSkin490.invoke(
            Class.forName("org.bukkit.ChatColor").getMethod("translateAlternateColorCodes", char.class, String.class), null, new Object[]{'&', var0}
         );
      } catch (Throwable var2) {
         return var0;
      }
   }

   private static boolean cfgBool(Object var0, String var1, boolean var2) {
      try {
         Object var3 = GuiSkin490.invoke(var0.getClass().getMethod("getConfig"), var0, new Object[0]);
         return (Boolean)GuiSkin490.invoke(var3.getClass().getMethod("getBoolean", String.class, boolean.class), var3, new Object[]{var1, var2});
      } catch (Throwable var4) {
         return var2;
      }
   }

   private static long cfgLong(Object var0, String var1, long var2) {
      try {
         Object var4 = GuiSkin490.invoke(var0.getClass().getMethod("getConfig"), var0, new Object[0]);
         return ((Number)GuiSkin490.invoke(var4.getClass().getMethod("getLong", String.class, long.class), var4, new Object[]{var1, var2})).longValue();
      } catch (Throwable var5) {
         return var2;
      }
   }

   private static String cfgString(Object var0, String var1, String var2) {
      try {
         Object var3 = GuiSkin490.invoke(var0.getClass().getMethod("getConfig"), var0, new Object[0]);
         Object var4 = GuiSkin490.invoke(var3.getClass().getMethod("getString", String.class, String.class), var3, new Object[]{var1, var2});
         return var4 == null ? var2 : var4.toString();
      } catch (Throwable var5) {
         return var2;
      }
   }

   private static void log(Object var0, String var1) {
      try {
         Object var2 = GuiSkin490.invoke(var0.getClass().getMethod("getLogger"), var0, new Object[0]);
         GuiSkin490.invoke(var2.getClass().getMethod("warning", String.class), var2, new Object[]{var1});
      } catch (Throwable var3) {
         LogBridge380.ERR.println("[TPoD-Core] " + var1);
      }
   }

   private static void logInfo(Object var0, String var1) {
      try {
         Object var2 = GuiSkin490.invoke(var0.getClass().getMethod("getLogger"), var0, new Object[0]);
         GuiSkin490.invoke(var2.getClass().getMethod("info", String.class), var2, new Object[]{var1});
      } catch (Throwable var3) {
         LogBridge380.OUT.println("[TPoD-Core] " + var1);
      }
   }

   private static String root(Throwable var0) {
      while (var0 instanceof InvocationTargetException && ((InvocationTargetException)var0).getTargetException() != null) {
         var0 = ((InvocationTargetException)var0).getTargetException();
      }

      return var0.getClass().getSimpleName() + ": " + var0.getMessage();
   }

   private interface CmdHandler {
      boolean handle(Object var1, String[] var2) throws Exception;
   }
}
