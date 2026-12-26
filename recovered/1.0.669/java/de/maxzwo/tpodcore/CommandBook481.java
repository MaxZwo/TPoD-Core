package de.maxzwo.tpodcore;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class CommandBook481 {
   private static Object plugin;
   private static final Map<String, String> GERMAN = Map.ofEntries(
      Map.entry("adminmuenzen", "adminmünzen"),
      Map.entry("adminmoebeltokens", "adminmöbeltokens"),
      Map.entry("muenzen", "münzen"),
      Map.entry("command", "befehle"),
      Map.entry("trade", "handel"),
      Map.entry("friend", "friend"),
      Map.entry("profil", "profil"),
      Map.entry("spielzeit", "playtime"),
      Map.entry("chatcolores", "chatfarben"),
      Map.entry("cooldowns", "cooldowns"),
      Map.entry("skull", "kopf"),
      Map.entry("skullvalue", "kopfvalue"),
      Map.entry("admininvsee", "admininventar"),
      Map.entry("rank", "rang"),
      Map.entry("adminrank", "adminrang"),
      Map.entry("handelchat", "handelschat")
   );
   private static final Map<String, String> ENGLISH = Map.ofEntries(
      Map.entry("command", "commands"),
      Map.entry("trade", "trade"),
      Map.entry("friend", "friend"),
      Map.entry("profil", "profile"),
      Map.entry("spielzeit", "playtime"),
      Map.entry("chatcolores", "chatcolors"),
      Map.entry("skull", "head"),
      Map.entry("skullvalue", "headvalue"),
      Map.entry("rank", "rank"),
      Map.entry("adminrank", "adminrank"),
      Map.entry("handelchat", "tradechat"),
      Map.entry("plotwelt", "plotworld"),
      Map.entry("farmwelt", "farmworld"),
      Map.entry("regeln", "rules"),
      Map.entry("adminweltreset", "adminworldreset"),
      Map.entry("adminserverneustart", "adminrestart"),
      Map.entry("adminmuenzen", "admincoins"),
      Map.entry("admintp-taler", "admintptokens"),
      Map.entry("adminmoebeltokens", "adminfurnituretokens"),
      Map.entry("befehleregelnreload", "commandsreload")
   );

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      return PlayerSystems479.call(var0, var1, var2);
   }

   private static Object stat(String var0, String var1, Object... var2) throws Exception {
      return PlayerSystems479.stat(var0, var1, var2);
   }

   public static void install(Object var0) throws Exception {
      plugin = var0;
      CommandCatalog507.install(var0);

      for (String var1 : List.of(
         "plotwelt",
         "farmwelt",
         "regeln",
         "adminweltreset",
         "adminserverneustart",
         "adminmuenzen",
         "admintp-taler",
         "adminmoebeltokens",
         "befehleregelnreload",
         "spielzeit",
         "msg"
      )) {
         Object var3 = call(var0, "getCommand", var1);
         if (var3 != null) {
            Object var4 = call(var3, "getExecutor");
            if (var4 != null) {
               call(
                  var3,
                  "setExecutor",
                  PlayerSystems479.proxy(
                     "org.bukkit.command.CommandExecutor",
                     (var2, var3x, var4x) -> {
                        if (!var3x.getName().equals("onCommand")) {
                           return PlayerSystems479.objectMethod(var2, var3x, var4x);
                        }

                        Object[] var5x = (Object[])var4x.clone();
                        if (String.valueOf(var4x[2]).equalsIgnoreCase(CommandNames499.name(var1))
                           || Set.of("msg", "spielzeit").contains(var1)
                           || String.valueOf(var4x[2]).equalsIgnoreCase(ENGLISH.get(var1))) {
                           var5x[2] = var1;
                        }

                        return call(var4, "onCommand", var5x);
                     }
                  )
               );
            }
         }
      }

      Object var5 = call(var0, "getCommand", "command");
      call(var5, "setExecutor", PlayerSystems479.proxy("org.bukkit.command.CommandExecutor", (var0x, var1x, var2) -> {
         if (!var1x.getName().equals("onCommand")) {
            return PlayerSystems479.objectMethod(var0x, var1x, var2);
         }

         Object var3x = var2[0];
         if (!Class.forName("org.bukkit.entity.Player").isInstance(var3x)) {
            PlayerSystems479.msg(var3x, "&cDieser Befehl ist nur im Spiel verfügbar.");
            return true;
         }

         try {
            String[] var4x = (String[])var2[3];
            if (var4x.length >= 2 && var4x[0].equalsIgnoreCase("info")) {
               CommandCatalog507.info(var3x, String.join(" ", Arrays.copyOfRange(var4x, 1, var4x.length)));
               return true;
            }

            int var5x = var4x.length == 1 && var4x[0].matches("[0-9]{1,3}") ? Math.max(1, Integer.parseInt(var4x[0])) : 1;
            open(var3x, var5x);
         } catch (Exception var6) {
            PlayerSystems479.error(var6);
            PlayerSystems479.msg(var3x, "&cDas Befehlsbuch konnte nicht geöffnet werden.");
         }

         return true;
      }));
   }

   public static int minimum(String var0) {
      int var1 = CommandCatalog507.minimum(var0);
      if (var1 >= 0) {
         return var1;
      } else if (var0.equals("glow")) {
         return 2;
      } else {
         return var0.equals("nightvision") ? 3 : RankRules485.minimum(var0, fallbackMinimum(var0));
      }
   }

   public static int fallbackMinimum(String var0) {
      if (var0.equals("config")) {
         return 0;
      } else if (Set.of("feed", "repair", "anvil", "workbench", "wb", "stonecutter", "smithingtable", "glow").contains(var0)) {
         return 1;
      } else if (Set.of("sit", "hat", "fly").contains(var0)) {
         return 2;
      } else if (Set.of("nightvision", "nachtsicht", "playersit").contains(var0)) {
         return 3;
      } else if (Set.of("tp", "vanish").contains(var0)) {
         return 7;
      } else if (Set.of("history", "mute", "unmute", "ban", "unban").contains(var0)) {
         return 8;
      } else if (var0.equals("sign flower")) {
         return 8;
      } else if (var0.equals("sign remove")) {
         return 13;
      } else if (var0.startsWith("admin")
         || Set.of(
               "plugins",
               "config",
               "rtpsystem",
               "fahrstuhl",
               "modify",
               "gamemode",
               "gm",
               "clearlag",
               "tpodcore",
               "befehleregelnreload",
               "auctionexpired",
               "tpodcorepvpjoin",
               "afkadmin",
               "op",
               "deop",
               "ban",
               "banip",
               "ban-ip",
               "pardon",
               "pardon-ip",
               "stop",
               "restart",
               "reload",
               "whitelist"
            )
            .contains(var0)) {
         return 13;
      } else if (Set.of("skullvalue", "headvalue", "kopfvalue").contains(var0)) {
         return 3;
      } else {
         return Set.of("enderchest", "ec", "invsee", "inventar", "skull", "head", "kopf").contains(var0) ? 2 : 0;
      }
   }

   public static List<CommandBook481.Entry> entries(Object var0) throws Exception {
      Map var1 = (Map)call(call(plugin, "getDescription"), "getCommands");
      ArrayList var2 = new ArrayList();

      for (Object var3 : var1.keySet()) {
         Object var5 = call(plugin, "getCommand", String.valueOf(var3));
         if (var5 != null) {
            var2.add(var5);
         }
      }

      for (String var17 : legacyCommands()) {
         Object var21 = null;

         try {
            var21 = call(stat("org.bukkit.Bukkit", "getCommandMap"), "getCommand", var17);
         } catch (Exception var16) {
         }

         if (var21 == null) {
            try {
               var21 = stat("org.bukkit.Bukkit", "getPluginCommand", var17);
            } catch (Exception var15) {
            }
         }

         if (var21 != null) {
            var2.add(var21);
         }
      }

      Set var18 = Collections.newSetFromMap(new IdentityHashMap());
      TreeMap var20 = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

      for (Object var22 : var2) {
         if (var22 != null && var18.add(var22)) {
            String var7 = String.valueOf(call(var22, "getName")).toLowerCase(Locale.ROOT);
            if (!var7.contains(":")
               && !Set.of("auctionexpired", "tpodcorepvpjoin", "team", "__old_freebuild_filter", "phoenixcrates", "phonexcrates").contains(var7)) {
               int var8 = minimum(var7);
               String var9 = (String)call(var22, "getPermission");
               if (var9 != null && (var9.endsWith(".admin") || var9.contains(".admin."))) {
                  var8 = Math.max(var8, 13);
               }

               if (PlayerSystems479.rank(var0) >= var8) {
                  boolean var10 = Boolean.TRUE.equals(call(var22, "testPermissionSilent", var0));
                  if (var10) {
                     List var11 = (List)call(var22, "getAliases");
                     String var12 = GERMAN.getOrDefault(var7, var7);
                     if (!var12.equals(var7) && !var11.contains(var12)) {
                        var12 = var7;
                     }

                     var12 = fittingName(var12, var7, var11);
                     String var13 = aliasNames(var7, var12, var11);
                     if (var8 < 13 && var8 < 3 && var8 >= 2) {
                     }

                     String var14 = RankRules485.arrow(var8);
                     var20.putIfAbsent(var12, new CommandBook481.Entry(var7, var12, var13, var14));
                     if (var7.equals("sign") && PlayerSystems479.rank(var0) >= 8) {
                        var20.put("sign flower", new CommandBook481.Entry("sign flower", "sign flower", "", "§e"));
                     }

                     if (var7.equals("sign") && PlayerSystems479.rank(var0) >= 13 && Boolean.TRUE.equals(call(var0, "hasPermission", "signsystem.remove"))) {
                        var20.put("sign remove", new CommandBook481.Entry("sign remove", "sign remove", "", "§c"));
                     }

                     if (var7.equals("cooldowns") && PlayerSystems479.rank(var0) >= 13) {
                        var20.put("admincooldowns", new CommandBook481.Entry("admincooldowns", "admincooldowns", "", "§c"));
                     }
                  }
               }
            }
         }
      }

      ArrayList var23 = new ArrayList(var20.values());
      CommandCatalog507.append(var0, var23);
      var23.sort(
         Comparator.<CommandBook481.Entry>comparingInt(var0x -> minimum(var0x.command))
            .thenComparing(CommandBook481.Entry::display, String.CASE_INSENSITIVE_ORDER)
      );
      return (List<CommandBook481.Entry>)Convenience624.filterBook(CommandVisibility615.filter(RepairNotice520.filter(var23)));
   }

   public static String aliasNames(String var0, String var1, List<String> var2) {
      TreeSet var3 = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
      var3.add(var0);
      var3.addAll(var2);
      var3.remove(var1);
      var3.removeIf(CommandNames499::legacy);
      if (!var0.startsWith("admin")) {
         var3.removeIf(var0x -> var0x.startsWith("admin"));
      }

      LinkedHashSet var4 = new LinkedHashSet();

      for (String var6 : var0.equals("spielzeit")
         ? List.of("spielzeit", "ot")
         : (var0.equals("msg") ? List.of("tell", "w", "message", "whisper") : List.of(ENGLISH.getOrDefault(var0, "")))) {
         if (!var6.isBlank() && var3.contains(var6)) {
            var4.add(var6);
         }
      }

      for (String var8 : var2) {
         if (var3.contains(var8)) {
            var4.add(var8);
         }
      }

      if (var3.contains(var0)) {
         var4.add(var0);
      }

      return String.join(", ", var4);
   }

   public static String aliasHover(CommandBook481.Entry var0) {
      return var0.alias.isEmpty() ? "" : "&7Alias » &b&o/" + var0.alias.replace(", ", "&7, &b&o/");
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private static Set<String> legacyCommands() {
      TreeSet var0 = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);

      try {
         Throwable var1 = null;
         Object var2 = null;

         try {
            InputStream var3 = CommandBook481.class.getResourceAsStream("/legacy-commands.txt");

            try {
               if (var3 != null) {
                  Throwable var4 = null;
                  Object var5 = null;

                  try {
                     BufferedReader var6 = new BufferedReader(new InputStreamReader(var3, StandardCharsets.UTF_8));

                     String var7;
                     try {
                        while ((var7 = var6.readLine()) != null) {
                           if (!var7.isBlank()) {
                              var0.add(var7.trim());
                           }
                        }
                     } finally {
                        if (var6 != null) {
                           var6.close();
                        }
                     }
                  } catch (Throwable var39) {
                     if (var4 == null) {
                        var4 = var39;
                     } else if (var4 != var39) {
                        var4.addSuppressed(var39);
                     }

                     throw var4;
                  }
               }
            } finally {
               if (var3 != null) {
                  var3.close();
               }
            }
         } catch (Throwable var41) {
            if (var1 == null) {
               var1 = var41;
            } else if (var1 != var41) {
               var1.addSuppressed(var41);
            }

            throw var1;
         }
      } catch (Exception var42) {
      }

      try {
         Object var43 = call(plugin, "getConfig");
         Object var44 = call(var43, "get", "befehle-regeln.commands-book.pages");
         if (var44 != null && !(var44 instanceof Map)) {
            try {
               var44 = call(var44, "getValues", true);
            } catch (Exception var36) {
            }
         }

         Matcher var45 = Pattern.compile("/([A-Za-zäöüÄÖÜß0-9_-]+)").matcher(String.valueOf(var44));

         while (var45.find()) {
            var0.add(var45.group(1));
         }
      } catch (Exception var37) {
      }

      if (var0.remove("repsir")) {
         var0.add("repair");
      }

      return var0;
   }

   static String fittingName(String var0, String var1, List<String> var2) {
      if (lineCount("► /" + var0) == 1) {
         return var0;
      }

      ArrayList var3 = new ArrayList(var2);
      var3.add(var1);
      var3.sort(Comparator.comparingInt(CommandBook481::pixelWidth).thenComparing(String.CASE_INSENSITIVE_ORDER));

      for (String var4 : var3) {
         if (lineCount("► /" + var4) == 1) {
            return var4;
         }
      }

      return var0;
   }

   static int pixelWidth(String var0) {
      int var1 = 0;
      char[] var5;
      int var4 = (var5 = var0.toCharArray()).length;

      for (int var3 = 0; var3 < var4; var3++) {
         char var2 = var5[var3];
         var1 += glyph(var2);
      }

      return var1;
   }

   static int glyph(char var0) {
      return switch (var0) {
         case ' ' -> 4;
         case '!', ',', '.', ':', ';', 'i', '|' -> 2;
         case '"', '(', ')', '*', '<', '>', 'f', 'k', '{', '}' -> 5;
         case '\'', '`', 'l' -> 3;
         case '@', '~', '►' -> 7;
         case 'I', '[', ']', 't' -> 4;
         default -> 6;
      };
   }

   static int lineCount(String var0) {
      return Math.max(1, (pixelWidth(var0) + 111) / 112);
   }

   private static String pageHeading(int var0, boolean var1) {
      return var1
         ? "&9&lAlle Befehle &8<" + var0 + ">\n\n"
         : "&0"
            + RankRules485.text("book.separator-character", "˗").repeat(Math.max(1, Math.min(40, RankRules485.number("book.separator-length", 38))))
            + "\n\n";
   }

   private static String heading(int var0, boolean var1, boolean var2) {
      String var3 = pageHeading(var0, var1);
      return var2 ? var3.replace("&l", "") : var3;
   }

   private static Object comp(String var0) throws Exception {
      return RankCommands.component(var0.replace('&', '§'));
   }

   public static List<Object> commandPages(Object var0, int var1) throws Exception {
      return commandPages(var0, var1, false);
   }

   public static List<Object> commandPages(Object var0, int var1, boolean var2) throws Exception {
      List var3 = entries(var0);
      short var4 = 588;
      int var5 = Math.max(1, (var3.size() + var4 - 1) / var4);
      var1 = Math.min(var1, var5);
      int var6 = (var1 - 1) * var4;
      int var7 = Math.min(var3.size(), var6 + var4);
      ArrayList var8 = new ArrayList();
      Object var9 = comp(heading(var3.size(), true, var2));
      int var10 = 2;

      for (int var11 = var6; var11 < var7; var11++) {
         CommandBook481.Entry var12 = (CommandBook481.Entry)var3.get(var11);
         int var13 = lineCount("► /" + var12.display);
         if (var10 + var13 > 13) {
            var8.add(var9);
            var9 = comp(heading(var3.size(), false, var2));
            var10 = 2;
         }

         var12.color + "► &0&o/" + var12.display;
         Object var14 = CommandArrow532.row(var12);
         String var15 = aliasHover(var12);
         String var16 = CommandCatalog507.hover(var12.command);
         if (!var16.isEmpty()) {
            var15 = var15 + (var15.isEmpty() ? "" : "\n\n") + var16;
         }

         if (!var15.isEmpty()) {
            var14 = call(var14, "hoverEvent", stat("net.kyori.adventure.text.event.HoverEvent", "showText", comp(var15)));
         }

         var14 = call(
            var14,
            "clickEvent",
            stat(
               "net.kyori.adventure.text.event.ClickEvent",
               "runCommand",
               CommandCatalog507.planned(var12.command) ? "/befehle info " + var12.command : "/" + var12.display
            )
         );
         var9 = call(var9, "append", var14);
         var9 = call(var9, "append", comp("\n"));
         var10 += var13;
      }

      if (var10 > 0) {
         var8.add(var9);
      }

      if (var8.isEmpty()) {
         var8.add(comp((var2 ? "&9" : "&9&l") + "Alle Befehle\n\n&7Keine verfügbaren Befehle."));
      }

      if (var5 > 1) {
         Object var19 = comp((var2 ? "&9" : "&9&l") + "Weitere Befehle\n\n");
         if (var1 > 1) {
            var19 = call(
               var19,
               "append",
               call(comp("&9◄ Vorherige Befehle\n"), "clickEvent", stat("net.kyori.adventure.text.event.ClickEvent", "runCommand", "/befehle " + (var1 - 1)))
            );
         }

         if (var1 < var5) {
            var19 = call(
               var19,
               "append",
               call(comp("&9Weitere Befehle ►"), "clickEvent", stat("net.kyori.adventure.text.event.ClickEvent", "runCommand", "/befehle " + (var1 + 1)))
            );
         }

         var8.add(var19);
      }

      return var8;
   }

   private static void open(Object var0, int var1) throws Exception {
      List var2 = commandPages(var0, var1);
      Class var3 = Class.forName("org.bukkit.Material");
      Enum var4 = Enum.valueOf(var3, "WRITTEN_BOOK");
      Object var5 = Class.forName("org.bukkit.inventory.ItemStack").getConstructor(var3).newInstance(var4);
      Object var6 = call(var5, "getItemMeta");
      call(var6, "setTitle", "Befehle");
      call(var6, "setAuthor", "TPoD");
      call(var6, "pages", var2);
      call(var5, "setItemMeta", var6);
      call(var0, "openBook", var5);
   }

   public record Entry(String command, String display, String alias, String color) {
   }
}
