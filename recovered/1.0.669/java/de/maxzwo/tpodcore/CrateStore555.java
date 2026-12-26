package de.maxzwo.tpodcore;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

final class CrateStore555 implements AutoCloseable {
   final Connection db;

   CrateStore555(Path var1) throws Exception {
      Class.forName("org.sqlite.JDBC");
      this.db = DriverManager.getConnection("jdbc:sqlite:" + var1.toAbsolutePath());

      try (Statement var2 = this.db.createStatement()) {
         var2.execute("PRAGMA journal_mode=WAL");
         var2.execute("PRAGMA synchronous=FULL");
         var2.execute("PRAGMA busy_timeout=5000");
         var2.execute(
            "CREATE TABLE IF NOT EXISTS key_accounts(player TEXT NOT NULL,crate TEXT NOT NULL,balance INTEGER NOT NULL CHECK(balance>=0),PRIMARY KEY(player,crate))"
         );
         var2.execute(
            "CREATE TABLE IF NOT EXISTS crate_stats(player TEXT NOT NULL,crate TEXT NOT NULL,opened INTEGER NOT NULL DEFAULT 0,cooldown INTEGER NOT NULL DEFAULT 0,PRIMARY KEY(player,crate))"
         );
         var2.execute("CREATE TABLE IF NOT EXISTS reward_wins(player TEXT NOT NULL,reward TEXT NOT NULL,count INTEGER NOT NULL,PRIMARY KEY(player,reward))");
         var2.execute("CREATE TABLE IF NOT EXISTS crate_meta(key TEXT PRIMARY KEY,value TEXT NOT NULL)");
         var2.execute("CREATE TABLE IF NOT EXISTS preferences(player TEXT PRIMARY KEY,fast INTEGER NOT NULL DEFAULT 0)");
         var2.execute(
            "CREATE TABLE IF NOT EXISTS progress(player TEXT NOT NULL,crate TEXT NOT NULL,count INTEGER NOT NULL DEFAULT 0,PRIMARY KEY(player,crate))"
         );
         var2.execute(
            "CREATE TABLE IF NOT EXISTS wishes(player TEXT NOT NULL,crate TEXT NOT NULL,reward TEXT NOT NULL,position INTEGER NOT NULL,PRIMARY KEY(player,crate,reward))"
         );
         var2.execute(
            "CREATE TABLE IF NOT EXISTS openings(id TEXT PRIMARY KEY,player TEXT NOT NULL,crate TEXT NOT NULL,reward TEXT NOT NULL,state TEXT NOT NULL,time INTEGER NOT NULL)"
         );
      }

      boolean var15 = false;

      try (
         Statement var3 = this.db.createStatement();
         ResultSet var4 = var3.executeQuery("PRAGMA table_info(openings)");
      ) {
         while (var4.next()) {
            if (var4.getString("name").equals("wished")) {
               var15 = true;
            }
         }
      }

      if (!var15) {
         try (Statement var16 = this.db.createStatement()) {
            var16.execute("ALTER TABLE openings ADD COLUMN wished INTEGER NOT NULL DEFAULT 0");
         }
      }
   }

   boolean fast(UUID var1) throws Exception {
      try (PreparedStatement var2 = this.db.prepareStatement("SELECT fast FROM preferences WHERE player=?")) {
         var2.setString(1, var1.toString());

         try (ResultSet var3 = var2.executeQuery()) {
            return var3.next() && var3.getInt(1) != 0;
         }
      }
   }

   void fast(UUID var1, boolean var2) throws Exception {
      try (PreparedStatement var3 = this.db.prepareStatement("INSERT INTO preferences VALUES(?,?) ON CONFLICT(player) DO UPDATE SET fast=excluded.fast")) {
         var3.setString(1, var1.toString());
         var3.setInt(2, var2 ? 1 : 0);
         var3.executeUpdate();
      }
   }

   int progress(UUID var1, String var2) throws Exception {
      try (PreparedStatement var3 = this.db.prepareStatement("SELECT count FROM progress WHERE player=? AND crate=?")) {
         var3.setString(1, var1.toString());
         var3.setString(2, var2);

         try (ResultSet var4 = var3.executeQuery()) {
            return var4.next() ? var4.getInt(1) : 0;
         }
      }
   }

   List<String> wishes(UUID var1, String var2) throws Exception {
      ArrayList var3 = new ArrayList();

      try (PreparedStatement var4 = this.db.prepareStatement("SELECT reward FROM wishes WHERE player=? AND crate=? ORDER BY position")) {
         var4.setString(1, var1.toString());
         var4.setString(2, var2);

         try (ResultSet var5 = var4.executeQuery()) {
            while (var5.next()) {
               var3.add(var5.getString(1));
            }
         }
      }

      return var3;
   }

   boolean toggle(UUID var1, String var2, String var3) throws Exception {
      List var4 = this.wishes(var1, var2);
      if (var4.contains(var3)) {
         try (PreparedStatement var19 = this.db.prepareStatement("DELETE FROM wishes WHERE player=? AND crate=? AND reward=?")) {
            var19.setString(1, var1.toString());
            var19.setString(2, var2);
            var19.setString(3, var3);
            var19.executeUpdate();
         }

         return false;
      } else {
         if (var4.size() >= 3) {
            throw new IllegalArgumentException("Du kannst höchstens drei Gewinne auf deine Wunschliste setzen.");
         }

         try (PreparedStatement var5 = this.db.prepareStatement("INSERT INTO wishes VALUES(?,?,?,?)")) {
            var5.setString(1, var1.toString());
            var5.setString(2, var2);
            var5.setString(3, var3);

            int var6;
            try (PreparedStatement var7 = this.db.prepareStatement("SELECT COALESCE(MAX(position),0)+1 FROM wishes WHERE player=? AND crate=?")) {
               var7.setString(1, var1.toString());
               var7.setString(2, var2);

               try (ResultSet var8 = var7.executeQuery()) {
                  var6 = var8.getInt(1);
               }
            }

            var5.setInt(4, var6);
            var5.executeUpdate();
         }

         return true;
      }
   }

   UUID reserve(UUID var1, String var2, String var3) throws Exception {
      UUID var4 = UUID.randomUUID();

      try (PreparedStatement var5 = this.db.prepareStatement("INSERT INTO openings(id,player,crate,reward,state,time) VALUES(?,?,?,?,'PREPARED',?)")) {
         var5.setString(1, var4.toString());
         var5.setString(2, var1.toString());
         var5.setString(3, var2);
         var5.setString(4, var3);
         var5.setLong(5, System.currentTimeMillis());
         var5.executeUpdate();
      }

      return var4;
   }

   void state(UUID var1, String var2) throws Exception {
      try (PreparedStatement var3 = this.db.prepareStatement("UPDATE openings SET state=? WHERE id=?")) {
         var3.setString(1, var2);
         var3.setString(2, var1.toString());
         var3.executeUpdate();
      }
   }

   void complete(UUID var1, UUID var2, String var3, boolean var4) throws Exception {
      this.db.setAutoCommit(false);

      try (PreparedStatement var5 = this.db.prepareStatement("UPDATE openings SET state='COMPLETE' WHERE id=? AND state='ISSUING'")) {
         var5.setString(1, var1.toString());
         if (var5.executeUpdate() != 1) {
            this.db.rollback();
         } else {
            try (PreparedStatement var29 = this.db
                  .prepareStatement("INSERT INTO progress VALUES(?,?,?) ON CONFLICT(player,crate) DO UPDATE SET count=CASE WHEN ? THEN 0 ELSE count+1 END")) {
               var29.setString(1, var2.toString());
               var29.setString(2, var3);
               var29.setInt(3, var4 ? 0 : 1);
               var29.setBoolean(4, var4);
               var29.executeUpdate();
            }

            try (PreparedStatement var30 = this.db
                  .prepareStatement("INSERT INTO crate_stats VALUES(?,?,1,0) ON CONFLICT(player,crate) DO UPDATE SET opened=opened+1")) {
               var30.setString(1, var2.toString());
               var30.setString(2, var3);
               var30.executeUpdate();
            }

            try (PreparedStatement var31 = this.db
                  .prepareStatement(
                     "INSERT INTO reward_wins SELECT player,reward,1 FROM openings WHERE id=? ON CONFLICT(player,reward) DO UPDATE SET count=count+1"
                  )) {
               var31.setString(1, var1.toString());
               var31.executeUpdate();
            }

            Connection var10000 = this.db;
            PetPassives608.refund(this.db, var2, var3);
            var10000.commit();
         }
      } catch (Exception var27) {
         this.db.rollback();
         throw var27;
      } finally {
         this.db.setAutoCommit(true);
      }
   }

   int pending() throws Exception {
      try (
         Statement var1 = this.db.createStatement();
         ResultSet var2 = var1.executeQuery("SELECT COUNT(*) FROM openings WHERE state IN ('PREPARED','WAITING','ISSUING','KEY_TAKEN')");
      ) {
         return var2.next() ? var2.getInt(1) : 0;
      }
   }

   int keys(UUID var1, String var2) throws Exception {
      try (PreparedStatement var3 = this.db.prepareStatement("SELECT balance FROM key_accounts WHERE player=? AND crate=?")) {
         var3.setString(1, var1.toString());
         var3.setString(2, var2);

         try (ResultSet var4 = var3.executeQuery()) {
            return var4.next() ? var4.getInt(1) : 0;
         }
      }
   }

   int changeKeys(UUID var1, String var2, int var3, boolean var4) throws Exception {
      long var5 = var4 ? var3 : (long)this.keys(var1, var2) + var3;
      if (var5 >= 0L && var5 <= 2147483647L) {
         try (PreparedStatement var7 = this.db
               .prepareStatement("INSERT INTO key_accounts VALUES(?,?,?) ON CONFLICT(player,crate) DO UPDATE SET balance=excluded.balance")) {
            var7.setString(1, var1.toString());
            var7.setString(2, var2);
            var7.setInt(3, (int)var5);
            var7.executeUpdate();
         }

         return (int)var5;
      } else {
         throw new IllegalArgumentException("Ungültiger Schlüsselstand.");
      }
   }

   UUID reserveKey(UUID var1, String var2, String var3) throws Exception {
      return this.reserveKey(var1, var2, var3, false);
   }

   UUID reserveKey(UUID var1, String var2, String var3, boolean var4) throws Exception {
      this.db.setAutoCommit(false);

      try (PreparedStatement var5 = this.db.prepareStatement("UPDATE key_accounts SET balance=balance-1 WHERE player=? AND crate=? AND balance>0")) {
         var5.setString(1, var1.toString());
         var5.setString(2, var2);
         if (var5.executeUpdate() != 1) {
            this.db.rollback();
            return null;
         }

         UUID var22 = this.reserve(var1, var2, var3);

         try (PreparedStatement var6 = this.db.prepareStatement("UPDATE openings SET wished=? WHERE id=?")) {
            var6.setBoolean(1, var4);
            var6.setString(2, var22.toString());
            var6.executeUpdate();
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

   int wins(UUID var1, String var2) throws Exception {
      try (PreparedStatement var3 = this.db.prepareStatement("SELECT count FROM reward_wins WHERE player=? AND reward=?")) {
         var3.setString(1, var1.toString());
         var3.setString(2, var2);

         try (ResultSet var4 = var3.executeQuery()) {
            return var4.next() ? var4.getInt(1) : 0;
         }
      }
   }

   int opened(UUID var1, String var2) throws Exception {
      try (PreparedStatement var3 = this.db.prepareStatement("SELECT opened FROM crate_stats WHERE player=? AND crate=?")) {
         var3.setString(1, var1.toString());
         var3.setString(2, var2);

         try (ResultSet var4 = var3.executeQuery()) {
            return var4.next() ? var4.getInt(1) : 0;
         }
      }
   }

   long cooldown(UUID var1, String var2) throws Exception {
      try (PreparedStatement var3 = this.db.prepareStatement("SELECT cooldown FROM crate_stats WHERE player=? AND crate=?")) {
         var3.setString(1, var1.toString());
         var3.setString(2, var2);

         try (ResultSet var4 = var3.executeQuery()) {
            return var4.next() ? var4.getLong(1) : 0L;
         }
      }
   }

   void cooldown(UUID var1, String var2, long var3) throws Exception {
      try (PreparedStatement var5 = this.db
            .prepareStatement("INSERT INTO crate_stats VALUES(?,?,0,?) ON CONFLICT(player,crate) DO UPDATE SET cooldown=excluded.cooldown")) {
         var5.setString(1, var1.toString());
         var5.setString(2, var2);
         var5.setLong(3, var3);
         var5.executeUpdate();
      }
   }

   boolean marked(String var1) throws Exception {
      try (PreparedStatement var2 = this.db.prepareStatement("SELECT 1 FROM crate_meta WHERE key=?")) {
         var2.setString(1, var1);

         try (ResultSet var3 = var2.executeQuery()) {
            return var3.next();
         }
      }
   }

   void mark(String var1) throws Exception {
      try (PreparedStatement var2 = this.db.prepareStatement("INSERT OR REPLACE INTO crate_meta VALUES(?,'true')")) {
         var2.setString(1, var1);
         var2.executeUpdate();
      }
   }

   void importStat(UUID var1, String var2, long var3, long var5) throws Exception {
      try (PreparedStatement var7 = this.db
            .prepareStatement(
               "INSERT INTO crate_stats VALUES(?,?,?,?) ON CONFLICT(player,crate) DO UPDATE SET opened=MAX(opened,excluded.opened),cooldown=MAX(cooldown,excluded.cooldown)"
            )) {
         var7.setString(1, var1.toString());
         var7.setString(2, var2);
         var7.setLong(3, Math.max(0L, var3));
         var7.setLong(4, Math.max(0L, var5));
         var7.executeUpdate();
      }
   }

   void importWin(UUID var1, String var2, long var3) throws Exception {
      try (PreparedStatement var5 = this.db
            .prepareStatement("INSERT INTO reward_wins VALUES(?,?,?) ON CONFLICT(player,reward) DO UPDATE SET count=MAX(count,excluded.count)")) {
         var5.setString(1, var1.toString());
         var5.setString(2, var2);
         var5.setLong(3, Math.max(0L, var3));
         var5.executeUpdate();
      }
   }

   boolean outstanding(UUID var1) throws Exception {
      try (PreparedStatement var2 = this.db
            .prepareStatement("SELECT COUNT(*) FROM openings WHERE player=? AND state IN ('PREPARED','WAITING','ISSUING','KEY_TAKEN')")) {
         var2.setString(1, var1.toString());

         try (ResultSet var3 = var2.executeQuery()) {
            return var3.next() && var3.getInt(1) > 0;
         }
      }
   }

   List<CrateStore555.Pending> waiting(UUID var1) throws Exception {
      ArrayList var2 = new ArrayList();

      try (PreparedStatement var3 = this.db
            .prepareStatement("SELECT id,crate,reward,wished,state FROM openings WHERE player=? AND state IN ('PREPARED','WAITING') ORDER BY time")) {
         var3.setString(1, var1.toString());

         try (ResultSet var4 = var3.executeQuery()) {
            while (var4.next()) {
               var2.add(
                  new CrateStore555.Pending(UUID.fromString(var4.getString(1)), var4.getString(2), var4.getString(3), var4.getBoolean(4), var4.getString(5))
               );
            }
         }
      }

      return var2;
   }

   void waitForSpace(UUID var1) throws Exception {
      try (PreparedStatement var2 = this.db.prepareStatement("UPDATE openings SET state='WAITING' WHERE id=? AND state IN ('PREPARED','WAITING')")) {
         var2.setString(1, var1.toString());
         var2.executeUpdate();
      }
   }

   boolean claim(UUID var1) throws Exception {
      try (PreparedStatement var2 = this.db.prepareStatement("UPDATE openings SET state='ISSUING' WHERE id=? AND state IN ('PREPARED','WAITING')")) {
         var2.setString(1, var1.toString());
         return var2.executeUpdate() == 1;
      }
   }

   @Override
   public void close() throws Exception {
      this.db.close();
   }

   record Pending(UUID id, String crate, String reward, boolean wished, String state) {
   }
}
