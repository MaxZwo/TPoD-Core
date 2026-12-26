package de.maxzwo.tpodcore;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class ProfileActions478 {
   private static Object plugin;
   private static volatile BiPredicate<UUID, UUID> friendship = (var0, var1) -> false;
   private static final String API = "io.papermc.paper.registry.data.dialog.";
   private static final String OWNER = "~tpod-owner:";

   private ProfileActions478() {
   }

   public static void install(Object var0) {
      plugin = var0;
   }

   public static void setFriendshipProvider(BiPredicate<UUID, UUID> var0) {
      friendship = Objects.requireNonNull(var0);
   }

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      return RankCommands.call(var0, var1, var2);
   }

   private static Object stat(String var0, String var1, Object... var2) throws Exception {
      return RankCommands.stat(var0, var1, var2);
   }

   private static Object component(String var0) throws Exception {
      return RankCommands.component(var0.replace('&', '§'));
   }

   private static void msg(Object var0, String var1) {
      try {
         call(var0, "sendMessage", var1.replace('&', '§'));
      } catch (Exception var2) {
      }
   }

   private static void fail(Object var0, Exception var1) {
      try {
         ((Logger)call(plugin, "getLogger")).log(Level.WARNING, "Profilaktion fehlgeschlagen", var1);
      } catch (Exception var2) {
      }

      msg(var0, "&cDiese Profilaktion konnte nicht ausgeführt werden.");
   }

   private static Object field(Object var0, String var1) throws Exception {
      Field var2 = var0 instanceof Class ? ((Class)var0).getDeclaredField(var1) : var0.getClass().getDeclaredField(var1);
      var2.setAccessible(true);
      return var2.get(var0 instanceof Class ? null : var0);
   }

   private static Object invoke(Object var0, String var1, Object... var2) throws Exception {
      Method[] var6;
      int var5 = (var6 = var0.getClass().getDeclaredMethods()).length;

      for (int var4 = 0; var4 < var5; var4++) {
         Method var3 = var6[var4];
         if (var3.getName().equals(var1) && var3.getParameterCount() == var2.length) {
            var3.setAccessible(true);

            try {
               return var3.invoke(var0, var2);
            } catch (IllegalArgumentException var7) {
            }
         }
      }

      throw new NoSuchMethodException(var1);
   }

   private static Object auction() throws Exception {
      return field(Class.forName("de.maxzwo.tpodcore.Auction167"), "INSTANCE");
   }

   private static boolean friends(Object var0, Object var1) throws Exception {
      return friendship.test((UUID)call(var0, "getUniqueId"), (UUID)call(var1, "getUniqueId"));
   }

   private static void item(Object var0, int var1, String var2, String var3, List<String> var4, boolean var5) throws Exception {
      Class var6 = Class.forName("org.bukkit.Material");
      Enum var7 = Enum.valueOf(var6, var2);
      Object var8 = Class.forName("org.bukkit.inventory.ItemStack").getConstructor(var6).newInstance(var7);
      Object var9 = call(var8, "getItemMeta");
      call(var9, "setDisplayName", var3.replace('&', '§'));
      ArrayList var10 = new ArrayList();

      for (String var11 : var4) {
         var10.add(var11.replace('&', '§'));
      }

      call(var9, "setLore", var10);
      if (var5) {
         call(var9, "setEnchantmentGlintOverride", true);
      }

      call(var8, "setItemMeta", var9);
      call(var0, "setItem", var1, var8);
   }

   public static void decorate(Object var0, Object var1, Object var2, String var3, String var4) throws Exception {
      boolean var5 = friends(var1, var2);
      item(
         var0,
         13,
         var5 ? "TOTEM_OF_UNDYING" : "NETHER_STAR",
         var5 ? "&aIhr seid befreundet ◕‿◕" : "&aKlicke hier, um " + var3 + var4 + "&a als",
         var5 ? List.of() : List.of("&aFreund hinzufügen."),
         var5
      );
      if (!var5 && !Settings503.on(var2, "friend-requests")) {
         item(var0, 13, "NETHER_STAR", var3 + var4 + " &chat Freundschaftsanfragen", List.of("&cvon anderen deaktiviert."), false);
      }

      item(
         var0,
         6,
         "CREEPER_BANNER_PATTERN",
         var3 + var4 + "&7's Onlineprofil",
         List.of(" &8► &7Klicke, um den Link zum", "   &aOnlineprofil &7des Spielers", "   &7zu erhalten."),
         false
      );
      boolean var6 = PlayerSystems479.near(var1, var2);
      item(
         var0,
         50,
         "EMERALD",
         var6 ? "&aHandelsanfrage schicken" : "&c&mHandelsanfrage schicken",
         var6
            ? List.of(" &8► &7Klicke, um dem Spieler eine", "   &aHandelsanfrage &7zu schicken.")
            : List.of(" &8► &cDer Spieler steht nicht", "   &cin deiner Nähe! &8<&710 Blöcke&8>"),
         false
      );
      boolean var7 = PlayerSystems479.canInv(var1, var2);
      item(
         var0,
         48,
         "ITEM_FRAME",
         var7 ? "&6In's Inventar schauen" : "&c&mIn's Inventar schauen",
         var7
            ? List.of(" &8► &7Klicke, um in das &6Inventar", "   &7des Spielers zu schauen.")
            : (
               PlayerSystems479.rank(var2) >= 7 && PlayerSystems479.rank(var1) < 7
                  ? List.of(" &8► &cDu kannst bei Team-Mitgliedern", "   &cnicht ins Inventar schauen.")
                  : List.of(" &8► &cDu benötigst &aLegend&c, um dies", "   &ctun zu können!")
            ),
         false
      );
      int var8 = auctionCount(var2);
      item(
         var0,
         32,
         "CLOCK",
         var3 + var4 + "&7's Auktionen &8<" + (var8 == 0 ? "&c" : "&e") + var8 + " Auktionen&8>",
         var8 == 0
            ? List.of(" &8► &cDer Spieler bietet aktuell keine", "   &cAuktionen an ◕︵◕")
            : List.of(" &8► &7Klicke, um die &6Auktionen &7des", "   &7Spielers aufzulisten."),
         false
      );
      item(var0, 51, "GOLD_INGOT", "&eMünzen überweisen", List.of(" &8► &7Klicke hier, um an den Spieler", "   &eMünzen &7zu überweisen."), false);
      Shoulder637.decorate(var0, var1, var2);
   }

   public static int auctionCount(Object var0) throws Exception {
      Object var1 = auction();
      if (var1 == null) {
         return 0;
      }

      invoke(var1, "refreshExpired");
      return ownerAuctions(var1, "~tpod-owner:" + call(var0, "getUniqueId")).size();
   }

   public static List<Object> ownerAuctions(Object var0, String var1) throws Exception {
      if (var1 != null && var1.startsWith("~tpod-owner:")) {
         String var2 = var1.substring("~tpod-owner:".length());
         UUID.fromString(var2);
         ArrayList var3 = new ArrayList();

         for (Object var4 : (Collection)invoke(var0, "activeAuctions", null)) {
            if (var2.equals(field(var4, "ownerUuid"))) {
               var3.add(var4);
            }
         }

         return var3;
      } else {
         return null;
      }
   }

   public static boolean auctionCommand(Object var0, Object var1, String[] var2) throws Exception {
      if (var2.length < 2 || !var2[0].equalsIgnoreCase("list") || !Class.forName("org.bukkit.entity.Player").isInstance(var1)) {
         return false;
      }

      if (var2.length == 2 && var2[1].matches("[A-Za-z0-9_]{1,16}")) {
         Object var3 = stat("org.bukkit.Bukkit", "getPlayerExact", var2[1]);
         if (var3 == null) {
            var3 = stat("org.bukkit.Bukkit", "getOfflinePlayerIfCached", var2[1]);
         }

         if (var3 == null) {
            msg(var1, "&cDieser Spieler existiert nicht auf unserem Netzwerk.");
            return true;
         } else {
            invoke(var0, "openAll", var1, "unsorted", 1, "~tpod-owner:" + call(var3, "getUniqueId"));
            return true;
         }
      } else {
         msg(var1, "&cBenutze &7'/auction list Spielername'");
         return true;
      }
   }

   public static void auctionMenu(Object var0, Object var1, String var2) throws Exception {
      if (var2 != null && var2.startsWith("~tpod-owner:")) {
         Object var3 = stat("org.bukkit.Bukkit", "getOfflinePlayer", UUID.fromString(var2.substring("~tpod-owner:".length())));
         String var4 = String.valueOf(call(var3, "getName"));
         Object var5 = call(var1, "getOpenInventory");
         Object var6 = call(var5, "getTopInventory");
         Object var7 = call(var6, "getItem", 48);
         if (var7 != null) {
            Object var8 = call(var7, "getItemMeta");
            call(var8, "setLore", List.of("§8► §7Spieler: §e" + var4));
            call(var7, "setItemMeta", var8);
         }

         Object var10 = ((Map)field(var0, "allPage")).get(call(var1, "getUniqueId"));
         int var9 = Math.max(1, (ownerAuctions(var0, var2).size() + 26) / 27);
         call(var5, "setTitle", "§6Auktionen von §e" + var4 + " §8<§6" + var10 + "§8/§6" + var9 + "§8>");
      }
   }

   public static void click(Object var0, Object var1, String var2, int var3) throws Exception {
      if (var2.matches("[A-Za-z0-9_]{1,16}")) {
         if (var3 == 13) {
            if (!friends(var0, var1)) {
               call(var0, "closeInventory");
               call(var0, "performCommand", "friend add " + var2);
            }
         } else if (var3 == 32) {
            if (auctionCount(var1) == 0) {
               call(var0, "playSound", call(var0, "getLocation"), "minecraft:entity.villager.no", 1.0F, 1.0F);
            } else {
               call(var0, "closeInventory");
               call(var0, "performCommand", "auction list " + var2);
            }
         } else if (var3 == 6) {
            call(var0, "closeInventory");
            Object var6 = call(
               component("&e&l*KLICKE HIER*"), "clickEvent", stat("net.kyori.adventure.text.event.ClickEvent", "openUrl", "https://www.TPoD.net/stats/" + var2)
            );
            call(var0, "sendMessage", call(component("&8► &aLink zum Onlineprofil: "), "append", var6));
         } else if (var3 == 50) {
            Object var5 = stat("org.bukkit.Bukkit", "getPlayerExact", var2);
            if (var5 != null && PlayerSystems479.near(var0, var5)) {
               call(var0, "closeInventory");
               call(var0, "performCommand", "trade " + var2);
            } else {
               PlayerSystems479.villager(var0);
            }
         } else if (var3 == 48) {
            Object var4 = PlayerSystems479.online(var0, var2);
            if (var4 != null && !PlayerSystems479.blockOwnInventory(var0, var4)) {
               if (PlayerSystems479.canInv(var0, var4)) {
                  call(var0, "closeInventory");
                  call(var0, "performCommand", "invsee " + var2);
               } else {
                  PlayerSystems479.villager(var0);
               }
            }
         } else {
            if (var3 == 51) {
               call(var0, "closeInventory");
               schedule(var0, () -> showPay(var0, var2, "", null));
            }
         }
      }
   }

   private static void schedule(Object var0, ProfileActions478.Task var1) throws Exception {
      call(stat("org.bukkit.Bukkit", "getScheduler"), "runTask", plugin, (Runnable)() -> {
         try {
            if (Boolean.TRUE.equals(call(var0, "isOnline"))) {
               var1.run();
            }
         } catch (Exception var3) {
            fail(var0, var3);
         }
      });
   }

   public static String amount(String var0) {
      if (var0 == null) {
         return null;
      }

      String var1 = var0.trim();
      if (!var1.matches("[0-9]{1,15}")) {
         return null;
      }

      try {
         long var2 = Long.parseLong(var1);
         return var2 > 0L ? Long.toString(var2) : null;
      } catch (NumberFormatException var4) {
         return null;
      }
   }

   private static void showPay(Object var0, String var1, String var2, String var3) throws Exception {
      UUID var4 = (UUID)call(var0, "getUniqueId");
      AtomicBoolean var5 = new AtomicBoolean();
      Class var6 = Class.forName("io.papermc.paper.registry.data.dialog.action.DialogActionCallback");
      Object var7 = ProxyGuard497.create(
         var6.getClassLoader(),
         new Class[]{var6},
         (var4x, var5x, var6x) -> {
            if (var5x.getName().equals("accept")) {
               if (Class.forName("org.bukkit.entity.Player").isInstance(var6x[1])
                  && var4.equals(call(var6x[1], "getUniqueId"))
                  && var5.compareAndSet(false, true)) {
                  schedule(var0, () -> {
                     String var3xx = (String)call(var6x[0], "getText", "amount");
                     String var4xx = amount(var3xx);
                     if (var4xx == null) {
                        showPay(var0, var1, "", "&cBitte gib eine positive, ganze Münzanzahl ein.");
                     } else {
                        if (PlayerSystems479.online(var0, var1) != null) {
                           call(var0, "performCommand", "pay " + var1 + " " + var4xx);
                        }
                     }
                  });
               }

               return null;
            } else {
               String var7x;
               switch ((var7x = var5x.getName()).hashCode()) {
                  case -1776922004:
                     if (var7x.equals("toString")) {
                        return "TPoD profile payment";
                     }
                     break;
                  case -1295482945:
                     if (var7x.equals("equals")) {
                        return var4x == var6x[0];
                     }
                     break;
                  case 147696667:
                     if (var7x.equals("hashCode")) {
                        return System.identityHashCode(var4x);
                     }
               }

               return null;
            }
         }
      );
      Object var8 = stat("net.kyori.adventure.text.event.ClickCallback$Options", "builder");
      call(var8, "uses", 1);
      call(var8, "lifetime", Duration.ofMinutes(5L));
      Object var9 = stat("io.papermc.paper.registry.data.dialog.action.DialogAction", "customClick", var7, call(var8, "build"));
      Object var10 = stat("io.papermc.paper.registry.data.dialog.ActionButton", "create", component("&aBestätigen"), null, 220, var9);
      Object var11 = stat("io.papermc.paper.registry.data.dialog.input.DialogInput", "text", "amount", 220, component("&fEingabe"), true, var2, 15, null);
      List var12 = var3 == null ? List.of() : List.of(stat("io.papermc.paper.registry.data.dialog.body.DialogBody", "plainMessage", component(var3), 400));
      Enum var13 = Enum.valueOf((Class<Enum>)Class.forName("io.papermc.paper.registry.data.dialog.DialogBase$DialogAfterAction"), "CLOSE");
      Object var14 = stat(
         "io.papermc.paper.registry.data.dialog.DialogBase", "create", component("&fMünzen überweisen"), null, true, false, var13, var12, List.of(var11)
      );
      Object var15 = stat("io.papermc.paper.registry.data.dialog.type.DialogType", "multiAction", List.of(var10), null, 1);
      Consumer var16 = var2x -> {
         try {
            Object var3x = call(var2x, "empty");
            call(var3x, "base", var14);
            call(var3x, "type", var15);
         } catch (Exception var4x) {
            throw new RuntimeException(var4x);
         }
      };
      call(var0, "showDialog", stat("io.papermc.paper.dialog.Dialog", "create", var16));
   }

   private interface Task {
      void run() throws Exception;
   }
}
