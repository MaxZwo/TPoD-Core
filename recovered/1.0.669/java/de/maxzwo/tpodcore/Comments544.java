package de.maxzwo.tpodcore;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class Comments544 {
   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   static List<Comments544.Comment> read(UUID var0) throws Exception {
      synchronized (Moderation511.store) {
         ArrayList var2 = new ArrayList();
         Throwable var3 = null;
         Object var4 = null;

         try {
            PreparedStatement var5 = Moderation542.db()
               .prepareStatement("SELECT id,actor,actor_name,created,comment FROM moderation_comments WHERE target=? ORDER BY created,id");

            try {
               var5.setString(1, var0.toString());
               Throwable var6 = null;
               Object var7 = null;

               try {
                  ResultSet var8 = var5.executeQuery();

                  try {
                     while (var8.next()) {
                        var2.add(
                           new Comments544.Comment(var8.getLong(1), UUID.fromString(var8.getString(2)), var8.getString(3), var8.getLong(4), var8.getString(5))
                        );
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

   public static void comments(Object var0, UUID var1, String var2, int var3) throws Exception {
      if (Moderation511.staff(var0, 8)) {
         List var4 = read(var1);
         int var5 = Moderation542.page(var3, var4.size(), 5);
         int var6 = Math.max(1, (var4.size() + 4) / 5);
         ArrayList var7 = new ArrayList();
         var7.add(Moderation511.body("&7Spieler: " + Moderation542.colored(var1, var2) + "\n&7Kommentare: &e" + var4.size()));
         if (var4.isEmpty()) {
            var7.add(Moderation511.body("\n&7Es sind noch keine Kommentare vorhanden.\n"));
         }

         for (int var8 = var5 * 5; var8 < Math.min(var4.size(), var5 * 5 + 5); var8++) {
            Comments544.Comment var9 = (Comments544.Comment)var4.get(var8);
            var7.add(
               Moderation511.body(
                  "&8──── &e" + ModerationRules511.date(var9.created) + " &8────\n&7Von: " + Moderation542.colored(var9.actor, var9.name) + "\n&f" + var9.text
               )
            );
            if (Moderation511.rank(var0) >= 13) {
               var7.add(
                  Moderation511.linkBody(
                     "&8[&cKommentar löschen&8]", "&cKlicke, um diesen Kommentar zu löschen.", "/history " + var2 + " comment-delete " + var9.id + " " + var5
                  )
               );
            }
         }

         if (var5 > 0) {
            var7.add(Moderation511.linkBody("&e◄ Vorherige Seite", "&7Vorherige Seite öffnen.", "/history " + var2 + " comments " + (var5 - 1)));
         }

         if (var5 + 1 < var6) {
            var7.add(Moderation511.linkBody("&eNächste Seite ►", "&7Nächste Seite öffnen.", "/history " + var2 + " comments " + (var5 + 1)));
         }

         Moderation511.footer(
            var0,
            "&eKommentare &8<&7" + (var5 + 1) + "/" + var6 + "&8>",
            var7,
            List.of(),
            Moderation511.button(var0, "Zurück zur Akte", 8, var3x -> Moderation542.history(var0, var1, var2, 0)),
            Moderation511.button(var0, "&aKommentar schreiben", 8, var3x -> Moderation542.write(var0, var1, var2))
         );
      }
   }

   public static boolean command(Object var0, String var1, String[] var2) throws Exception {
      if (!var1.equals("history") || var2.length < 2 || !var2[1].equalsIgnoreCase("comment-delete")) {
         return false;
      }

      if (!Moderation511.staff(var0, 13)) {
         return true;
      }

      Object var3 = Moderation511.known(var0, var2[0]);
      if (var3 == null) {
         return true;
      }

      try {
         if (var2.length < 3) {
            throw new NumberFormatException();
         }

         confirm(var0, Moderation511.id(var3), Moderation511.name(var3), Long.parseLong(var2[2]), var2.length > 3 ? Integer.parseInt(var2[3]) : 0);
      } catch (NumberFormatException var4) {
         Moderation511.msg(var0, "&cBitte wähle einen gültigen Kommentar aus.");
      }

      return true;
   }

   static void confirm(Object var0, UUID var1, String var2, long var3, int var5) throws Exception {
      if (Moderation511.staff(var0, 13)) {
         Comments544.Comment var6 = read(var1).stream().filter(var2x -> var2x.id == var3).findFirst().orElse(null);
         if (var6 == null) {
            Moderation511.msg(var0, "&cDieser Kommentar existiert nicht mehr.");
            comments(var0, var1, var2, var5);
         } else {
            Moderation511.footer(
               var0,
               "&cKommentar löschen?",
               List.of(
                  Moderation511.body(
                     "&7Spieler: "
                        + Moderation542.colored(var1, var2)
                        + "\n&7Von: "
                        + Moderation542.colored(var6.actor, var6.name)
                        + "\n&7Erstellt: &e"
                        + ModerationRules511.date(var6.created)
                        + "\n\n&f"
                        + var6.text
                  )
               ),
               List.of(),
               Moderation511.button(var0, "Abbrechen", 13, var4 -> comments(var0, var1, var2, var5)),
               Moderation511.button(var0, "&cLöschen", 13, var6x -> {
                  if (Moderation511.staff(var0, 13)) {
                     if (delete(var0, var1, var3)) {
                        Moderation511.msg(var0, "&8► &aDer Kommentar wurde gelöscht.");
                     } else {
                        Moderation511.msg(var0, "&cDieser Kommentar existiert nicht mehr.");
                     }

                     comments(var0, var1, var2, var5);
                  }
               })
            );
         }
      }
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   static boolean delete(Object var0, UUID var1, long var2) throws Exception {
      if (!Moderation511.staff(var0, 13)) {
         return false;
      }

      synchronized (Moderation511.store) {
         Connection var5 = Moderation542.db();
         var5.setAutoCommit(false);

         boolean var11;
         try {
            Throwable var7 = null;
            Object var8 = null;

            int var6;
            try {
               PreparedStatement var9 = var5.prepareStatement("DELETE FROM moderation_comments WHERE id=? AND target=?");

               try {
                  var9.setLong(1, var2);
                  var9.setString(2, var1.toString());
                  var6 = var9.executeUpdate();
               } finally {
                  if (var9 != null) {
                     var9.close();
                  }
               }
            } catch (Throwable var50) {
               if (var7 == null) {
                  var7 = var50;
               } else if (var7 != var50) {
                  var7.addSuppressed(var50);
               }

               throw var7;
            }

            if (var6 > 0) {
               var7 = null;
               var8 = null;

               try {
                  PreparedStatement var56 = var5.prepareStatement("INSERT INTO moderation_audit(created,actor,action,reference,details) VALUES(?,?,?,?,?)");

                  try {
                     var56.setLong(1, System.currentTimeMillis());
                     var56.setString(2, Moderation511.id(var0).toString());
                     var56.setString(3, "DELETE_COMMENT");
                     var56.setLong(4, var2);
                     var56.setString(5, var1.toString());
                     var56.executeUpdate();
                  } finally {
                     if (var56 != null) {
                        var56.close();
                     }
                  }
               } catch (Throwable var48) {
                  if (var7 == null) {
                     var7 = var48;
                  } else if (var7 != var48) {
                     var7.addSuppressed(var48);
                  }

                  throw var7;
               }
            }

            var5.commit();
            var11 = var6 > 0;
         } catch (Exception var51) {
            var5.rollback();
            throw var51;
         } finally {
            var5.setAutoCommit(true);
         }

         return var11;
      }
   }

   record Comment(long id, UUID actor, String name, long created, String text) {
   }
}
