package de.maxzwo.tpodcore;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerCommandSendEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.plugin.java.JavaPlugin;

public final class CooldownSystem352 implements CommandExecutor, TabCompleter, Listener {
   private static final String TITLE = color("&8            &6&lCOOLDOWNS");
   private static final Set<String> DEFAULT_SKULLVALUE_RANKS = Set.of(
      "platin", "streamer", "youtuber", "builder", "jrsupporter", "supporter", "supporter+", "moderator", "moderator+", "developer", "admin", "op", "xx"
   );
   private static final Set<String> FLOWER_RANKS = Set.of(
      "builder", "youtuber", "streamer", "jrsupporter", "supporter", "supporter+", "moderator", "moderator+", "developer", "admin", "op", "xx"
   );
   private static final Set<String> HEAD_BYPASS = Set.of("__dev_no_bypass__", "__admin_cfg_only__", "__owner_removed__", "__inhaber_cfg_only__");
   private static final Set<String> ADMIN_RANKS = Set.of("admin", "op", "xx");
   private final JavaPlugin plugin;
   private final Map<UUID, Long> skullValueCooldowns = new HashMap<>();

   public CooldownSystem352(JavaPlugin var1) {
      this.plugin = var1;
   }

   public static void start(JavaPlugin var0) {
      CooldownSystem352 var1 = new CooldownSystem352(var0);
      PluginCommand var2 = var0.getCommand("cooldowns");
      if (var2 != null) {
         var2.setExecutor(var1);
         var2.setTabCompleter(var1);
      }

      PluginCommand var3 = var0.getCommand("skullvalue");
      if (var3 != null) {
         var3.setExecutor(var1);
         var3.setTabCompleter(var1);
      }

      Bukkit.getPluginManager().registerEvents(var1, var0);

      for (Player var5 : Bukkit.getOnlinePlayers()) {
         var1.ensureFlowerPermission(var5);
      }

      Bukkit.getScheduler().runTaskTimer(var0, var1::refreshOpenMenus, 20L, 20L);
   }

   public boolean onCommand(CommandSender var1, Command var2, String var3, String[] var4) {
      if (var1 instanceof Player var5) {
         String var6 = var2.getName().toLowerCase(Locale.ROOT);
         if (var6.equals("cooldowns")) {
            if (var4.length > 0 && var4[0].equalsIgnoreCase("remove")) {
               return this.handleRemove(var5, var4);
            }

            this.open(var5);
            return true;
         } else {
            return var6.equals("skullvalue") ? this.handleSkullValue(var5, var4) : true;
         }
      } else {
         return true;
      }
   }

   private boolean handleRemove(Player var1, String[] var2) {
      if (!this.isCooldownAdmin(var1)) {
         return true;
      }

      if (var2.length < 3) {
         var1.sendMessage(FriendChat482.string(var1, color("&cBenutze &7'/cooldowns remove <Spieler> <sign|flower|kopf|kopfvalue|all>'")));
         return true;
      }

      OfflinePlayer var3 = Bukkit.getOfflinePlayer(var2[1]);
      if (var3 != null && var3.getUniqueId() != null) {
         UUID var4 = var3.getUniqueId();
         String var5 = var2[2].toLowerCase(Locale.ROOT);
         CooldownNotifier314.invalidate(var4, var5);
         boolean var6 = false;
         if (var5.equals("sign") || var5.equals("all")) {
            var6 |= this.removeFromExecutorMap("sign", "signCooldowns", var4);
         }

         if (var5.equals("flower") || var5.equals("signflower") || var5.equals("sign_flower") || var5.equals("all")) {
            Object var7 = this.executor("sign");
            if (findFieldObject(var7, "flowerWeeks") instanceof Map var9) {
               var6 |= var9.remove(var4) != null;
               invokeNoArgs(var7, "saveFlowerCooldowns");
            }
         }

         if (var5.equals("kopf") || var5.equals("skull") || var5.equals("all")) {
            var6 |= this.removeFromExecutorMap("skull", "cooldowns", var4);
         }

         if (var5.equals("kopfvalue") || var5.equals("skullvalue") || var5.equals("headvalue") || var5.equals("all")) {
            var6 |= this.skullValueCooldowns.remove(var4) != null;
         }

         var1.sendMessage(FriendChat482.string(var1, color(var6 ? "&8► &aCooldown wurde zurückgesetzt!" : "&8► &eEs war kein passender Cooldown aktiv.")));
         Player var10 = Bukkit.getPlayerExact(var2[1]);
         if (var10 != null) {
            this.refreshIfOpen(var10);
         }

         return true;
      } else {
         var1.sendMessage(FriendChat482.string(var1, color("&cDieser Spieler konnte nicht gefunden werden!")));
         return true;
      }
   }

   private boolean removeFromExecutorMap(String var1, String var2, UUID var3) {
      Object var4 = this.executor(var1);
      return findFieldObject(var4, var2) instanceof Map var6 ? var6.remove(var3) != null : false;
   }

   private boolean isCooldownAdmin(Player var1) {
      return var1.isOp() || ADMIN_RANKS.contains(rank(var1));
   }

   private void open(Player var1) {
      this.ensureFlowerPermission(var1);
      Inventory var2 = Bukkit.createInventory(null, 18, TITLE);
      this.fill(var1, var2);
      var1.openInventory(var2);
   }

   private void fill(Player var1, Inventory var2) {
      var2.clear();
      Object var3 = this.executor("sign");
      int var4 = 0;
      long var5 = invokeLong(var3, "remainingSignCooldown", var1);
      var2.setItem(
         var4++,
         item(
            Material.NAME_TAG,
            "&e/sign",
            List.of("&8► &fHiermit kannst du", "  &fein Item mit deiner", "  &fSignatur versehen.", "", availability(var5)),
            var5 <= 0L
         )
      );
      if (this.isFlowerEligible(var1)) {
         long var7 = invokeLong(var3, "secondsUntilNextFlower", var1);
         ItemStack var9 = flowerItem(var3, var1);
         var2.setItem(
            var4++,
            decorate(
               var9, "&e/sign flower", List.of("&8► &fHiermit kannst du", "  &feine Blume deines Ranges", "  &ferstellen.", "", availability(var7)), var7 <= 0L
            )
         );
      }

      long var13 = this.headRemaining(var1);
      var2.setItem(
         var4++,
         item(
            Material.LEATHER_HELMET,
            "&6/kopf",
            List.of("&8► &fHiermit kannst du", "  &fdir einen Kopf eines", "  &fSpielers holen.", "", availability(var13)),
            var13 <= 0L
         )
      );
      if (this.canSkullValue(var1)) {
         long var14 = this.skullValueRemaining(var1);
         var2.setItem(
            var4,
            item(
               Material.LEATHER_HELMET,
               "&6/kopfvalue",
               List.of("&8► &fHiermit kannst du", "  &fdir einen Kopf mit einer", "  &fvorgegebenen Kopfvalue holen.", "", availability(var14)),
               var14 <= 0L
            )
         );
      }

      Feed505.decorate(var1, var2);
   }

   private void refreshOpenMenus() {
      for (Player var2 : Bukkit.getOnlinePlayers()) {
         this.refreshIfOpen(var2);
      }
   }

   private void refreshIfOpen(Player var1) {
      try {
         InventoryView var2 = var1.getOpenInventory();
         if (var2 != null && TITLE.equals(var2.getTitle())) {
            this.fill(var1, var2.getTopInventory());
         }
      } catch (Throwable var3) {
      }
   }

   private boolean handleSkullValue(Player var1, String[] var2) {
      if (!this.canSkullValue(var1)) {
         return true;
      }

      if (var2.length != 1) {
         var1.sendMessage(FriendChat482.string(var1, color("&cBenutze &7'/skullvalue (Value)'")));
         return true;
      }

      long var3 = this.skullValueRemaining(var1);
      if (var3 > 0L) {
         var1.sendMessage(FriendChat482.string(var1, color("&cDu kannst diesen Befehl erst in &7&o" + format(var3) + " &cwieder benutzen.")));
         return true;
      }

      try {
         ItemStack var5 = this.createStackableHead(var2[0]);
         ItemMeta var6 = var5.getItemMeta();
         if (var6 != null) {
            var6.setDisplayName(color("&ePlayer's Kopf"));
            var6.setLore(null);
            var5.setItemMeta(var6);
         }

         var1.getInventory().addItem(new ItemStack[]{var5});
         var1.playSound(var1.getLocation(), "minecraft:block.stone.break", 1.0F, 1.0F);
         var1.sendTitle(color("&a✔"), color("&e&oKopf erstellt!"), 5, 35, 10);
         if (!this.skullValueBypass(var1)) {
            long var7 = this.skullValueSeconds();
            this.skullValueCooldowns.put(var1.getUniqueId(), System.currentTimeMillis() + var7 * 1000L);

            try {
               CooldownNotifier314.schedule(this.plugin, var1, "/skullvalue", var7);
            } catch (Throwable var10) {
            }
         }
      } catch (Throwable var11) {
         var1.sendMessage(FriendChat482.string(var1, color("&cDie angegebene Kopfvalue konnte nicht geladen werden!")));
      }

      return true;
   }

   private ItemStack createStackableHead(String var1) throws Exception {
      String var2 = var1 == null ? "" : var1.trim();
      String var3;
      if (!var2.startsWith("http://") && !var2.startsWith("https://")) {
         boolean var4 = false;

         try {
            String var5 = new String(Base64.getDecoder().decode(var2), StandardCharsets.UTF_8);
            var4 = var5.contains("textures") && var5.contains("SKIN");
         } catch (Exception var9) {
         }

         var3 = var4 ? var2 : encodeTexture("http://textures.minecraft.net/texture/" + var2);
      } else {
         var3 = encodeTexture(var2);
      }

      ItemStack var10 = new ItemStack(Material.PLAYER_HEAD);
      if (var10.getItemMeta() instanceof SkullMeta var6) {
         UUID var7 = UUID.nameUUIDFromBytes(("tpod:" + var3).getBytes(StandardCharsets.UTF_8));
         PlayerProfile var8 = Bukkit.createProfile(var7, null);
         var8.setProperty(new ProfileProperty("textures", var3));
         var6.setPlayerProfile(var8);
         var10.setItemMeta(var6);
         return var10;
      } else {
         return var10;
      }
   }

   private static String encodeTexture(String var0) {
      String var1 = "{\"textures\":{\"SKIN\":{\"url\":\"" + var0 + "\"}}}";
      return Base64.getEncoder().encodeToString(var1.getBytes(StandardCharsets.UTF_8));
   }

   @EventHandler
   public void click(InventoryClickEvent var1) {
      if (TITLE.equals(var1.getView().getTitle())) {
         var1.setCancelled(true);
      }
   }

   @EventHandler
   public void drag(InventoryDragEvent var1) {
      if (TITLE.equals(var1.getView().getTitle())) {
         var1.setCancelled(true);
      }
   }

   @EventHandler
   public void join(PlayerJoinEvent var1) {
      this.ensureFlowerPermission(var1.getPlayer());
   }

   @EventHandler
   public void preprocess(PlayerCommandPreprocessEvent var1) {
      String var2 = var1.getMessage().toLowerCase(Locale.ROOT).trim();
      if (var2.equals("/sign flower") || var2.startsWith("/sign flower ")) {
         this.ensureFlowerPermission(var1.getPlayer());
      }
   }

   @EventHandler
   public void commandSend(PlayerCommandSendEvent var1) {
      if (!this.canSkullValue(var1.getPlayer())) {
         Collection var2 = var1.getCommands();
         var2.remove("skullvalue");
         var2.remove("kopfvalue");
         var2.remove("headvalue");
         var2.remove("kopfvlue");
         var2.remove("headvalu");
      }
   }

   private void ensureFlowerPermission(Player var1) {
      if (this.isFlowerEligible(var1) && !var1.hasPermission("signsystem.flower")) {
         try {
            var1.addAttachment(this.plugin, "signsystem.flower", true);
            var1.updateCommands();
         } catch (Throwable var3) {
         }
      }
   }

   private boolean isFlowerEligible(Player var1) {
      return FlowerEligibility414.allowed(var1);
   }

   public List<String> onTabComplete(CommandSender var1, Command var2, String var3, String[] var4) {
      if (var1 instanceof Player var5) {
         if (var2.getName().equalsIgnoreCase("skullvalue")) {
            return List.of();
         }

         if (!this.isCooldownAdmin(var5)) {
            return List.of();
         }

         if (var4.length == 1) {
            return match(var4[0], List.of("remove"));
         }

         if (var4.length == 2 && var4[0].equalsIgnoreCase("remove")) {
            ArrayList var6 = new ArrayList();

            for (Player var8 : Bukkit.getOnlinePlayers()) {
               var6.add(var8.getName());
            }

            return match(var4[1], var6);
         } else {
            return var4.length == 3 && var4[0].equalsIgnoreCase("remove") ? match(var4[2], List.of("sign", "flower", "kopf", "kopfvalue", "all")) : List.of();
         }
      } else {
         return List.of();
      }
   }

   private static List<String> match(String var0, List<String> var1) {
      String var2 = var0 == null ? "" : var0.toLowerCase(Locale.ROOT);
      ArrayList var3 = new ArrayList();

      for (String var5 : var1) {
         if (var5.toLowerCase(Locale.ROOT).startsWith(var2)) {
            var3.add(var5);
         }
      }

      return var3;
   }

   private Object executor(String var1) {
      try {
         PluginCommand var2 = this.plugin.getCommand(var1);
         return var2 == null ? null : var2.getExecutor();
      } catch (Throwable var3) {
         return null;
      }
   }

   private static Object findFieldObject(Object var0, String var1) {
      if (var0 == null) {
         return null;
      }

      for (Class var2 = var0.getClass(); var2 != null; var2 = var2.getSuperclass()) {
         try {
            Field var3 = var2.getDeclaredField(var1);
            var3.setAccessible(true);
            return var3.get(var0);
         } catch (Throwable var4) {
         }
      }

      return null;
   }

   private static Method method(Object var0, String var1, int var2) {
      if (var0 == null) {
         return null;
      }

      for (Class var3 = var0.getClass(); var3 != null; var3 = var3.getSuperclass()) {
         for (Method var7 : var3.getDeclaredMethods()) {
            if (var7.getName().equals(var1) && var7.getParameterCount() == var2) {
               try {
                  var7.setAccessible(true);
               } catch (Throwable var9) {
               }

               return var7;
            }
         }
      }

      return null;
   }

   private static Object invokeNoArgs(Object var0, String var1) {
      try {
         Method var2 = method(var0, var1, 0);
         return var2 == null ? null : GuiSkin490.invoke(var2, var0, new Object[0]);
      } catch (Throwable var3) {
         return null;
      }
   }

   private static long invokeLong(Object var0, String var1, Player var2) {
      try {
         Method var3 = method(var0, var1, 1);
         return (var3 == null ? null : GuiSkin490.invoke(var3, var0, new Object[]{var2})) instanceof Number var5 ? Math.max(0L, var5.longValue()) : 0L;
      } catch (Throwable var6) {
         return 0L;
      }
   }

   private static ItemStack flowerItem(Object var0, Player var1) {
      return (ItemStack)Ui501.flower(var1);
   }

   private long headRemaining(Player var1) {
      String var2 = rank(var1);
      if (!var1.isOp() && !HEAD_BYPASS.contains(var2)) {
         Object var3 = this.executor("skull");
         return findFieldObject(var3, "cooldowns") instanceof Map var5 && var5.get(var1.getUniqueId()) instanceof Number var7
            ? Math.max(0L, (var7.longValue() - System.currentTimeMillis() + 999L) / 1000L)
            : 0L;
      } else {
         return 0L;
      }
   }

   private boolean canSkullValue(Player var1) {
      if (var1.isOp()) {
         return true;
      }

      List var2 = this.configStringList("cooldowns.skullvalue.allowed-ranks");
      Set var3 = var2.isEmpty() ? DEFAULT_SKULLVALUE_RANKS : new HashSet<>(normalize(var2));
      return var3.contains(rank(var1));
   }

   private boolean skullValueBypass(Player var1) {
      if (var1.isOp()) {
         return true;
      }

      List var2 = this.configStringList("cooldowns.skullvalue.bypass-ranks");
      Set var3 = var2.isEmpty() ? Set.of("admin", "op", "xx") : new HashSet<>(normalize(var2));
      return var3.contains(rank(var1));
   }

   private long skullValueSeconds() {
      return Patch359Helper.skullValueSeconds(this);
   }

   private List<String> configStringList(String var1) {
      try {
         return this.plugin.getConfig().getStringList(var1);
      } catch (Throwable var3) {
         return List.of();
      }
   }

   private static List<String> normalize(List<String> var0) {
      ArrayList var1 = new ArrayList();

      for (String var3 : var0) {
         if (var3 != null) {
            var1.add(var3.toLowerCase(Locale.ROOT));
         }
      }

      return var1;
   }

   private long skullValueRemaining(Player var1) {
      if (this.skullValueBypass(var1)) {
         return 0L;
      }

      Long var2 = this.skullValueCooldowns.get(var1.getUniqueId());
      if (var2 == null) {
         return 0L;
      }

      long var3 = Math.max(0L, (var2 - System.currentTimeMillis() + 999L) / 1000L);
      if (var3 == 0L) {
         this.skullValueCooldowns.remove(var1.getUniqueId());
      }

      return var3;
   }

   private static String rank(Player var0) {
      try {
         String var1 = RankResolver314.resolve(var0);
         return var1 == null ? "" : var1.toLowerCase(Locale.ROOT);
      } catch (Throwable var2) {
         return "";
      }
   }

   private static ItemStack item(Material var0, String var1, List<String> var2, boolean var3) {
      return (ItemStack)GuiSkin490.icon(decorate(new ItemStack(var0), var1, var2, var3), "de/maxzwo/tpodcore/CooldownSystem352", -1);
   }

   private static ItemStack decorate(ItemStack var0, String var1, List<String> var2, boolean var3) {
      ItemMeta var4 = var0.getItemMeta();
      var4.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ATTRIBUTES});
      if (var4 != null) {
         var4.setDisplayName(color(var1));
         ArrayList var5 = new ArrayList();

         for (String var7 : var2) {
            var5.add(color(var7));
         }

         var4.setLore(var5);
         if (var3) {
            try {
               var4.addEnchant(Enchantment.UNBREAKING, 1, true);
               var4.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
            } catch (Throwable var8) {
            }
         }

         var0.setItemMeta(var4);
      }

      return var0;
   }

   private static ItemStack decorate(ItemStack var0, String var1, List<String> var2) {
      return decorate(var0, var1, var2, false);
   }

   private static String availability(long var0) {
      return var0 <= 0L ? "&8► &a&oVerfügbar" : "&8► &cVerfügbar in: &7&o" + format(var0);
   }

   private static String format(long var0) {
      return TimeFormat486.format(var0);
   }

   private static String color(String var0) {
      return var0 == null ? null : var0.replace('&', '§');
   }
}
