package de.maxzwo.tpodcore;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class AuctionExpiryNotify176 {
   private static AuctionExpiryNotify176 INSTANCE;
   private final Object plugin;
   private final Map<Integer, String> lastStatus = new HashMap<>();
   private final Set<Integer> processedExpiry = new HashSet<>();
   private final List<Object> keep = new ArrayList<>();

   private AuctionExpiryNotify176(Object var1) {
      this.plugin = var1;
   }

   public static synchronized void start(Object var0) throws Exception {
      INSTANCE = new AuctionExpiryNotify176(var0);
      INSTANCE.snapshotInitialState();
      INSTANCE.registerExpiredOpenCommand();
      INSTANCE.startTicker();
   }

   static void sendDemo(Object var0, String var1) {
      sendDemo(var0, var1, 1);
   }

   static void sendDemo(Object var0, String var1, int var2) {
      AuctionExpiryNotify176 var3 = INSTANCE;
      if (var3 != null) {
         var3.sendExpiredMessage(var0, var1, var2);
      }
   }

   private void snapshotInitialState() {
      try {
         long var1 = System.currentTimeMillis();

         for (Object var4 : this.allAuctions()) {
            int var5 = intField(var4, "id", -1);
            if (var5 >= 0) {
               String var6 = stringField(var4, "status", "");
               this.lastStatus.put(var5, var6);
               long var7 = longField(var4, "expires", 0L);
               if ("expired".equalsIgnoreCase(var6) || "active".equalsIgnoreCase(var6) && var7 > 0L && var7 <= var1) {
                  this.processedExpiry.add(var5);
               }
            }
         }
      } catch (Throwable var9) {
      }
   }

   private void startTicker() throws Exception {
      Class var1 = Class.forName("org.bukkit.Bukkit", true, this.plugin.getClass().getClassLoader());
      Object var2 = Reflect168.callStatic(var1, "getScheduler");
      Runnable var3 = this::tick;
      Object var4 = Reflect168.call(var2, "runTaskTimer", this.plugin, var3, 20L, 10L);
      this.keep.add(var3);
      this.keep.add(var4);
   }

   private void tick() {
      try {
         long var1 = System.currentTimeMillis();

         for (Object var4 : this.allAuctions()) {
            int var5 = intField(var4, "id", -1);
            if (var5 >= 0) {
               String var6 = stringField(var4, "status", "");
               long var7 = longField(var4, "expires", 0L);
               boolean var9 = "expired".equalsIgnoreCase(var6) || "active".equalsIgnoreCase(var6) && var7 > 0L && var7 <= var1;
               String var10 = this.lastStatus.put(var5, var6);
               if (var9 && !this.processedExpiry.contains(var5) && var10 != null && "active".equalsIgnoreCase(var10)) {
                  this.processedExpiry.add(var5);
                  this.notifyIfOwnerOnline(var4);
               }
            }
         }
      } catch (Throwable var11) {
      }
   }

   private void notifyIfOwnerOnline(Object var1) {
      try {
         Object var2 = Reflect168.field(var1, "ownerUuid");
         UUID var3 = var2 instanceof UUID ? (UUID)var2 : UUID.fromString(String.valueOf(var2));
         Object var4 = this.onlinePlayer(var3);
         if (var4 == null || !Reflect168.bool(Reflect168.call(var4, "isOnline"))) {
            return;
         }

         this.sendExpiredMessage(var4, this.chatItemName(var1), this.itemAmount(var1));
      } catch (Throwable var5) {
      }
   }

   private void sendExpiredMessage(Object var1, String var2, int var3) {
      try {
         Reflect168.send(var1, "&8► &b&oEine deiner Auktionen ist ausgelaufen!");
         String var4 = var2 != null && !var2.isBlank() ? var2 : "&fUnbekanntes Item";
         int var5 = Math.max(1, var3);
         Reflect168.send(var1, " &8• &fBetroffene Auktion: " + var4 + " &8[&7" + var5 + "x&8]");
         this.sendClickableExpired(var1);
      } catch (Throwable var6) {
      }
   }

   private void sendClickableExpired(Object var1) {
      try {
         ClassLoader var2 = this.plugin.getClass().getClassLoader();
         Class var3 = Class.forName("net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer", true, var2);
         Object var4 = Reflect168.callStatic(var3, "legacySection");
         Class var5 = Class.forName("net.kyori.adventure.text.event.ClickEvent", true, var2);
         Class var6 = Class.forName("net.kyori.adventure.text.event.HoverEvent", true, var2);
         Object var7 = Reflect168.call(var4, "deserialize", Reflect168.color("&8[&b&lℹ&8] &7&oDas Item kannst du hier zurück holen &8» "));
         Object var8 = Reflect168.call(var4, "deserialize", Reflect168.color("&b&l*Klicke Hier*"));
         Object var9 = Reflect168.callStatic(var5, "runCommand", "/auctionexpired");
         Object var10 = Reflect168.call(var4, "deserialize", Reflect168.color("&b&oKlicke hier, um deine Liste deiner verfallenen Auktionen aufzurufen."));
         Object var11 = Reflect168.callStatic(var6, "showText", var10);
         var8 = Reflect168.call(var8, "clickEvent", var9);
         var8 = Reflect168.call(var8, "hoverEvent", var11);
         Object var12 = Reflect168.call(var7, "append", var8);
         Reflect168.call(var1, "sendMessage", var12);
      } catch (Throwable var13) {
         Reflect168.send(var1, "&8[&b&lℹ&8] &7&oDas Item kannst du hier zurück holen &8» &b&l*Klicke Hier*");
      }
   }

   private void registerExpiredOpenCommand() throws Exception {
      Object var1 = Reflect168.call(this.plugin, "getCommand", "auctionexpired");
      if (var1 != null) {
         ClassLoader var2 = this.plugin.getClass().getClassLoader();
         Class var3 = Class.forName("org.bukkit.command.CommandExecutor", true, var2);
         Object var4 = SafeProxy329.newProxyInstance(var2, new Class[]{var3}, (var1x, var2x, var3x) -> {
            String var4x = var2x.getName();
            if (var4x.equals("toString")) {
               return "TPoD-AuctionExpired-180";
            }

            if (var4x.equals("hashCode")) {
               return System.identityHashCode(var1x);
            }

            if (var4x.equals("equals")) {
               return var1x == var3x[0];
            }

            if (!var4x.equals("onCommand")) {
               return null;
            }

            this.openExpired(var3x[0]);
            return true;
         });
         Reflect168.call(var1, "setExecutor", var4);
         this.keep.add(var4);
      }
   }

   static void openExpiredFor(Object var0) {
      AuctionExpiryNotify176 var1 = INSTANCE;
      if (var1 != null) {
         var1.openExpired(var0);
      }
   }

   private void openExpired(Object var1) {
      try {
         Object var2 = this.auctionInstance();
         Method var3 = findMethod(var2.getClass(), "openOwn", 2);
         var3.setAccessible(true);
         GuiSkin490.invoke(var3, var2, new Object[]{var1, "expired"});
      } catch (Throwable var4) {
      }
   }

   private List<Object> allAuctions() throws Exception {
      Object var1 = this.auctionInstance();
      Method var2 = findMethod(var1.getClass(), "allAuctions", 0);
      var2.setAccessible(true);
      Object var3 = GuiSkin490.invoke(var2, var1, new Object[0]);
      return var3 instanceof List ? (List)var3 : List.of();
   }

   private int itemAmount(Object var1) {
      try {
         Object var2 = Reflect168.field(var1, "item");
         Object var3 = Reflect168.call(var2, "getAmount");
         return var3 instanceof Number ? Math.max(1, ((Number)var3).intValue()) : 1;
      } catch (Throwable var4) {
         return 1;
      }
   }

   private String chatItemName(Object var1) {
      try {
         Object var2 = this.auctionInstance();
         Method var3 = findMethod(var2.getClass(), "chatItemName", 1);
         var3.setAccessible(true);
         Object var4 = GuiSkin490.invoke(var3, var2, new Object[]{var1});
         if (var4 != null) {
            return String.valueOf(var4);
         }
      } catch (Throwable var5) {
      }

      return "&fItem";
   }

   private Object auctionInstance() throws Exception {
      Class var1 = Class.forName("de.maxzwo.tpodcore.Auction167", true, this.plugin.getClass().getClassLoader());
      Field var2 = var1.getDeclaredField("INSTANCE");
      var2.setAccessible(true);
      Object var3 = var2.get(null);
      if (var3 == null) {
         throw new IllegalStateException("Auction167 noch nicht gestartet");
      } else {
         return var3;
      }
   }

   private Object onlinePlayer(UUID var1) {
      try {
         Class var2 = Class.forName("org.bukkit.Bukkit", true, this.plugin.getClass().getClassLoader());
         return Reflect168.callStatic(var2, "getPlayer", var1);
      } catch (Throwable var3) {
         return null;
      }
   }

   private static Method findMethod(Class<?> var0, String var1, int var2) throws NoSuchMethodException {
      for (Method var6 : var0.getDeclaredMethods()) {
         if (var6.getName().equals(var1) && var6.getParameterCount() == var2) {
            return var6;
         }
      }

      throw new NoSuchMethodException(var1);
   }

   private static int intField(Object var0, String var1, int var2) {
      try {
         Object var3 = Reflect168.field(var0, var1);
         return var3 instanceof Number ? ((Number)var3).intValue() : Integer.parseInt(String.valueOf(var3));
      } catch (Throwable var4) {
         return var2;
      }
   }

   private static long longField(Object var0, String var1, long var2) {
      try {
         Object var4 = Reflect168.field(var0, var1);
         return var4 instanceof Number ? ((Number)var4).longValue() : Long.parseLong(String.valueOf(var4));
      } catch (Throwable var5) {
         return var2;
      }
   }

   private static String stringField(Object var0, String var1, String var2) {
      try {
         Object var3 = Reflect168.field(var0, var1);
         return var3 == null ? var2 : String.valueOf(var3);
      } catch (Throwable var4) {
         return var2;
      }
   }
}
