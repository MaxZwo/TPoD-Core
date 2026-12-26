package de.maxzwo.tpodcore;

import java.util.ArrayList;
import java.util.List;

public final class HelpBook501 {
   static Object call(Object var0, String var1, Object... var2) throws Exception {
      return Ui501.call(var0, var1, var2);
   }

   static Object stat(String var0, String var1, Object... var2) throws Exception {
      return Ui501.stat(var0, var1, var2);
   }

   static Object c(String var0) throws Exception {
      return Ui501.component(var0);
   }

   static Object link(String var0, String var1) throws Exception {
      Object var2 = c(var0);
      if (!var1.isBlank()) {
         var2 = call(var2, "clickEvent", stat("net.kyori.adventure.text.event.ClickEvent", "openUrl", var1));
         var2 = call(var2, "hoverEvent", stat("net.kyori.adventure.text.event.HoverEvent", "showText", c("&b&oKlicke, um den Link zu öffnen.")));
      }

      return var2;
   }

   static Object linksPage(String var0, String[][] var1) throws Exception {
      Object var2 = c("&0" + var0 + "\n\n");
      String[][] var6 = var1;
      int var5 = var1.length;

      for (int var4 = 0; var4 < var5; var4++) {
         String[] var3 = var6[var4];
         String var7 = Ui501.cfg("features.links." + var3[1], var3[2]);
         var2 = call(var2, "append", c(var3[3] + var3[0] + "\n"));
         var2 = call(
            var2, "append", link(var7.isBlank() ? "&7Noch nicht hinterlegt\n\n" : var3[3] + "▸ &0&o" + var7.replaceFirst("https?://", "") + "\n\n", var7)
         );
      }

      return var2;
   }

   public static List<Object> pages(Object var0) throws Exception {
      ArrayList var1 = new ArrayList();
      Object var2 = c("&9Inhaltsverzeichnis\n\n");
      String[] var3 = new String[]{"Über uns", "Regeln", "Nützliche Links", "Social Media", "Discord", "Alle Befehle"};
      int[] var4 = new int[]{2, 3, 6, 7, 8, 9};

      for (int var5 = 0; var5 < var3.length; var5++) {
         Object var6 = call(
            c("&0" + (var5 + 1) + ". " + var3[var5] + "\n"), "clickEvent", stat("net.kyori.adventure.text.event.ClickEvent", "changePage", var4[var5])
         );
         var6 = call(var6, "hoverEvent", stat("net.kyori.adventure.text.event.HoverEvent", "showText", c("&8» &7Zum Kapitel: &9" + var3[var5])));
         var2 = call(var2, "append", var6);
      }

      var2 = call(var2, "append", c("\n&0Klicke auf ein &9Kapitel&0,\num es direkt zu öffnen."));
      var1.add(var2);
      String var8 = Ui501.cfg("features.help.launch-date", "");
      var1.add(
         c(
            "&0Über uns\n\n&9▸ TPoD&0.\nDas ist unser Name!\n\n"
               + (
                  var8.isBlank()
                     ? "&0Auf unserem Netzwerk\nerwarten dich CityBuild,\nPvP und gemeinsame\nAbenteuer."
                     : "&0Am &9&o" + var8 + " &0haben\nwir unseren Server das\nerste Mal für die\nÖffentlichkeit\nzugänglich gemacht."
               )
         )
      );
      var1.add(
         c(
            "&0Regeln\n\n&cGlobale Regeln:\n\n&c• &0Keine Beleidigungen\n  oder Provokationen\n\n&c• &0Keine Benutzung von\n  unerlaubten\n  Modifikationen\n\n&c• &0Kein Spam/Caps"
         )
      );
      var1.add(
         c(
            "\n&c• &0Kein Ausnutzen\n  von Fehlern (&cBugs&0)\n  &8» &0Team melden\n\n&c• &0Das Umgehen einer\n  Sperre ist verboten\n\n&c• &0Unangebrachte Bau-\n  werke sind verboten"
         )
      );
      Object var10 = c(
         "&0──────────────────\n\n&c• &0Drohungen werden\n  nicht toleriert\n\n&c• &0Das Werben für\n  andere Server\n  ist untersagt\n\n&cAlle Regeln:\n"
      );
      var10 = call(var10, "append", link("&0&o▸ www.TPoD.net/regeln", Ui501.cfg("features.links.rules", "https://www.TPoD.net/regeln")));
      var1.add(var10);
      var1.add(
         linksPage(
            "Nützliche Links",
            new String[][]{
               {"Webseite", "website", "https://www.TPoD.net", "&e"},
               {"Onlineshop", "shop", "https://shop.TPoD.net", "&a"},
               {"Regeln", "rules", "https://www.TPoD.net/regeln", "&c"}
            }
         )
      );
      var1.add(
         linksPage("Social Media", new String[][]{{"TikTok", "tiktok", "", "&9"}, {"Instagram", "instagram", "", "&d"}, {"WhatsApp", "whatsapp", "", "&a"}})
      );
      var1.add(linksPage("Discord", new String[][]{{"Discord", "discord", Ui501.cfg("features.discord-url", "https://discord.gg/udgwSGF26"), "&b"}}));
      var1.addAll(CommandBook481.commandPages(var0, 1, true));
      return var1;
   }

   public static void open(Object var0) throws Exception {
      Object var1 = Ui501.item("WRITTEN_BOOK", "TPoD Hilfe", List.of());
      Object var2 = call(var1, "getItemMeta");
      call(var2, "setTitle", "TPoD Hilfe");
      call(var2, "setAuthor", "TPoD");
      call(var2, "pages", pages(var0));
      call(var1, "setItemMeta", var2);
      call(var0, "openBook", var1);
   }
}
