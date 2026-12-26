package de.maxzwo.tpodcore;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class ModerationStore511 implements AutoCloseable {
   private final Connection db;
   private volatile Map<UUID, ModerationStore511.Penalty> bans = Map.of();
   private volatile Map<UUID, ModerationStore511.Penalty> mutes = Map.of();

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public ModerationStore511(Path var1) throws Exception {
      Files.createDirectories(var1.toAbsolutePath().getParent());
      Class.forName("org.sqlite.JDBC");
      this.db = DriverManager.getConnection("jdbc:sqlite:" + var1.toAbsolutePath());
      Throwable var2 = null;
      Object var3 = null;

      try {
         Statement var4 = this.db.createStatement();

         try {
            var4.execute("PRAGMA journal_mode=WAL");
            var4.execute("PRAGMA synchronous=FULL");
            var4.execute("PRAGMA foreign_keys=ON");
            var4.execute("PRAGMA busy_timeout=5000");
            var4.execute(
               "CREATE TABLE IF NOT EXISTS reports(id INTEGER PRIMARY KEY AUTOINCREMENT,target TEXT NOT NULL,target_name TEXT NOT NULL,reporter TEXT NOT NULL,reporter_name TEXT NOT NULL,reasons TEXT NOT NULL,details TEXT NOT NULL,target_world TEXT NOT NULL,reporter_world TEXT NOT NULL,created INTEGER NOT NULL,state TEXT NOT NULL DEFAULT 'OPEN',owner TEXT,owner_name TEXT,outcome TEXT NOT NULL DEFAULT '',punishment INTEGER NOT NULL DEFAULT 0)"
            );
            var4.execute(
               "CREATE TABLE IF NOT EXISTS penalties(id INTEGER PRIMARY KEY AUTOINCREMENT,target TEXT NOT NULL,target_name TEXT NOT NULL,type TEXT NOT NULL,reason TEXT NOT NULL,actor TEXT NOT NULL,actor_name TEXT NOT NULL,created INTEGER NOT NULL,expires INTEGER NOT NULL,revoked INTEGER NOT NULL DEFAULT 0,revoke_by TEXT NOT NULL DEFAULT '',report INTEGER NOT NULL DEFAULT 0)"
            );
            var4.execute(
               "CREATE TABLE IF NOT EXISTS moderation_audit(id INTEGER PRIMARY KEY AUTOINCREMENT,created INTEGER NOT NULL,actor TEXT NOT NULL,action TEXT NOT NULL,reference INTEGER NOT NULL,details TEXT NOT NULL)"
            );
            var4.execute("CREATE TABLE IF NOT EXISTS moderation_notices(id INTEGER PRIMARY KEY AUTOINCREMENT,owner TEXT NOT NULL,message TEXT NOT NULL)");
            var4.execute("CREATE INDEX IF NOT EXISTS reports_target ON reports(target,state)");
            var4.execute("CREATE INDEX IF NOT EXISTS penalties_player ON penalties(target,type,reason,created)");
         } finally {
            if (var4 != null) {
               var4.close();
            }
         }
      } catch (Throwable var10) {
         if (var2 == null) {
            var2 = var10;
         } else if (var2 != var10) {
            var2.addSuppressed(var10);
         }

         throw var2;
      }

      this.column("reports", "closed_at", "INTEGER NOT NULL DEFAULT 0");
      this.column("penalties", "display_reason", "TEXT NOT NULL DEFAULT ''");
      this.column("penalties", "deleted", "INTEGER NOT NULL DEFAULT 0");
      this.exec("UPDATE reports SET closed_at=? WHERE state='CLOSED' AND closed_at=0", System.currentTimeMillis());
      this.refresh();
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private void column(String var1, String var2, String var3) throws SQLException {
      boolean var4 = false;
      Throwable var5 = null;
      Object var6 = null;

      try {
         Statement var7 = this.db.createStatement();

         try {
            ResultSet var8 = var7.executeQuery("PRAGMA table_info(" + var1 + ")");

            try {
               while (var8.next()) {
                  if (var2.equals(var8.getString("name"))) {
                     var4 = true;
                  }
               }
            } finally {
               if (var8 != null) {
                  var8.close();
               }
            }
         } catch (Throwable var19) {
            if (var5 == null) {
               var5 = var19;
            } else if (var5 != var19) {
               var5.addSuppressed(var19);
            }

            if (var7 != null) {
               var7.close();
            }

            throw var5;
         }

         if (var7 != null) {
            var7.close();
         }
      } catch (Throwable var20) {
         if (var5 == null) {
            var5 = var20;
         } else if (var5 != var20) {
            var5.addSuppressed(var20);
         }

         throw var5;
      }

      if (!var4) {
         this.exec("ALTER TABLE " + var1 + " ADD COLUMN " + var2 + " " + var3);
      }
   }

   private <T> T tx(ModerationStore511.Work<T> var1) throws Exception {
      this.db.setAutoCommit(false);

      try {
         Object var2 = var1.run();
         this.db.commit();
         this.refresh();
         return (T)var2;
      } catch (Exception var7) {
         this.db.rollback();
         throw var7;
      } finally {
         this.db.setAutoCommit(true);
      }
   }

   private PreparedStatement statement(String var1, Object... var2) throws SQLException {
      PreparedStatement var3 = this.db.prepareStatement(var1);

      for (int var4 = 0; var4 < var2.length; var4++) {
         var3.setObject(var4 + 1, var2[var4] == null ? null : (var2[var4] instanceof UUID ? var2[var4].toString() : var2[var4]));
      }

      return var3;
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private void exec(String var1, Object... var2) throws SQLException {
      Throwable var3 = null;
      Object var4 = null;

      try {
         PreparedStatement var5 = this.statement(var1, var2);

         try {
            var5.executeUpdate();
         } finally {
            if (var5 != null) {
               var5.close();
            }
         }
      } catch (Throwable var11) {
         if (var3 == null) {
            var3 = var11;
         } else if (var3 != var11) {
            var3.addSuppressed(var11);
         }

         throw var3;
      }
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private long last() throws SQLException {
      Throwable var1 = null;
      Object var2 = null;

      try {
         Statement var3 = this.db.createStatement();

         long var10000;
         try {
            ResultSet var4 = var3.executeQuery("SELECT last_insert_rowid()");

            try {
               var10000 = var4.next() ? var4.getLong(1) : 0L;
            } finally {
               if (var4 != null) {
                  var4.close();
               }
            }
         } catch (Throwable var15) {
            if (var1 == null) {
               var1 = var15;
            } else if (var1 != var15) {
               var1.addSuppressed(var15);
            }

            if (var3 != null) {
               var3.close();
            }

            throw var1;
         }

         if (var3 != null) {
            var3.close();
         }

         return var10000;
      } catch (Throwable var16) {
         if (var1 == null) {
            var1 = var16;
         } else if (var1 != var16) {
            var1.addSuppressed(var16);
         }

         throw var1;
      }
   }

   private void audit(UUID var1, String var2, long var3, String var5) throws SQLException {
      this.exec("INSERT INTO moderation_audit(created,actor,action,reference,details) VALUES(?,?,?,?,?)", System.currentTimeMillis(), var1, var2, var3, var5);
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public synchronized void checkReport(UUID var1, UUID var2, long var3, long var5) throws SQLException {
      if (var5 > 0L) {
         Throwable var7 = null;
         Object var8 = null;

         try {
            PreparedStatement var9 = this.statement("SELECT id FROM reports WHERE reporter=? AND target=? AND created>? LIMIT 1", var2, var1, var3 - var5);

            try {
               ResultSet var10 = var9.executeQuery();

               try {
                  if (var10.next()) {
                     throw new IllegalStateException("Du hast diesen Spieler kürzlich erst gemeldet. Warte, bevor du ihn erneut meldest.");
                  }
               } finally {
                  if (var10 != null) {
                     var10.close();
                  }
               }
            } catch (Throwable var21) {
               if (var7 == null) {
                  var7 = var21;
               } else if (var7 != var21) {
                  var7.addSuppressed(var21);
               }

               if (var9 != null) {
                  var9.close();
               }

               throw var7;
            }

            if (var9 != null) {
               var9.close();
            }
         } catch (Throwable var22) {
            if (var7 == null) {
               var7 = var22;
            } else if (var7 != var22) {
               var7.addSuppressed(var22);
            }

            throw var7;
         }
      }
   }

   public synchronized long report(UUID var1, String var2, UUID var3, String var4, String var5, String var6, String var7, String var8, long var9, long var11) throws Exception {
      if (var5 != null && !var5.isBlank() && Arrays.stream(var5.split(",")).allMatch(Set.of("hacking", "chat", "bugs", "betrug", "spielerfalle")::contains)) {
         return this.tx(
            () -> {
               this.checkReport(var1, var3, var9, var11);
               this.exec(
                  "INSERT INTO reports(target,target_name,reporter,reporter_name,reasons,details,target_world,reporter_world,created) VALUES(?,?,?,?,?,?,?,?,?)",
                  var1,
                  var2,
                  var3,
                  var4,
                  var5,
                  var6,
                  var7,
                  var8,
                  var9
               );
               long var13 = this.last();
               this.audit(var3, "REPORT", var13, var5);
               return var13;
            }
         );
      } else {
         throw new IllegalArgumentException("Bitte wähle mindestens einen gültigen Meldegrund aus.");
      }
   }

   private static UUID uuid(String var0) {
      return var0 == null ? null : UUID.fromString(var0);
   }

   private static ModerationStore511.Report report(ResultSet var0) throws SQLException {
      return new ModerationStore511.Report(
         var0.getLong("id"),
         uuid(var0.getString("target")),
         var0.getString("target_name"),
         uuid(var0.getString("reporter")),
         var0.getString("reporter_name"),
         var0.getString("reasons"),
         var0.getString("details"),
         var0.getString("target_world"),
         var0.getString("reporter_world"),
         var0.getLong("created"),
         var0.getString("state"),
         uuid(var0.getString("owner")),
         var0.getString("owner_name"),
         var0.getString("outcome"),
         var0.getLong("punishment")
      );
   }

   private static ModerationStore511.Penalty penalty(ResultSet var0) throws SQLException {
      return new ModerationStore511.Penalty(
         var0.getLong("id"),
         uuid(var0.getString("target")),
         var0.getString("target_name"),
         var0.getString("type"),
         var0.getString("reason"),
         uuid(var0.getString("actor")),
         var0.getString("actor_name"),
         var0.getLong("created"),
         var0.getLong("expires"),
         var0.getInt("revoked") != 0,
         var0.getString("revoke_by"),
         var0.getLong("report")
      );
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public synchronized ModerationStore511.Report getReport(long var1) throws SQLException {
      Throwable var3 = null;
      Object var4 = null;

      try {
         PreparedStatement var5 = this.statement("SELECT * FROM reports WHERE id=?", var1);

         ModerationStore511.Report var10000;
         try {
            ResultSet var6 = var5.executeQuery();

            try {
               var10000 = var6.next() ? report(var6) : null;
            } finally {
               if (var6 != null) {
                  var6.close();
               }
            }
         } catch (Throwable var17) {
            if (var3 == null) {
               var3 = var17;
            } else if (var3 != var17) {
               var3.addSuppressed(var17);
            }

            if (var5 != null) {
               var5.close();
            }

            throw var3;
         }

         if (var5 != null) {
            var5.close();
         }

         return var10000;
      } catch (Throwable var18) {
         if (var3 == null) {
            var3 = var18;
         } else if (var3 != var18) {
            var3.addSuppressed(var18);
         }

         throw var3;
      }
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public synchronized List<ModerationStore511.Report> reports() throws SQLException {
      ArrayList var1 = new ArrayList();
      Throwable var2 = null;
      Object var3 = null;

      try {
         Statement var4 = this.db.createStatement();

         try {
            ResultSet var5 = var4.executeQuery("SELECT * FROM reports ORDER BY created ASC,id ASC");

            try {
               while (var5.next()) {
                  var1.add(report(var5));
               }
            } finally {
               if (var5 != null) {
                  var5.close();
               }
            }
         } catch (Throwable var16) {
            if (var2 == null) {
               var2 = var16;
            } else if (var2 != var16) {
               var2.addSuppressed(var16);
            }

            if (var4 != null) {
               var4.close();
            }

            throw var2;
         }

         if (var4 != null) {
            var4.close();
         }
      } catch (Throwable var17) {
         if (var2 == null) {
            var2 = var17;
         } else if (var2 != var17) {
            var2.addSuppressed(var17);
         }

         throw var2;
      }

      return List.copyOf(var1);
   }

   public synchronized ModerationStore511.Report claim(long var1, UUID var3, String var4, boolean var5) throws Exception {
      return this.tx(() -> {
         ModerationStore511.Report var6 = this.getReport(var1);
         if (var6 == null || var6.state.equals("CLOSED")) {
            throw new IllegalStateException("Diese Meldung ist bereits abgeschlossen oder existiert nicht mehr.");
         }

         if (var6.owner != null && !var6.owner.equals(var3) && !var5) {
            throw new IllegalStateException("Diese Meldung wird bereits von " + var6.ownerName + " bearbeitet.");
         }

         this.exec("UPDATE reports SET state='CLAIMED',owner=?,owner_name=? WHERE id=?", var3, var4, var1);
         this.audit(var3, "CLAIM", var1, var6.ownerName == null ? var4 : var6.ownerName + " -> " + var4);
         return this.getReport(var1);
      });
   }

   private ModerationStore511.Report owned(long var1, UUID var3) throws SQLException {
      ModerationStore511.Report var4 = this.getReport(var1);
      if (var4 != null && var4.state.equals("CLAIMED") && var3.equals(var4.owner)) {
         return var4;
      } else {
         throw new IllegalStateException("Du bearbeitest diese Meldung nicht mehr. Öffne sie bitte erneut.");
      }
   }

   public synchronized void release(long var1, UUID var3) throws Exception {
      this.tx(() -> {
         this.owned(var1, var3);
         this.exec("UPDATE reports SET state='OPEN',owner=NULL,owner_name=NULL WHERE id=?", var1);
         this.audit(var3, "RELEASE", var1, "");
         return null;
      });
   }

   public synchronized void dismiss(long var1, UUID var3) throws Exception {
      this.tx(() -> {
         this.owned(var1, var3);
         this.exec("UPDATE reports SET state='CLOSED',outcome='Keine Bestrafung',closed_at=? WHERE id=?", System.currentTimeMillis(), var1);
         this.audit(var3, "DISMISS", var1, "");
         return null;
      });
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public synchronized long previous(UUID var1, String var2, String var3) throws SQLException {
      Throwable var4 = null;
      Object var5 = null;

      try {
         PreparedStatement var6 = this.statement(
            "SELECT COUNT(*) FROM penalties WHERE target=? AND type=? AND reason=? AND revoked=0 AND deleted=0", var1, var2, var3
         );

         long var10000;
         try {
            ResultSet var7 = var6.executeQuery();

            try {
               var10000 = var7.next() ? var7.getLong(1) : 0L;
            } finally {
               if (var7 != null) {
                  var7.close();
               }
            }
         } catch (Throwable var18) {
            if (var4 == null) {
               var4 = var18;
            } else if (var4 != var18) {
               var4.addSuppressed(var18);
            }

            if (var6 != null) {
               var6.close();
            }

            throw var4;
         }

         if (var6 != null) {
            var6.close();
         }

         return var10000;
      } catch (Throwable var19) {
         if (var4 == null) {
            var4 = var19;
         } else if (var4 != var19) {
            var4.addSuppressed(var19);
         }

         throw var4;
      }
   }

   public synchronized ModerationStore511.Penalty punish(
      UUID var1, String var2, String var3, String var4, UUID var5, String var6, long var7, long var9, String var11
   ) throws Exception {
      return this.punish(var1, var2, var3, var4, var5, var6, var7, var9, var11, "");
   }

   public synchronized ModerationStore511.Penalty punish(
      UUID var1, String var2, String var3, String var4, UUID var5, String var6, long var7, long var9, String var11, String var12
   ) throws Exception {
      return this.tx(
         () -> {
            if (!Set.of("BAN", "MUTE", "WARN").contains(var3) || var7 < 0L) {
               throw new IllegalArgumentException("Ungültige Strafe");
            }

            if (var9 > 0L && !this.owned(var9, var5).target.equals(var1)) {
               throw new IllegalStateException("Die Meldung gehört zu einem anderen Spieler.");
            }

            long var13 = System.currentTimeMillis();
            Throwable var15 = null;
            Object var16 = null;

            try {
               PreparedStatement var17 = this.statement(
                  "SELECT id FROM penalties WHERE target=? AND type=? AND revoked=0 AND deleted=0 AND (expires=0 OR expires>?)", var1, var3, var13
               );

               try {
                  ResultSet var18 = var17.executeQuery();

                  try {
                     if (!var3.equals("WARN") && var18.next()) {
                        throw new IllegalStateException(
                           "Für diesen Spieler besteht bereits eine aktive " + (var3.equals("BAN") ? "Sperre" : "Chatsperre") + "."
                        );
                     }
                  } finally {
                     if (var18 != null) {
                        var18.close();
                     }
                  }
               } catch (Throwable var29) {
                  if (var15 == null) {
                     var15 = var29;
                  } else if (var15 != var29) {
                     var15.addSuppressed(var29);
                  }

                  if (var17 != null) {
                     var17.close();
                  }

                  throw var15;
               }

               if (var17 != null) {
                  var17.close();
               }
            } catch (Throwable var30) {
               if (var15 == null) {
                  var15 = var30;
               } else if (var15 != var30) {
                  var15.addSuppressed(var30);
               }

               throw var15;
            }

            this.exec(
               "INSERT INTO penalties(target,target_name,type,reason,actor,actor_name,created,expires,report) VALUES(?,?,?,?,?,?,?,?,?)",
               var1,
               var2,
               var3,
               var4,
               var5,
               var6,
               var13,
               var7 == 0L ? 0L : Math.addExact(var13, Math.multiplyExact(var7, 1000L)),
               var9
            );
            long var31 = this.last();
            this.exec("UPDATE penalties SET display_reason=? WHERE id=?", var12, var31);
            this.audit(var5, "PUNISH_" + var3, var31, var4);
            if (var9 > 0L) {
               ModerationStore511.Report var32 = this.owned(var9, var5);
               this.exec("UPDATE reports SET state='CLOSED',outcome=?,punishment=?,closed_at=? WHERE id=?", var3, var31, var13, var9);
               this.exec("INSERT INTO moderation_notices(owner,message) VALUES(?,?)", var32.reporter, var11);
            }

            return this.findPenalty(var31);
         }
      );
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public synchronized String display(ModerationStore511.Penalty var1) throws SQLException {
      Throwable var2 = null;
      Object var3 = null;

      try {
         PreparedStatement var4 = this.statement("SELECT display_reason FROM penalties WHERE id=?", var1.id());

         String var10000;
         try {
            ResultSet var5 = var4.executeQuery();

            try {
               var10000 = var5.next() && !var5.getString(1).isBlank() ? var5.getString(1) : ModerationRules511.label(var1.reason());
            } finally {
               if (var5 != null) {
                  var5.close();
               }
            }
         } catch (Throwable var16) {
            if (var2 == null) {
               var2 = var16;
            } else if (var2 != var16) {
               var2.addSuppressed(var16);
            }

            if (var4 != null) {
               var4.close();
            }

            throw var2;
         }

         if (var4 != null) {
            var4.close();
         }

         return var10000;
      } catch (Throwable var17) {
         if (var2 == null) {
            var2 = var17;
         } else if (var2 != var17) {
            var2.addSuppressed(var17);
         }

         throw var2;
      }
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public synchronized List<ModerationStore511.Report> reports(boolean var1, long var2) throws SQLException {
      ArrayList var4 = new ArrayList();
      Throwable var5 = null;
      Object var6 = null;

      try {
         PreparedStatement var7 = this.statement(
            "SELECT * FROM reports WHERE " + (var1 ? "state='CLOSED' AND closed_at<=?" : "state!='CLOSED' OR closed_at>?") + " ORDER BY created,id",
            var2 - 86400000L
         );

         try {
            ResultSet var8 = var7.executeQuery();

            try {
               while (var8.next()) {
                  var4.add(report(var8));
               }
            } finally {
               if (var8 != null) {
                  var8.close();
               }
            }
         } catch (Throwable var19) {
            if (var5 == null) {
               var5 = var19;
            } else if (var5 != var19) {
               var5.addSuppressed(var19);
            }

            if (var7 != null) {
               var7.close();
            }

            throw var5;
         }

         if (var7 != null) {
            var7.close();
         }
      } catch (Throwable var20) {
         if (var5 == null) {
            var5 = var20;
         } else if (var5 != var20) {
            var5.addSuppressed(var20);
         }

         throw var5;
      }

      return List.copyOf(var4);
   }

   public synchronized void delete(long var1, UUID var3, UUID var4, String var5) throws Exception {
      this.tx(() -> {
         Throwable var6 = null;
         Object var7 = null;

         try {
            PreparedStatement var8 = this.statement("UPDATE penalties SET deleted=1 WHERE id=? AND target=? AND deleted=0", var1, var3);

            try {
               if (var8.executeUpdate() != 1) {
                  throw new IllegalStateException("Dieser Akteneintrag wurde bereits entfernt.");
               }
            } finally {
               if (var8 != null) {
                  var8.close();
               }
            }
         } catch (Throwable var14) {
            if (var6 == null) {
               var6 = var14;
            } else if (var6 != var14) {
               var6.addSuppressed(var14);
            }

            throw var6;
         }

         this.audit(var4, "DELETE_ENTRY", var1, var5 + " / " + var3);
         return null;
      });
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private ModerationStore511.Penalty findPenalty(long var1) throws SQLException {
      Throwable var3 = null;
      Object var4 = null;

      try {
         PreparedStatement var5 = this.statement("SELECT * FROM penalties WHERE id=?", var1);

         ModerationStore511.Penalty var10000;
         try {
            ResultSet var6 = var5.executeQuery();

            try {
               if (!var6.next()) {
                  throw new SQLException("Strafe nicht gespeichert");
               }

               var10000 = penalty(var6);
            } finally {
               if (var6 != null) {
                  var6.close();
               }
            }
         } catch (Throwable var17) {
            if (var3 == null) {
               var3 = var17;
            } else if (var3 != var17) {
               var3.addSuppressed(var17);
            }

            if (var5 != null) {
               var5.close();
            }

            throw var3;
         }

         if (var5 != null) {
            var5.close();
         }

         return var10000;
      } catch (Throwable var18) {
         if (var3 == null) {
            var3 = var18;
         } else if (var3 != var18) {
            var3.addSuppressed(var18);
         }

         throw var3;
      }
   }

   public synchronized void revoke(UUID var1, String var2, UUID var3, String var4) throws Exception {
      this.tx(
         () -> {
            long var5 = System.currentTimeMillis();
            Throwable var7 = null;
            Object var8 = null;

            try {
               PreparedStatement var9 = this.statement(
                  "UPDATE penalties SET revoked=1,revoke_by=? WHERE target=? AND type=? AND revoked=0 AND deleted=0 AND (expires=0 OR expires>?)",
                  var4,
                  var1,
                  var2,
                  var5
               );

               try {
                  if (var9.executeUpdate() == 0) {
                     throw new IllegalStateException("Für diesen Spieler besteht keine aktive " + (var2.equals("BAN") ? "Sperre" : "Chatsperre") + ".");
                  }
               } finally {
                  if (var9 != null) {
                     var9.close();
                  }
               }
            } catch (Throwable var15) {
               if (var7 == null) {
                  var7 = var15;
               } else if (var7 != var15) {
                  var7.addSuppressed(var15);
               }

               throw var7;
            }

            this.audit(var3, "REVOKE_" + var2, 0L, var1.toString());
            return null;
         }
      );
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public synchronized List<ModerationStore511.Penalty> history(UUID var1) throws SQLException {
      ArrayList var2 = new ArrayList();
      Throwable var3 = null;
      Object var4 = null;

      try {
         PreparedStatement var5 = this.statement("SELECT * FROM penalties WHERE target=? AND deleted=0 ORDER BY created DESC,id DESC", var1);

         try {
            ResultSet var6 = var5.executeQuery();

            try {
               while (var6.next()) {
                  var2.add(penalty(var6));
               }
            } finally {
               if (var6 != null) {
                  var6.close();
               }
            }
         } catch (Throwable var17) {
            if (var3 == null) {
               var3 = var17;
            } else if (var3 != var17) {
               var3.addSuppressed(var17);
            }

            if (var5 != null) {
               var5.close();
            }

            throw var3;
         }

         if (var5 != null) {
            var5.close();
         }
      } catch (Throwable var18) {
         if (var3 == null) {
            var3 = var18;
         } else if (var3 != var18) {
            var3.addSuppressed(var18);
         }

         throw var3;
      }

      return List.copyOf(var2);
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public synchronized List<ModerationStore511.Notice> notices(UUID var1) throws SQLException {
      ArrayList var2 = new ArrayList();
      Throwable var3 = null;
      Object var4 = null;

      try {
         PreparedStatement var5 = this.statement("SELECT * FROM moderation_notices WHERE owner=? ORDER BY id", var1);

         try {
            ResultSet var6 = var5.executeQuery();

            try {
               while (var6.next()) {
                  var2.add(new ModerationStore511.Notice(var6.getLong("id"), var1, var6.getString("message")));
               }
            } finally {
               if (var6 != null) {
                  var6.close();
               }
            }
         } catch (Throwable var17) {
            if (var3 == null) {
               var3 = var17;
            } else if (var3 != var17) {
               var3.addSuppressed(var17);
            }

            if (var5 != null) {
               var5.close();
            }

            throw var3;
         }

         if (var5 != null) {
            var5.close();
         }

         return var2;
      } catch (Throwable var18) {
         if (var3 == null) {
            var3 = var18;
         } else if (var3 != var18) {
            var3.addSuppressed(var18);
         }

         throw var3;
      }
   }

   public synchronized void delivered(long var1) throws SQLException {
      this.exec("DELETE FROM moderation_notices WHERE id=?", var1);
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private void refresh() throws SQLException {
      HashMap var1 = new HashMap();
      HashMap var2 = new HashMap();
      Throwable var3 = null;
      Object var4 = null;

      try {
         Statement var5 = this.db.createStatement();

         try {
            ResultSet var6 = var5.executeQuery("SELECT * FROM penalties WHERE revoked=0 AND deleted=0 AND type IN ('BAN','MUTE') ORDER BY id");

            try {
               while (var6.next()) {
                  ModerationStore511.Penalty var7 = penalty(var6);
                  if (var7.active(System.currentTimeMillis())) {
                     (var7.type.equals("BAN") ? var1 : var2).put(var7.target, var7);
                  }
               }
            } finally {
               if (var6 != null) {
                  var6.close();
               }
            }
         } catch (Throwable var18) {
            if (var3 == null) {
               var3 = var18;
            } else if (var3 != var18) {
               var3.addSuppressed(var18);
            }

            if (var5 != null) {
               var5.close();
            }

            throw var3;
         }

         if (var5 != null) {
            var5.close();
         }
      } catch (Throwable var19) {
         if (var3 == null) {
            var3 = var19;
         } else if (var3 != var19) {
            var3.addSuppressed(var19);
         }

         throw var3;
      }

      this.bans = Map.copyOf(var1);
      this.mutes = Map.copyOf(var2);
   }

   public ModerationStore511.Penalty active(UUID var1, String var2) {
      ModerationStore511.Penalty var3 = (var2.equals("BAN") ? this.bans : this.mutes).get(var1);
      return var3 != null && var3.active(System.currentTimeMillis()) ? var3 : null;
   }

   @Override
   public synchronized void close() throws SQLException {
      this.db.close();
   }

   public record Notice(long id, UUID owner, String text) {
   }

   public record Penalty(
      long id,
      UUID target,
      String targetName,
      String type,
      String reason,
      UUID actor,
      String actorName,
      long created,
      long expires,
      boolean revoked,
      String revokeBy,
      long report
   ) {
      public boolean active(long var1) {
         return !this.revoked && !this.type.equals("WARN") && (this.expires == 0L || this.expires > var1);
      }
   }

   public record Report(
      long id,
      UUID target,
      String targetName,
      UUID reporter,
      String reporterName,
      String reasons,
      String text,
      String targetWorld,
      String reporterWorld,
      long created,
      String state,
      UUID owner,
      String ownerName,
      String outcome,
      long punishment
   ) {
   }

   private interface Work<T> {
      T run() throws Exception;
   }
}
