package de.maxzwo.tpodcore;

import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class Advert532 {
   static Object c(Object var0, String var1, Object... var2) throws Exception {
      return Settings503.call(var0, var1, var2);
   }

   public static String link(String var0) {
      try {
         var0 = var0.trim();
         if (var0.startsWith("//")) {
            var0 = "https:" + var0;
         }

         if (var0.matches("[A-Za-z0-9_]{1,25}")) {
            var0 = "https://twitch.tv/" + var0;
         } else if (var0.matches("(?i)(www\\.)?twitch\\.tv/.*")) {
            var0 = "https://" + var0;
         }

         URI var1 = new URI(var0);
         String var2 = var1.getHost();
         if ("https".equalsIgnoreCase(var1.getScheme())
            && var2 != null
            && Set.of("twitch.tv", "www.twitch.tv").contains(var2.toLowerCase(Locale.ROOT))
            && var1.getUserInfo() == null
            && var1.getPort() == -1
            && var1.getQuery() == null
            && var1.getFragment() == null) {
            String var3 = var1.getPath().replaceFirst("^/", "").replaceFirst("/$", "");
            return !var3.matches("[A-Za-z0-9_]{1,25}") ? null : "https://twitch.tv/" + var3;
         } else {
            return null;
         }
      } catch (Exception var4) {
         return null;
      }
   }

   public static boolean command(Object var0, String[] var1) {
      try {
         if (PlayerSystems479.rank(var0) < 4) {
            Format532.msg(var0, "&cDu benötigst mindestens den Rang &sStreamer&c.");
            return true;
         }

         if (var1.length == 0) {
            Format532.msg(var0, "&e/werbung link [https://twitch.tv/DeinName]\n&e/werbung description <Rainbow> <Nachricht>\n&e/werbung broadcast");
            return true;
         }

         String var2 = var1[0].toLowerCase(Locale.ROOT);
         if (var2.equals("link")) {
            if (var1.length == 1) {
               String var12 = Settings503.get(var0, "advert-link");
               Format532.msg(var0, var12.isBlank() ? "&cDu hast noch keinen Twitch-Link gespeichert." : "&cDein aktueller Link: &e&o" + var12);
               return true;
            }

            String var11 = link(String.join("", Arrays.copyOfRange(var1, 1, var1.length)));
            if (var11 == null) {
               Format532.msg(var0, "&cBitte gib einen gültigen Twitch-Link ein: &ehttps://twitch.tv/DeinName");
               return true;
            }

            Settings503.set(var0, "advert-link", var11);
            Format532.msg(var0, "&aNeuer Twitch-Link gespeichert.");
            return true;
         }

         if (var2.equals("description")) {
            if (var1.length >= 3 && Format532.selector(var1[1])) {
               String var10 = String.join(" ", Arrays.copyOfRange(var1, 2, var1.length)).trim();
               if (!Format532.plain(var10).isBlank() && var10.codePointCount(0, var10.length()) <= 200) {
                  Settings503.apply(var0, Map.of("advert-color", var1[1], "advert-description", var10));
                  Format532.msg(var0, "&8► &eRundruf Beschreibung:\n" + Format532.description(var1[1], var10));
                  return true;
               }

               Format532.msg(var0, "&cBitte gib eine Beschreibung mit 1 bis 200 Zeichen ein.");
               return true;
            }

            Format532.msg(var0, "&cVerwendung: /werbung description <Rainbow> <Nachricht>");
            return true;
         }

         if (var2.equals("broadcast") && var1.length == 1) {
            if (!Stream532.active(var0)) {
               Format532.msg(var0, "&cBitte aktiviere den Streamermode.");
               Sounds485.play(var0, "cancel");
               return true;
            }

            String var3 = link(Settings503.get(var0, "advert-link"));
            String var4 = Settings503.get(var0, "advert-description");
            String var5 = Settings503.get(var0, "advert-color");
            if (var3 == null) {
               Format532.msg(var0, "&cDu hast noch keinen gültigen Twitch-Link gespeichert. &7/werbung link <Link>");
               return true;
            }

            if (!var4.isBlank() && Format532.selector(var5)) {
               Object var6 = broadcast(var0, var3, var5, var4);

               for (Object var7 : Staff523.players()) {
                  c(var7, "sendMessage", var6);
               }

               return true;
            }

            Format532.msg(var0, "&cDu hast noch keine Beschreibung gespeichert. &7/werbung description <Rainbow> <Nachricht>");
            return true;
         }

         Format532.msg(var0, "&cVerwendung: /werbung <broadcast|link|description>");
      } catch (Exception var9) {
         PlayerSystems479.error(var9);
         PlayerSystems479.msg(var0, "&cDie Twitch-Werbung konnte nicht verarbeitet werden.");
      }

      return true;
   }

   public static Object hover(Object var0, String var1) throws Exception {
      return c(var0, "hoverEvent", Settings503.stat("net.kyori.adventure.text.event.HoverEvent", "showText", Format532.component(var1)));
   }

   public static Object broadcast(Object var0, String var1, String var2, String var3) throws Exception {
      Object var4 = Format532.component("\n&s&lTWITCH WERBUNG\n &8► " + PlayerSystems479.simple(var0) + " &b&oist live!\n\n");
      Object var5 = Format532.component("&8[&b&lⓘ&8]");
      Object var6 = c(var4, "append", var5);
      var6 = c(var6, "append", Format532.component(" " + Format532.description(var2, var3) + "\n\n&8• &7Schau mir doch zu! "));
      Object var7 = hover(Format532.component("&8[&s&lZUSCHAUEN&8]"), "&bKlicke, um den Stream zu öffnen");
      var7 = c(var7, "clickEvent", Settings503.stat("net.kyori.adventure.text.event.ClickEvent", "openUrl", var1));
      return c(c(var6, "append", var7), "append", Format532.component("\n"));
   }

   public static List<String> tabs(Object var0, String[] var1) {
      if (PlayerSystems479.rank(var0) < 4) {
         return List.of();
      }

      ArrayList var2 = new ArrayList();
      if (var1.length == 1) {
         var2.addAll(List.of("broadcast", "link", "description"));
      } else if (var1.length == 2 && var1[0].equalsIgnoreCase("link")) {
         var2.add("https://twitch.tv/");
      } else if (var1.length == 2 && var1[0].equalsIgnoreCase("description")) {
         var2.addAll(Format532.colors());
      }

      String var3 = var1.length == 0 ? "" : var1[var1.length - 1].toLowerCase(Locale.ROOT);
      var2.removeIf(var1x -> !var1x.toLowerCase(Locale.ROOT).startsWith(var3));
      return var2;
   }
}
