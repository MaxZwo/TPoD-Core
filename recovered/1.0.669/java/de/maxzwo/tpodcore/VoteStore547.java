package de.maxzwo.tpodcore;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class VoteStore547 implements AutoCloseable {
   final Connection db;

   VoteStore547(Path var1) throws Exception {
      Files.createDirectories(var1.toAbsolutePath().getParent());
      Class.forName("org.sqlite.JDBC");
      this.db = DriverManager.getConnection("jdbc:sqlite:" + var1.toAbsolutePath());

      try (Statement var2 = this.db.createStatement()) {
         var2.execute("PRAGMA journal_mode=WAL");
         var2.execute("PRAGMA synchronous=FULL");
         var2.execute("PRAGMA busy_timeout=5000");
         var2.execute("CREATE TABLE IF NOT EXISTS metadata(key TEXT PRIMARY KEY,value TEXT NOT NULL)");
         var2.execute("INSERT OR IGNORE INTO metadata VALUES('tracking-started','" + System.currentTimeMillis() + "')");
         var2.execute("CREATE TABLE IF NOT EXISTS votes(id TEXT PRIMARY KEY,player TEXT NOT NULL,site TEXT NOT NULL,day TEXT NOT NULL,time INTEGER NOT NULL)");
         var2.execute("CREATE INDEX IF NOT EXISTS votes_calendar ON votes(player,day,site)");
         var2.execute("CREATE TABLE IF NOT EXISTS vote_days(player TEXT NOT NULL,day TEXT NOT NULL,ordinal INTEGER NOT NULL,PRIMARY KEY(player,day))");
         var2.execute("CREATE TABLE IF NOT EXISTS normal_rewards(receipt TEXT PRIMARY KEY,amount INTEGER NOT NULL)");
         var2.execute("CREATE TABLE IF NOT EXISTS gold(player TEXT PRIMARY KEY,balance INTEGER NOT NULL DEFAULT 0 CHECK(balance>=0))");
         var2.execute("CREATE TABLE IF NOT EXISTS daily_bonus(player TEXT NOT NULL,day TEXT NOT NULL,amount INTEGER NOT NULL,PRIMARY KEY(player,day))");
         var2.execute(
            "CREATE TABLE IF NOT EXISTS gold_purchases(id TEXT PRIMARY KEY,player TEXT NOT NULL,item TEXT NOT NULL,cost INTEGER NOT NULL,state TEXT NOT NULL,created INTEGER NOT NULL)"
         );
      }
   }

   synchronized LocalDate started() throws Exception {
      try (
         Statement var1 = this.db.createStatement();
         ResultSet var2 = var1.executeQuery("SELECT value FROM metadata WHERE key='tracking-started'");
      ) {
         return var2.next()
            ? Instant.ofEpochMilli(Long.parseLong(var2.getString(1))).atZone(ZoneId.of("Europe/Berlin")).toLocalDate()
            : LocalDate.now(ZoneId.of("Europe/Berlin"));
      }
   }

   synchronized Set<String> sites(UUID var1, LocalDate var2) throws Exception {
      HashSet var3 = new HashSet();

      try (PreparedStatement var4 = this.db.prepareStatement("SELECT DISTINCT site FROM votes WHERE player=? AND day=?")) {
         var4.setString(1, var1.toString());
         var4.setString(2, var2.toString());

         try (ResultSet var5 = var4.executeQuery()) {
            while (var5.next()) {
               var3.add(var5.getString(1));
            }
         }
      }

      return var3;
   }

   synchronized int gold(UUID var1) throws Exception {
      try (PreparedStatement var2 = this.db.prepareStatement("SELECT balance FROM gold WHERE player=?")) {
         var2.setString(1, var1.toString());

         try (ResultSet var3 = var2.executeQuery()) {
            return var3.next() ? var3.getInt(1) : 0;
         }
      }
   }

   void setGold(UUID var1, int var2) throws Exception {
      if (var2 < 0) {
         throw new IllegalArgumentException("Negative Coins");
      }

      try (PreparedStatement var3 = this.db
            .prepareStatement("INSERT INTO gold(player,balance) VALUES(?,?) ON CONFLICT(player) DO UPDATE SET balance=excluded.balance")) {
         var3.setString(1, var1.toString());
         var3.setInt(2, var2);
         var3.executeUpdate();
      }
   }

   synchronized int changeGold(UUID var1, int var2, int var3, boolean var4) throws Exception {
      int var5 = this.gold(var1);
      long var6 = var4 ? var2 : (long)var5 + var2;
      if (var6 >= 0L && var6 <= var3) {
         this.setGold(var1, (int)var6);
         return (int)var6;
      } else {
         throw new IllegalArgumentException("Der Kontostand muss zwischen 0 und " + var3 + " liegen.");
      }
   }

   synchronized int record(UUID var1, String var2, String var3, long var4, int var6, int var7, Set<String> var8) throws Exception {
      if (var4 > 0L && var3 != null && !var3.isBlank() && var8.contains(var2)) {
         LocalDate var9 = Instant.ofEpochMilli(var4).atZone(ZoneId.of("Europe/Berlin")).toLocalDate();
         this.db.setAutoCommit(false);

         try (PreparedStatement var11 = this.db.prepareStatement("INSERT OR IGNORE INTO votes(id,player,site,day,time) VALUES(?,?,?,?,?)")) {
            var11.setString(1, var3);
            var11.setString(2, var1.toString());
            var11.setString(3, var2);
            var11.setString(4, var9.toString());
            var11.setLong(5, var4);
            int var10 = var11.executeUpdate();
            int var34 = 0;
            if (var10 > 0 && var6 > 0 && this.sites(var1, var9).containsAll(var8)) {
               try (PreparedStatement var12 = this.db.prepareStatement("INSERT OR IGNORE INTO daily_bonus(player,day,amount) VALUES(?,?,0)")) {
                  var12.setString(1, var1.toString());
                  var12.setString(2, var9.toString());
                  if (var12.executeUpdate() > 0) {
                     int var13 = this.gold(var1);
                     var34 = Math.min(var6, Math.max(0, var7 - var13));
                     this.setGold(var1, var13 + var34);

                     try (PreparedStatement var14 = this.db.prepareStatement("UPDATE daily_bonus SET amount=? WHERE player=? AND day=?")) {
                        var14.setInt(1, var34);
                        var14.setString(2, var1.toString());
                        var14.setString(3, var9.toString());
                        var14.executeUpdate();
                     }
                  }
               }
            }

            this.db.commit();
            return var34;
         } catch (Exception var32) {
            this.db.rollback();
            throw var32;
         } finally {
            this.db.setAutoCommit(true);
         }
      } else {
         return 0;
      }
   }

   synchronized int voteDay(UUID var1, LocalDate var2, boolean var3) throws Exception {
      try (PreparedStatement var4 = this.db.prepareStatement("SELECT ordinal FROM vote_days WHERE player=? AND day=?")) {
         var4.setString(1, var1.toString());
         var4.setString(2, var2.toString());

         try (ResultSet var5 = var4.executeQuery()) {
            if (var5.next()) {
               return var5.getInt(1);
            }
         }
      }

      int var19;
      try (PreparedStatement var20 = this.db.prepareStatement("SELECT COALESCE(MAX(ordinal),0)+1 FROM vote_days WHERE player=?")) {
         var20.setString(1, var1.toString());

         try (ResultSet var22 = var20.executeQuery()) {
            var19 = var22.getInt(1);
         }
      }

      if (var3) {
         try (PreparedStatement var21 = this.db.prepareStatement("INSERT INTO vote_days VALUES(?,?,?)")) {
            var21.setString(1, var1.toString());
            var21.setString(2, var2.toString());
            var21.setInt(3, var19);
            var21.executeUpdate();
         }
      }

      return var19;
   }

   synchronized int claimNormal(UUID var1, LocalDate var2, String var3) throws Exception {
      this.db.setAutoCommit(false);

      try {
         int var4 = this.voteDay(var1, var2, true);
         int var5 = var4 % 7 == 0 ? 8 : 2;

         try (PreparedStatement var6 = this.db.prepareStatement("INSERT OR IGNORE INTO normal_rewards VALUES(?,?)")) {
            var6.setString(1, var3);
            var6.setInt(2, var5);
            if (var6.executeUpdate() == 0) {
               var5 = 0;
            }
         }

         this.db.commit();
         return var5;
      } catch (Exception var16) {
         this.db.rollback();
         throw var16;
      } finally {
         this.db.setAutoCommit(true);
      }
   }

   synchronized UUID reserve(UUID var1, String var2, int var3) throws Exception {
      if (var3 <= 0) {
         throw new IllegalArgumentException("Ungültiger Preis");
      }

      UUID var4 = UUID.randomUUID();
      this.db.setAutoCommit(false);

      try (PreparedStatement var5 = this.db.prepareStatement("UPDATE gold SET balance=balance-? WHERE player=? AND balance>=?")) {
         var5.setInt(1, var3);
         var5.setString(2, var1.toString());
         var5.setInt(3, var3);
         if (var5.executeUpdate() != 1) {
            this.db.rollback();
            return null;
         }

         try (PreparedStatement var21 = this.db.prepareStatement("INSERT INTO gold_purchases VALUES(?,?,?,?,?,?)")) {
            var21.setString(1, var4.toString());
            var21.setString(2, var1.toString());
            var21.setString(3, var2);
            var21.setInt(4, var3);
            var21.setString(5, "PENDING");
            var21.setLong(6, System.currentTimeMillis());
            var21.executeUpdate();
         }

         this.db.commit();
         return var4;
      } catch (Exception var19) {
         this.db.rollback();
         throw var19;
      } finally {
         this.db.setAutoCommit(true);
      }
   }

   synchronized void finish(UUID var1, boolean var2) throws Exception {
      this.db.setAutoCommit(false);

      try {
         String var3 = null;
         int var4 = 0;

         try (PreparedStatement var5 = this.db.prepareStatement("SELECT player,cost FROM gold_purchases WHERE id=? AND state='PENDING'")) {
            var5.setString(1, var1.toString());

            try (ResultSet var6 = var5.executeQuery()) {
               if (var6.next()) {
                  var3 = var6.getString(1);
                  var4 = var6.getInt(2);
               }
            }
         }

         if (var3 != null) {
            if (!var2) {
               this.setGold(UUID.fromString(var3), Math.addExact(this.gold(UUID.fromString(var3)), var4));
            }

            try (PreparedStatement var26 = this.db.prepareStatement("UPDATE gold_purchases SET state=? WHERE id=? AND state='PENDING'")) {
               var26.setString(1, var2 ? "COMPLETE" : "REFUNDED");
               var26.setString(2, var1.toString());
               var26.executeUpdate();
            }
         }

         this.db.commit();
      } catch (Exception var24) {
         this.db.rollback();
         throw var24;
      } finally {
         this.db.setAutoCommit(true);
      }
   }

   synchronized int pending() throws Exception {
      try (
         Statement var1 = this.db.createStatement();
         ResultSet var2 = var1.executeQuery("SELECT COUNT(*) FROM gold_purchases WHERE state='PENDING'");
      ) {
         return var2.next() ? var2.getInt(1) : 0;
      }
   }

   @Override
   public synchronized void close() throws Exception {
      this.db.close();
   }
}
