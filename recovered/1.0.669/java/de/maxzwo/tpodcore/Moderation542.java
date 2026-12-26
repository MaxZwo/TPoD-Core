package de.maxzwo.tpodcore;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public final class Moderation542 {
   static Object c(Object var0, String var1, Object... var2) throws Exception {
      return Settings503.call(var0, var1, var2);
   }

   static Object s(String var0, String var1, Object... var2) throws Exception {
      return Settings503.stat(var0, var1, var2);
   }

   static Connection db() throws Exception {
      Field var0 = ModerationStore511.class.getDeclaredField("db");
      var0.setAccessible(true);
      return (Connection)var0.get(Moderation511.store);
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static void schema() throws Exception {
      synchronized (Moderation511.store) {
         Throwable var1 = null;
         Object var2 = null;

         try {
            Statement var3 = db().createStatement();

            try {
               var3.execute(
                  "CREATE TABLE IF NOT EXISTS moderation_comments(id INTEGER PRIMARY KEY AUTOINCREMENT,target TEXT NOT NULL,actor TEXT NOT NULL,actor_name TEXT NOT NULL,created INTEGER NOT NULL,comment TEXT NOT NULL)"
               );
               var3.execute("CREATE INDEX IF NOT EXISTS moderation_comments_target ON moderation_comments(target,created,id)");
            } finally {
               if (var3 != null) {
                  var3.close();
               }
            }
         } catch (Throwable var11) {
            if (var1 == null) {
               var1 = var11;
            } else if (var1 != var11) {
               var1.addSuppressed(var11);
            }

            throw var1;
         }
      }
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   static List<Moderation542.Comment> read(UUID var0) throws Exception {
      synchronized (Moderation511.store) {
         ArrayList var2 = new ArrayList();
         Throwable var3 = null;
         Object var4 = null;

         try {
            PreparedStatement var5 = db()
               .prepareStatement("SELECT actor,actor_name,created,comment FROM moderation_comments WHERE target=? ORDER BY created,id");

            try {
               var5.setString(1, var0.toString());
               Throwable var6 = null;
               Object var7 = null;

               try {
                  ResultSet var8 = var5.executeQuery();

                  try {
                     while (var8.next()) {
                        var2.add(new Moderation542.Comment(UUID.fromString(var8.getString(1)), var8.getString(2), var8.getLong(3), var8.getString(4)));
                     }
                  } finally {
                     if (var8 != null) {
                        var8.close();
                     }
                  }
               } catch (Throwable var30) {
                  if (var6 == null) {
                     var6 = var30;
                  } else if (var6 != var30) {
                     var6.addSuppressed(var30);
                  }

                  throw var6;
               }
            } finally {
               if (var5 != null) {
                  var5.close();
               }
            }
         } catch (Throwable var32) {
            if (var3 == null) {
               var3 = var32;
            } else if (var3 != var32) {
               var3.addSuppressed(var32);
            }

            throw var3;
         }

         return var2;
      }
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   static void add(UUID var0, UUID var1, String var2, String var3) throws Exception {
      if (!var3.isBlank() && var3.length() <= 500) {
         synchronized (Moderation511.store) {
            Throwable var5 = null;
            Object var6 = null;

            try {
               PreparedStatement var7 = db().prepareStatement("INSERT INTO moderation_comments(target,actor,actor_name,created,comment) VALUES(?,?,?,?,?)");

               try {
                  var7.setString(1, var0.toString());
                  var7.setString(2, var1.toString());
                  var7.setString(3, var2);
                  var7.setLong(4, System.currentTimeMillis());
                  var7.setString(5, var3);
                  var7.executeUpdate();
               } finally {
                  if (var7 != null) {
                     var7.close();
                  }
               }
            } catch (Throwable var15) {
               if (var5 == null) {
                  var5 = var15;
               } else if (var5 != var15) {
                  var5.addSuppressed(var15);
               }

               throw var5;
            }
         }
      } else {
         throw new IllegalArgumentException("Bitte schreibe einen Kommentar mit höchstens 500 Zeichen.");
      }
   }

   public static String colored(UUID var0, String var1) {
      try {
         Object var2 = Moderation511.online(var0);
         if (var2 != null) {
            return PlayerSystems479.simple(var2);
         }

         Object var3 = c(c(RankCommands.lp(), "getUserManager"), "getUser", var0);
         if (var3 != null) {
            return RankColor446.color(PlayerSystems479.normalize(c(var3, "getPrimaryGroup").toString())) + var1;
         }

         Object var4 = s("org.bukkit.Bukkit", "getOfflinePlayer", var0);
         return RankColor446.color(PlayerSystems479.group(var4)) + var1;
      } catch (Exception var5) {
         return "&9" + var1;
      }
   }

   public static void msg(Object var0, String var1) throws Exception {
      try {
         String var2 = "&8► &aDie Maßnahme für &f";
         String var3 = " &awurde gespeichert.";
         if (var1.startsWith(var2) && var1.endsWith(var3)) {
            String var4 = var1.substring(var2.length(), var1.length() - var3.length());
            Object var5 = s("org.bukkit.Bukkit", "getPlayerExact", var4);
            if (var5 == null) {
               var5 = s("org.bukkit.Bukkit", "getOfflinePlayer", var4);
            }

            var1 = "&8► &aDie Maßnahme für " + colored((UUID)c(var5, "getUniqueId"), var4) + var3;
         }
      } catch (Exception var6) {
         PlayerSystems479.error(var6);
      }

      Format532.msg(var0, var1);
   }

   public static String reasonLine(String var0) {
      return "&7" + (var0.split(",").length == 1 ? "Grund" : "Gründe") + ": &e" + Moderation511.reasons(var0);
   }

   public static void announce(ModerationStore511.Report var0) throws Exception {
      for (Object var1 : (Collection)s("org.bukkit.Bukkit", "getOnlinePlayers")) {
         if (Moderation511.rank(var1) >= 7) {
            Object var3 = Moderation511.component(
               "\n&8► &cNeue Meldung &8<&7#"
                  + var0.id()
                  + "&8>\n &7Spieler: "
                  + colored(var0.target(), var0.targetName())
                  + "\n &7Gemeldet von: "
                  + colored(var0.reporter(), var0.reporterName())
                  + "\n "
                  + reasonLine(var0.reasons())
                  + "\n "
            );
            Object var4 = Moderation511.component("&a&nKlicke hier, um den Report zu öffnen.");
            var4 = c(var4, "clickEvent", s("net.kyori.adventure.text.event.ClickEvent", "runCommand", "/report view " + var0.id()));
            var4 = c(
               var4,
               "hoverEvent",
               s("net.kyori.adventure.text.event.HoverEvent", "showText", Moderation511.component("&aKlicke hier, um die Meldung anzusehen."))
            );
            c(var1, "sendMessage", c(c(var3, "append", var4), "append", Moderation511.component("\n")));
         }
      }
   }

   static String route(String var0, String var1) {
      return "/history " + var0 + " " + var1;
   }

   public static boolean dispatch(Object var0, String var1, String[] var2) {
      try {
         return command(var0, var1, var2) ? true : Boolean.TRUE.equals(s("de.maxzwo.tpodcore.Moderation511", "commandBefore542", var0, var1, var2));
      } catch (Exception var5) {
         PlayerSystems479.error(var5);

         try {
            Format532.msg(var0, "&cDie Aktion konnte nicht ausgeführt werden. Bitte versuche es erneut.");
         } catch (Exception var4) {
         }

         return true;
      }
   }

   public static boolean command(Object var0, String var1, String[] var2) throws Exception {
      if (Comments544.command(var0, var1, var2)) {
         return true;
      }

      if (!var1.equals("history")) {
         return false;
      }

      if (!Moderation511.staff(var0, 8)) {
         return true;
      }

      if (var2.length == 0) {
         Moderation511.msg(var0, "&cBenutze: &7/history <Spieler>");
         return true;
      }

      Object var3 = Moderation511.known(var0, var2[0]);
      if (var3 == null) {
         return true;
      }

      UUID var4 = Moderation511.id(var3);
      String var5 = Moderation511.name(var3);

      try {
         if (var2.length == 1) {
            history(var0, var4, var5, 0);
         } else {
            String var6;
            switch ((var6 = var2[1].toLowerCase(Locale.ROOT)).hashCode()) {
               case -602415628:
                  if (var6.equals("comments")) {
                     comments(var0, var4, var5, var2.length > 2 ? Integer.parseInt(var2[2]) : 0);
                     return true;
                  }
                  break;
               case 3433103:
                  if (var6.equals("page")) {
                     history(var0, var4, var5, var2.length > 2 ? Integer.parseInt(var2[2]) : 0);
                     return true;
                  }
                  break;
               case 96667762:
                  if (var6.equals("entry")) {
                     if (var2.length > 2) {
                        entry(var0, var4, var5, Long.parseLong(var2[2]), var2.length > 3 ? Integer.parseInt(var2[3]) : 0);
                     }

                     return true;
                  }
            }

            history(var0, var4, var5, 0);
         }
      } catch (NumberFormatException var7) {
         Moderation511.msg(var0, "&cBitte gib eine gültige Aktennummer an.");
      }

      return true;
   }

   static int page(int var0, int var1, int var2) {
      return Math.max(0, Math.min(var0, Math.max(1, (var1 + var2 - 1) / var2) - 1));
   }

   static int display(List<ModerationStore511.Penalty> var0, long var1) {
      for (int var3 = 0; var3 < var0.size(); var3++) {
         if (((ModerationStore511.Penalty)var0.get(var3)).id() == var1) {
            return var3 + 1;
         }
      }

      return 0;
   }

   public static void history(Object var0, UUID var1, String var2, int var3) throws Exception {
      if (Moderation511.staff(var0, 8)) {
         List var4 = Moderation511.store.history(var1);
         int var5 = page(var3, var4.size(), 6);
         int var6 = Math.max(1, (var4.size() + 5) / 6);
         ArrayList var7 = new ArrayList();
         var7.add(
            Moderation511.body(
               "&7Spieler: "
                  + colored(var1, var2)
                  + "\n&7Einträge: &e"
                  + var4.size()
                  + "\n\n"
                  + (var4.isEmpty() ? "&aKeine bisherigen Strafen." : "&7Wähle einen Eintrag, um die Details anzusehen.")
            )
         );

         for (int var8 = var5 * 6; var8 < Math.min(var4.size(), var5 * 6 + 6); var8++) {
            ModerationStore511.Penalty var9 = (ModerationStore511.Penalty)var4.get(var8);
            var7.add(
               Moderation511.linkBody(
                  "&f#" + (var8 + 1) + " &8• &e" + Moderation511.penaltyType(var9) + " &8• " + Moderation511.penaltyStatus(var9),
                  "&bKlicke, um den Akteneintrag zu öffnen.",
                  route(var2, "entry " + var9.id() + " " + var5)
               )
            );
         }

         if (var5 > 0) {
            var7.add(Moderation511.linkBody("&e◄ Vorherige Seite", "&7Vorherige Seite öffnen.", route(var2, "page " + (var5 - 1))));
         }

         if (var5 + 1 < var6) {
            var7.add(Moderation511.linkBody("&eNächste Seite ►", "&7Nächste Seite öffnen.", route(var2, "page " + (var5 + 1))));
         }

         Moderation511.footer(
            var0,
            "&eSpielerakte &8<&7" + (var5 + 1) + "/" + var6 + "&8>",
            var7,
            List.of(),
            Moderation511.close(),
            Dialogs501.button("&eKommentare", 180, Moderation511.action(var0, 8, var3x -> comments(var0, var1, var2, 0)))
         );
      }
   }

   public static void entry(Object var0, UUID var1, String var2, long var3, int var5) throws Exception {
      if (Moderation511.staff(var0, 8)) {
         List var6 = Moderation511.store.history(var1);
         ModerationStore511.Penalty var7 = var6.stream().filter(var2x -> var2x.id() == var3).findFirst().orElse(null);
         if (var7 == null) {
            Moderation511.msg(var0, "&cDieser Akteneintrag existiert nicht mehr.");
            history(var0, var1, var2, var5);
         } else {
            ArrayList var8 = new ArrayList();
            if (Moderation511.rank(var0) >= 13) {
               var8.add(Moderation511.button(var0, "&cEintrag löschen", 13, var5x -> deleteEntry(var0, var1, var2, var7, var5)));
            }

            Moderation511.dialog(
               var0,
               "&eAkteneintrag #" + display(var6, var3),
               List.of(
                  Moderation511.body(
                     "&7Spieler: "
                        + colored(var1, var2)
                        + "\n\n&7Maßnahme: &e"
                        + Moderation511.penaltyType(var7)
                        + "\n&7Grund: &f"
                        + ModerationRules511.display(var7)
                        + "\n&7Team-Mitglied: "
                        + colored(var7.actor(), var7.actorName())
                        + "\n&7Erstellt: &e"
                        + ModerationRules511.date(var7.created())
                        + "\n&7Bis: &e"
                        + (var7.type().equals("WARN") ? "-/-" : ModerationRules511.until(var7))
                        + "\n&7Status: "
                        + Moderation511.penaltyStatus(var7)
                  )
               ),
               List.of(),
               var8,
               Moderation511.button(var0, "Zurück zur Akte", 8, var4 -> history(var0, var1, var2, var5))
            );
         }
      }
   }

   public static void deleteEntry(Object var0, UUID var1, String var2, ModerationStore511.Penalty var3, int var4) throws Exception {
      if (Moderation511.staff(var0, 13)) {
         int var5 = display(Moderation511.store.history(var1), var3.id());
         if (var5 == 0) {
            history(var0, var1, var2, var4);
         } else {
            Moderation511.footer(
               var0,
               "&cAkteneintrag löschen?",
               List.of(
                  Moderation511.body(
                     "&7Spieler: "
                        + colored(var1, var2)
                        + "\n&7Eintrag: &e#"
                        + var5
                        + "\n&7Grund: &f"
                        + ModerationRules511.display(var3)
                        + "\n\n&7Der Eintrag wird aus der Spielerakte und Strafstaffel entfernt.\n&7Eine zugehörige aktive Strafe wird ebenfalls aufgehoben."
                  )
               ),
               List.of(),
               Moderation511.button(var0, "Abbrechen", 13, var5x -> entry(var0, var1, var2, var3.id(), var4)),
               Moderation511.button(var0, "&cLöschen", 13, var5x -> {
                  if (Moderation511.staff(var0, 13)) {
                     Moderation511.store.delete(var3.id(), var1, Moderation511.id(var0), Moderation511.name(var0));
                     Moderation511.muteNotice.remove(var1);
                     Moderation511.msg(var0, "&8► &aDer Akteneintrag wurde gelöscht.");
                     history(var0, var1, var2, var4);
                  }
               })
            );
         }
      }
   }

   static void comments(Object var0, UUID var1, String var2, int var3) throws Exception {
      Comments544.comments(var0, var1, var2, var3);
   }

   static void write(Object var0, UUID var1, String var2) throws Exception {
      if (Moderation511.staff(var0, 8)) {
         Object var3 = s("io.papermc.paper.registry.data.dialog.input.TextDialogInput$MultilineOptions", "create", 5, 85);
         Object var4 = s(
            "io.papermc.paper.registry.data.dialog.input.DialogInput", "text", "comment", 300, Moderation511.component("Kommentar"), true, "", 500, var3
         );
         Moderation511.footer(
            var0,
            "&eKommentar schreiben",
            List.of(Moderation511.body("&7Spieler: " + colored(var1, var2) + "\n&7Dein Kommentar wird mit Datum und deinem Namen gespeichert.")),
            List.of(var4),
            Moderation511.button(var0, "Abbrechen", 8, var3x -> comments(var0, var1, var2, 0)),
            Moderation511.button(var0, "&aSpeichern", 8, var3x -> {
               if (Moderation511.staff(var0, 8)) {
                  String var4x = Moderation511.clean((String)c(var3x, "getText", "comment"), 500);
                  if (var4x.isBlank()) {
                     Moderation511.msg(var0, "&cBitte schreibe einen Kommentar.");
                     write(var0, var1, var2);
                  } else {
                     add(var1, Moderation511.id(var0), Moderation511.name(var0), var4x);
                     Moderation511.msg(var0, "&8► &aDein Kommentar wurde gespeichert.");
                     comments(var0, var1, var2, Math.max(0, (read(var1).size() - 1) / 5));
                  }
               }
            })
         );
      }
   }

   record Comment(UUID actor, String actorName, long created, String text) {
   }
}
