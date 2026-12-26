package de.maxzwo.tpodcore;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class LobbyAuctionShowcases184 {
   private static final String TAG_PREFIX = "tpod_auction_vitrine_184_";
   private static final String TAG_DYNAMIC = "tpod_auction_vitrine_dynamic_184";
   private static Object plugin;
   private static final List<Object> KEEP = new ArrayList<>();
   private static final Map<Integer, LobbyAuctionShowcases184.SlotView> VIEWS = new HashMap<>();
   private static final DecimalFormat NUM;
   private static long animationTick;

   private LobbyAuctionShowcases184() {
   }

   public static synchronized void start(Object var0) throws Exception {
      plugin = var0;
      cleanupOldDynamic();
      registerInteractions();
      Object var1 = scheduler();
      Runnable var2 = LobbyAuctionShowcases184::safeTick;
      Object var3 = Reflect168.call(var1, "runTaskTimer", plugin, var2, 40L, 20L);
      Runnable var4 = LobbyAuctionShowcases184::safeAnimate;
      Object var5 = Reflect168.call(var1, "runTaskTimer", plugin, var4, 42L, 2L);
      KEEP.add(var2);
      KEEP.add(var3);
      KEEP.add(var4);
      KEEP.add(var5);
   }

   private static void safeTick() {
      try {
         tick();
      } catch (Throwable var1) {
      }
   }

   private static void safeAnimate() {
      try {
         animateItems();
      } catch (Throwable var1) {
      }
   }

   private static void animateItems() throws Exception {
      animationTick++;
      Object var0 = world();
      if (var0 != null) {
         for (LobbyAuctionShowcases184.SlotView var2 : new ArrayList<>(VIEWS.values())) {
            if (var2 != null && alive(var2.itemEntity)) {
               double var3 = Math.sin((animationTick + var2.index * 3L) * 0.32) * 0.035;
               teleport(var2.itemEntity, var0, var2.itemX, var2.itemBaseY + var3, var2.itemZ);
            }
         }
      }
   }

   private static void tick() throws Exception {
      Object var0 = auctionInstance();
      if (var0 != null) {
         try {
            invokePrivate(var0, "refreshExpired");
         } catch (Throwable var8) {
         }

         List var1 = activeSpecialAuctions(var0);
         var1.sort((var0x, var1x) -> Long.compare(longField(var0x, "created"), longField(var1x, "created")));
         if (var1.size() > 13) {
            var1 = new ArrayList(var1.subList(0, 13));
         }

         List var2 = locations();
         int var3 = Math.min(13, var2.size());
         boolean var4 = false;

         for (int var5 = 0; var5 < var3; var5++) {
            int var6 = var5 < var1.size() ? intField(var1.get(var5), "id") : -1;
            LobbyAuctionShowcases184.SlotView var7 = VIEWS.get(var5);
            if (var6 < 0) {
               if (var7 != null) {
                  removeView(var5);
               }
            } else if (var7 == null || var7.auctionId != var6 || !viewAlive(var7)) {
               var4 = true;
               break;
            }
         }

         for (Integer var12 : new ArrayList<>(VIEWS.keySet())) {
            if (var12 >= var3 || var12 >= var1.size()) {
               removeView(var12);
            }
         }

         if (var4) {
            clearViews();

            for (int var10 = 0; var10 < var3 && var10 < var1.size(); var10++) {
               createView(var10, (double[])var2.get(var10), var1.get(var10), var0);
            }
         } else {
            for (int var11 = 0; var11 < var3 && var11 < var1.size(); var11++) {
               LobbyAuctionShowcases184.SlotView var13 = VIEWS.get(var11);
               if (var13 != null) {
                  updateTime(var13, var1.get(var11), var0);
               }
            }
         }

         cleanupTaggedOrphans();
      }
   }

   private static List<Object> activeSpecialAuctions(Object var0) throws Exception {
      Method var1 = findMethod(var0.getClass(), "allAuctions", 0);
      var1.setAccessible(true);
      Object var2 = GuiSkin490.invoke(var1, var0, new Object[0]);
      ArrayList var3 = new ArrayList();
      if (!(var2 instanceof Iterable)) {
         return var3;
      }

      for (Object var5 : (Iterable)var2) {
         try {
            if ("active".equalsIgnoreCase(String.valueOf(field(var5, "status"))) && "special".equalsIgnoreCase(String.valueOf(field(var5, "category")))) {
               var3.add(var5);
            }
         } catch (Throwable var7) {
         }
      }

      return var3;
   }

   private static void createView(int var0, double[] var1, Object var2, Object var3) throws Exception {
      Object var4 = world();
      if (var4 != null) {
         LobbyAuctionShowcases184.SlotView var5 = new LobbyAuctionShowcases184.SlotView();
         var5.auctionId = intField(var2, "id");
         var5.index = var0;
         var5.itemX = var1[0];
         var5.itemBaseY = var1[1] + 0.32;
         var5.itemZ = var1[2];
         Object var6 = field(var2, "item");
         Object var7 = var6 == null ? null : Reflect168.call(var6, "clone");
         if (var7 != null) {
            var5.itemEntity = spawnEntity(var4, var5.itemX, var5.itemBaseY, var5.itemZ, "ITEM_DISPLAY");

            try {
               Reflect168.call(var5.itemEntity, "setItemStack", var7);
            } catch (Throwable var11) {
            }

            setItemDisplayTransform(var5.itemEntity, "GROUND");
            safe(var5.itemEntity, "setTeleportDuration", 2);
            safe(var5.itemEntity, "setInvulnerable", Boolean.TRUE);
            safe(var5.itemEntity, "setPersistent", Boolean.TRUE);
            tag(var5.itemEntity, var0);
         }

         var5.interaction = spawnEntity(var4, var1[0], var1[1] + 0.05, var1[2], "INTERACTION");
         safe(var5.interaction, "setInteractionWidth", 0.98F);
         safe(var5.interaction, "setInteractionHeight", 1.45F);
         safe(var5.interaction, "setResponsive", Boolean.TRUE);
         safe(var5.interaction, "setPersistent", Boolean.TRUE);
         tag(var5.interaction, var0);
         String var8 = itemName(var3, var2);
         long var9 = longField(var2, "price");
         var5.nameHolo = spawnHologram(var4, var1[0], var1[1] + 1.0325, var1[2], var8);
         var5.timeHolo = spawnHologram(var4, var1[0], var1[1] + 0.7725, var1[2], "");
         var5.priceHolo = spawnHologram(var4, var1[0], var1[1] + 0.5125, var1[2], "§e" + NUM.format(var9) + " ⛂");
         tag(var5.nameHolo, var0);
         tag(var5.timeHolo, var0);
         tag(var5.priceHolo, var0);
         VIEWS.put(var0, var5);
         updateTime(var5, var2, var3);
      }
   }

   private static void setItemDisplayTransform(Object var0, String var1) {
      if (var0 != null) {
         try {
            ClassLoader var2 = plugin.getClass().getClassLoader();
            Class var3 = Class.forName("org.bukkit.entity.ItemDisplay$ItemDisplayTransform", true, var2);
            Enum var4 = Enum.valueOf(var3.asSubclass(Enum.class), var1);
            Reflect168.call(var0, "setItemDisplayTransform", var4);
         } catch (Throwable var5) {
         }
      }
   }

   private static void updateTime(LobbyAuctionShowcases184.SlotView var0, Object var1, Object var2) {
      try {
         long var3 = longField(var1, "expires");
         Method var5 = findMethod(var2.getClass(), "remaining", 1);
         var5.setAccessible(true);
         String var6 = String.valueOf(GuiSkin490.invoke(var5, var2, new Object[]{var3}));
         long var7 = var3 - System.currentTimeMillis();
         String var9 = var7 > 0L && var7 < 300000L ? "§c" : "§b";
         safe(var0.timeHolo, "setCustomName", var9 + var6);
         safe(var0.timeHolo, "setCustomNameVisible", Boolean.TRUE);
      } catch (Throwable var10) {
      }
   }

   private static String itemName(Object var0, Object var1) {
      try {
         Method var2 = findMethod(var0.getClass(), "chatItemName", 1);
         var2.setAccessible(true);
         String var3 = String.valueOf(GuiSkin490.invoke(var2, var0, new Object[]{var1}));
         if (!var3.isBlank()) {
            return color(var3);
         }
      } catch (Throwable var4) {
      }

      return "§fItem";
   }

   private static Object spawnHologram(Object var0, double var1, double var3, double var5, String var7) throws Exception {
      Object var8 = spawnEntity(var0, var1, var3, var5, "ARMOR_STAND");
      safe(var8, "setVisible", Boolean.FALSE);
      safe(var8, "setGravity", Boolean.FALSE);
      safe(var8, "setInvulnerable", Boolean.TRUE);
      safe(var8, "setMarker", Boolean.TRUE);
      safe(var8, "setBasePlate", Boolean.FALSE);
      safe(var8, "setSmall", Boolean.TRUE);
      safe(var8, "setPersistent", Boolean.TRUE);
      safe(var8, "setCustomName", var7);
      safe(var8, "setCustomNameVisible", Boolean.TRUE);
      return var8;
   }

   private static Object spawnEntity(Object var0, double var1, double var3, double var5, String var7) throws Exception {
      ClassLoader var8 = plugin.getClass().getClassLoader();
      Class var9 = Class.forName("org.bukkit.World", true, var8);
      Class var10 = Class.forName("org.bukkit.Location", true, var8);
      Class var11 = Class.forName("org.bukkit.entity.EntityType", true, var8);
      Object var12 = var10.getConstructor(var9, double.class, double.class, double.class).newInstance(var0, var1, var3, var5);
      Enum var13 = Enum.valueOf(var11.asSubclass(Enum.class), var7);
      return Reflect168.call(var0, "spawnEntity", var12, var13);
   }

   private static void teleport(Object var0, Object var1, double var2, double var4, double var6) {
      if (var0 != null && var1 != null) {
         try {
            ClassLoader var8 = plugin.getClass().getClassLoader();
            Class var9 = Class.forName("org.bukkit.World", true, var8);
            Class var10 = Class.forName("org.bukkit.Location", true, var8);
            Object var11 = var10.getConstructor(var9, double.class, double.class, double.class).newInstance(var1, var2, var4, var6);
            Reflect168.call(var0, "teleport", var11);
         } catch (Throwable var12) {
         }
      }
   }

   private static void registerInteractions() throws Exception {
      try {
         registerInteraction("org.bukkit.event.player.PlayerInteractEntityEvent");
      } catch (Throwable var2) {
      }

      try {
         registerInteraction("org.bukkit.event.player.PlayerInteractAtEntityEvent");
      } catch (Throwable var1) {
      }
   }

   private static void registerInteraction(String var0) throws Exception {
      ClassLoader var1 = plugin.getClass().getClassLoader();
      Class var2 = Class.forName("org.bukkit.event.Listener", true, var1);
      Class var3 = Class.forName("org.bukkit.plugin.EventExecutor", true, var1);
      Class var4 = Class.forName(var0, true, var1);
      Class var5 = Class.forName("org.bukkit.event.EventPriority", true, var1);
      Enum var6 = Enum.valueOf(var5.asSubclass(Enum.class), "HIGHEST");
      Object var7 = SafeProxy329.newProxyInstance(
         var1, new Class[]{var2}, (var0x, var1x, var2x) -> objectMethod(var0x, var1x, var2x, "TPoD-Showcase187-Listener")
      );
      Object var8 = SafeProxy329.newProxyInstance(var1, new Class[]{var3}, (var0x, var1x, var2x) -> {
         if (var1x.getName().equals("execute")) {
            try {
               onInteract(var2x[1]);
            } catch (Throwable var4x) {
            }

            return null;
         } else {
            return objectMethod(var0x, var1x, var2x, "TPoD-Showcase187-Executor");
         }
      });
      Class var9 = Class.forName("org.bukkit.Bukkit", true, var1);
      Object var10 = Reflect168.callStatic(var9, "getPluginManager");
      Reflect168.call(var10, "registerEvent", var4, var7, var6, var8, plugin, Boolean.FALSE);
      KEEP.add(var7);
      KEEP.add(var8);
   }

   private static void onInteract(Object var0) throws Exception {
      Object var1 = Reflect168.call(var0, "getRightClicked");
      int var2 = taggedIndex(var1);
      if (var2 >= 0) {
         try {
            Reflect168.call(var0, "setCancelled", Boolean.TRUE);
         } catch (Throwable var8) {
         }

         LobbyAuctionShowcases184.SlotView var3 = VIEWS.get(var2);
         if (var3 != null) {
            Object var4 = Reflect168.call(var0, "getPlayer");
            Object var5 = auctionInstance();
            Object var6 = auctionById(var5, var3.auctionId);
            if (var6 != null && "active".equals(String.valueOf(field(var6, "status")))) {
               Method var7 = findMethod(var5.getClass(), "openDetail", 2);
               var7.setAccessible(true);
               GuiSkin490.invoke(var7, var5, new Object[]{var4, var3.auctionId});
            }
         }
      }
   }

   private static Object auctionById(Object var0, int var1) {
      try {
         Method var2 = findMethod(var0.getClass(), "auction", 1);
         var2.setAccessible(true);
         return GuiSkin490.invoke(var2, var0, new Object[]{var1});
      } catch (Throwable var3) {
         return null;
      }
   }

   private static int taggedIndex(Object var0) {
      try {
         Object var1 = Reflect168.call(var0, "getScoreboardTags");
         if (!(var1 instanceof Iterable)) {
            return -1;
         }

         for (Object var3 : (Iterable)var1) {
            String var4 = String.valueOf(var3);
            if (var4.startsWith("tpod_auction_vitrine_184_")) {
               return Integer.parseInt(var4.substring("tpod_auction_vitrine_184_".length()));
            }
         }
      } catch (Throwable var5) {
      }

      return -1;
   }

   private static void tag(Object var0, int var1) {
      if (var0 != null) {
         try {
            Reflect168.call(var0, "addScoreboardTag", "tpod_auction_vitrine_dynamic_184");
         } catch (Throwable var4) {
         }

         try {
            Reflect168.call(var0, "addScoreboardTag", "tpod_auction_vitrine_184_" + var1);
         } catch (Throwable var3) {
         }
      }
   }

   private static boolean viewAlive(LobbyAuctionShowcases184.SlotView var0) {
      return alive(var0.itemEntity) && alive(var0.interaction) && alive(var0.nameHolo) && alive(var0.timeHolo) && alive(var0.priceHolo);
   }

   private static boolean alive(Object var0) {
      if (var0 == null) {
         return false;
      }

      try {
         return Reflect168.bool(Reflect168.call(var0, "isValid"));
      } catch (Throwable var2) {
         return true;
      }
   }

   private static void removeView(int var0) {
      LobbyAuctionShowcases184.SlotView var1 = VIEWS.remove(var0);
      if (var1 != null) {
         remove(var1.itemEntity);
         remove(var1.interaction);
         remove(var1.nameHolo);
         remove(var1.timeHolo);
         remove(var1.priceHolo);
      }
   }

   private static void clearViews() {
      for (Integer var1 : new ArrayList<>(VIEWS.keySet())) {
         removeView(var1);
      }

      VIEWS.clear();
   }

   private static void cleanupOldDynamic() {
      try {
         Object var0 = world();
         if (var0 == null) {
            return;
         }

         Object var1 = Reflect168.call(var0, "getEntities");
         if (!(var1 instanceof Iterable)) {
            return;
         }

         for (Object var3 : (Iterable)var1) {
            try {
               Object var4 = Reflect168.call(var3, "getScoreboardTags");
               if (var4 instanceof Collection && ((Collection)var4).contains("tpod_auction_vitrine_dynamic_184")) {
                  Reflect168.call(var3, "remove");
               }
            } catch (Throwable var5) {
            }
         }
      } catch (Throwable var6) {
      }
   }

   private static void cleanupTaggedOrphans() {
      try {
         Object var0 = world();
         if (var0 == null) {
            return;
         }

         HashSet var1 = new HashSet();

         for (LobbyAuctionShowcases184.SlotView var3 : VIEWS.values()) {
            addUuid(var1, var3.itemEntity);
            addUuid(var1, var3.interaction);
            addUuid(var1, var3.nameHolo);
            addUuid(var1, var3.timeHolo);
            addUuid(var1, var3.priceHolo);
         }

         Object var9 = Reflect168.call(var0, "getEntities");
         if (!(var9 instanceof Iterable)) {
            return;
         }

         for (Object var4 : (Iterable)var9) {
            try {
               Object var5 = Reflect168.call(var4, "getScoreboardTags");
               if (var5 instanceof Collection && ((Collection)var5).contains("tpod_auction_vitrine_dynamic_184")) {
                  String var6 = String.valueOf(Reflect168.call(var4, "getUniqueId"));
                  if (!var1.contains(var6)) {
                     Reflect168.call(var4, "remove");
                  }
               }
            } catch (Throwable var7) {
            }
         }
      } catch (Throwable var8) {
      }
   }

   private static void addUuid(Set<String> var0, Object var1) {
      if (var1 != null) {
         try {
            var0.add(String.valueOf(Reflect168.call(var1, "getUniqueId")));
         } catch (Throwable var3) {
         }
      }
   }

   private static void remove(Object var0) {
      if (var0 != null) {
         try {
            Reflect168.call(var0, "remove");
         } catch (Throwable var2) {
         }
      }
   }

   private static Object world() throws Exception {
      Class var0 = Class.forName("org.bukkit.Bukkit", true, plugin.getClass().getClassLoader());
      String var1 = Reflect168.cfg(plugin, "lobby-showcases.world", "Lobby");
      return Reflect168.callStatic(var0, "getWorld", var1);
   }

   private static Object scheduler() throws Exception {
      Class var0 = Class.forName("org.bukkit.Bukkit", true, plugin.getClass().getClassLoader());
      return Reflect168.callStatic(var0, "getScheduler");
   }

   private static List<double[]> locations() {
      ArrayList var0 = new ArrayList();

      try {
         Object var1 = Reflect168.call(plugin, "getConfig");
         Object var2 = Reflect168.call(var1, "getStringList", "lobby-showcases.locations");
         if (var2 instanceof Iterable) {
            for (Object var4 : (Iterable)var2) {
               String[] var5 = String.valueOf(var4).trim().split("\\s+");
               if (var5.length >= 3) {
                  var0.add(new double[]{Double.parseDouble(var5[0]), Double.parseDouble(var5[1]), Double.parseDouble(var5[2])});
               }
            }
         }
      } catch (Throwable var6) {
      }

      return !var0.isEmpty()
         ? var0
         : Arrays.asList(
            new double[]{52.5, 63.0, 24.5},
            new double[]{52.5, 63.0, 28.5},
            new double[]{48.5, 63.0, 28.5},
            new double[]{48.5, 63.0, 24.5},
            new double[]{44.5, 63.0, 28.5},
            new double[]{44.5, 63.0, 24.5},
            new double[]{39.5, 63.0, 28.5},
            new double[]{39.5, 63.0, 24.5},
            new double[]{35.5, 63.0, 28.5},
            new double[]{35.5, 63.0, 24.5},
            new double[]{35.5, 63.0, 32.5},
            new double[]{35.5, 63.0, 36.5},
            new double[]{35.5, 63.0, 40.5}
         );
   }

   private static Object auctionInstance() throws Exception {
      Class var0 = Class.forName("de.maxzwo.tpodcore.Auction167", true, plugin.getClass().getClassLoader());
      Field var1 = var0.getDeclaredField("INSTANCE");
      var1.setAccessible(true);
      return var1.get(null);
   }

   private static Object invokePrivate(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      Method var3 = findMethod(var0.getClass(), var1, var2.length);
      var3.setAccessible(true);
      return GuiSkin490.invoke(var3, var0, var2);
   }

   private static Method findMethod(Class<?> var0, String var1, int var2) throws Exception {
      for (Method var6 : var0.getDeclaredMethods()) {
         if (var6.getName().equals(var1) && var6.getParameterCount() == var2) {
            return var6;
         }
      }

      throw new NoSuchMethodException(var1 + "/" + var2);
   }

   private static Object field(Object var0, String var1) throws Exception {
      Field var2 = var0.getClass().getDeclaredField(var1);
      var2.setAccessible(true);
      return var2.get(var0);
   }

   private static int intField(Object var0, String var1) {
      try {
         Object var2 = field(var0, var1);
         return var2 instanceof Number ? ((Number)var2).intValue() : -1;
      } catch (Throwable var3) {
         return -1;
      }
   }

   private static long longField(Object var0, String var1) {
      try {
         Object var2 = field(var0, var1);
         return var2 instanceof Number ? ((Number)var2).longValue() : 0L;
      } catch (Throwable var3) {
         return 0L;
      }
   }

   private static void safe(Object var0, String var1, Object var2) {
      if (var0 != null) {
         try {
            Reflect168.call(var0, var1, var2);
         } catch (Throwable var4) {
         }
      }
   }

   private static String color(String var0) {
      return var0 == null ? "" : var0.replace('&', '§');
   }

   private static Object objectMethod(Object var0, Method var1, Object[] var2, String var3) {
      return switch (var1.getName()) {
         case "toString" -> var3;
         case "hashCode" -> System.identityHashCode(var0);
         case "equals" -> var0 == (var2 == null ? null : var2[0]);
         default -> null;
      };
   }

   static {
      DecimalFormatSymbols var0 = new DecimalFormatSymbols(Locale.GERMANY);
      var0.setGroupingSeparator('.');
      NUM = new DecimalFormat("#,##0", var0);
      NUM.setGroupingUsed(true);
   }

   private static final class SlotView {
      int auctionId;
      Object itemEntity;
      Object interaction;
      Object nameHolo;
      Object timeHolo;
      Object priceHolo;
      double itemX;
      double itemBaseY;
      double itemZ;
      int index;
   }
}
