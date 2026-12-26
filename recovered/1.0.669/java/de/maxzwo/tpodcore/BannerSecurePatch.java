package de.maxzwo.tpodcore;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class BannerSecurePatch {
   private static volatile boolean registered;
   private static volatile boolean bookFixed;
   private static Object moduleRef;
   private static Object pluginRef;
   private static Object keySecure;
   private static Object keyOwner;
   private static Object keyOwnerUuid;
   private static Object pdtByte;
   private static Object pdtString;
   private static Object listenerProxy;
   private static final Map<Object, BannerSecurePatch.Session> sessions = new ConcurrentHashMap<>();
   private static final String MARKER = "§8► §eDieses Banner wurde gesichert.";
   private static final String OWNER_PREFIX = "  §8• §7Besitzer: ";

   private BannerSecurePatch() {
   }

   public static synchronized void ensureRegistered(Object var0) {
      if (!registered) {
         try {
            moduleRef = var0;
            pluginRef = getFieldValue(var0, "plugin");
            initPdc();
            registerCommand();
            registerBugCommand();
            registerEvents();
            registered = true;
         } catch (Throwable var2) {
         }
      }
   }

   public static void tick(Object var0) {
      if (registered) {
         fixBookPagesOnce();

         try {
            Object var1 = call(pluginRef, "getServer");
            Object var2 = call(var1, "getOnlinePlayers");
            if (!(var2 instanceof Iterable)) {
               return;
            }

            for (Object var4 : (Iterable)var2) {
               try {
                  Object var5 = call(var4, "getInventory");
                  Object var6 = call(var5, "getContents");
                  if (var6 != null && var6.getClass().isArray()) {
                     int var7 = Array.getLength(var6);

                     for (int var8 = 0; var8 < var7; var8++) {
                        Object var9 = Array.get(var6, var8);
                        if (var9 != null && isBanner(var9) && isSecured(var9)) {
                           String var10 = getStoredOwner(var9);
                           if (var10 == null || var10.isEmpty()) {
                              var10 = "§fUnbekannt";
                           }

                           ensureLore(var9, var10);
                        }
                     }
                  }
               } catch (Throwable var11) {
               }
            }
         } catch (Throwable var12) {
         }
      }
   }

   private static void fixBookPagesOnce() {
      if (!bookFixed && pluginRef != null) {
         try {
            String[] var0 = new String[]{
               "&9► &0&o/afk",
               "&9► &0&o/auction",
               "&9► &0&o/bannersichern",
               "&9► &0&o/booster",
               "&9► &0&o/bug",
               "&9► &0&o/chat",
               "&9► &0&o/chatcolors",
               "&9► &0&o/chatsmileys",
               "&9► &0&o/gamemode",
               "&9► &0&o/command",
               "&9► &0&o/config",
               "&9► &0&o/cooldowns",
               "&9► &0&o/crate",
               "&9► &0&o/deco",
               "&9► &0&o/delhome",
               "&9► &0&o/discord",
               "&9► &0&o/disguise",
               "&9► &0&o/emote",
               "&9► &0&o/enchants",
               "&9► &0&o/fly",
               "&9► &0&o/freebuild",
               "&9► &0&o/friend",
               "&9► &0&o/furniture",
               "&9► &0&o/gg",
               "&9► &0&o/guide",
               "&9► &0&o/handelchat",
               "&9► &0&o/help",
               "&9► &0&o/home",
               "&9► &0&o/homepage",
               "&9► &0&o/homes",
               "&9► &0&o/ignore",
               "&9► &0&o/ignorelist",
               "&9► &0&o/instagram",
               "&9► &0&o/job",
               "&9► &0&o/jobworkbench",
               "&9► &0&o/knockbackffa",
               "&9► &0&o/list",
               "&9► &0&o/mail",
               "&9► &0&o/mixelrewind",
               "&9► &0&o/money",
               "&9► &0&o/msg",
               "&9► &0&o/onlineshop",
               "&9► &0&o/particle",
               "&9► &0&o/pay",
               "&9► &0&o/pet",
               "&9► &0&o/pinata",
               "&9► &0&o/ping",
               "&9► &0&o/playtime",
               "&9► &0&o/plot",
               "&9► &0&o/plotwelt",
               "&9► &0&o/plugins",
               "&9► &0&o/profile",
               "&9► &0&o/quest",
               "&9► &0&o/questshop",
               "&9► &0&o/rank",
               "&9► &0&o/recipe",
               "&9► &0&o/regeln",
               "&9► &0&o/repsir",
               "&9► &0&o/reply",
               "&9► &0&o/report",
               "&9► &0&o/sethome",
               "&9► &0&o/sommer",
               "&9► &0&o/spawn",
               "&9► &0&o/spawner",
               "&9► &0&o/store",
               "&9► &0&o/support",
               "&9► &0&o/team",
               "&9► &0&o/teamspeak",
               "&9► &0&o/testmessage",
               "&9► &0&o/tiktok",
               "&9► &0&o/title",
               "&9► &0&o/top",
               "&9► &0&o/tpa",
               "&9► &0&o/tpaccept",
               "&9► &0&o/tpahere",
               "&9► &0&o/tpdeny",
               "&9► &0&o/trade",
               "&9► &0&o/trash",
               "&9► &0&o/undisguise",
               "&9► &0&o/unignore",
               "&9► &0&o/usershop",
               "&9► &0&o/vote",
               "&9► &0&o/voteshop",
               "&9► &0&o/warp",
               "&9► &0&o/warplist",
               "&9► &0&o/whatsapp",
               "&9► &0&o/wiki",
               "&9► &0&o/youtube",
               "&6► &0&o/feed",
               "&6► &0&o/nightvision",
               "&6► &0&o/sit",
               "&a► &0&o/anvil",
               "&a► &0&o/enderchest",
               "&a► &0&o/hat",
               "&a► &0&o/invsee",
               "&a► &0&o/smithingtable",
               "&a► &0&o/stonecutter",
               "&a► &0&o/workbench",
               "&d► &0&o/champgiveaway",
               "&d► &0&o/glow",
               "&d► &0&o/sign",
               "&d► &0&o/skull",
               "&d► &0&o/storage",
               "&9► &0&o/skullvalue",
               "&9► &0&o/speed"
            };
            ArrayList var1 = new ArrayList<>(Arrays.asList(var0));
            Object var2 = call(pluginRef, "getConfig");

            for (int var3 = 1; var3 <= 11; var3++) {
               ArrayList var4 = new ArrayList();
               if (var3 == 1) {
                  var4.add("&9&lAlle Befehle &8<105>");
                  var4.add("");
               } else {
                  var4.add("&0˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗");
                  var4.add("");
               }

               int var5 = (var3 - 1) * 10;
               int var6 = Math.min(var5 + 10, var1.size());

               for (int var7 = var5; var7 < var6; var7++) {
                  var4.add((String)var1.get(var7));
               }

               var4.add("");
               call(var2, "set", "befehle-regeln.commands-book.pages.page-" + var3, var4);
            }

            try {
               call(pluginRef, "saveConfig");
            } catch (Throwable var8) {
            }

            bookFixed = true;
         } catch (Throwable var9) {
         }
      }
   }

   private static void registerCommand() throws Exception {
      Object var0 = call(pluginRef, "getCommand", "bannersichern");
      if (var0 != null) {
         Class var1 = Class.forName("org.bukkit.command.CommandExecutor");
         Object var2 = SafeProxy329.newProxyInstance(var1.getClassLoader(), new Class[]{var1}, (var0x, var1x, var2x) -> {
            if (var1x.getName().equals("onCommand") && var2x != null && var2x.length >= 1) {
               return handleCommand(var2x[0]);
            } else {
               return var1x.getDeclaringClass() == Object.class ? objectMethod(var0x, var1x, var2x) : null;
            }
         });
         call(var0, "setExecutor", var2);
      }
   }

   private static void registerBugCommand() throws Exception {
      Object var0 = call(pluginRef, "getCommand", "bug");
      if (var0 != null) {
         Class var1 = Class.forName("org.bukkit.command.CommandExecutor");
         Object var2 = SafeProxy329.newProxyInstance(
            var1.getClassLoader(),
            new Class[]{var1},
            (var0x, var1x, var2x) -> {
               if (var1x.getName().equals("onCommand") && var2x != null && var2x.length >= 1) {
                  Object var3 = var2x[0];
                  String[] var4 = new String[]{
                     " ",
                     "     §eDu hast einen Bug gefunden?",
                     "      §fDann melde ihn bitte bei uns!",
                     " ",
                     " §7Erstelle dafür ein §eSupport-Ticket §7auf unserem",
                     "                    §9Discord§7.",
                     " ",
                     " §cSchwerwiegende Bugs bitte nicht öffentlich teilen,",
                     "              §csondern privat melden.",
                     " ",
                     "     §aVielen Dank für deine Hilfe! ◕‿◕",
                     "   §9https://discord.gg/GSz9UwSCjU",
                     " "
                  };

                  for (String var8 : var4) {
                     call(var3, "sendMessage", var8);
                  }

                  return true;
               } else {
                  return var1x.getDeclaringClass() == Object.class ? objectMethod(var0x, var1x, var2x) : null;
               }
            }
         );
         call(var0, "setExecutor", var2);
      }
   }

   private static boolean handleCommand(Object var0) {
      try {
         Class var1 = Class.forName("org.bukkit.entity.Player");
         if (!var1.isInstance(var0)) {
            call(var0, "sendMessage", "§cNur für Spieler!");
            return true;
         } else {
            Object var2 = var0;
            Object var3 = call(var2, "getInventory");
            Object var4 = call(var3, "getItemInMainHand");
            if (var4 == null || !isBanner(var4)) {
               call(var2, "sendMessage", "§cDu hast keine passenden Items im Inventar!");
               return true;
            } else if (!hasPatterns(var4)) {
               call(var2, "sendMessage", "§cBanner ohne Muster können nicht gesichert werden.");
               return true;
            } else if (isSecured(var4)) {
               call(var2, "sendMessage", "§cDieser Banner ist bereits gesichert!");
               return true;
            } else {
               openGui(var2, var4);
               return true;
            }
         }
      } catch (Throwable var6) {
         try {
            call(var0, "sendMessage", "§cBanner konnte nicht gesichert werden.");
         } catch (Throwable var5) {
         }

         return true;
      }
   }

   private static void openGui(Object var0, Object var1) throws Exception {
      Class var2 = Class.forName("org.bukkit.Bukkit");
      Class var3 = Class.forName("org.bukkit.event.inventory.InventoryType");
      Enum var4 = Enum.valueOf(var3, "HOPPER");
      Object var5 = callStatic(var2, "createInventory", null, var4, "          §8Banner sichern?");
      Object var6 = makeNamedItem("GRAY_STAINED_GLASS_PANE", " ", Collections.emptyList());

      try {
         call(var5, "setItem", 1, var6);
      } catch (Throwable var12) {
      }

      try {
         call(var5, "setItem", 3, call(var6, "clone"));
      } catch (Throwable var11) {
      }

      Object var7 = makeNamedItem("RED_DYE", "§cBanner nicht sichern", Collections.emptyList());
      Object var8 = makeNamedItem("LIME_DYE", "§aBanner sichern", Arrays.asList("§8► §fKlicke hier, um das", "  §fBanner zu sichern."));
      Object var9 = call(var1, "clone");
      var9 = BannerPreview318.apply(var0, var9);
      call(var5, "setItem", 0, var7);
      call(var5, "setItem", 2, var9);
      call(var5, "setItem", 4, var8);
      Object var10 = call(var0, "getUniqueId");
      sessions.put(var10, new BannerSecurePatch.Session(var5));
      call(var0, "openInventory", var5);
   }

   private static Object makeNamedItem(String var0, String var1, List<String> var2) throws Exception {
      Class var3 = Class.forName("org.bukkit.Material");
      Enum var4 = Enum.valueOf(var3, var0);
      Class var5 = Class.forName("org.bukkit.inventory.ItemStack");
      Object var6 = newInstance(var5, var4);
      Object var7 = call(var6, "getItemMeta");
      call(var7, "setDisplayName", var1);
      if (!var2.isEmpty()) {
         call(var7, "setLore", new ArrayList(var2));
      }

      call(var6, "setItemMeta", var7);
      return GuiSkin490.icon(var6, "de/maxzwo/tpodcore/BannerSecurePatch", -1);
   }

   private static void registerEvents() throws Exception {
      Class var0 = Class.forName("org.bukkit.event.Listener");
      listenerProxy = SafeProxy329.newProxyInstance(
         var0.getClassLoader(), new Class[]{var0}, (var0x, var1, var2) -> var1.getDeclaringClass() == Object.class ? objectMethod(var0x, var1, var2) : null
      );
      registerEvent("org.bukkit.event.inventory.InventoryClickEvent", BannerSecurePatch::onInventoryClick);
      registerEvent("org.bukkit.event.inventory.InventoryDragEvent", BannerSecurePatch::onInventoryDrag);
      registerEvent("org.bukkit.event.inventory.InventoryCloseEvent", BannerSecurePatch::onInventoryClose);
      registerEvent("org.bukkit.event.block.BlockPlaceEvent", BannerSecurePatch::onBlockPlace);
      registerEvent("org.bukkit.event.block.BlockBreakEvent", BannerSecurePatch::onBlockBreak);
      registerEvent("org.bukkit.event.inventory.PrepareItemCraftEvent", BannerSecurePatch::onPrepareItemCraft);
      registerEvent("org.bukkit.event.inventory.CraftItemEvent", BannerSecurePatch::onCraftItem);
   }

   private static void registerEvent(String var0, BannerSecurePatch.EventHandler var1) throws Exception {
      Class var2 = Class.forName(var0);
      Class var3 = Class.forName("org.bukkit.plugin.EventExecutor");
      Object var4 = SafeProxy329.newProxyInstance(var3.getClassLoader(), new Class[]{var3}, (var1x, var2x, var3x) -> {
         if (var2x.getName().equals("execute") && var3x != null && var3x.length == 2) {
            try {
               var1.handle(var3x[1]);
            } catch (Throwable var5x) {
            }

            return null;
         } else {
            return var2x.getDeclaringClass() == Object.class ? objectMethod(var1x, var2x, var3x) : null;
         }
      });
      Class var5 = Class.forName("org.bukkit.event.EventPriority");
      Enum var6 = Enum.valueOf(var5, "HIGHEST");
      Object var7 = call(pluginRef, "getServer");
      Object var8 = call(var7, "getPluginManager");
      call(var8, "registerEvent", var2, listenerProxy, var6, var4, pluginRef, false);
   }

   private static void onInventoryClick(Object var0) throws Exception {
      Object var1 = call(var0, "getWhoClicked");
      if (var1 != null) {
         Object var2 = call(var1, "getUniqueId");
         BannerSecurePatch.Session var3 = sessions.get(var2);
         if (var3 != null) {
            Object var4 = call(var0, "getView");
            Object var5 = call(var4, "getTopInventory");
            if (var5 == var3.inventory || var5.equals(var3.inventory)) {
               call(var0, "setCancelled", true);
               int var6 = ((Number)call(var0, "getRawSlot")).intValue();
               if (var6 == 0) {
                  sessions.remove(var2);
                  call(var1, "closeInventory");
               } else if (var6 == 4) {
                  Object var7 = call(var1, "getInventory");
                  Object var8 = call(var7, "getItemInMainHand");
                  if (var8 == null || !isBanner(var8)) {
                     call(var1, "sendMessage", "§cDu hast keine passenden Items im Inventar!");
                     sessions.remove(var2);
                     call(var1, "closeInventory");
                  } else if (!hasPatterns(var8)) {
                     call(var1, "sendMessage", "§cBanner ohne Muster können nicht gesichert werden.");
                     sessions.remove(var2);
                     call(var1, "closeInventory");
                  } else if (isSecured(var8)) {
                     call(var1, "sendMessage", "§cDieser Banner ist bereits gesichert!");
                     sessions.remove(var2);
                     call(var1, "closeInventory");
                  } else {
                     String var9 = rankColor(var1) + call(var1, "getName");
                     secureItem(var8, var9);
                     setOwnerUuid(var8, String.valueOf(call(var1, "getUniqueId")));
                     sessions.remove(var2);
                     call(var1, "closeInventory");
                     Object var10 = call(var1, "getLocation");

                     try {
                        call(var1, "playSound", var10, "minecraft:block.wooden_door.close", 1.0F, 1.0F);
                     } catch (Throwable var13) {
                     }

                     try {
                        call(var1, "sendTitle", "§a✔", "§7Banner erfolgreich gesichert!", 5, 35, 10);
                     } catch (Throwable var12) {
                     }
                  }
               }
            }
         }
      }
   }

   private static void onInventoryDrag(Object var0) throws Exception {
      Object var1 = call(var0, "getWhoClicked");
      if (var1 != null) {
         Object var2 = call(var1, "getUniqueId");
         BannerSecurePatch.Session var3 = sessions.get(var2);
         if (var3 != null) {
            Object var4 = call(var0, "getView");
            Object var5 = call(var4, "getTopInventory");
            if (var5 == var3.inventory || var5.equals(var3.inventory)) {
               try {
                  call(var0, "setCancelled", true);
               } catch (Throwable var7) {
               }
            }
         }
      }
   }

   private static void onInventoryClose(Object var0) throws Exception {
      Object var1 = call(var0, "getPlayer");
      if (var1 != null) {
         sessions.remove(call(var1, "getUniqueId"));
      }
   }

   private static void onBlockPlace(Object var0) throws Exception {
      Object var1 = call(var0, "getItemInHand");
      if (var1 != null && isBanner(var1) && isSecured(var1)) {
         String var2 = getStoredOwner(var1);
         Object var3 = call(var0, "getBlockPlaced");
         Object var4 = call(var3, "getState");
         setStateSecure(var4, var2 == null ? "§fUnbekannt" : var2);

         try {
            call(var4, "update", true, false);
         } catch (Throwable var8) {
            try {
               call(var4, "update");
            } catch (Throwable var7) {
            }
         }
      }
   }

   private static void onBlockBreak(Object var0) throws Exception {
      Object var1 = call(var0, "getBlock");
      Object var2 = call(var1, "getState");
      if (isStateSecured(var2)) {
         String var3 = getStateOwner(var2);
         Object var4 = call(var0, "getPlayer");
         Object var5 = call(var4, "getInventory");
         Object var6 = call(var5, "getItemInMainHand");

         Object var7;
         try {
            var7 = call(var1, "getDrops", var6, var4);
         } catch (Throwable var12) {
            var7 = call(var1, "getDrops", var6);
         }

         ArrayList var8 = new ArrayList();
         if (var7 instanceof Iterable) {
            for (Object var10 : (Iterable)var7) {
               if (var10 != null && isBanner(var10)) {
                  secureItem(var10, var3 == null ? "§fUnbekannt" : var3);
                  var8.add(call(var10, "clone"));
               }
            }
         }

         if (!var8.isEmpty()) {
            try {
               call(var0, "setDropItems", false);
            } catch (Throwable var11) {
            }

            Object var13 = call(var1, "getWorld");
            Object var14 = call(var1, "getLocation");
            schedule(1L, () -> {
               for (Object var4x : var8) {
                  try {
                     call(var13, "dropItemNaturally", var14, var4x);
                  } catch (Throwable var6x) {
                  }
               }
            });
         }
      }
   }

   private static void onPrepareItemCraft(Object var0) throws Exception {
      Object var1 = call(var0, "getInventory");
      Object var2 = call(var1, "getMatrix");
      if (var2 != null && var2.getClass().isArray()) {
         Object var3 = null;
         Object var4 = null;
         int var5 = 0;
         int var6 = Array.getLength(var2);

         for (int var7 = 0; var7 < var6; var7++) {
            Object var8 = Array.get(var2, var7);
            if (var8 != null) {
               try {
                  Object var9 = call(var8, "getType");
                  if ("AIR".equals(String.valueOf(call(var9, "name")))) {
                     continue;
                  }
               } catch (Throwable var13) {
               }

               var5++;
               if (!isBanner(var8)) {
                  return;
               }

               if (isSecured(var8)) {
                  if (var3 != null) {
                     return;
                  }

                  var3 = var8;
               } else {
                  if (hasPatterns(var8)) {
                     return;
                  }

                  if (var4 != null) {
                     return;
                  }

                  var4 = var8;
               }
            }
         }

         if (var5 == 2 && var3 != null && var4 != null) {
            try {
               if (!String.valueOf(call(call(var3, "getType"), "name")).equals(String.valueOf(call(call(var4, "getType"), "name")))) {
                  call(var1, "setResult", null);
                  return;
               }
            } catch (Throwable var12) {
            }

            Object var14 = null;

            try {
               var14 = call(call(var0, "getView"), "getPlayer");
            } catch (Throwable var11) {
            }

            if (var14 != null && isOwner(var14, var3)) {
               Object var16 = call(var3, "clone");

               try {
                  call(var16, "setAmount", 1);
               } catch (Throwable var10) {
               }

               String var17 = getStoredOwner(var3);
               if (var17 == null || var17.isEmpty()) {
                  var17 = rankColor(var14) + call(var14, "getName");
               }

               secureItem(var16, var17);
               setOwnerUuid(var16, String.valueOf(call(var14, "getUniqueId")));
               call(var1, "setResult", var16);
            } else {
               Object var15 = makeNamedItem(
                  "BARRIER", "§cDa dieses Banner von einem", Arrays.asList("§canderen Spieler gesichert wurde,", "§ckannst du dies nicht kopieren.")
               );
               call(var1, "setResult", var15);
            }
         }
      }
   }

   private static void onCraftItem(Object var0) throws Exception {
      Object var1 = call(var0, "getInventory");
      Object var2 = call(var1, "getMatrix");
      if (var2 != null && var2.getClass().isArray()) {
         Object var3 = null;
         int var4 = Array.getLength(var2);

         for (int var5 = 0; var5 < var4; var5++) {
            Object var6 = Array.get(var2, var5);
            if (var6 != null && isBanner(var6) && isSecured(var6)) {
               var3 = var6;
               break;
            }
         }

         if (var3 != null) {
            Object var9 = call(var0, "getWhoClicked");
            if (!isOwner(var9, var3)) {
               int var10 = -1;

               try {
                  var10 = ((Number)call(var0, "getRawSlot")).intValue();
               } catch (Throwable var8) {
               }

               if (var10 == 0) {
                  call(var0, "setCancelled", true);
               }
            }
         }
      }
   }

   private static boolean isOwner(Object var0, Object var1) {
      try {
         String var2 = getOwnerUuid(var1);
         if (var2 != null && !var2.isEmpty()) {
            return var2.equalsIgnoreCase(String.valueOf(call(var0, "getUniqueId")));
         }

         String var3 = getStoredOwner(var1);
         return var3 == null ? false : stripColors(var3).equalsIgnoreCase(String.valueOf(call(var0, "getName")));
      } catch (Throwable var4) {
         return false;
      }
   }

   private static String stripColors(String var0) {
      return var0 == null
         ? ""
         : var0.replaceAll("(?i)\\u00A7x(?:\\u00A7[0-9A-F]){6}", "")
            .replaceAll("(?i)\\u00A7[0-9A-FK-OR]", "")
            .replaceAll("(?i)&#[0-9A-F]{6}", "")
            .replaceAll("(?i)&[0-9A-FK-OR]", "");
   }

   private static void setOwnerUuid(Object var0, String var1) {
      try {
         Object var2 = call(var0, "getItemMeta");
         Object var3 = call(var2, "getPersistentDataContainer");
         call(var3, "set", keyOwnerUuid, pdtString, var1);
         call(var0, "setItemMeta", var2);
      } catch (Throwable var4) {
      }
   }

   private static String getOwnerUuid(Object var0) {
      try {
         Object var1 = call(var0, "getItemMeta");
         Object var2 = call(var1, "getPersistentDataContainer");
         Object var3 = call(var2, "get", keyOwnerUuid, pdtString);
         return var3 == null ? null : String.valueOf(var3);
      } catch (Throwable var4) {
         return null;
      }
   }

   private static boolean isBanner(Object var0) {
      try {
         Object var1 = call(var0, "getType");
         String var2 = String.valueOf(call(var1, "name"));
         return var2.endsWith("_BANNER");
      } catch (Throwable var3) {
         return false;
      }
   }

   private static boolean hasPatterns(Object var0) {
      try {
         Object var1 = call(var0, "getItemMeta");
         if (var1 == null) {
            return false;
         }

         try {
            Object var2 = call(var1, "numberOfPatterns");
            if (var2 instanceof Number) {
               return ((Number)var2).intValue() > 0;
            }
         } catch (Throwable var7) {
         }

         try {
            Object var9 = call(var1, "getNumberOfPatterns");
            if (var9 instanceof Number) {
               return ((Number)var9).intValue() > 0;
            }
         } catch (Throwable var6) {
         }

         try {
            Object var10 = call(var1, "getPatterns");
            if (var10 instanceof Collection) {
               return !((Collection)var10).isEmpty();
            }

            if (var10 instanceof Iterable) {
               return ((Iterable)var10).iterator().hasNext();
            }
         } catch (Throwable var5) {
         }

         try {
            Object var11 = call(var1, "serialize");
            if (var11 instanceof Map) {
               Object var3 = ((Map)var11).get("patterns");
               if (var3 instanceof Collection) {
                  return !((Collection)var3).isEmpty();
               }

               if (var3 instanceof Iterable) {
                  return ((Iterable)var3).iterator().hasNext();
               }
            }
         } catch (Throwable var4) {
         }
      } catch (Throwable var8) {
      }

      return false;
   }

   private static void secureItem(Object var0, String var1) throws Exception {
      Object var2 = call(var0, "getItemMeta");
      Object var3 = call(var2, "getPersistentDataContainer");
      call(var3, "set", keySecure, pdtByte, (byte)1);
      call(var3, "set", keyOwner, pdtString, var1);
      setLore(var2, var1);
      call(var0, "setItemMeta", var2);
   }

   private static boolean isSecured(Object var0) {
      try {
         Object var1 = call(var0, "getItemMeta");
         Object var2 = call(var1, "getPersistentDataContainer");
         Object var3 = call(var2, "has", keySecure, pdtByte);
         if (Boolean.TRUE.equals(var3)) {
            return true;
         }

         Object var4 = call(var1, "getLore");
         if (var4 instanceof Iterable) {
            for (Object var6 : (Iterable)var4) {
               if (String.valueOf(var6).contains("Dieses Banner wurde gesichert.")) {
                  return true;
               }
            }
         }
      } catch (Throwable var7) {
      }

      return false;
   }

   private static String getStoredOwner(Object var0) {
      try {
         Object var1 = call(var0, "getItemMeta");
         Object var2 = call(var1, "getPersistentDataContainer");
         Object var3 = call(var2, "get", keyOwner, pdtString);
         return var3 == null ? null : String.valueOf(var3);
      } catch (Throwable var4) {
         return null;
      }
   }

   private static void ensureLore(Object var0, String var1) {
      try {
         Object var2 = call(var0, "getItemMeta");
         List var3 = loreList(var2);
         String var4 = "  §8• §7Besitzer: " + var1;
         int var5 = var3.size();
         if (var5 >= 3
            && " ".equals(var3.get(var5 - 3))
            && "§8► §eDieses Banner wurde gesichert.".equals(var3.get(var5 - 2))
            && var4.equals(var3.get(var5 - 1))) {
            return;
         }

         setLore(var2, var1);
         call(var0, "setItemMeta", var2);
      } catch (Throwable var6) {
      }
   }

   private static void setLore(Object var0, String var1) throws Exception {
      List var2 = loreList(var0);
      ArrayList var3 = new ArrayList();

      for (String var5 : var2) {
         if (!var5.contains("Dieses Banner wurde gesichert.") && !var5.contains("Besitzer:")) {
            var3.add(var5);
         }
      }

      while (!var3.isEmpty() && ((String)var3.get(var3.size() - 1)).trim().isEmpty()) {
         var3.remove(var3.size() - 1);
      }

      var3.add(" ");
      var3.add("§8► §eDieses Banner wurde gesichert.");
      var3.add("  §8• §7Besitzer: " + var1);
      call(var0, "setLore", var3);
   }

   private static List<String> loreList(Object var0) {
      try {
         Object var1 = call(var0, "getLore");
         if (var1 instanceof List) {
            ArrayList var2 = new ArrayList();

            for (Object var4 : (List)var1) {
               var2.add(String.valueOf(var4));
            }

            return var2;
         }
      } catch (Throwable var5) {
      }

      return new ArrayList<>();
   }

   private static void setStateSecure(Object var0, String var1) throws Exception {
      Object var2 = call(var0, "getPersistentDataContainer");
      call(var2, "set", keySecure, pdtByte, (byte)1);
      call(var2, "set", keyOwner, pdtString, var1);
   }

   private static boolean isStateSecured(Object var0) {
      try {
         Object var1 = call(var0, "getPersistentDataContainer");
         return Boolean.TRUE.equals(call(var1, "has", keySecure, pdtByte));
      } catch (Throwable var2) {
         return false;
      }
   }

   private static String getStateOwner(Object var0) {
      try {
         Object var1 = call(var0, "getPersistentDataContainer");
         Object var2 = call(var1, "get", keyOwner, pdtString);
         return var2 == null ? null : String.valueOf(var2);
      } catch (Throwable var3) {
         return null;
      }
   }

   private static void initPdc() throws Exception {
      Class var0 = Class.forName("org.bukkit.NamespacedKey");
      keySecure = newInstance(var0, pluginRef, "secured_banner");
      keyOwner = newInstance(var0, pluginRef, "secured_banner_owner");
      keyOwnerUuid = newInstance(var0, pluginRef, "secured_banner_owner_uuid");
      Class var1 = Class.forName("org.bukkit.persistence.PersistentDataType");
      pdtByte = var1.getField("BYTE").get(null);
      pdtString = var1.getField("STRING").get(null);
   }

   private static String rankColor(Object var0) {
      try {
         Class var1 = Class.forName("net.luckperms.api.LuckPermsProvider");
         Object var2 = callStatic(var1, "get");
         Object var3 = call(var2, "getUserManager");
         Object var4 = call(var3, "getUser", call(var0, "getUniqueId"));
         if (var4 != null) {
            Object var5 = call(var4, "getCachedData");
            Object var6 = call(var5, "getMetaData");
            Object var7 = call(var6, "getPrefix");
            if (var7 != null) {
               String var8 = extractColor(String.valueOf(var7));
               if (var8 != null) {
                  return var8;
               }
            }
         }
      } catch (Throwable var9) {
      }

      return "§f";
   }

   private static String extractColor(String var0) {
      if (var0 == null) {
         return null;
      }

      for (int var1 = 0; var1 + 1 < var0.length(); var1++) {
         char var2 = var0.charAt(var1);
         char var3 = Character.toLowerCase(var0.charAt(var1 + 1));
         if ((var2 == '&' || var2 == 167) && "0123456789abcdef".indexOf(var3) >= 0) {
            return "§" + var3;
         }

         if (var2 == '#' && var1 + 6 < var0.length()) {
            String var4 = var0.substring(var1 + 1, var1 + 7);
            if (var4.matches("[0-9A-Fa-f]{6}")) {
               StringBuilder var5 = new StringBuilder("§x");

               for (char var9 : var4.toCharArray()) {
                  var5.append('§').append(var9);
               }

               return var5.toString();
            }
         }
      }

      return null;
   }

   private static void schedule(long var0, Runnable var2) {
      try {
         Object var3 = call(pluginRef, "getServer");
         Object var4 = call(var3, "getScheduler");
         call(var4, "runTaskLater", pluginRef, var2, var0);
      } catch (Throwable var5) {
      }
   }

   private static Object objectMethod(Object var0, Method var1, Object[] var2) {
      switch (var1.getName()) {
         case "toString":
            return "TPoD-Core BannerSecurePatch Proxy";
         case "hashCode":
            return System.identityHashCode(var0);
         case "equals":
            return var0 == (var2 == null ? null : var2[0]);
         default:
            return null;
      }
   }

   private static Object getFieldValue(Object var0, String var1) throws Exception {
      for (Class var2 = var0.getClass(); var2 != null; var2 = var2.getSuperclass()) {
         try {
            Field var3 = var2.getDeclaredField(var1);
            var3.setAccessible(true);
            return var3.get(var0);
         } catch (NoSuchFieldException var4) {
         }
      }

      throw new NoSuchFieldException(var1);
   }

   private static Object newInstance(Class<?> var0, Object... var1) throws Exception {
      for (Constructor var5 : var0.getConstructors()) {
         if (var5.getParameterCount() == var1.length && compatible(var5.getParameterTypes(), var1)) {
            return var5.newInstance(var1);
         }
      }

      for (Constructor var9 : var0.getDeclaredConstructors()) {
         if (var9.getParameterCount() == var1.length && compatible(var9.getParameterTypes(), var1)) {
            var9.setAccessible(true);
            return var9.newInstance(var1);
         }
      }

      throw new NoSuchMethodException("constructor " + var0.getName());
   }

   private static Object callStatic(Class<?> var0, String var1, Object... var2) throws Exception {
      for (Method var6 : var0.getMethods()) {
         if (Modifier.isStatic(var6.getModifiers())
            && var6.getName().equals(var1)
            && var6.getParameterCount() == var2.length
            && compatible(var6.getParameterTypes(), var2)) {
            return GuiSkin490.invoke(var6, null, var2);
         }
      }

      throw new NoSuchMethodException(var0.getName() + "." + var1);
   }

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      if (var0 == null) {
         throw new NullPointerException(var1);
      }

      Method var3 = null;

      for (Method var7 : var0.getClass().getMethods()) {
         if (var7.getName().equals(var1) && var7.getParameterCount() == var2.length && compatible(var7.getParameterTypes(), var2)) {
            var3 = var7;
            break;
         }
      }

      if (var3 == null) {
         for (Class var10 = var0.getClass(); var10 != null && var3 == null; var10 = var10.getSuperclass()) {
            for (Method var8 : var10.getDeclaredMethods()) {
               if (var8.getName().equals(var1) && var8.getParameterCount() == var2.length && compatible(var8.getParameterTypes(), var2)) {
                  var3 = var8;
                  break;
               }
            }
         }
      }

      if (var3 == null) {
         throw new NoSuchMethodException(var0.getClass() + "." + var1);
      }

      var3.setAccessible(true);
      return GuiSkin490.invoke(var3, var0, var2);
   }

   private static boolean compatible(Class<?>[] var0, Object[] var1) {
      for (int var2 = 0; var2 < var0.length; var2++) {
         if (var1[var2] == null) {
            if (var0[var2].isPrimitive()) {
               return false;
            }
         } else if (!wrap(var0[var2]).isAssignableFrom(var1[var2].getClass())) {
            return false;
         }
      }

      return true;
   }

   private static Class<?> wrap(Class<?> var0) {
      if (!var0.isPrimitive()) {
         return var0;
      } else if (var0 == boolean.class) {
         return Boolean.class;
      } else if (var0 == byte.class) {
         return Byte.class;
      } else if (var0 == short.class) {
         return Short.class;
      } else if (var0 == int.class) {
         return Integer.class;
      } else if (var0 == long.class) {
         return Long.class;
      } else if (var0 == float.class) {
         return Float.class;
      } else if (var0 == double.class) {
         return Double.class;
      } else {
         return var0 == char.class ? Character.class : var0;
      }
   }

   private interface EventHandler {
      void handle(Object var1) throws Exception;
   }

   private static final class Session {
      final Object inventory;

      Session(Object var1) {
         this.inventory = var1;
      }
   }
}
