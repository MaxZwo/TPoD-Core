package de.maxzwo.tpodcore;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class OfflineInventory501 {
   static final Map<UUID, OfflineInventory501.Target> loaded = new HashMap<>();

   static Object call(Object var0, String var1, Object... var2) throws Exception {
      return PlayerSystems479.call(var0, var1, var2);
   }

   public static boolean offline(Object var0) {
      return var0 instanceof OfflineInventory501.Target;
   }

   public static boolean usable(Object var0) throws Exception {
      return var0 instanceof OfflineInventory501.Target var1
         ? !Boolean.TRUE.equals(call(var1.account, "isOnline"))
         : Boolean.TRUE.equals(call(var0, "isOnline"));
   }

   public static Object resolve(Object var0, String var1) throws Exception {
      Object var2 = PlayerSystems479.known(var1);
      if (var2 == null) {
         Object[] var6;
         int var5 = (var6 = (Object[])RankCommands.stat("org.bukkit.Bukkit", "getOfflinePlayers")).length;

         for (int var4 = 0; var4 < var5; var4++) {
            Object var3 = var6[var4];
            if (var1.equalsIgnoreCase(String.valueOf(call(var3, "getName"))) && Boolean.TRUE.equals(call(var3, "hasPlayedBefore"))) {
               var2 = var3;
               break;
            }
         }
      }

      if (var2 == null) {
         PlayerSystems479.msg(var0, "&cDiese Person war noch nie auf unserem Netzwerk.");
         return null;
      }

      if (Boolean.TRUE.equals(call(var2, "isOnline"))) {
         return var2;
      }

      UUID var9 = (UUID)call(var2, "getUniqueId");
      OfflineInventory501.Target var10 = loaded.get(var9);
      if (var10 != null && Arrays.equals(var10.disk, Files.readAllBytes(var10.file))) {
         return var10;
      }

      Path var11 = null;

      for (Object var12 : (Collection)RankCommands.stat("org.bukkit.Bukkit", "getWorlds")) {
         Path var8 = ((File)call(var12, "getWorldFolder")).toPath().resolve("playerdata").resolve(var9 + ".dat");
         if (Files.isRegularFile(var8)) {
            var11 = var8;
            break;
         }
      }

      if (var11 == null) {
         PlayerSystems479.msg(var0, "&cFür diesen Spieler sind keine gespeicherten Inventardaten vorhanden.");
         return null;
      } else {
         OfflineInventory501.Target var13 = new OfflineInventory501.Target(var2, var11);
         loaded.put(var9, var13);
         return var13;
      }
   }

   public static class Inv {
      final Object[] items;

      Inv(int var1) {
         this.items = new Object[var1];
      }

      public Object[] getContents() {
         return (Object[])this.items.clone();
      }

      public Object getItem(int var1) {
         return this.items[var1];
      }

      public void setItem(int var1, Object var2) {
         this.items[var1] = var2;
      }
   }

   public static final class Target {
      final Object account;
      final Path file;
      byte[] disk;
      Nbt501.Root root;
      final OfflineInventory501.Inv inventory = new OfflineInventory501.Inv(41);
      final OfflineInventory501.Inv ender = new OfflineInventory501.Inv(27);
      final List<Nbt501.Tag> extra = new ArrayList<>();

      Target(Object var1, Path var2) throws Exception {
         this.account = var1;
         this.file = var2;
         this.disk = Files.readAllBytes(var2);
         this.root = Nbt501.read(this.disk);
         Map var3 = Nbt501.map(this.root.tag());
         int var4 = ((Number)((Nbt501.Tag)var3.get("DataVersion")).value()).intValue();
         this.readItems((Nbt501.Tag)var3.get("Inventory"), this.inventory, true, var4);
         this.readItems((Nbt501.Tag)var3.get("EnderItems"), this.ender, false, var4);
      }

      public UUID getUniqueId() throws Exception {
         return (UUID)OfflineInventory501.call(this.account, "getUniqueId");
      }

      public String getName() throws Exception {
         return String.valueOf(OfflineInventory501.call(this.account, "getName"));
      }

      public boolean isOnline() {
         return false;
      }

      public boolean hasPlayedBefore() {
         return true;
      }

      public OfflineInventory501.Inv getInventory() {
         return this.inventory;
      }

      public OfflineInventory501.Inv getEnderChest() {
         return this.ender;
      }

      void readItems(Nbt501.Tag var1, OfflineInventory501.Inv var2, boolean var3, int var4) throws Exception {
         if (var1 != null) {
            for (Nbt501.Tag var5 : ((Nbt501.Seq)var1.value()).values()) {
               LinkedHashMap var7 = new LinkedHashMap<>(Nbt501.map(var5));
               int var8 = ((Number)((Nbt501.Tag)var7.remove("Slot")).value()).intValue() & 0xFF;
               int var9 = var3 ? (var8 < 36 ? var8 : (var8 >= 100 && var8 <= 103 ? var8 - 64 : (var8 == 150 ? 40 : -1))) : var8;
               if (var9 >= 0 && var9 < var2.items.length) {
                  var7.put("DataVersion", new Nbt501.Tag(3, var4));
                  var2.items[var9] = RankCommands.stat(
                     "org.bukkit.inventory.ItemStack", "deserializeBytes", Nbt501.write(new Nbt501.Root("", new Nbt501.Tag(10, var7)))
                  );
               } else if (var3) {
                  this.extra.add(var5);
               }
            }
         }
      }

      Nbt501.Tag items(OfflineInventory501.Inv var1, boolean var2) throws Exception {
         ArrayList var3 = new ArrayList();
         if (var2) {
            var3.addAll(this.extra);
         }

         for (int var4 = 0; var4 < var1.items.length; var4++) {
            Object var5 = var1.items[var4];
            if (var5 != null
               && !String.valueOf(OfflineInventory501.call(var5, "getType")).equals("AIR")
               && ((Number)OfflineInventory501.call(var5, "getAmount")).intValue() >= 1) {
               Nbt501.Root var6 = Nbt501.read((byte[])OfflineInventory501.call(var5, "serializeAsBytes"));
               LinkedHashMap var7 = new LinkedHashMap<>(Nbt501.map(var6.tag()));
               var7.remove("DataVersion");
               int var8 = var2 ? (var4 < 36 ? var4 : (var4 < 40 ? var4 + 64 : 150)) : var4;
               var7.put("Slot", new Nbt501.Tag(1, (byte)var8));
               var3.add(new Nbt501.Tag(10, var7));
            }
         }

         return new Nbt501.Tag(9, new Nbt501.Seq(10, var3));
      }

      public void saveData() throws Exception {
         if (!OfflineInventory501.usable(this)) {
            throw new IOException("Spieler ist inzwischen online");
         }

         byte[] var1 = Files.readAllBytes(this.file);
         if (!Arrays.equals(var1, this.disk)) {
            throw new IOException("Spielerdaten wurden zwischenzeitlich verändert");
         }

         Nbt501.Root var2 = Nbt501.read(this.disk);
         Map var3 = Nbt501.map(var2.tag());
         var3.put("Inventory", this.items(this.inventory, true));
         var3.put("EnderItems", this.items(this.ender, false));
         byte[] var4 = Nbt501.write(var2);
         Path var5 = Files.createTempFile(this.file.getParent(), "tpod-inventory-", ".tmp");

         try {
            Files.copy(this.file, this.file.resolveSibling(this.file.getFileName() + ".tpod-backup"), StandardCopyOption.REPLACE_EXISTING);
            Files.write(var5, var4);
            Files.move(var5, this.file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
         } finally {
            Files.deleteIfExists(var5);
         }

         this.disk = var4;
         this.root = var2;
      }
   }
}
