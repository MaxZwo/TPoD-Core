package de.maxzwo.tpodcore;

import java.io.File;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.logging.Logger;

public final class Moderation511 {
   static Object plugin;
   static ModerationStore511 store;
   static boolean installed;
   static final Map<UUID, Long> muteNotice = new ConcurrentHashMap<>();
   static final List<String> IDS = List.of("hacking", "chat", "bugs", "betrug", "spielerfalle");
   static final List<String> LABELS = List.of("Hacking", "Unangemessenes Chatverhalten", "Bug-Ausnutzung", "Betrug", "Spielerfalle");
   static final List<String> DESCRIPTIONS = List.of(
      "Nutzt Cheats oder unerlaubte Hilfsmittel.",
      "Verstößt gegen die Chatregeln.",
      "Nutzt Spielfehler gezielt aus.",
      "Betrügt oder täuscht andere Spieler.",
      "Lockt Spieler in tödliche Fallen."
   );
   static final List<String> TIPS = List.of(
      "Der Spieler verwendet Cheats oder unerlaubte Hilfsmittel.",
      "Der Spieler beleidigt, provoziert, spammt oder verbreitet unangemessene Inhalte oder Werbung.",
      "Der Spieler nutzt einen Spielfehler gezielt zu seinem Vorteil aus.",
      "Der Spieler betrügt andere, beispielsweise bei einem Handel.",
      "Der Spieler lockt andere in eine Falle, um sie zu töten."
   );

   static Object call(Object var0, String var1, Object... var2) throws Exception {
      return Settings503.call(var0, var1, var2);
   }

   static Object stat(String var0, String var1, Object... var2) throws Exception {
      return Settings503.stat(var0, var1, var2);
   }

   static UUID id(Object var0) throws Exception {
      return Settings503.id(var0);
   }

   static String name(Object var0) throws Exception {
      return String.valueOf(call(var0, "getName"));
   }

   static Object component(String var0) throws Exception {
      return Dialogs501.c(var0);
   }

   static void msg(Object var0, String var1) {
      Moderation542.msg(var0, var1);
   }

   static int rank(Object var0) {
      return PlayerSystems479.rank(var0);
   }

   static boolean staff(Object var0, int var1) {
      if (rank(var0) >= var1) {
         return true;
      }

      msg(var0, "&cDu benötigst mindestens " + RankRules485.arrow(var1) + RankCommands.display(PlayerSystems479.RANKS.get(var1)) + "&c.");
      return false;
   }

   static Object action(Object var0, int var1, Moderation511.Action var2) throws Exception {
      UUID var3 = id(var0);
      Object var4 = PlayerSystems479.proxy("io.papermc.paper.registry.data.dialog.action.DialogActionCallback", (var4x, var5x, var6) -> {
         if (!var5x.getName().equals("accept")) {
            return PlayerSystems479.objectMethod(var4x, var5x, var6);
         }

         if (!var3.equals(id(var6[1]))) {
            return null;
         }

         Object var7 = var6[0];
         PlayerSystems479.later(() -> {
            try {
               if (!Boolean.TRUE.equals(call(var0, "isOnline")) || !staff(var0, var1)) {
                  return;
               }

               var2.run(var7);
            } catch (IllegalStateException | IllegalArgumentException var5xx) {
               msg(var0, "&c" + var5xx.getMessage());
            } catch (Exception var6x) {
               PlayerSystems479.error(var6x);
               msg(var0, "&cDie Aktion konnte nicht gespeichert werden. Bitte versuche es erneut.");
            }
         });
         return null;
      });
      Object var5 = stat("net.kyori.adventure.text.event.ClickCallback$Options", "builder");
      call(var5, "uses", 1);
      call(var5, "lifetime", Duration.ofMinutes(15L));
      return stat("io.papermc.paper.registry.data.dialog.action.DialogAction", "customClick", var4, call(var5, "build"));
   }

   static Object button(Object var0, String var1, int var2, Moderation511.Action var3) throws Exception {
      return Dialogs501.button(var1, 240, action(var0, var2, var3));
   }

   static void dialog(Object var0, String var1, List<Object> var2, List<Object> var3, List<Object> var4, Object var5) throws Exception {
      Object var6 = var4.isEmpty()
         ? stat("io.papermc.paper.registry.data.dialog.type.DialogType", "notice", var5)
         : stat("io.papermc.paper.registry.data.dialog.type.DialogType", "multiAction", var4, var5, var4.size() > 1 ? 2 : 1);
      Dialogs501.showInputs(var0, var1, var2, var6, var3);
   }

   static void footer(Object var0, String var1, List<Object> var2, List<Object> var3, Object var4, Object var5) throws Exception {
      Object var6 = stat("io.papermc.paper.registry.data.dialog.type.DialogType", "confirmation", var4, var5);
      Enum var7 = Enum.valueOf((Class<Enum>)Class.forName("io.papermc.paper.registry.data.dialog.DialogBase$DialogAfterAction"), "CLOSE");
      Object var8 = stat("io.papermc.paper.registry.data.dialog.DialogBase", "create", component(var1), null, false, false, var7, var2, var3);
      Consumer var9 = var2x -> {
         try {
            Object var3x = call(var2x, "empty");
            call(var3x, "base", var8);
            call(var3x, "type", var6);
         } catch (Exception var4x) {
            throw new RuntimeException(var4x);
         }
      };
      call(var0, "showDialog", stat("io.papermc.paper.dialog.Dialog", "create", var9));
   }

   static Object linkBody(String var0, String var1, String var2) throws Exception {
      Object var3 = call(component(var0), "clickEvent", stat("net.kyori.adventure.text.event.ClickEvent", "runCommand", var2));
      var3 = call(var3, "hoverEvent", stat("net.kyori.adventure.text.event.HoverEvent", "showText", component(var1)));
      return stat("io.papermc.paper.registry.data.dialog.body.DialogBody", "plainMessage", var3, 500);
   }

   static Object body(String var0) throws Exception {
      return Dialogs501.body(var0, 500);
   }

   static Object close() throws Exception {
      return Dialogs501.button("Schließen", 180, null);
   }

   static String world(Object param0) throws Exception {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.ClassCastException: class org.jetbrains.java.decompiler.modules.decompiler.exps.AssignmentExprent cannot be cast to class org.jetbrains.java.decompiler.modules.decompiler.exps.VarExprent (org.jetbrains.java.decompiler.modules.decompiler.exps.AssignmentExprent and org.jetbrains.java.decompiler.modules.decompiler.exps.VarExprent are in unnamed module of loader 'app')
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper.findSyntheticDupVar(SwitchHelper.java:430)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper$StringSwitch.isValid(SwitchHelper.java:929)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper$Merged.match(SwitchHelper.java:1111)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper$StringSwitch.match(SwitchHelper.java:901)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper.trySimplifyStringSwitch(SwitchHelper.java:221)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper.simplify(SwitchHelper.java:210)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper.simplifySwitches(SwitchHelper.java:30)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper.simplifySwitches(SwitchHelper.java:34)
      //   at org.jetbrains.java.decompiler.modules.decompiler.SwitchHelper.simplifySwitches(SwitchHelper.java:34)
      //   at org.jetbrains.java.decompiler.main.rels.MethodProcessor.codeToJava(MethodProcessor.java:410)
      //
      // Bytecode:
      // 00: aload 0
      // 01: ldc_w "getWorld"
      // 04: bipush 0
      // 05: anewarray 4
      // 08: invokestatic de/maxzwo/tpodcore/Moderation511.call (Ljava/lang/Object;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/Object;
      // 0b: ldc "getName"
      // 0d: bipush 0
      // 0e: anewarray 4
      // 11: invokestatic de/maxzwo/tpodcore/Moderation511.call (Ljava/lang/Object;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/Object;
      // 14: invokestatic java/lang/String.valueOf (Ljava/lang/Object;)Ljava/lang/String;
      // 17: astore 1
      // 18: aload 1
      // 19: getstatic java/util/Locale.ROOT Ljava/util/Locale;
      // 1c: invokevirtual java/lang/String.toLowerCase (Ljava/util/Locale;)Ljava/lang/String;
      // 1f: dup
      // 20: astore 2
      // 21: invokevirtual java/lang/String.hashCode ()I
      // 24: lookupswitch 195 7 -625860390 68 111402 81 3234110 94 94445633 107 103144406 120 583756808 133 2022478315 146
      // 68: aload 2
      // 69: ldc_w "farmwelt_the_end"
      // 6c: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // 6f: ifne e1
      // 72: goto e7
      // 75: aload 2
      // 76: ldc_w "pvp"
      // 79: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // 7c: ifne d5
      // 7f: goto e7
      // 82: aload 2
      // 83: ldc_w "ikea"
      // 86: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // 89: ifne c3
      // 8c: goto e7
      // 8f: aload 2
      // 90: ldc_w "cbbig"
      // 93: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // 96: ifne cf
      // 99: goto e7
      // 9c: aload 2
      // 9d: ldc_w "lobby"
      // a0: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // a3: ifne c3
      // a6: goto e7
      // a9: aload 2
      // aa: ldc_w "cbsmall"
      // ad: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // b0: ifne c9
      // b3: goto e7
      // b6: aload 2
      // b7: ldc_w "farmwelt_nether"
      // ba: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // bd: ifne db
      // c0: goto e7
      // c3: ldc_w "Spawn"
      // c6: goto e8
      // c9: ldc_w "Plot Aqua Klein"
      // cc: goto e8
      // cf: ldc_w "Plot Aqua Groß"
      // d2: goto e8
      // d5: ldc_w "PVP"
      // d8: goto e8
      // db: ldc_w "Nether"
      // de: goto e8
      // e1: ldc_w "Ende"
      // e4: goto e8
      // e7: aload 1
      // e8: areturn
   }

   static Object known(Object var0, String var1) throws Exception {
      if (!var1.matches("[A-Za-z0-9_]{1,16}")) {
         msg(var0, "&cBitte gib einen gültigen Spielernamen an.");
         return null;
      } else {
         Object var2 = PlayerSystems479.known(var1);
         if (var2 == null) {
            msg(var0, "&cDieser Spieler war noch nie auf unserem Netzwerk.");
            return null;
         } else {
            return var2;
         }
      }
   }

   static Object online(UUID var0) throws Exception {
      return stat("org.bukkit.Bukkit", "getPlayer", var0);
   }

   static String colored(UUID var0, String var1) {
      return Moderation542.colored(var0, var1);
   }

   static String reasons(String var0) {
      ArrayList var1 = new ArrayList();
      String[] var5;
      int var4 = (var5 = var0.split(",")).length;

      for (int var3 = 0; var3 < var4; var3++) {
         String var2 = var5[var3];
         int var6 = IDS.indexOf(var2);
         if (var6 >= 0) {
            var1.add(LABELS.get(var6));
         }
      }

      return String.join(", ", var1);
   }

   static String clean(String var0, int var1) {
      if (var0 == null) {
         return "";
      }

      String var2 = var0.replaceAll("(?i)[&§](?:#[0-9a-f]{6}|[0-9a-z])", "").replaceAll("[\\p{Cc}\\p{Cf}]", " ").trim();
      return var2.length() > var1 ? var2.substring(0, var1) : var2;
   }

   static List<String> reportTab(Object var0, String[] var1) throws Exception {
      if (var1.length == 1 && Class.forName("org.bukkit.entity.Player").isInstance(var0)) {
         String var2 = var1[0].toLowerCase(Locale.ROOT);
         TreeSet var3 = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);

         for (Object var4 : (Collection)stat("org.bukkit.Bukkit", "getOnlinePlayers")) {
            if (rank(var4) < 6 && !id(var0).equals(id(var4)) && ChatCompletions514.visible(var0, var4)) {
               String var6 = name(var4);
               if (var6.toLowerCase(Locale.ROOT).startsWith(var2)) {
                  var3.add(var6);
               }
            }
         }

         if (rank(var0) >= 7) {
            for (String var7 : List.of("view", "list", "archive")) {
               if (var7.startsWith(var2)) {
                  var3.add(var7);
               }
            }
         }

         return List.copyOf(var3);
      } else {
         return List.of();
      }
   }

   public static void install(Object var0) throws Exception {
      if (!installed) {
         plugin = var0;
         ModerationRules511.install(var0);
         store = new ModerationStore511(((File)call(var0, "getDataFolder")).toPath().resolve("moderation.db"));

         for (String var1 : List.of("report", "ban", "mute", "unban", "unmute", "history", "chatclear", "warn")) {
            Object var3 = call(var0, "getCommand", var1);
            if (var3 != null) {
               call(
                  var3,
                  "setExecutor",
                  PlayerSystems479.proxy(
                     "org.bukkit.command.CommandExecutor",
                     (var1x, var2, var3x) -> var2.getName().equals("onCommand")
                        ? command(var3x[0], var1, (String[])var3x[3])
                        : PlayerSystems479.objectMethod(var1x, var2, var3x)
                  )
               );
            }
         }

         Object var5 = call(var0, "getCommand", "report");
         if (var5 != null) {
            call(
               var5,
               "setTabCompleter",
               PlayerSystems479.proxy(
                  "org.bukkit.command.TabCompleter",
                  (var0x, var1x, var2) -> var1x.getName().equals("onTabComplete")
                     ? reportTab(var2[0], (String[])var2[3])
                     : PlayerSystems479.objectMethod(var0x, var1x, var2)
               )
            );
         }

         ChatCompletions514.install(var0);
         PlayerSystems479.event(
            "org.bukkit.event.player.PlayerCommandPreprocessEvent",
            var0x -> {
               try {
                  if (Boolean.TRUE.equals(call(var0x, "isCancelled"))) {
                     return;
                  }

                  String[] var1x = String.valueOf(call(var0x, "getMessage")).substring(1).trim().split("\\s+");
                  String var2 = var1x[0].toLowerCase(Locale.ROOT);
                  String var3x = var2.substring(var2.lastIndexOf(58) + 1);
                  if (var3x.equals("akte")) {
                     var3x = "history";
                  }

                  if (var3x.equals("ermahnen")) {
                     var3x = "warn";
                  }

                  Object var4x = call(var0x, "getPlayer");
                  if ((
                        Set.of("msg", "tell", "w", "message", "whisper", "r", "reply", "me", "say", "handelchat", "handelschat", "tradechat").contains(var3x)
                           || Set.of("f", "friend").contains(var3x) && var1x.length > 1 && Set.of("chat", "msg").contains(var1x[1].toLowerCase(Locale.ROOT))
                     )
                     && !canChat(var4x)) {
                     call(var0x, "setCancelled", true);
                     return;
                  }

                  if (Set.of("report", "ban", "mute", "unban", "unmute", "history", "chatclear", "warn").contains(var3x)) {
                     call(var0x, "setCancelled", true);
                     command(var4x, var3x, Arrays.copyOfRange(var1x, 1, var1x.length));
                  }
               } catch (Exception var5x) {
                  PlayerSystems479.error(var5x);
               }
            }
         );
         PlayerSystems479.event(
            "org.bukkit.event.player.PlayerCommandSendEvent",
            var0x -> {
               try {
                  Object var1x = call(var0x, "getPlayer");
                  Collection var2 = (Collection)call(var0x, "getCommands");
                  var2.removeIf(
                     var1xx -> {
                        String var2x = var1xx.substring(var1xx.lastIndexOf(58) + 1).toLowerCase(Locale.ROOT);
                        int var3xx = Set.of("chatclear").contains(var2x)
                           ? 7
                           : (Set.of("ban", "mute", "unban", "unmute", "history", "akte", "warn", "ermahnen").contains(var2x) ? 8 : 0);
                        return rank(var1x) < var3xx;
                     }
                  );
               } catch (Exception var3x) {
                  PlayerSystems479.error(var3x);
               }
            }
         );

         for (String var6 : List.of("io.papermc.paper.event.player.AsyncChatEvent", "org.bukkit.event.player.AsyncPlayerChatEvent")) {
            PlayerSystems479.event(var6, var0x -> {
               try {
                  if (!canChat(call(var0x, "getPlayer"))) {
                     call(var0x, "setCancelled", true);
                  }
               } catch (Exception var2) {
                  PlayerSystems479.error(var2);
               }
            });
         }

         PlayerSystems479.event("org.bukkit.event.player.AsyncPlayerPreLoginEvent", var0x -> {
            try {
               ModerationStore511.Penalty var1x = store.active((UUID)call(var0x, "getUniqueId"), "BAN");
               if (var1x != null) {
                  Enum var2 = Enum.valueOf((Class<Enum>)Class.forName("org.bukkit.event.player.AsyncPlayerPreLoginEvent$Result"), "KICK_BANNED");
                  call(var0x, "disallow", var2, component(ModerationRules511.screen(var1x)));
               }
            } catch (Exception var3x) {
               PlayerSystems479.error(var3x);
            }
         });
         PlayerSystems479.event("org.bukkit.event.player.PlayerJoinEvent", var0x -> {
            try {
               Object var1x = call(var0x, "getPlayer");
               PlayerSystems479.later(() -> {
                  try {
                     ModerationStore511.Penalty var1xx = store.active(id(var1x), "BAN");
                     if (var1xx != null) {
                        kick(var1x, var1xx);
                     } else {
                        deliver(var1x);
                     }
                  } catch (Exception var2x) {
                     PlayerSystems479.error(var2x);
                  }
               });
            } catch (Exception var2) {
               PlayerSystems479.error(var2);
            }
         });
         PlayerSystems479.event("org.bukkit.event.server.PluginDisableEvent", var0x -> {
            try {
               if (call(var0x, "getPlugin") == plugin) {
                  store.close();
               }
            } catch (Exception var2) {
               PlayerSystems479.error(var2);
            }
         });

         for (Object var7 : (Collection)stat("org.bukkit.Bukkit", "getOnlinePlayers")) {
            ModerationStore511.Penalty var4 = store.active(id(var7), "BAN");
            if (var4 != null) {
               kick(var7, var4);
            } else {
               deliver(var7);
            }
         }

         installed = true;
      }
   }

   public static boolean commandBefore542(Object var0, String var1, String[] var2) {
      try {
         if (!Class.forName("org.bukkit.entity.Player").isInstance(var0)) {
            msg(var0, "&cDiese Dialoge können nur im Spiel geöffnet werden.");
            return true;
         }

         if (var1.equals("report")) {
            if (var2.length == 0) {
               if (rank(var0) >= 7) {
                  list(var0, 0);
               } else {
                  msg(var0, "&cBenutze: &7/report <Spieler>");
               }

               return true;
            }

            if (Set.of("view", "list", "archive").contains(var2[0].toLowerCase(Locale.ROOT))) {
               if (!staff(var0, 7)) {
                  return true;
               }

               if (!var2[0].equalsIgnoreCase("view")) {
                  list(var0, var2.length > 1 ? Math.max(0, Integer.parseInt(var2[1]) - 1) : 0, var2[0].equalsIgnoreCase("archive"));
               } else if (var2.length > 1) {
                  detail(
                     var0,
                     Long.parseLong(var2[1]),
                     var2.length > 2 ? Math.max(0, Integer.parseInt(var2[2]) - 1) : 0,
                     var2.length > 3 && var2[3].equals("archive")
                  );
               }

               return true;
            }

            Object var10 = known(var0, var2[0]);
            if (var10 == null) {
               return true;
            }

            if (id(var10).equals(id(var0))) {
               msg(var0, "&cDas ergibt doch kein Sinn!");
               return true;
            }

            if (!Boolean.TRUE.equals(call(var10, "isOnline"))) {
               msg(var0, "&cDieser Spieler ist gerade nicht online.");
               return true;
            }

            if (rank(var10) >= 6) {
               msg(var0, "&cDiesen Spieler kannst du nicht melden!");
               return true;
            }

            store.checkReport(id(var10), id(var0), System.currentTimeMillis(), reportCooldown(var0));
            form(var0, var10);
            return true;
         }

         if (var1.equals("chatclear")) {
            if (!staff(var0, 7)) {
               return true;
            }

            int var9 = Math.max(250, Math.min(1000, ((Number)ModerationRules511.cfg("chatclear-lines", 250)).intValue()));

            for (Object var4 : (Collection)stat("org.bukkit.Bukkit", "getOnlinePlayers")) {
               msg(var4, "\n".repeat(var9) + (id(var4).equals(id(var0)) ? "&aChat erfolgreich geleert!" : "&e&oDer Chat wurde geleert."));
            }

            ((Logger)call(plugin, "getLogger")).info(name(var0) + " hat den Chat geleert.");
            return true;
         }

         if (!staff(var0, 8)) {
            return true;
         }

         if (var2.length == 0) {
            msg(var0, "&cBenutze: &7/" + var1 + " <Spieler>");
            return true;
         }

         Object var3 = known(var0, var2[0]);
         if (var3 == null) {
            return true;
         }

         if (var1.equals("history")) {
            history(var0, id(var3), name(var3), 0);
            return true;
         }

         if (!canPunish(var0, var3)) {
            return true;
         }

         if (var1.equals("unban") || var1.equals("unmute")) {
            revoke(var0, var3, var1.equals("unban") ? "BAN" : "MUTE");
            return true;
         }

         choose(var0, id(var3), name(var3), var1.equals("ban") ? "BAN" : (var1.equals("mute") ? "MUTE" : "WARN"), 0L);
      } catch (NumberFormatException var6) {
         msg(var0, "&cBitte gib eine gültige Report-Nummer an.");
      } catch (IllegalStateException | IllegalArgumentException var7) {
         msg(var0, "&c" + var7.getMessage());
      } catch (Exception var8) {
         PlayerSystems479.error(var8);
         msg(var0, "&cDas Moderationsmenü konnte nicht geöffnet werden.");
      }

      return true;
   }

   static boolean canPunish(Object var0, Object var1) throws Exception {
      if (id(var0).equals(id(var1))) {
         msg(var0, "&cDas ergibt doch kein Sinn!");
         return false;
      } else if (rank(var1) >= rank(var0)) {
         msg(var0, "&cDu kannst diesen Spieler aufgrund seiner Rangstufe nicht bestrafen.");
         return false;
      } else {
         return true;
      }
   }

   static long reportCooldown(Object var0) {
      return rank(var0) >= 6 ? 0L : Math.max(0L, ((Number)ModerationRules511.cfg("report-cooldown-seconds", 3600)).longValue()) * 1000L;
   }

   static String aligned(String var0) {
      return var0 + " ".repeat(Math.max(0, (280 - CommandBook481.pixelWidth(var0) + 3) / 4));
   }

   static void form(Object var0, Object var1) throws Exception {
      UUID var2 = id(var1);
      String var3 = name(var1);
      int var4 = Math.max(1, Math.min(2000, ((Number)ModerationRules511.cfg("report-max-text-length", 500)).intValue()));
      ArrayList var5 = new ArrayList();

      for (int var6 = 0; var6 < IDS.size(); var6++) {
         Object var7 = Layout519.component("&f" + aligned(LABELS.get(var6)) + "\n&7" + aligned(DESCRIPTIONS.get(var6)));
         var7 = call(
            var7, "hoverEvent", stat("net.kyori.adventure.text.event.HoverEvent", "showText", Layout519.component("&6Information\n&7" + TIPS.get(var6)))
         );
         var5.add(stat("io.papermc.paper.registry.data.dialog.input.DialogInput", "bool", IDS.get(var6), var7, false, "true", "false"));
      }

      Object var8 = stat("io.papermc.paper.registry.data.dialog.input.TextDialogInput$MultilineOptions", "create", 5, 85);
      var5.add(
         stat(
            "io.papermc.paper.registry.data.dialog.input.DialogInput",
            "text",
            "details",
            240,
            Layout519.component("Zusätzliche Informationen (optional)"),
            true,
            "",
            var4,
            var8
         )
      );
      Object var10 = Dialogs501.button(
         "&aAbsenden",
         120,
         action(
            var0,
            0,
            var4x -> {
               Object var5x = online(var2);
               if (var5x == null) {
                  msg(var0, "&cDieser Spieler ist gerade nicht online.");
               } else if (rank(var5x) >= 6) {
                  msg(var0, "&cDiesen Spieler kannst du nicht melden!");
               } else {
                  ArrayList var6x = new ArrayList();

                  for (String var7x : IDS) {
                     if (Boolean.TRUE.equals(call(var4x, "getBoolean", var7x))) {
                        var6x.add(var7x);
                     }
                  }

                  if (var6x.isEmpty()) {
                     msg(var0, "&cBitte wähle mindestens einen Meldegrund aus.");
                     form(var0, var5x);
                  } else {
                     String var12 = clean((String)call(var4x, "getText", "details"), var4);
                     long var13 = reportCooldown(var0);
                     long var10x = store.report(
                        var2, var3, id(var0), name(var0), String.join(",", var6x), var12, world(var5x), world(var0), System.currentTimeMillis(), var13
                     );
                     msg(
                        var0,
                        "\n&8[&a✔&8] &aDanke! Deine Meldung zu "
                           + PlayerSystems479.simple(var5x)
                           + " &awurde erfolgreich übermittelt. &7Unser Team prüft den Fall zeitnah.\n"
                     );
                     call(var0, "sendTitle", "§a✔", "§aReport abgeschickt!", 5, 60, 15);
                     announce(store.getReport(var10x));
                  }
               }
            }
         )
      );
      footer(
         var0,
         "&c&lSpieler melden",
         List.of(Layout519.body("&fDu meldest " + PlayerSystems479.simple(var1) + "&f.\n&7Wähle die zutreffenden Gründe aus.")),
         var5,
         Dialogs501.button("Abbruch", 120, null),
         var10
      );
   }

   static void announce(ModerationStore511.Report var0) throws Exception {
      Moderation542.announce(var0);
   }

   static void list(Object var0, int var1) throws Exception {
      list(var0, var1, false);
   }

   static void list(Object var0, int var1, boolean var2) throws Exception {
      if (staff(var0, 7)) {
         List var3 = store.reports(var2, System.currentTimeMillis());
         int var4 = Math.max(1, (var3.size() + 7) / 8);
         var1 = Math.max(0, Math.min(var1, var4 - 1));
         ArrayList var5 = new ArrayList();
         var5.add(body("&7Meldungen von &ealt nach neu &8• &7Insgesamt: &e" + var3.size() + "\n&7Klicke auf eine Meldung, um sie zu öffnen."));

         for (int var6 = var1 * 8; var6 < Math.min(var3.size(), var1 * 8 + 8); var6++) {
            ModerationStore511.Report var7 = (ModerationStore511.Report)var3.get(var6);
            String var8 = var7.state().equals("OPEN")
               ? "&eOffen"
               : (var7.state().equals("CLAIMED") ? "&6In Bearbeitung: " + var7.ownerName() : "&7Abgeschlossen");
            var5.add(
               linkBody(
                  "&8► &f#" + var7.id() + " &f" + var7.targetName() + " &8– " + var8,
                  "&7Gründe: &e" + reasons(var7.reasons()) + "\n&aKlicke hier, um die Meldung zu öffnen.",
                  "/report view " + var7.id() + " " + (var1 + 1) + (var2 ? " archive" : "")
               )
            );
         }

         if (var3.isEmpty()) {
            var5.add(body("\n&7Es liegen keine Meldungen vor.\n"));
         }

         String var10 = var2 ? "archive" : "list";
         if (var1 > 0) {
            var5.add(linkBody("&e◄ Vorherige Seite", "&7Vorherige Seite öffnen.", "/report " + var10 + " " + var1));
         }

         if (var1 + 1 < var4) {
            var5.add(linkBody("&eNächste Seite ►", "&7Nächste Seite öffnen.", "/report " + var10 + " " + (var1 + 2)));
         }

         footer(
            var0,
            (var2 ? "&cAbgeschlossene Reports" : "&cReports") + " &8<&7" + (var1 + 1) + "/" + var4 + "&8>",
            var5,
            List.of(),
            Dialogs501.button("Schließen", 180, null),
            Dialogs501.button(var2 ? "&eAktuelle Reports" : "&eAbgeschlossene Reports", 180, action(var0, 7, var2x -> list(var0, 0, !var2)))
         );
      }
   }

   static void detail(Object var0, long var1, int var3) throws Exception {
      detail(var0, var1, var3, false);
   }

   static void detail(Object var0, long var1, int var3, boolean var4) throws Exception {
      if (staff(var0, 7)) {
         ModerationStore511.Report var5 = store.getReport(var1);
         if (var5 == null) {
            msg(var0, "&cDieser Report existiert nicht mehr.");
         } else {
            String var6 = var5.state().equals("OPEN")
               ? "&eOffen"
               : (var5.state().equals("CLAIMED") ? "&6In Bearbeitung durch &f" + var5.ownerName() : "&7Abgeschlossen &8– &f" + var5.outcome());
            List var7 = List.of(
               body(
                  "&7Gemeldeter Spieler: "
                     + colored(var5.target(), var5.targetName())
                     + "\n&7Reporter: "
                     + colored(var5.reporter(), var5.reporterName())
                     + "\n&7Gründe: &e"
                     + reasons(var5.reasons())
                     + "\n&7Zusätzlicher Text: &f"
                     + (var5.text().isBlank() ? "-/-" : var5.text())
                     + "\n\n&7Welt des Spielers: &f"
                     + var5.targetWorld()
                     + "\n&7Welt des Reporters: &f"
                     + var5.reporterWorld()
                     + "\n&7Eingegangen: &e"
                     + ModerationRules511.date(var5.created())
                     + "\n&7Status: "
                     + var6
               )
            );
            ArrayList var8 = new ArrayList();
            if (!var5.state().equals("CLOSED")) {
               boolean var9 = id(var0).equals(var5.owner());
               if (!var9) {
                  boolean var10 = var5.owner() != null && online(var5.owner()) == null;
                  if (var5.owner() == null || var10 || rank(var0) >= 13) {
                     var8.add(button(var0, var5.owner() == null ? "&aJetzt bearbeiten" : "&eBearbeitung übernehmen", 7, var4x -> {
                        ModerationStore511.Report var5x = store.getReport(var1);
                        boolean var6x = var5x != null && var5x.owner() != null && (online(var5x.owner()) == null || rank(var0) >= 13);
                        store.claim(var1, id(var0), name(var0), var6x);
                        detail(var0, var1, var3);
                     }));
                  }
               } else {
                  var8.add(button(var0, "&cSpieler bestrafen", 8, var3x -> punishmentTypes(var0, var5, var3)));
                  var8.add(button(var0, "&aNicht bestrafen", 7, var4x -> confirmDismiss(var0, var1, var3)));
                  var8.add(button(var0, "&7Bearbeitung freigeben", 7, var4x -> {
                     store.release(var1, id(var0));
                     detail(var0, var1, var3);
                  }));
               }
            }

            var8.add(button(var0, "&eSpielerakte", 8, var2 -> history(var0, var5.target(), var5.targetName(), 0)));
            dialog(var0, "&cMeldung #" + var5.id(), var7, List.of(), var8, button(var0, "Zurück zur Übersicht", 7, var3x -> list(var0, var3, var4)));
         }
      }
   }

   static void confirmDismiss(Object var0, long var1, int var3) throws Exception {
      dialog(
         var0,
         "&aReport abschließen?",
         List.of(body("&7Die Meldung wird ohne Bestrafung abgeschlossen.")),
         List.of(),
         List.of(button(var0, "&aOhne Bestrafung abschließen", 7, var4 -> {
            store.dismiss(var1, id(var0));
            msg(var0, "&8► &aDie Meldung wurde ohne Bestrafung abgeschlossen.");
            list(var0, var3);
         })),
         button(var0, "Abbrechen", 7, var4 -> detail(var0, var1, var3))
      );
   }

   static void punishmentTypes(Object var0, ModerationStore511.Report var1, int var2) throws Exception {
      if (staff(var0, 8)) {
         dialog(
            var0,
            "&cSpieler bestrafen",
            List.of(body("&7Spieler: " + colored(var1.target(), var1.targetName()) + "\n&7Wähle die passende Maßnahme aus.")),
            List.of(),
            List.of(
               button(var0, "&cNetzwerksperre", 8, var2x -> choose(var0, var1.target(), var1.targetName(), "BAN", var1.id())),
               button(var0, "&6Chatsperre", 8, var2x -> choose(var0, var1.target(), var1.targetName(), "MUTE", var1.id())),
               button(var0, "&eErmahnung", 8, var2x -> choose(var0, var1.target(), var1.targetName(), "WARN", var1.id()))
            ),
            button(var0, "Zurück", 7, var3 -> detail(var0, var1.id(), var2))
         );
      }
   }

   static void choose(Object var0, UUID var1, String var2, String var3, long var4) throws Exception {
      if (staff(var0, 8)) {
         ArrayList var6 = new ArrayList();

         for (ModerationRules511.Reason var7 : ModerationRules511.reasons.values()) {
            if (var7.type().equals(var3)) {
               var6.add(button(var0, "&f" + ModerationRules511.label(var7.id()), 8, var6x -> confirm(var0, var1, var2, var7.id(), var4)));
            }
         }

         dialog(
            var0,
            var3.equals("BAN") ? "&cSpieler sperren" : (var3.equals("MUTE") ? "&6Spieler stummschalten" : "&eSpieler ermahnen"),
            List.of(body("&7Spieler: " + colored(var1, var2) + "\n&7Wähle den Grund aus. Die Dauer richtet sich nach der Spielerakte.")),
            List.of(),
            var6,
            close()
         );
      }
   }

   static void confirm(Object var0, UUID var1, String var2, String var3, long var4) throws Exception {
      ModerationRules511.Reason var6 = ModerationRules511.reasons.get(var3);
      long var7 = store.previous(var1, var6.type(), var3);
      long var9 = ModerationRules511.duration(var3, var7);
      dialog(
         var0,
         "&cMaßnahme bestätigen",
         List.of(
            body(
               "&7Spieler: "
                  + colored(var1, var2)
                  + "\n&7Grund: &c"
                  + ModerationRules511.label(var3)
                  + "\n&7Bisherige Strafen für diesen Grund: &e"
                  + var7
                  + "\n&7Dauer: &e"
                  + (var6.type().equals("WARN") ? "Ermahnung" : ModerationRules511.durationText(var9))
                  + "\n\n&7Die Maßnahme wird in der Spielerakte gespeichert."
            )
         ),
         List.of(
            stat(
               "io.papermc.paper.registry.data.dialog.input.DialogInput",
               "text",
               "reason",
               300,
               component("Grund (änderbar)"),
               true,
               ModerationRules511.label(var3),
               160,
               null
            )
         ),
         List.of(
            button(
               var0,
               "&cJetzt bestätigen",
               8,
               var11 -> {
                  Object var12 = PlayerSystems479.known(var2);
                  if (var12 == null || !id(var12).equals(var1)) {
                     msg(var0, "&cDieser Spieler konnte nicht eindeutig zugeordnet werden.");
                  } else if (canPunish(var0, var12)) {
                     if (store.previous(var1, var6.type(), var3) != var7) {
                        msg(var0, "&eDie Spielerakte hat sich geändert. Bitte prüfe die neue Strafdauer.");
                        confirm(var0, var1, var2, var3, var4);
                     } else {
                        long var13 = ModerationRules511.duration(var3, var7);
                        if (var13 != var9) {
                           confirm(var0, var1, var2, var3, var4);
                        } else {
                           String var15 = clean((String)call(var11, "getText", "reason"), 160);
                           if (var15.isBlank()) {
                              msg(var0, "&cBitte gib einen Grund an.");
                              confirm(var0, var1, var2, var3, var4);
                           } else {
                              String var16 = "\n&8► &7Ein kürzlich von dir gemeldeter Spieler hat gegen unsere &cRegeln &7verstoßen und wurde dafür "
                                 + (var6.type().equals("WARN") ? "&cermahnt" : "&cbestraft")
                                 + "&7.\n\n &8» &aDanke für die Meldung! "
                                 + ChatSmileysSystem170.replaceSmileys(":)")
                                 + "\n";
                              ModerationStore511.Penalty var17 = store.punish(var1, var2, var6.type(), var3, id(var0), name(var0), var9, var4, var16, var15);
                              Object var18 = online(var1);
                              if (var18 != null) {
                                 if (var6.type().equals("BAN")) {
                                    kick(var18, var17);
                                 } else {
                                    showPenalty(var18, var17);
                                 }
                              }

                              if (var4 > 0L) {
                                 ModerationStore511.Report var19 = store.getReport(var4);
                                 Object var20 = online(var19.reporter());
                                 if (var20 != null) {
                                    deliver(var20);
                                 }
                              }

                              msg(var0, "&8► &aDie Maßnahme für &f" + var2 + " &awurde gespeichert.");
                           }
                        }
                     }
                  }
               }
            )
         ),
         button(var0, "Abbrechen", 8, var6x -> choose(var0, var1, var2, var6.type(), var4))
      );
   }

   static void revoke(Object var0, Object var1, String var2) throws Exception {
      ModerationStore511.Penalty var3 = store.active(id(var1), var2);
      if (var3 == null) {
         msg(var0, "&cFür diesen Spieler besteht keine aktive " + (var2.equals("BAN") ? "Sperre" : "Chatsperre") + ".");
      } else {
         dialog(
            var0,
            "&eStrafe aufheben?",
            List.of(
               body(
                  "&7Spieler: "
                     + PlayerSystems479.simple(var1)
                     + "\n&7Grund: &c"
                     + ModerationRules511.display(var3)
                     + "\n&7Bis: &e"
                     + ModerationRules511.until(var3)
               )
            ),
            List.of(),
            List.of(button(var0, "&aAufheben", 8, var4 -> {
               if (canPunish(var0, var1)) {
                  ModerationStore511.Penalty var5 = store.active(id(var1), var2);
                  if (var5 != null && var5.id() == var3.id()) {
                     store.revoke(id(var1), var2, id(var0), name(var0));
                     muteNotice.remove(id(var1));
                     msg(var0, "&8► &aDie Strafe wurde aufgehoben.");
                     Object var6 = online(id(var1));
                     if (var6 != null) {
                        msg(var6, "&8► &aDeine " + (var2.equals("BAN") ? "Sperre" : "Chatsperre") + " wurde aufgehoben.");
                     }
                  } else {
                     throw new IllegalStateException("Die aktive Strafe hat sich geändert. Bitte öffne den Dialog erneut.");
                  }
               }
            })),
            close()
         );
      }
   }

   static String penaltyType(ModerationStore511.Penalty var0) {
      return var0.type().equals("BAN") ? "Netzwerksperre" : (var0.type().equals("MUTE") ? "Chatsperre" : "Ermahnung");
   }

   static String penaltyStatus(ModerationStore511.Penalty var0) {
      return var0.revoked()
         ? "&aAufgehoben durch " + var0.revokeBy()
         : (var0.type().equals("WARN") ? "&eErmahnt" : (var0.active(System.currentTimeMillis()) ? "&cAktiv" : "&7Abgelaufen"));
   }

   static void history(Object var0, UUID var1, String var2, int var3) throws Exception {
      Moderation542.history(var0, var1, var2, var3);
   }

   static void entry(Object var0, UUID var1, String var2, long var3, int var5) throws Exception {
      Moderation542.entry(var0, var1, var2, var3, var5);
   }

   static void deleteEntry(Object var0, UUID var1, String var2, ModerationStore511.Penalty var3, int var4) throws Exception {
      Moderation542.deleteEntry(var0, var1, var2, var3, var4);
   }

   static String remaining(ModerationStore511.Penalty var0) {
      if (var0.expires() == 0L) {
         return "Permanent";
      }

      long var1 = Math.max(0L, (var0.expires() - System.currentTimeMillis() + 999L) / 1000L);
      return var1 == 0L ? "Abgelaufen" : Feed505.format(var1);
   }

   static void showPenalty(Object var0, ModerationStore511.Penalty var1) throws Exception {
      boolean var2 = var1.type().equals("WARN");
      call(
         var0,
         "sendTitle",
         var2 ? "§cDu wurdest ermahnt!" : "§cDu bist gestummt!",
         "§c" + ModerationRules511.display(var1) + (var2 ? "" : " §8(§e" + remaining(var1) + "§8)"),
         5,
         100,
         15
      );
      WarningAdvice621.extra(var0, var1);
   }

   static void kick(Object var0, ModerationStore511.Penalty var1) throws Exception {
      try {
         call(var0, "kick", component(ModerationRules511.screen(var1)));
      } catch (NoSuchMethodException var2) {
         call(var0, "kickPlayer", ModerationRules511.screen(var1));
      }
   }

   static void deliver(Object var0) throws Exception {
      if (Boolean.TRUE.equals(call(var0, "isOnline"))) {
         for (ModerationStore511.Notice var1 : store.notices(id(var0))) {
            msg(var0, var1.text());
            store.delivered(var1.id());
         }
      }
   }

   public static boolean canChat(Object var0) {
      if (store == null) {
         return true;
      }

      try {
         if (!Class.forName("org.bukkit.entity.Player").isInstance(var0)) {
            return true;
         }

         UUID var1 = id(var0);
         ModerationStore511.Penalty var2 = store.active(var1, "MUTE");
         if (var2 == null) {
            return true;
         }

         long var3 = System.currentTimeMillis();
         Long var5 = muteNotice.put(var1, var3);
         if (var5 == null || var3 - var5 > 1500L) {
            PlayerSystems479.later(() -> {
               try {
                  showPenalty(var0, var2);
               } catch (Exception var3x) {
                  PlayerSystems479.error(var3x);
               }
            });
         }

         return false;
      } catch (Exception var6) {
         PlayerSystems479.error(var6);
         return false;
      }
   }

   public static boolean command(Object var0, String var1, String[] var2) {
      return Moderation542.dispatch(var0, var1, var2);
   }

   interface Action {
      void run(Object var1) throws Exception;
   }
}
