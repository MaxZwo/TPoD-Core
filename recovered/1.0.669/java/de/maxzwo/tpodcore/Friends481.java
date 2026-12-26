package de.maxzwo.tpodcore;

import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ConcurrentHashMap;

public final class Friends481 {
   private static boolean eventsInstalled;
   private static Object plugin;
   private static Path file;
   private static volatile Properties data = new Properties();
   private static final int LIMIT = 20;
   private static final Set<UUID> rankLoads = ConcurrentHashMap.newKeySet();
   private static final Map<UUID, Friends481.Menu> menus = new HashMap<>();

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      return PlayerSystems479.call(var0, var1, var2);
   }

   private static Object stat(String var0, String var1, Object... var2) throws Exception {
      return PlayerSystems479.stat(var0, var1, var2);
   }

   private static UUID id(Object var0) throws Exception {
      return PlayerSystems479.id(var0);
   }

   private static String name(Object var0) throws Exception {
      return PlayerSystems479.name(var0);
   }

   private static void msg(Object var0, String var1) {
      PlayerSystems479.msg(var0, var1);
   }

   private static String edge(UUID var0, UUID var1) {
      return var0.toString().compareTo(var1.toString()) < 0 ? "friend." + var0 + "." + var1 : "friend." + var1 + "." + var0;
   }

   private static String request(UUID var0, UUID var1) {
      return "request." + var0 + "." + var1;
   }

   public static List<UUID> friendsOf(UUID var0) {
      return friends(var0);
   }

   public static String knownName(UUID var0) {
      return data.getProperty("name." + var0, "");
   }

   public static String knownColor(UUID var0) {
      return data.getProperty("color." + var0, "§9");
   }

   public static boolean areFriends(UUID var0, UUID var1) {
      return data.containsKey(edge(var0, var1));
   }

   private static void remember(Object var0) throws Exception {
      data.setProperty("name." + id(var0), name(var0));
      data.setProperty("color." + id(var0), PlayerSystems479.simple(var0).replace(name(var0), ""));
      if (!Boolean.TRUE.equals(call(var0, "isOnline")) && !data.containsKey("seen." + id(var0))) {
         try {
            Object var1 = call(var0, "getLastPlayed");
            data.setProperty("seen." + id(var0), String.valueOf(((Number)var1).longValue()));
         } catch (Exception var2) {
         }
      }
   }

   private static void rankColor(UUID var0, Object var1) throws Exception {
      if (var1 != null) {
         String var2 = PlayerSystems479.normalize(String.valueOf(call(var1, "getPrimaryGroup")));
         String var3 = RankColor446.color(var2);
         data.setProperty("color." + var0, var3);

         for (Friends481.Menu var4 : new ArrayList<>(menus.values())) {
            int var6 = var4.selected != null ? (var4.selected.equals(var0) ? 2 : -1) : var4.entries.indexOf(var0);
            if (var6 >= 0) {
               Object var7 = call(var4.inventory, "getItem", var6);
               if (var7 != null) {
                  Object var8 = call(var7, "getItemMeta");
                  call(var8, "setDisplayName", var3 + data.getProperty("name." + var0, "Spieler"));
                  call(var7, "setItemMeta", var8);
               }
            }
         }
      }
   }

   private static void refreshRank(UUID var0) {
      try {
         Object var1 = call(RankCommands.lp(), "getUserManager");
         Object var2 = call(var1, "getUser", var0);
         if (var2 != null) {
            rankColor(var0, var2);
            return;
         }

         if (!rankLoads.add(var0)) {
            return;
         }

         if (call(var1, "loadUser", var0) instanceof CompletionStage var4) {
            var4.whenComplete((var1x, var2x) -> {
               try {
                  PlayerSystems479.later(() -> {
                     try {
                        if (var2x == null) {
                           rankColor(var0, var1x);
                        }
                     } catch (Exception var6) {
                     } finally {
                        rankLoads.remove(var0);
                     }
                  });
               } catch (Exception var3) {
                  rankLoads.remove(var0);
               }
            });
         } else {
            rankLoads.remove(var0);
         }
      } catch (Exception var5) {
         rankLoads.remove(var0);
      }
   }

   private static String label(UUID var0) {
      return data.getProperty("color." + var0, "§7") + data.getProperty("name." + var0, "Spieler");
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private static void commit(Properties var0) throws Exception {
      try {
         Files.createDirectories(file.getParent());
         Path var1 = Files.createTempFile(file.getParent(), "friends-", ".tmp");

         try {
            Throwable var2 = null;
            Object var3 = null;

            try {
               OutputStream var4 = Files.newOutputStream(var1);

               try {
                  data.store(var4, "TPoD friendships, requests and known players");
               } finally {
                  if (var4 != null) {
                     var4.close();
                  }
               }
            } catch (Throwable var23) {
               if (var2 == null) {
                  var2 = var23;
               } else if (var2 != var23) {
                  var2.addSuppressed(var23);
               }

               throw var2;
            }

            try {
               Files.move(var1, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException var21) {
               Files.move(var1, file, StandardCopyOption.REPLACE_EXISTING);
            }
         } finally {
            Files.deleteIfExists(var1);
         }
      } catch (Exception var25) {
         data = var0;
         throw var25;
      }
   }

   private static Properties backup() {
      return (Properties)data.clone();
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static void install(Object var0) throws Exception {
      plugin = var0;
      file = ((File)call(var0, "getDataFolder")).toPath().resolve("friends.properties");
      data = new Properties();
      if (Files.exists(file)) {
         Throwable var1 = null;
         Object var2 = null;

         try {
            InputStream var3 = Files.newInputStream(file);

            try {
               data.load(var3);
            } finally {
               if (var3 != null) {
                  var3.close();
               }
            }
         } catch (Throwable var9) {
            if (var1 == null) {
               var1 = var9;
            } else if (var1 != var9) {
               var1.addSuppressed(var9);
            }

            throw var1;
         }
      }

      FriendPresentation483.install(var0);
      ProfileActions478.setFriendshipProvider(Friends481::areFriends);
      Object var10 = call(var0, "getCommand", "friend");
      call(
         var10,
         "setExecutor",
         PlayerSystems479.proxy(
            "org.bukkit.command.CommandExecutor",
            (var0x, var1x, var2x) -> var1x.getName().equals("onCommand")
               ? command(var2x[0], (String[])var2x[3])
               : PlayerSystems479.objectMethod(var0x, var1x, var2x)
         )
      );
      call(
         var10,
         "setTabCompleter",
         PlayerSystems479.proxy(
            "org.bukkit.command.TabCompleter",
            (var0x, var1x, var2x) -> !var1x.getName().equals("onTabComplete")
               ? PlayerSystems479.objectMethod(var0x, var1x, var2x)
               : tabs(var2x[0], (String[])var2x[3])
         )
      );
      if (!eventsInstalled) {
         eventsInstalled = true;
         PlayerSystems479.event("org.bukkit.event.inventory.InventoryClickEvent", Friends481::click);
         PlayerSystems479.event("org.bukkit.event.inventory.InventoryDragEvent", var0x -> {
            try {
               Object var1x = call(var0x, "getWhoClicked");
               Friends481.Menu var2x = menus.get(id(var1x));
               if (var2x != null && call(call(var0x, "getView"), "getTopInventory") == var2x.inventory) {
                  call(var0x, "setCancelled", true);
               }
            } catch (Exception var3x) {
               PlayerSystems479.error(var3x);
            }
         });
         PlayerSystems479.event("org.bukkit.event.inventory.InventoryCloseEvent", var0x -> {
            try {
               Object var1x = call(var0x, "getPlayer");
               Friends481.Menu var2x = menus.get(id(var1x));
               if (var2x != null && call(var0x, "getInventory") == var2x.inventory) {
                  menus.remove(id(var1x));
               }
            } catch (Exception var3x) {
               PlayerSystems479.error(var3x);
            }
         });
         PlayerSystems479.event("org.bukkit.event.player.PlayerJoinEvent", var0x -> presence(var0x, true));
         PlayerSystems479.event("org.bukkit.event.player.PlayerQuitEvent", var0x -> presence(var0x, false));
      }
   }

   private static List<UUID> friends(UUID var0) {
      ArrayList var1 = new ArrayList();

      for (String var2 : data.stringPropertyNames()) {
         if (var2.startsWith("friend.")) {
            String[] var4 = var2.split("\\.");
            if (var4.length == 3) {
               if (var4[1].equals(var0.toString())) {
                  var1.add(UUID.fromString(var4[2]));
               } else if (var4[2].equals(var0.toString())) {
                  var1.add(UUID.fromString(var4[1]));
               }
            }
         }
      }

      return var1;
   }

   private static List<UUID> requests(UUID var0, boolean var1) {
      ArrayList var2 = new ArrayList();

      for (String var3 : data.stringPropertyNames()) {
         if (var3.startsWith("request.")) {
            String[] var5 = var3.split("\\.");
            if (var5.length == 3 && var5[var1 ? 1 : 2].equals(var0.toString())) {
               var2.add(UUID.fromString(var5[var1 ? 2 : 1]));
            }
         }
      }

      return var2;
   }

   private static Object online(UUID var0) throws Exception {
      for (Object var1 : (Collection)stat("org.bukkit.Bukkit", "getOnlinePlayers")) {
         if (var0.equals(id(var1)) && Boolean.TRUE.equals(call(var1, "isOnline"))) {
            return var1;
         }
      }

      return null;
   }

   private static Object target(String var0) throws Exception {
      return var0.matches("[A-Za-z0-9_]{1,16}") ? PlayerSystems479.known(var0) : null;
   }

   private static boolean command(Object var0, String[] var1) {
      try {
         if (!Class.forName("org.bukkit.entity.Player").isInstance(var0)) {
            msg(var0, "&cDieser Befehl ist nur im Spiel verfügbar.");
            return true;
         }

         UUID var2 = id(var0);
         String var3 = var1.length == 0 ? "help" : var1[0].toLowerCase(Locale.ROOT);
         if (var1.length == 1 && var3.strip().equals("help")) {
            help(var0);
            return true;
         }

         if (var1.length == 0) {
            PlayerSystems479.later(() -> {
               try {
                  if (Boolean.TRUE.equals(call(var0, "isOnline"))) {
                     open(var0, 1);
                  }
               } catch (Exception var2x) {
                  PlayerSystems479.error(var2x);
                  msg(var0, "&cDas Freundemenü konnte nicht geöffnet werden.");
               }
            });
            return true;
         }

         if (var1.length == 1 && var3.equals("requested")) {
            showRequests(var0, true);
            return true;
         }

         if (var1.length == 1 && var3.equals("requests")) {
            showRequests(var0, false);
            return true;
         }

         if (var1.length == 1 && (var3.equals("list") || var3.equals("online"))) {
            showList(var0, var3.equals("online"));
            return true;
         }

         if (var1.length != 2 || !Set.of("add", "revoke", "accept", "deny", "remove").contains(var3)) {
            help(var0);
            return true;
         }

         Object var4 = target(var1[1]);
         if (var4 == null) {
            msg(var0, "&cDieser Spieler existiert nicht auf unserem Netzwerk.");
            return true;
         }

         UUID var5 = id(var4);
         if (var2.equals(var5)) {
            msg(var0, "&cDas ergibt doch kein Sinn!");
            return true;
         }

         Properties var6 = backup();
         remember(var0);
         remember(var4);
         Object var7 = Staff523.visible(online(var5), var0);
         if ((var3.equals("add") || var3.equals("accept")) && var7 == null) {
            msg(var0, "&cDieser Spieler ist nicht online.");
            return true;
         }

         String var8 = var3;
         switch (var3.hashCode()) {
            case -1423461112:
               if (var8.equals("accept")) {
                  if (!data.containsKey(request(var5, var2))) {
                     msg(var0, "&cVon diesem Spieler liegt keine Freundschaftsanfrage vor.");
                     return true;
                  }

                  if (!space(var0, var4)) {
                     return true;
                  }

                  data.remove(request(var5, var2));
                  data.remove(request(var2, var5));
                  data.setProperty(edge(var2, var5), Long.toString(System.currentTimeMillis()));
                  commit(var6);
                  msg(var0, "\n&8► &aDu bist jetzt mit " + label(var5) + " &abefreundet!\n");
                  if (var7 != null) {
                     msg(var7, "\n&8► &aDer Spieler " + label(var2) + " &ahat deine Freundschaftsanfrage angenommen.\n");
                  }
               }
               break;
            case -934610812:
               if (var8.equals("remove")) {
                  if (!areFriends(var2, var5)) {
                     msg(var0, "&cIhr seid nicht befreundet.");
                     return true;
                  }

                  confirm(var0, var5, 1, 1);
                  return true;
               }
               break;
            case -934343034:
               if (var8.equals("revoke")) {
                  if (!data.containsKey(request(var2, var5))) {
                     msg(var0, "&cDu hast diesem Spieler keine offene Anfrage gesendet.");
                     return true;
                  }

                  data.remove(request(var2, var5));
                  commit(var6);
                  msg(var0, "\n&8► &eFreundschaftsanfrage zurückgezogen &8» " + label(var5) + "\n");
               }
               break;
            case 96417:
               if (var8.equals("add")) {
                  if (!Settings503.friendRequest(var0, var4)) {
                     return true;
                  }

                  if (areFriends(var2, var5)) {
                     msg(var0, "&cIhr seid bereits befreundet.");
                     return true;
                  }

                  if (data.containsKey(request(var2, var5))) {
                     msg(var0, "&cDu hast diesem Spieler bereits eine Freundschaftsanfrage gesendet.");
                     return true;
                  }

                  if (requests(var2, true).size() >= 20) {
                     msg(var0, "&cDu kannst höchstens 20 offene Freundschaftsanfragen haben.");
                     return true;
                  }

                  if (!space(var0, var4)) {
                     return true;
                  }

                  data.setProperty(request(var2, var5), Long.toString(System.currentTimeMillis()));
                  commit(var6);
                  msg(var0, "\n&8► &eFreundschaftsanfrage gesendet &8» " + label(var5) + "\n");
                  if (var7 != null) {
                     Object var9 = RankCommands.component("\n§8► §eDer Spieler " + label(var2) + " §emöchte mit dir befreundet sein.\n   ");
                     Object var10 = action("&7<&aannehmen&7>", "/friend accept " + name(var0));
                     Object var11 = action(" &7<&cablehnen&7>", "/friend deny " + name(var0));
                     call(var7, "sendMessage", call(call(call(var9, "append", var10), "append", var11), "append", RankCommands.component("\n")));
                  }
               }
               break;
            case 3079692:
               if (var8.equals("deny")) {
                  if (!data.containsKey(request(var5, var2))) {
                     msg(var0, "&cVon diesem Spieler liegt keine Freundschaftsanfrage vor.");
                     return true;
                  }

                  data.remove(request(var5, var2));
                  commit(var6);
                  msg(var0, "\n&8► &cFreundschaftsanfrage abgelehnt &8» " + label(var5) + "\n");
               }
         }
      } catch (Exception var12) {
         PlayerSystems479.error(var12);
         msg(var0, "&cDie Freundesaktion konnte nicht gespeichert werden.");
      }

      return true;
   }

   private static Object action(String var0, String var1) throws Exception {
      String var2 = var1.startsWith("/friend accept ") ? "anzunehmen" : (var1.startsWith("/friend deny ") ? "abzulehnen" : "zurückzuziehen");
      Object var3 = call(RankCommands.component(var0.replace('&', '§')), "clickEvent", stat("net.kyori.adventure.text.event.ClickEvent", "runCommand", var1));
      return call(
         var3,
         "hoverEvent",
         stat("net.kyori.adventure.text.event.HoverEvent", "showText", RankCommands.component("§b§oKlicke hier, um die Freundschaftsanfrage " + var2 + "."))
      );
   }

   private static void help(Object var0) {
      StringBuilder var1 = new StringBuilder("&8━━━━━ &eFriend &8━━━━━");

      for (String var2 : List.of(
         "help", "add (Spieler)", "revoke (Spieler)", "requested", "accept (Spieler)", "deny (Spieler)", "requests", "remove (Spieler)", "list", "online"
      )) {
         var1.append("\n&e• &7/friend ").append(var2);
      }

      msg(var0, var1.toString());
   }

   private static void showRequests(Object var0, boolean var1) throws Exception {
      List var2 = requests(id(var0), var1);
      msg(var0, (var1 ? "&bGesendete Freundschaftsanfragen &8<&7" + var2.size() + "/20" : "&aFreundschaftsanfragen &8<&7" + var2.size()) + "&8>");
      if (var2.isEmpty()) {
         msg(var0, " &7Keine offenen Anfragen ◕︵◕");
      } else {
         for (UUID var3 : var2) {
            String var5 = data.getProperty("name." + var3, "Spieler");
            Object var6 = RankCommands.component(" " + label(var3) + " ");
            if (var1) {
               var6 = call(var6, "append", action("&7<&cZurückziehen&7>", "/friend revoke " + var5));
            } else {
               var6 = call(
                  call(var6, "append", action("&7<&aannehmen&7>", "/friend accept " + var5)), "append", action(" &7<&cablehnen&7>", "/friend deny " + var5)
               );
            }

            call(var0, "sendMessage", var6);
         }
      }
   }

   private static void showList(Object var0, boolean var1) throws Exception {
      List var2 = friends(id(var0));
      var2.sort(Comparator.comparing(var0x -> data.getProperty("name." + var0x, ""), String.CASE_INSENSITIVE_ORDER));
      StringBuilder var3 = new StringBuilder(var1 ? "&eOnline Freunde" : "&eFreunde");
      int var4 = 0;

      for (UUID var5 : var2) {
         boolean var7 = Staff523.visible(online(var5), var0) != null;
         if (!var1 || var7) {
            var3.append("\n &8• ").append(label(var5)).append(var7 ? " &8» &aOnline" : " &8» &cOffline");
            var4++;
         }
      }

      msg(var0, var3.insert(var1 ? "&eOnline Freunde".length() : "&eFreunde".length(), " &8<&e" + var4 + "&8>").toString());
   }

   private static String date(long var0) {
      return DateTimeFormatter.ofPattern("dd.MM.yyyy, HH:mm 'Uhr'", Locale.GERMAN).withZone(ZoneId.of("Europe/Berlin")).format(Instant.ofEpochMilli(var0));
   }

   private static String last(UUID var0) {
      long var1 = Long.parseLong(data.getProperty("seen." + var0, "0"));
      if (var1 == 0L) {
         try {
            Object var3 = stat("org.bukkit.Bukkit", "getOfflinePlayer", var0);
            var1 = ((Number)call(var3, "getLastPlayed")).longValue();
         } catch (Exception var4) {
         }
      }

      if (var1 == 0L) {
         return "-/-";
      }

      ZonedDateTime var5 = Instant.ofEpochMilli(var1).atZone(ZoneId.of("Europe/Berlin"));
      return var5.toLocalDate().equals(LocalDate.now(ZoneId.of("Europe/Berlin")))
         ? "Heute, " + var5.format(DateTimeFormatter.ofPattern("HH:mm 'Uhr'"))
         : date(var1);
   }

   private static String world(Object param0) throws Exception {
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
      // 08: invokestatic de/maxzwo/tpodcore/Friends481.call (Ljava/lang/Object;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/Object;
      // 0b: ldc_w "getName"
      // 0e: bipush 0
      // 0f: anewarray 4
      // 12: invokestatic de/maxzwo/tpodcore/Friends481.call (Ljava/lang/Object;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/Object;
      // 15: invokestatic java/lang/String.valueOf (Ljava/lang/Object;)Ljava/lang/String;
      // 18: astore 1
      // 19: aload 1
      // 1a: getstatic java/util/Locale.ROOT Ljava/util/Locale;
      // 1d: invokevirtual java/lang/String.toLowerCase (Ljava/util/Locale;)Ljava/lang/String;
      // 20: dup
      // 21: astore 2
      // 22: invokevirtual java/lang/String.hashCode ()I
      // 25: lookupswitch 194 7 -625860390 67 111402 80 3234110 93 94445633 106 103144406 119 583756808 132 2022478315 145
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

   private static Object item(String var0, String var1, List<String> var2, Object var3) throws Exception {
      Class var4 = Class.forName("org.bukkit.Material");
      Enum var5 = Enum.valueOf(var4, var0);
      Object var6 = Class.forName("org.bukkit.inventory.ItemStack").getConstructor(var4).newInstance(var5);
      Object var7 = call(var6, "getItemMeta");
      call(var7, "setDisplayName", var1.replace('&', '§'));
      ArrayList var8 = new ArrayList();

      for (String var9 : var2) {
         var8.add(var9.replace('&', '§'));
      }

      call(var7, "setLore", var8);
      if (var3 != null) {
         call(var7, "setOwningPlayer", var3);
      }

      if (var1.equals(" ")) {
         call(var7, "setHideTooltip", true);
      }

      call(var6, "setItemMeta", var7);
      return GuiSkin490.icon(var6, "Friends481", -1);
   }

   private static void open(Object var0, int var1) throws Exception {
      List var2 = friends(id(var0));
      HashSet var3 = new HashSet();

      for (UUID var4 : var2) {
         if (Staff523.visible(online(var4), var0) != null) {
            var3.add(var4);
         }
      }

      var2.sort(
         Comparator.<UUID, Boolean>comparing(var1x -> !var3.contains(var1x))
            .thenComparing(var0x -> data.getProperty("name." + var0x, ""), String.CASE_INSENSITIVE_ORDER)
      );
      int var15 = Math.max(1, (var2.size() + 35) / 36);
      var1 = Math.max(1, Math.min(var1, var15));
      Object[] var16 = new Object[1];
      Object var6 = PlayerSystems479.proxy(
         "org.bukkit.inventory.InventoryHolder",
         (var1x, var2x, var3x) -> var2x.getName().equals("getInventory") ? var16[0] : PlayerSystems479.objectMethod(var1x, var2x, var3x)
      );
      Object var7 = stat("org.bukkit.Bukkit", "createInventory", var6, 54, RankCommands.component("§e§lFreunde §8<§e" + var2.size() + "§8>"));
      var16[0] = var7;
      int var8 = (var1 - 1) * 36;
      ArrayList var9 = new ArrayList();

      for (int var10 = var8; var10 < Math.min(var8 + 36, var2.size()); var10++) {
         UUID var11 = (UUID)var2.get(var10);
         refreshRank(var11);
         call(var7, "setItem", var10 - var8, friendHead(var0, var11));
         var9.add(var11);
      }

      Object var17 = item("YELLOW_STAINED_GLASS_PANE", " ", List.of(), null);

      for (int var18 = 36; var18 < 45; var18++) {
         call(var7, "setItem", var18, var17);
      }

      int var19 = requests(id(var0), false).size();
      int var12 = requests(id(var0), true).size();
      call(
         var7,
         "setItem",
         48,
         item(
            "HOPPER",
            "&aFreundschaftsanfragen &8<" + (var19 == 0 ? "&c" : "&a") + var19 + "&8>",
            var19 == 0 ? List.of(" &7Keine neuen Anfragen ◕︵◕") : List.of(" &7Klicke, um deine Anfragen anzusehen."),
            null
         )
      );
      call(
         var7,
         "setItem",
         50,
         item("ARROW", "&bGesendete Anfragen &8<&b" + var12 + "&8>", List.of(" &8► &fKlicke, um deine offenen", "   &fAnfragen zu verwalten."), null)
      );
      if (var1 > 1) {
         call(var7, "setItem", 45, item("ARROW", "&eZurück zur " + (var1 - 1) + ". Seite", List.of(), null));
      }

      if (var1 < var15) {
         call(var7, "setItem", 53, item("ARROW", "&eZur " + (var1 + 1) + ". Seite", List.of(), null));
      }

      Friends481.Menu var13 = new Friends481.Menu(var7, var1, var9, null, 0);
      menus.put(id(var0), var13);
      call(var0, "openInventory", var7);
   }

   private static Object friendHead(Object var0, UUID var1) throws Exception {
      Object var2 = Staff523.visible(online(var1), var0);
      ArrayList var3 = new ArrayList();
      if (var2 == null) {
         var3.add(" &8• &cOffline &8<&7&o" + last(var1) + "&8>");
      } else {
         var3.add(" &8• &aOnline &8<&e" + world(var2) + "&8>");
      }

      var3.add("");
      var3.add(" &8• &7&oBefreundet seit:");
      var3.add("  &8▸ &e" + date(Long.parseLong(data.getProperty(edge(id(var0), var1), "0"))));
      Object var4 = var2;
      if (var4 == null && Settings503.on(var0, "offline-skin")) {
         var4 = stat("org.bukkit.Bukkit", "getOfflinePlayer", var1);
      }

      return item(
         var2 == null && !Settings503.on(var0, "offline-skin") ? "SKELETON_SKULL" : "PLAYER_HEAD",
         var2 == null ? label(var1) : PlayerSystems479.simple(var2),
         var3,
         var4
      );
   }

   private static void detail(Object var0, UUID var1, int var2) throws Exception {
      if (!areFriends(id(var0), var1)) {
         open(var0, var2);
      } else {
         refreshRank(var1);
         Object[] var3 = new Object[1];
         Object var4 = PlayerSystems479.proxy(
            "org.bukkit.inventory.InventoryHolder",
            (var1x, var2x, var3x) -> var2x.getName().equals("getInventory") ? var3[0] : PlayerSystems479.objectMethod(var1x, var2x, var3x)
         );
         Enum var5 = Enum.valueOf((Class<Enum>)Class.forName("org.bukkit.event.inventory.InventoryType"), "HOPPER");
         Object var6 = stat("org.bukkit.Bukkit", "createInventory", var4, var5, RankCommands.component("§eFreund §8▸ " + label(var1)));
         var3[0] = var6;
         call(var6, "setItem", 0, item("SPRUCE_DOOR", "&cZurück zur Übersicht", List.of(), null));
         call(var6, "setItem", 2, friendHead(var0, var1));
         call(
            var6,
            "setItem",
            4,
            item("LAVA_BUCKET", "&cFreundschaft kündigen", List.of(" &8► &7Klicke, um die Freundschaft", "   &7mit " + label(var1) + " &7zu beenden."), null)
         );
         menus.put(id(var0), new Friends481.Menu(var6, var2, List.of(var1), var1, 0));
         call(var0, "openInventory", var6);
      }
   }

   private static boolean space(Object var0, Object var1) throws Exception {
      for (Object var2 : List.of(var0, var1)) {
         int var4 = RankRules485.friendLimit(var2);
         if (var4 >= 0 && friends(id(var2)).size() >= var4) {
            msg(
               var0,
               id(var2).equals(id(var0)) ? "&cDu hast dein Freundeslimit erreicht. &8<&e" + var4 + "&8>" : "&cDieser Spieler hat sein Freundeslimit erreicht."
            );
            return false;
         }
      }

      return true;
   }

   private static void confirm(Object var0, UUID var1, int var2, int var3) throws Exception {
      if (!areFriends(id(var0), var1)) {
         open(var0, var2);
      } else {
         Object[] var4 = new Object[1];
         Object var5 = PlayerSystems479.proxy(
            "org.bukkit.inventory.InventoryHolder",
            (var1x, var2x, var3x) -> var2x.getName().equals("getInventory") ? var4[0] : PlayerSystems479.objectMethod(var1x, var2x, var3x)
         );
         Enum var6 = Enum.valueOf((Class<Enum>)Class.forName("org.bukkit.event.inventory.InventoryType"), "HOPPER");
         Object var7 = stat("org.bukkit.Bukkit", "createInventory", var5, var6, RankCommands.component("§c         Freund Löschen?"));
         var4[0] = var7;
         call(var7, "setItem", 0, item("RED_DYE", "&cAbbrechen", List.of(), null));
         call(var7, "setItem", 2, friendHead(var0, var1));
         call(
            var7,
            "setItem",
            4,
            item(
               "GREEN_DYE",
               "&cFreund löschen",
               List.of(" &8▸ &fWenn du hier klickst, wird", "   " + label(var1) + " &fvon deiner", "   &fFreundesliste gelöscht."),
               null
            )
         );
         menus.put(id(var0), new Friends481.Menu(var7, var2, List.of(var1), var1, var3));
         call(var0, "openInventory", var7);
      }
   }

   private static void removeFriend(Object var0, UUID var1, int var2) throws Exception {
      UUID var3 = id(var0);
      if (!areFriends(var3, var1)) {
         open(var0, var2);
      } else {
         Properties var4 = backup();
         data.remove(edge(var3, var1));
         commit(var4);
         msg(var0, "\n&8► &cFreundschaft gekündigt &8» " + label(var1) + "\n");
         Object var5 = online(var1);
         if (var5 != null) {
            msg(var5, "\n&8► " + label(var3) + " &chat die Freundschaft gekündigt. ◕︵◕\n");
         }

         Sounds485.play(var0, "delete");
         open(var0, var2);
      }
   }

   private static void click(Object var0) {
      try {
         Object var1 = call(var0, "getWhoClicked");
         Friends481.Menu var2 = menus.get(id(var1));
         if (var2 == null || call(call(var0, "getView"), "getTopInventory") != var2.inventory) {
            return;
         }

         call(var0, "setCancelled", true);
         String var3 = String.valueOf(call(var0, "getClick"));
         if (!var3.equals("LEFT") && !var3.equals("RIGHT")) {
            return;
         }

         int var4 = ((Number)call(var0, "getRawSlot")).intValue();
         PlayerSystems479.later(() -> {
            try {
               if (menus.get(id(var1)) != var2) {
                  return;
               }

               if (var2.selected != null) {
                  if (var2.confirmation > 0) {
                     if (var4 == 0) {
                        detail(var1, var2.selected, var2.page);
                     } else if (var4 == 4) {
                        removeFriend(var1, var2.selected, var2.page);
                     }

                     return;
                  }

                  if (var4 == 0) {
                     open(var1, var2.page);
                  } else if (var4 != 2 && var4 == 4) {
                     confirm(var1, var2.selected, var2.page, 1);
                  }

                  return;
               }

               if (var4 >= 0 && var4 < var2.entries.size()) {
                  detail(var1, var2.entries.get(var4), var2.page);
                  Sounds485.play(var1, "open");
               } else if (var4 == 45 && var2.page > 1) {
                  Sounds485.play(var1, "page");
                  open(var1, var2.page - 1);
               } else if (var4 == 53 && friends(id(var1)).size() > var2.page * 36) {
                  Sounds485.play(var1, "page");
                  open(var1, var2.page + 1);
               } else if (var4 == 48 || var4 == 50) {
                  if (requests(id(var1), var4 == 50).isEmpty()) {
                     call(var1, "playSound", call(var1, "getLocation"), "minecraft:entity.villager.no", 1.0F, 1.0F);
                     return;
                  }

                  call(var1, "closeInventory");
                  showRequests(var1, var4 == 50);
               }
            } catch (Exception var4x) {
               PlayerSystems479.error(var4x);
               msg(var1, "&cDie Aktion konnte nicht gespeichert werden. Bitte versuche es erneut.");
               Sounds485.play(var1, "cancel");
            }
         });
      } catch (Exception var5) {
         PlayerSystems479.error(var5);
      }
   }

   private static List<String> tabs(Object var0, String[] var1) throws Exception {
      ArrayList var2 = new ArrayList();
      if (var1.length == 1) {
         var2.addAll(List.of("help", "add", "revoke", "requested", "accept", "deny", "requests", "remove", "list", "online"));
      } else if (var1.length == 2 && !var1[0].equalsIgnoreCase("add") && !var1[0].equalsIgnoreCase("accept")) {
         for (Object var3 : PlayerSystems479.known.values()) {
            if (call(var3, "getName") != null) {
               var2.add(name(var3));
            }
         }
      }

      if (var1.length == 2) {
         for (Object var5 : (Collection)stat("org.bukkit.Bukkit", "getOnlinePlayers")) {
            var2.add(name(var5));
         }
      }

      String var6 = var1.length == 0 ? "" : var1[var1.length - 1].toLowerCase(Locale.ROOT);
      var2.removeIf(var1x -> !var1x.toLowerCase(Locale.ROOT).startsWith(var6));
      return new ArrayList<>(new TreeSet<>(var2));
   }

   private static void presence(Object var0, boolean var1) {
      if (Staff523.presenceAllowed(var0)) {
         try {
            Object var2 = call(var0, "getPlayer");
            Properties var3 = backup();
            remember(var2);
            if (!var1) {
               data.setProperty("seen." + id(var2), Long.toString(System.currentTimeMillis()));
            }

            commit(var3);
            menus.remove(id(var2));

            for (UUID var4 : friends(id(var2))) {
               Object var6 = online(var4);
               if (var6 != null && Settings503.on(var6, "friend-notices")) {
                  msg(
                     var6,
                     "&8► "
                        + (Settings503.on(var6, "friend-chat") ? FriendPresentation483.badge(var6, var2) : "")
                        + PlayerSystems479.simple(var2)
                        + (var1 ? " &8» &aOnline" : " &8» &cOffline")
                  );
               }
            }

            if (var1 && !requests(id(var2), false).isEmpty()) {
               msg(var2, "&8► &aDu hast &e" + requests(id(var2), false).size() + " &aoffene Freundschaftsanfragen. &7/friend requests");
            }
         } catch (Exception var7) {
            PlayerSystems479.error(var7);
         }
      }
   }

   private record Menu(Object inventory, int page, List<UUID> entries, UUID selected, int confirmation) {
   }
}
