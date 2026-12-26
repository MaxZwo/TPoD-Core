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
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class VoteStore552 implements AutoCloseable {
   final Connection db;

   VoteStore552(Path var1) throws Exception {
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

      try (Statement var9 = this.db.createStatement()) {
         var9.execute(
            "CREATE TABLE IF NOT EXISTS accounts(player TEXT PRIMARY KEY,name TEXT NOT NULL,points INTEGER NOT NULL DEFAULT 0 CHECK(points>=0),legacy_total INTEGER NOT NULL DEFAULT 0,legacy_day INTEGER NOT NULL DEFAULT 0,legacy_week INTEGER NOT NULL DEFAULT 0,legacy_month INTEGER NOT NULL DEFAULT 0,anchor TEXT NOT NULL)"
         );
         var9.execute("CREATE UNIQUE INDEX IF NOT EXISTS account_names ON accounts(name COLLATE NOCASE)");
         var9.execute(
            "CREATE TABLE IF NOT EXISTS core_votes(receipt TEXT PRIMARY KEY,player TEXT NOT NULL,site TEXT NOT NULL,day TEXT NOT NULL,time INTEGER NOT NULL,reward INTEGER NOT NULL,UNIQUE(player,site,day))"
         );
         var9.execute("CREATE TABLE IF NOT EXISTS pending_votes(receipt TEXT PRIMARY KEY,name TEXT NOT NULL,site TEXT NOT NULL,time INTEGER NOT NULL)");
         var9.execute(
            "CREATE TABLE IF NOT EXISTS core_purchases(id TEXT PRIMARY KEY,player TEXT NOT NULL,item TEXT NOT NULL,cost INTEGER NOT NULL,currency TEXT NOT NULL,state TEXT NOT NULL,created INTEGER NOT NULL)"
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

   synchronized void setup552() throws Exception {
      try (Statement var1 = this.db.createStatement()) {
         var1.execute(
            "CREATE TABLE IF NOT EXISTS reset_vote_archive(receipt TEXT PRIMARY KEY,player TEXT NOT NULL,site TEXT NOT NULL,day TEXT NOT NULL,time INTEGER NOT NULL,reward INTEGER NOT NULL)"
         );
         var1.execute(
            "CREATE TABLE IF NOT EXISTS reset_site_archive(id TEXT PRIMARY KEY,player TEXT NOT NULL,site TEXT NOT NULL,day TEXT NOT NULL,time INTEGER NOT NULL)"
         );
         var1.execute(
            "CREATE TABLE IF NOT EXISTS streak_days(player TEXT NOT NULL,day TEXT NOT NULL,revived INTEGER NOT NULL DEFAULT 0,PRIMARY KEY(player,day))"
         );
         var1.execute("CREATE TABLE IF NOT EXISTS vote_streak_resets(player TEXT NOT NULL,month TEXT NOT NULL,day TEXT NOT NULL,PRIMARY KEY(player,month))");
         var1.execute("CREATE TABLE IF NOT EXISTS vote_adjustments(player TEXT PRIMARY KEY,amount INTEGER NOT NULL DEFAULT 0)");
         var1.execute("CREATE TABLE IF NOT EXISTS month_gold(player TEXT NOT NULL,month TEXT NOT NULL,amount INTEGER NOT NULL,PRIMARY KEY(player,month))");
      }

      if (!this.meta("streak552-import")) {
         try (Statement var8 = this.db.createStatement()) {
            var8.execute("INSERT OR IGNORE INTO streak_days SELECT player,day,0 FROM vote_days");
         }

         this.mark("streak552-import", "true");
      }
   }

   synchronized int streak(UUID var1, LocalDate var2, boolean var3) throws Exception {
      String var4 = var2.withDayOfMonth(1).toString();

      try (PreparedStatement var5 = this.db.prepareStatement("SELECT day FROM vote_streak_resets WHERE player=? AND month=?")) {
         var5.setString(1, var1.toString());
         var5.setString(2, YearMonth.from(var2).toString());

         try (ResultSet var6 = var5.executeQuery()) {
            if (var6.next() && var6.getString(1).compareTo(var4) > 0) {
               var4 = var6.getString(1);
            }
         }
      }

      int var18;
      try (PreparedStatement var19 = this.db.prepareStatement("SELECT COUNT(*) FROM streak_days WHERE player=? AND day>=? AND day<=?")) {
         var19.setString(1, var1.toString());
         var19.setString(2, var4);
         var19.setString(3, var2.toString());

         try (ResultSet var7 = var19.executeQuery()) {
            var18 = var7.next() ? var7.getInt(1) : 0;
         }
      }

      boolean var20 = this.tracked(var1, var2);
      return var18 + (var3 && !var20 ? 1 : 0);
   }

   synchronized boolean tracked(UUID var1, LocalDate var2) throws Exception {
      try (PreparedStatement var3 = this.db.prepareStatement("SELECT 1 FROM streak_days WHERE player=? AND day=?")) {
         var3.setString(1, var1.toString());
         var3.setString(2, var2.toString());

         try (ResultSet var4 = var3.executeQuery()) {
            return var4.next();
         }
      }
   }

   synchronized void addDay(UUID var1, LocalDate var2, boolean var3) throws Exception {
      try (PreparedStatement var4 = this.db.prepareStatement("INSERT OR IGNORE INTO streak_days VALUES(?,?,?)")) {
         var4.setString(1, var1.toString());
         var4.setString(2, var2.toString());
         var4.setInt(3, var3 ? 1 : 0);
         var4.executeUpdate();
      }
   }

   synchronized boolean revived(UUID var1, LocalDate var2) throws Exception {
      try (PreparedStatement var3 = this.db.prepareStatement("SELECT revived FROM streak_days WHERE player=? AND day=?")) {
         var3.setString(1, var1.toString());
         var3.setString(2, var2.toString());

         try (ResultSet var4 = var3.executeQuery()) {
            return var4.next() && var4.getInt(1) != 0;
         }
      }
   }

   synchronized int resetToday(UUID var1, LocalDate var2) throws Exception {
      this.db.setAutoCommit(false);

      try {
         int var3 = this.sites(var1, var2).size();

         for (String var5 : List.of(
            "INSERT OR IGNORE INTO reset_vote_archive SELECT * FROM core_votes WHERE player=? AND day=?",
            "INSERT OR IGNORE INTO reset_site_archive SELECT * FROM votes WHERE player=? AND day=?",
            "DELETE FROM core_votes WHERE player=? AND day=?",
            "DELETE FROM votes WHERE player=? AND day=?"
         )) {
            try (PreparedStatement var6 = this.db.prepareStatement(var5)) {
               var6.setString(1, var1.toString());
               var6.setString(2, var2.toString());
               var6.executeUpdate();
            }
         }

         this.db.commit();
         return var3;
      } catch (Exception var16) {
         this.db.rollback();
         throw var16;
      } finally {
         this.db.setAutoCommit(true);
      }
   }

   synchronized int monthGold(UUID var1, YearMonth var2) throws Exception {
      try (PreparedStatement var3 = this.db.prepareStatement("SELECT amount FROM month_gold WHERE player=? AND month=?")) {
         var3.setString(1, var1.toString());
         var3.setString(2, var2.toString());

         try (ResultSet var4 = var3.executeQuery()) {
            return var4.next() ? var4.getInt(1) : 0;
         }
      }
   }

   synchronized int changePoints(UUID var1, int var2, boolean var3, int var4) throws Exception {
      long var5 = var3 ? var2 : (long)this.points(var1) + var2;
      if (var5 >= 0L && (var4 <= 0 || var5 <= var4)) {
         try (PreparedStatement var7 = this.db.prepareStatement("UPDATE accounts SET points=? WHERE player=?")) {
            var7.setInt(1, (int)var5);
            var7.setString(2, var1.toString());
            var7.executeUpdate();
         }

         return (int)var5;
      } else {
         throw new IllegalArgumentException("Der Kontostand muss zwischen 0 und " + var4 + " liegen.");
      }
   }

   synchronized void editVotes(UUID var1, int var2, boolean var3) throws Exception {
      int var4 = this.total(var1, "all");
      int var5 = var3 ? var2 : Math.addExact(var4, var2);
      if (var5 < 0) {
         throw new IllegalArgumentException("Die Vote-Anzahl darf nicht negativ sein.");
      }

      try (PreparedStatement var6 = this.db
            .prepareStatement("INSERT INTO vote_adjustments VALUES(?,?) ON CONFLICT(player) DO UPDATE SET amount=amount+excluded.amount")) {
         var6.setString(1, var1.toString());
         var6.setInt(2, var5 - var4);
         var6.executeUpdate();
      }
   }

   synchronized int adjustment(UUID var1) throws Exception {
      try (PreparedStatement var2 = this.db.prepareStatement("SELECT amount FROM vote_adjustments WHERE player=?")) {
         var2.setString(1, var1.toString());

         try (ResultSet var3 = var2.executeQuery()) {
            return var3.next() ? var3.getInt(1) : 0;
         }
      }
   }

   synchronized void resetStreak(UUID var1, LocalDate var2) throws Exception {
      try (PreparedStatement var3 = this.db.prepareStatement("INSERT OR REPLACE INTO vote_streak_resets VALUES(?,?,?)")) {
         var3.setString(1, var1.toString());
         var3.setString(2, YearMonth.from(var2).toString());
         var3.setString(3, var2.plusDays(1L).toString());
         var3.executeUpdate();
      }
   }

   synchronized void revive(UUID var1, LocalDate var2) throws Exception {
      if (var2.isAfter(LocalDate.now(Vote552.ZONE))) {
         throw new IllegalArgumentException("Ein zukünftiger Tag kann nicht wiederbelebt werden.");
      }

      this.addDay(var1, var2, true);

      try (PreparedStatement var3 = this.db.prepareStatement("DELETE FROM vote_streak_resets WHERE player=? AND month=?")) {
         var3.setString(1, var1.toString());
         var3.setString(2, YearMonth.from(var2).toString());
         var3.executeUpdate();
      }
   }

   synchronized int pendingCore() throws Exception {
      try (
         Statement var1 = this.db.createStatement();
         ResultSet var2 = var1.executeQuery("SELECT COUNT(*) FROM core_purchases WHERE state='PENDING'");
      ) {
         return var2.next() ? var2.getInt(1) : 0;
      }
   }

   synchronized boolean meta(String var1) throws Exception {
      try (PreparedStatement var2 = this.db.prepareStatement("SELECT 1 FROM metadata WHERE key=?")) {
         var2.setString(1, var1);

         try (ResultSet var3 = var2.executeQuery()) {
            return var3.next();
         }
      }
   }

   synchronized void mark(String var1, String var2) throws Exception {
      try (PreparedStatement var3 = this.db.prepareStatement("INSERT OR REPLACE INTO metadata VALUES(?,?)")) {
         var3.setString(1, var1);
         var3.setString(2, var2);
         var3.executeUpdate();
      }
   }

   synchronized void account(UUID var1, String var2) throws Exception {
      try (PreparedStatement var3 = this.db
            .prepareStatement("INSERT INTO accounts(player,name,anchor) VALUES(?,?,?) ON CONFLICT(player) DO UPDATE SET name=excluded.name")) {
         var3.setString(1, var1.toString());
         var3.setString(2, var2);
         var3.setString(3, LocalDate.now(Vote552.ZONE).toString());
         var3.executeUpdate();
      }
   }

   synchronized UUID find(String var1) throws Exception {
      try (PreparedStatement var2 = this.db.prepareStatement("SELECT player FROM accounts WHERE name=? COLLATE NOCASE")) {
         var2.setString(1, var1);

         try (ResultSet var3 = var2.executeQuery()) {
            return var3.next() ? UUID.fromString(var3.getString(1)) : null;
         }
      }
   }

   synchronized int points(UUID var1) throws Exception {
      try (PreparedStatement var2 = this.db.prepareStatement("SELECT points FROM accounts WHERE player=?")) {
         var2.setString(1, var1.toString());

         try (ResultSet var3 = var2.executeQuery()) {
            return var3.next() ? var3.getInt(1) : 0;
         }
      }
   }

   synchronized long last(UUID var1, String var2) throws Exception {
      try (PreparedStatement var3 = this.db.prepareStatement("SELECT MAX(time) FROM votes WHERE player=? AND site=?")) {
         var3.setString(1, var1.toString());
         var3.setString(2, var2);

         try (ResultSet var4 = var3.executeQuery()) {
            return var4.next() ? var4.getLong(1) : 0L;
         }
      }
   }

   synchronized int receive(UUID var1, String var2, String var3, String var4, long var5, int var7, int var8, int var9, long var10) throws Exception {
      if (Vote552.SERVICES.contains(var3) && var5 > 0L) {
         LocalDate var12 = Instant.ofEpochMilli(var5).atZone(Vote552.ZONE).toLocalDate();
         this.account(var1, var2);
         this.db.setAutoCommit(false);

         try (PreparedStatement var13 = this.db
               .prepareStatement("SELECT 1 FROM reset_vote_archive WHERE receipt=? UNION ALL SELECT 1 FROM reset_site_archive WHERE id=?")) {
            var13.setString(1, var4);
            var13.setString(2, var4);

            try (ResultSet var14 = var13.executeQuery()) {
               if (var14.next()) {
                  this.db.rollback();
                  return -1;
               }
            }

            try (PreparedStatement var69 = this.db.prepareStatement("SELECT 1 FROM core_votes WHERE receipt=? OR (player=? AND site=? AND day=?)")) {
               var69.setString(1, var4);
               var69.setString(2, var1.toString());
               var69.setString(3, var3);
               var69.setString(4, var12.toString());

               try (ResultSet var72 = var69.executeQuery()) {
                  if (var72.next()) {
                     this.db.rollback();
                     return -1;
                  }
               }
            }

            try (PreparedStatement var70 = this.db.prepareStatement("SELECT 1 FROM votes WHERE player=? AND site=? AND day=?")) {
               var70.setString(1, var1.toString());
               var70.setString(2, var3);
               var70.setString(3, var12.toString());

               try (ResultSet var73 = var70.executeQuery()) {
                  if (var73.next()) {
                     this.db.rollback();
                     return -1;
                  }
               }
            }

            this.addDay(var1, var12, false);
            int var71 = this.streak(var1, var12, false);
            int var74 = var71 > 0 && var71 % 7 == 0 ? 8 : 2;
            int var75 = this.points(var1);
            int var16 = var7 > 0 ? Math.min(var74, Math.max(0, var7 - var75)) : var74;

            try (PreparedStatement var17 = this.db.prepareStatement("UPDATE accounts SET points=points+? WHERE player=?")) {
               var17.setInt(1, var16);
               var17.setString(2, var1.toString());
               var17.executeUpdate();
            }

            try (PreparedStatement var78 = this.db.prepareStatement("INSERT INTO core_votes VALUES(?,?,?,?,?,?)")) {
               var78.setString(1, var4);
               var78.setString(2, var1.toString());
               var78.setString(3, var3);
               var78.setString(4, var12.toString());
               var78.setLong(5, var5);
               var78.setInt(6, var74);
               var78.executeUpdate();
            }

            try (PreparedStatement var79 = this.db.prepareStatement("INSERT OR IGNORE INTO votes VALUES(?,?,?,?,?)")) {
               var79.setString(1, var4);
               var79.setString(2, var1.toString());
               var79.setString(3, var3);
               var79.setString(4, var12.toString());
               var79.setLong(5, var5);
               var79.executeUpdate();
            }

            if (var8 > 0 && this.sites(var1, var12).containsAll(Vote552.SERVICES)) {
               try (PreparedStatement var80 = this.db.prepareStatement("INSERT OR IGNORE INTO daily_bonus VALUES(?,?,?)")) {
                  int var18 = Math.min(var8, Math.max(0, var9 - this.gold(var1)));
                  var80.setString(1, var1.toString());
                  var80.setString(2, var12.toString());
                  var80.setInt(3, var18);
                  if (var80.executeUpdate() > 0) {
                     this.setGold(var1, this.gold(var1) + var18);
                  }
               }
            }

            if (var71 >= 25) {
               try (PreparedStatement var81 = this.db.prepareStatement("INSERT OR IGNORE INTO month_gold VALUES(?,?,?)")) {
                  int var82 = Math.min(1, Math.max(0, var9 - this.gold(var1)));
                  var81.setString(1, var1.toString());
                  var81.setString(2, YearMonth.from(var12).toString());
                  var81.setInt(3, var82);
                  if (var81.executeUpdate() > 0) {
                     this.setGold(var1, this.gold(var1) + var82);
                  }
               }
            }

            this.db.commit();
            return var16;
         } catch (Exception var67) {
            this.db.rollback();
            throw var67;
         } finally {
            this.db.setAutoCommit(true);
         }
      } else {
         return -1;
      }
   }

   synchronized int total(UUID var1, String var2) throws Exception {
      LocalDate var3 = LocalDate.now(Vote552.ZONE);
      LocalDate var4 = var2.equals("day")
         ? var3
         : (
            var2.equals("week")
               ? var3.minusDays(var3.getDayOfWeek().getValue() - 1)
               : (var2.equals("month") ? var3.withDayOfMonth(1) : LocalDate.of(1970, 1, 1))
         );
      byte var5 = 0;

      try (PreparedStatement var6 = this.db.prepareStatement("SELECT legacy_total,legacy_day,legacy_week,legacy_month,anchor FROM accounts WHERE player=?")) {
         var6.setString(1, var1.toString());

         try (ResultSet var7 = var6.executeQuery()) {
            if (var7.next()) {
               LocalDate var8 = LocalDate.parse(var7.getString(5));
               var5 = (byte)(var2.equals("all")
                  ? var7.getInt(1)
                  : (!var8.isBefore(var4) && !var8.isAfter(var3) ? var7.getInt(var2.equals("day") ? 2 : (var2.equals("week") ? 3 : 4)) : 0));
            }
         }
      }

      try (PreparedStatement var18 = this.db
            .prepareStatement(
               "SELECT COUNT(*) FROM (SELECT player,day FROM core_votes UNION ALL SELECT player,day FROM reset_vote_archive) WHERE player=? AND day>=? AND day<=?"
            )) {
         var18.setString(1, var1.toString());
         var18.setString(2, var4.toString());
         var18.setString(3, var3.toString());

         try (ResultSet var19 = var18.executeQuery()) {
            return Math.max(0, var5 + (var19.next() ? var19.getInt(1) : 0) + (var2.equals("all") ? this.adjustment(var1) : 0));
         }
      }
   }

   synchronized UUID reserveCore(UUID var1, String var2, int var3, boolean var4) throws Exception {
      if (var3 <= 0) {
         throw new IllegalArgumentException("Ungültiger Preis");
      }

      this.db.setAutoCommit(false);

      try {
         if (var4) {
            if (this.gold(var1) < var3) {
               this.db.rollback();
               return null;
            }

            this.setGold(var1, this.gold(var1) - var3);
         } else {
            try (PreparedStatement var5 = this.db.prepareStatement("UPDATE accounts SET points=points-? WHERE player=? AND points>=?")) {
               var5.setInt(1, var3);
               var5.setString(2, var1.toString());
               var5.setInt(3, var3);
               if (var5.executeUpdate() != 1) {
                  this.db.rollback();
                  return null;
               }
            }
         }

         UUID var22 = UUID.randomUUID();

         try (PreparedStatement var23 = this.db.prepareStatement("INSERT INTO core_purchases VALUES(?,?,?,?,?,'PENDING',?)")) {
            var23.setString(1, var22.toString());
            var23.setString(2, var1.toString());
            var23.setString(3, var2);
            var23.setInt(4, var3);
            var23.setString(5, var4 ? "gold" : "normal");
            var23.setLong(6, System.currentTimeMillis());
            var23.executeUpdate();
         }

         this.db.commit();
         return var22;
      } catch (Exception var20) {
         this.db.rollback();
         throw var20;
      } finally {
         this.db.setAutoCommit(true);
      }
   }

   synchronized void finishCore(UUID var1, boolean var2) throws Exception {
      this.db.setAutoCommit(false);

      try {
         try (PreparedStatement var3 = this.db.prepareStatement("SELECT player,cost,currency FROM core_purchases WHERE id=? AND state='PENDING'")) {
            var3.setString(1, var1.toString());

            try (ResultSet var4 = var3.executeQuery()) {
               if (var4.next() && !var2) {
                  UUID var5 = UUID.fromString(var4.getString(1));
                  int var6 = var4.getInt(2);
                  if (var4.getString(3).equals("gold")) {
                     this.setGold(var5, Math.addExact(this.gold(var5), var6));
                  } else {
                     try (PreparedStatement var7 = this.db.prepareStatement("UPDATE accounts SET points=points+? WHERE player=?")) {
                        var7.setInt(1, var6);
                        var7.setString(2, var5.toString());
                        var7.executeUpdate();
                     }
                  }
               }
            }
         }

         try (PreparedStatement var31 = this.db.prepareStatement("UPDATE core_purchases SET state=? WHERE id=? AND state='PENDING'")) {
            var31.setString(1, var2 ? "COMPLETE" : "REFUNDED");
            var31.setString(2, var1.toString());
            var31.executeUpdate();
         }

         this.db.commit();
      } catch (Exception var29) {
         this.db.rollback();
         throw var29;
      } finally {
         this.db.setAutoCommit(true);
      }
   }

   synchronized void queue(String var1, String var2, String var3, long var4) throws Exception {
      try (PreparedStatement var6 = this.db.prepareStatement("INSERT OR IGNORE INTO pending_votes VALUES(?,?,?,?)")) {
         var6.setString(1, var3);
         var6.setString(2, var1);
         var6.setString(3, var2);
         var6.setLong(4, var4);
         var6.executeUpdate();
      }
   }

   synchronized List<Object[]> queued(String var1) throws Exception {
      ArrayList var2 = new ArrayList();

      try (PreparedStatement var3 = this.db.prepareStatement("SELECT receipt,site,time FROM pending_votes WHERE name=? COLLATE NOCASE ORDER BY time")) {
         var3.setString(1, var1);

         try (ResultSet var4 = var3.executeQuery()) {
            while (var4.next()) {
               var2.add(new Object[]{var4.getString(1), var4.getString(2), var4.getLong(3)});
            }
         }
      }

      return var2;
   }

   synchronized void dequeue(String var1) throws Exception {
      try (PreparedStatement var2 = this.db.prepareStatement("DELETE FROM pending_votes WHERE receipt=?")) {
         var2.setString(1, var1);
         var2.executeUpdate();
      }
   }

   synchronized int importUsers(Path var1, LocalDate var2, Map<String, String> var3) throws Exception {
      if (this.meta("votingplugin-import")) {
         return 0;
      }

      int var4 = 0;

      try (
         Connection var5 = DriverManager.getConnection("jdbc:sqlite:" + var1.toAbsolutePath().toUri() + "?mode=ro");
         Statement var6 = var5.createStatement();
         ResultSet var7 = var6.executeQuery("SELECT * FROM Users");
      ) {
         this.db.setAutoCommit(false);

         try {
            while (var7.next()) {
               UUID var8 = UUID.fromString(var7.getString("uuid"));
               String var9 = var7.getString("PlayerName");
               if (var9 != null && !var9.isBlank()) {
                  try (PreparedStatement var10 = this.db.prepareStatement("INSERT OR IGNORE INTO accounts VALUES(?,?,?,?,?,?,?,?)")) {
                     var10.setString(1, var8.toString());
                     var10.setString(2, var9);
                     var10.setInt(3, Math.max(0, var7.getInt("Points")));
                     var10.setInt(4, Math.max(0, var7.getInt("AllTimeTotal")));
                     var10.setInt(5, Math.max(0, var7.getInt("DailyTotal")));
                     var10.setInt(6, Math.max(0, var7.getInt("WeeklyTotal")));
                     var10.setInt(7, Math.max(0, var7.getInt("MonthTotal")));
                     var10.setString(8, var2.toString());
                     var4 += var10.executeUpdate();
                  }

                  String var49 = var7.getString("LastVotes");
                  if (var49 != null) {
                     for (String var14 : var49.split("%line%")) {
                        String[] var15 = var14.split("//", 2);
                        String var16 = var15.length == 2 ? (String)var3.get(var15[0]) : null;
                        if (var16 != null && Vote552.SERVICES.contains(var16)) {
                           long var17;
                           try {
                              var17 = Long.parseLong(var15[1]);
                           } catch (NumberFormatException var43) {
                              continue;
                           }

                           if (var17 > 0L) {
                              try (PreparedStatement var19 = this.db.prepareStatement("INSERT OR IGNORE INTO votes VALUES(?,?,?,?,?)")) {
                                 var19.setString(1, "import:" + var8 + ":" + var16 + ":" + var17);
                                 var19.setString(2, var8.toString());
                                 var19.setString(3, var16);
                                 var19.setString(4, Instant.ofEpochMilli(var17).atZone(Vote552.ZONE).toLocalDate().toString());
                                 var19.setLong(5, var17);
                                 var19.executeUpdate();
                              }
                           }
                        }
                     }
                  }
               }
            }

            this.mark("votingplugin-import", var1.toString());
            this.db.commit();
            return var4;
         } catch (Exception var44) {
            this.db.rollback();
            throw var44;
         } finally {
            this.db.setAutoCommit(true);
         }
      }
   }
}
