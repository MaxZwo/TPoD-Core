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
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import org.bukkit.inventory.ItemStack;

final class DeathStore590 implements AutoCloseable {
   final Connection db;

   DeathStore590(Path var1) throws Exception {
      var1 = var1.toAbsolutePath().normalize();
      Files.createDirectories(var1.getParent());
      Class.forName("org.sqlite.JDBC");
      this.db = DriverManager.getConnection("jdbc:sqlite:" + var1.toAbsolutePath());

      try (Statement var2 = this.db.createStatement()) {
         var2.execute("PRAGMA journal_mode=WAL");
         var2.execute("PRAGMA synchronous=FULL");
         var2.execute("PRAGMA foreign_keys=ON");
         var2.execute(
            "CREATE TABLE IF NOT EXISTS deaths(id TEXT PRIMARY KEY,owner TEXT NOT NULL,name TEXT NOT NULL,world TEXT NOT NULL,world_name TEXT NOT NULL,x REAL NOT NULL,y REAL NOT NULL,z REAL NOT NULL,created INTEGER NOT NULL,grave_until INTEGER NOT NULL,buy_until INTEGER NOT NULL,found INTEGER NOT NULL DEFAULT 0,bought INTEGER NOT NULL DEFAULT 0,cause TEXT NOT NULL,xp INTEGER NOT NULL DEFAULT 0,xp_claimed INTEGER NOT NULL DEFAULT 0,committed INTEGER NOT NULL DEFAULT 0)"
         );
         var2.execute("CREATE INDEX IF NOT EXISTS deaths_owner_created ON deaths(owner,created DESC)");
         var2.execute(
            "CREATE TABLE IF NOT EXISTS death_items(death TEXT NOT NULL REFERENCES deaths(id) ON DELETE CASCADE,slot INTEGER NOT NULL,item BLOB NOT NULL,status TEXT NOT NULL DEFAULT 'AVAILABLE',special INTEGER NOT NULL,PRIMARY KEY(death,slot))"
         );
         var2.execute(
            "CREATE TABLE IF NOT EXISTS death_jobs(id TEXT PRIMARY KEY,death TEXT NOT NULL REFERENCES deaths(id),owner TEXT NOT NULL,slot INTEGER NOT NULL,mode TEXT NOT NULL,price REAL NOT NULL,phase TEXT NOT NULL,item BLOB NOT NULL)"
         );
      }

      boolean var16 = false;

      try (
         Statement var3 = this.db.createStatement();
         ResultSet var4 = var3.executeQuery("PRAGMA table_info(deaths)");
      ) {
         while (var4.next()) {
            if (var4.getString("name").equals("committed")) {
               var16 = true;
            }
         }
      }

      if (!var16) {
         try (Statement var17 = this.db.createStatement()) {
            var17.execute("ALTER TABLE deaths ADD COLUMN committed INTEGER NOT NULL DEFAULT 0");
         }
      }
   }

   static boolean special(ItemStack var0) {
      return var0.hasItemMeta()
         && (
            !BeginnerItems577.kind(var0).isEmpty()
               || !SpecialRewards576.kind(var0).isEmpty()
               || var0.getItemMeta()
                  .getPersistentDataContainer()
                  .getKeys()
                  .stream()
                  .anyMatch(var0x -> var0x.getNamespace().equals("specialitems") || var0x.getKey().equals("crate-key"))
         );
   }

   void create(DeathStore590.Death var1, List<ItemStack> var2) throws SQLException {
      this.db.setAutoCommit(false);

      try {
         try (PreparedStatement var3 = this.db
               .prepareStatement(
                  "INSERT INTO deaths(id,owner,name,world,world_name,x,y,z,created,grave_until,buy_until,found,bought,cause,xp,xp_claimed,committed) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)"
               )) {
            var3.setString(1, var1.id);
            var3.setString(2, var1.owner.toString());
            var3.setString(3, var1.name);
            var3.setString(4, var1.world.toString());
            var3.setString(5, var1.worldName);
            var3.setDouble(6, var1.x);
            var3.setDouble(7, var1.y);
            var3.setDouble(8, var1.z);
            var3.setLong(9, var1.created);
            var3.setLong(10, var1.graveUntil);
            var3.setLong(11, var1.buyUntil);
            var3.setBoolean(12, var1.found);
            var3.setInt(13, var1.bought);
            var3.setString(14, var1.cause);
            var3.setInt(15, var1.xp);
            var3.setBoolean(16, var1.xpClaimed);
            var3.setBoolean(17, var1.committed);
            var3.executeUpdate();
         }

         try (PreparedStatement var19 = this.db.prepareStatement("INSERT INTO death_items(death,slot,item,special) VALUES(?,?,?,?)")) {
            for (int var4 = 0; var4 < var2.size(); var4++) {
               var19.setString(1, var1.id);
               var19.setInt(2, var4);
               var19.setBytes(3, ((ItemStack)var2.get(var4)).serializeAsBytes());
               var19.setBoolean(4, special((ItemStack)var2.get(var4)));
               var19.addBatch();
            }

            var19.executeBatch();
         }

         this.db.commit();
      } catch (Exception var17) {
         this.db.rollback();
         throw var17;
      } finally {
         this.db.setAutoCommit(true);
      }
   }

   static DeathStore590.Death read(ResultSet var0) throws SQLException {
      return new DeathStore590.Death(
         var0.getString("id"),
         UUID.fromString(var0.getString("owner")),
         var0.getString("name"),
         UUID.fromString(var0.getString("world")),
         var0.getString("world_name"),
         var0.getDouble("x"),
         var0.getDouble("y"),
         var0.getDouble("z"),
         var0.getLong("created"),
         var0.getLong("grave_until"),
         var0.getLong("buy_until"),
         var0.getBoolean("found"),
         var0.getInt("bought"),
         var0.getString("cause"),
         var0.getInt("xp"),
         var0.getBoolean("xp_claimed"),
         var0.getBoolean("committed")
      );
   }

   DeathStore590.Death get(String var1) throws SQLException {
      try (PreparedStatement var2 = this.db.prepareStatement("SELECT * FROM deaths WHERE id=?")) {
         var2.setString(1, var1);

         try (ResultSet var3 = var2.executeQuery()) {
            return var3.next() ? read(var3) : null;
         }
      }
   }

   List<DeathStore590.Death> recent(UUID var1, int var2) throws SQLException {
      ArrayList var3 = new ArrayList();

      try (PreparedStatement var4 = this.db.prepareStatement("SELECT * FROM deaths WHERE owner=? ORDER BY created DESC,rowid DESC LIMIT ?")) {
         var4.setString(1, var1.toString());
         var4.setInt(2, var2);

         try (ResultSet var5 = var4.executeQuery()) {
            while (var5.next()) {
               var3.add(read(var5));
            }
         }
      }

      return var3;
   }

   List<DeathStore590.Death> graves(long var1) throws SQLException {
      ArrayList var3 = new ArrayList();

      try (PreparedStatement var4 = this.db.prepareStatement("SELECT * FROM deaths WHERE committed=1 AND grave_until>?")) {
         var4.setLong(1, var1);

         try (ResultSet var5 = var4.executeQuery()) {
            while (var5.next()) {
               var3.add(read(var5));
            }
         }
      }

      return var3;
   }

   List<DeathStore590.Death> last(int var1) throws SQLException {
      ArrayList var2 = new ArrayList();

      try (PreparedStatement var3 = this.db.prepareStatement("SELECT * FROM deaths WHERE committed=1 ORDER BY created DESC,rowid DESC LIMIT ?")) {
         var3.setInt(1, var1);

         try (ResultSet var4 = var3.executeQuery()) {
            while (var4.next()) {
               var2.add(read(var4));
            }
         }
      }

      return var2;
   }

   List<DeathStore590.Death> uniqueLast(int var1, String var2) throws SQLException {
      ArrayList var3 = new ArrayList();
      HashSet var4 = new HashSet();

      try (PreparedStatement var5 = this.db
            .prepareStatement("SELECT * FROM deaths WHERE committed=1 AND lower(world_name)<>lower(?) ORDER BY created DESC,rowid DESC")) {
         var5.setString(1, var2);

         try (ResultSet var6 = var5.executeQuery()) {
            while (var6.next() && var3.size() < var1) {
               DeathStore590.Death var7 = read(var6);
               if (var4.add(var7.owner())) {
                  var3.add(var7);
               }
            }
         }
      }

      return var3;
   }

   List<DeathStore590.Entry> items(String var1) throws SQLException {
      ArrayList var2 = new ArrayList();

      try (PreparedStatement var3 = this.db.prepareStatement("SELECT * FROM death_items WHERE death=? ORDER BY slot")) {
         var3.setString(1, var1);

         try (ResultSet var4 = var3.executeQuery()) {
            while (var4.next()) {
               var2.add(
                  new DeathStore590.Entry(
                     var4.getInt("slot"), ItemStack.deserializeBytes(var4.getBytes("item")), var4.getString("status"), var4.getBoolean("special")
                  )
               );
            }
         }
      }

      return var2;
   }

   DeathStore590.Entry entry(String var1, int var2) throws SQLException {
      return this.items(var1).stream().filter(var1x -> var1x.slot == var2).findFirst().orElse(null);
   }

   DeathStore590.Job reserve(String var1, UUID var2, int var3, boolean var4, long var5, double var7, double var9) throws SQLException {
      this.db.setAutoCommit(false);

      try {
         DeathStore590.Death var11 = this.get(var1);
         DeathStore590.Entry var12 = this.entry(var1, var3);
         if (var11 == null
            || !var11.committed
            || !var11.owner.equals(var2)
            || var12 == null
            || !var12.status.equals("AVAILABLE")
            || (var4 ? var11.buyUntil <= var5 || var11.bought >= 3 : var11.graveUntil <= var5)) {
            this.db.rollback();
            return null;
         }

         double var13 = var4 ? (var12.special ? var9 : var7) : 0.0;
         String var15 = UUID.randomUUID().toString();

         try (PreparedStatement var16 = this.db.prepareStatement("UPDATE death_items SET status='RESERVED' WHERE death=? AND slot=? AND status='AVAILABLE'")) {
            var16.setString(1, var1);
            var16.setInt(2, var3);
            if (var16.executeUpdate() != 1) {
               this.db.rollback();
               return null;
            }
         }

         if (var4) {
            try (PreparedStatement var36 = this.db.prepareStatement("UPDATE deaths SET bought=bought+1 WHERE id=?")) {
               var36.setString(1, var1);
               var36.executeUpdate();
            }
         }

         try (PreparedStatement var37 = this.db.prepareStatement("INSERT INTO death_jobs(id,death,owner,slot,mode,price,phase,item) VALUES(?,?,?,?,?,?,?,?)")) {
            var37.setString(1, var15);
            var37.setString(2, var1);
            var37.setString(3, var2.toString());
            var37.setInt(4, var3);
            var37.setString(5, var4 ? "BUY" : "GRAVE");
            var37.setDouble(6, var13);
            var37.setString(7, var4 ? "PREPARED" : "PAID");
            var37.setBytes(8, var12.item.serializeAsBytes());
            var37.executeUpdate();
         }

         this.db.commit();
         return new DeathStore590.Job(var15, var1, var2, var3, var4 ? "BUY" : "GRAVE", var13, var4 ? "PREPARED" : "PAID", var12.item.clone());
      } catch (Exception var34) {
         this.db.rollback();
         throw var34;
      } finally {
         this.db.setAutoCommit(true);
      }
   }

   void commitDeath(String var1) throws SQLException {
      try (PreparedStatement var2 = this.db.prepareStatement("UPDATE deaths SET committed=1 WHERE id=?")) {
         var2.setString(1, var1);
         var2.executeUpdate();
      }
   }

   void phase(String var1, String var2) throws SQLException {
      try (PreparedStatement var3 = this.db.prepareStatement("UPDATE death_jobs SET phase=? WHERE id=?")) {
         var3.setString(1, var2);
         var3.setString(2, var1);
         var3.executeUpdate();
      }
   }

   void release(DeathStore590.Job var1) throws SQLException {
      this.db.setAutoCommit(false);

      try (PreparedStatement var2 = this.db.prepareStatement("UPDATE death_jobs SET phase='CANCELLED' WHERE id=? AND phase IN ('PREPARED','PAID')")) {
         var2.setString(1, var1.id);
         if (var2.executeUpdate() != 1) {
            this.db.rollback();
         } else {
            try (PreparedStatement var22 = this.db.prepareStatement("UPDATE death_items SET status='AVAILABLE' WHERE death=? AND slot=? AND status='RESERVED'")) {
               var22.setString(1, var1.death);
               var22.setInt(2, var1.slot);
               var22.executeUpdate();
            }

            if (var1.mode.equals("BUY")) {
               try (PreparedStatement var23 = this.db.prepareStatement("UPDATE deaths SET bought=MAX(0,bought-1) WHERE id=?")) {
                  var23.setString(1, var1.death);
                  var23.executeUpdate();
               }
            }

            this.phase(var1.id, "CANCELLED");
            this.db.commit();
         }
      } catch (Exception var20) {
         this.db.rollback();
         throw var20;
      } finally {
         this.db.setAutoCommit(true);
      }
   }

   void finish(DeathStore590.Job var1) throws SQLException {
      this.db.setAutoCommit(false);

      try {
         try (PreparedStatement var2 = this.db.prepareStatement("UPDATE death_items SET status=? WHERE death=? AND slot=? AND status='RESERVED'")) {
            var2.setString(1, var1.mode.equals("BUY") ? "BOUGHT" : "TAKEN");
            var2.setString(2, var1.death);
            var2.setInt(3, var1.slot);
            var2.executeUpdate();
         }

         this.phase(var1.id, "DELIVERED");
         this.db.commit();
      } catch (Exception var12) {
         this.db.rollback();
         throw var12;
      } finally {
         this.db.setAutoCommit(true);
      }
   }

   List<DeathStore590.Job> pending(UUID var1) throws SQLException {
      ArrayList var2 = new ArrayList();

      try (PreparedStatement var3 = this.db.prepareStatement("SELECT * FROM death_jobs WHERE owner=? AND phase IN ('PAID','PREPARED')")) {
         var3.setString(1, var1.toString());

         try (ResultSet var4 = var3.executeQuery()) {
            while (var4.next()) {
               var2.add(
                  new DeathStore590.Job(
                     var4.getString("id"),
                     var4.getString("death"),
                     var1,
                     var4.getInt("slot"),
                     var4.getString("mode"),
                     var4.getDouble("price"),
                     var4.getString("phase"),
                     ItemStack.deserializeBytes(var4.getBytes("item"))
                  )
               );
            }
         }
      }

      return var2;
   }

   void found(String var1, long var2) throws SQLException {
      try (PreparedStatement var4 = this.db.prepareStatement("UPDATE deaths SET found=1,grave_until=MIN(grave_until,?) WHERE id=? AND found=0")) {
         var4.setLong(1, var2);
         var4.setString(2, var1);
         var4.executeUpdate();
      }
   }

   int claimXp(String var1) throws SQLException {
      this.db.setAutoCommit(false);

      try {
         DeathStore590.Death var2 = this.get(var1);
         if (var2 != null && !var2.xpClaimed) {
            try (PreparedStatement var3 = this.db.prepareStatement("UPDATE deaths SET xp_claimed=1 WHERE id=? AND xp_claimed=0")) {
               var3.setString(1, var1);
               var3.executeUpdate();
            }

            this.db.commit();
            return var2.xp;
         } else {
            this.db.rollback();
            return 0;
         }
      } catch (Exception var13) {
         this.db.rollback();
         throw var13;
      } finally {
         this.db.setAutoCommit(true);
      }
   }

   void syncChest(String var1, ItemStack[] var2) throws SQLException {
      ArrayList var3 = new ArrayList();

      for (ItemStack var7 : var2) {
         if (var7 != null && !var7.getType().isAir()) {
            var3.add(var7.clone());
         }
      }

      this.db.setAutoCommit(false);

      try {
         List var31 = this.items(var1);
         int var32 = var31.stream().mapToInt(DeathStore590.Entry::slot).max().orElse(-1) + 1;
         boolean[] var33 = new boolean[var3.size()];

         for (DeathStore590.Entry var8 : var31) {
            if (var8.status.equals("AVAILABLE")) {
               int var9 = -1;

               for (int var10 = 0; var10 < var3.size(); var10++) {
                  if (!var33[var10] && var8.item.isSimilar((ItemStack)var3.get(var10))) {
                     var9 = var10;
                     break;
                  }
               }

               if (var9 < 0) {
                  try (PreparedStatement var38 = this.db
                        .prepareStatement("UPDATE death_items SET status='TAKEN' WHERE death=? AND slot=? AND status='AVAILABLE'")) {
                     var38.setString(1, var1);
                     var38.setInt(2, var8.slot);
                     var38.executeUpdate();
                  }
               } else {
                  var33[var9] = true;
                  ItemStack var39 = (ItemStack)var3.get(var9);
                  if (!var39.equals(var8.item)) {
                     try (PreparedStatement var11 = this.db.prepareStatement("UPDATE death_items SET item=? WHERE death=? AND slot=? AND status='AVAILABLE'")) {
                        var11.setBytes(1, var39.serializeAsBytes());
                        var11.setString(2, var1);
                        var11.setInt(3, var8.slot);
                        var11.executeUpdate();
                     }
                  }
               }
            }
         }

         try (PreparedStatement var35 = this.db.prepareStatement("INSERT INTO death_items(death,slot,item,status,special) VALUES(?,?,?,'AVAILABLE',?)")) {
            for (int var36 = 0; var36 < var3.size(); var36++) {
               if (!var33[var36]) {
                  ItemStack var37 = (ItemStack)var3.get(var36);
                  var35.setString(1, var1);
                  var35.setInt(2, var32++);
                  var35.setBytes(3, var37.serializeAsBytes());
                  var35.setBoolean(4, special(var37));
                  var35.addBatch();
               }
            }

            var35.executeBatch();
         }

         this.db.commit();
      } catch (Exception var29) {
         this.db.rollback();
         throw var29;
      } finally {
         this.db.setAutoCommit(true);
      }
   }

   @Override
   public void close() throws SQLException {
      this.db.close();
   }

   record Death(
      String id,
      UUID owner,
      String name,
      UUID world,
      String worldName,
      double x,
      double y,
      double z,
      long created,
      long graveUntil,
      long buyUntil,
      boolean found,
      int bought,
      String cause,
      int xp,
      boolean xpClaimed,
      boolean committed
   ) {
   }

   record Entry(int slot, ItemStack item, String status, boolean special) {
   }

   record Job(String id, String death, UUID owner, int slot, String mode, double price, String phase, ItemStack item) {
   }
}
