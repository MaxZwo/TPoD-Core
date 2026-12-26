package de.maxzwo.tpodcore;

import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.logging.Level;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.Event.Result;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public final class MiniSkin625 implements Listener {
   static final String ID = "minime_skin_choice";
   static final List<String> CHOICES = List.of("jotebu", "maxzwo", "bella1904");
   static JavaPlugin plugin;
   static MiniSkin625 listener;
   static Path path;
   static YamlConfiguration data;
   static final Map<UUID, MiniSkin625.Session> sessions = new HashMap<>();

   static String root(UUID var0) {
      return "players." + var0 + ".unlocked";
   }

   static String pending(UUID var0) {
      return "pending." + var0 + ".";
   }

   static boolean owned(UUID var0, String var1) {
      return var1.equals("steve") || CHOICES.contains(var1) && data != null && data.getStringList(root(var0)).contains(var1);
   }

   static String name(String var0) {
      return switch (var0) {
         case "bella1904" -> "Bella1904";
         case "jotebu" -> "Jotebu";
         case "maxzwo" -> "MaxZwo";
         default -> "Steve";
      };
   }

   static String color(String var0) {
      return var0.equals("bella1904") ? "&c" : "&3";
   }

   static void save() throws Exception {
      LuxuryAccounts582.atomic(data, path);
   }

   static ItemStack item() {
      ItemStack var0 = new ItemStack(Material.PAPER);
      ItemMeta var1 = var0.getItemMeta();
      Component var2 = Pets608.text("&f&kI&r ")
         .append(PremiumShop621.text(PremiumShop621.gradient("MiniMe Skin Auswahl", 16755251, 16738816)).decorate(TextDecoration.BOLD))
         .append(Pets608.text(" &f&kI&r"));
      ItemText584.name(var1, var2);
      var1.lore(List.of(Pets608.text("&8► &fMit diesem Item kannst du einen"), Pets608.text("  &bMiniMe Skin &fauswählen.")));
      var1.setItemModel(NamespacedKey.minecraft("tpod/special/mini_skin_choice"));
      var1.getPersistentDataContainer().set(SpecialRewards576.TYPE, PersistentDataType.STRING, "minime_skin_choice");
      var0.setItemMeta(var1);
      return var0;
   }

   static boolean voucher(ItemStack var0) {
      return var0 != null && !var0.getType().isAir() && var0.getAmount() > 0 && "minime_skin_choice".equals(SpecialRewards576.kind(var0));
   }

   public static List<String> extendCatalog(List<String> var0) {
      ArrayList var1 = new ArrayList();
      boolean var2 = false;
      List var3 = List.of("high_heels", "minime_skin_choice", "shadow_lance");

      for (String var5 : var0) {
         if (!var3.contains(var5)) {
            var1.add(var5);
         } else if (!var2) {
            for (String var7 : var3) {
               if (var7.equals("minime_skin_choice") || var0.contains(var7)) {
                  var1.add(var7);
               }
            }

            var2 = true;
         }
      }

      if (!var2) {
         var1.add("minime_skin_choice");
      }

      return List.copyOf(var1);
   }

   static MiniSkin625.Session begin(Player var0, int var1) {
      if (data.contains("pending." + var0.getUniqueId())) {
         Pets608.no(var0);
         return null;
      }

      ItemStack var2 = var0.getInventory().getItem(var1);
      if (!voucher(var2)) {
         return null;
      }

      MiniSkin625.Session var3 = new MiniSkin625.Session(UUID.randomUUID(), var1, var2.asOne(), System.currentTimeMillis() + 300000L);
      sessions.put(var0.getUniqueId(), var3);
      return var3;
   }

   static Component choiceLabel(String var0, boolean var1) {
      Component var2 = MiniMe620.face(var0);
      return ((TextComponent)((TextComponent)((TextComponent)Component.empty().font(Key.key("minecraft:default"))).append(var2)).append(Component.space()))
         .append(Pets608.text(color(var0) + name(var0)));
   }

   static Object dialog(Player var0, MiniSkin625.Session var1) throws Exception {
      ArrayList var2 = new ArrayList();

      for (String var4 : CHOICES) {
         boolean var5 = owned(var0.getUniqueId(), var4);
         Component var6 = MiniMe620.face(var4);
         Component var7 = choiceLabel(var4, var5);
         Object var8 = null;
         if (!var5) {
            Class var9 = Class.forName("io.papermc.paper.registry.data.dialog.action.DialogActionCallback");
            Object var10 = ProxyGuard497.create(
               var9.getClassLoader(),
               new Class[]{var9},
               (var3, var4x, var5x) -> {
                  // $VF: Couldn't be decompiled
                  // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
                  // java.lang.RuntimeException: invalid constant type: Ljava/io/Serializable; with value TPoD MiniMe skin selection
                  //   at org.jetbrains.java.decompiler.modules.decompiler.exps.ConstExprent.toJava(ConstExprent.java:364)
                  //   at org.jetbrains.java.decompiler.modules.decompiler.exps.SwitchExprent.toJava(SwitchExprent.java:152)
                  //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.getCastedExprent(ExprProcessor.java:1054)
                  //   at org.jetbrains.java.decompiler.modules.decompiler.exps.ExitExprent.toJava(ExitExprent.java:85)
                  //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.listToJava(ExprProcessor.java:925)
                  //   at org.jetbrains.java.decompiler.modules.decompiler.stats.BasicBlockStatement.toJava(BasicBlockStatement.java:87)
                  //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.jmpWrapper(ExprProcessor.java:860)
                  //   at org.jetbrains.java.decompiler.modules.decompiler.stats.SequenceStatement.toJava(SequenceStatement.java:107)
                  //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.jmpWrapper(ExprProcessor.java:860)
                  //   at org.jetbrains.java.decompiler.modules.decompiler.stats.IfStatement.toJava(IfStatement.java:258)
                  //   at org.jetbrains.java.decompiler.modules.decompiler.stats.RootStatement.toJava(RootStatement.java:36)
                  //   at org.jetbrains.java.decompiler.main.ClassWriter.methodLambdaToJava(ClassWriter.java:1017)
                  //
                  // Bytecode:
                  // 00: aload 4
                  // 02: invokevirtual java/lang/reflect/Method.getName ()Ljava/lang/String;
                  // 05: ldc_w "accept"
                  // 08: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
                  // 0b: ifeq 53
                  // 0e: getstatic de/maxzwo/tpodcore/MiniSkin625.plugin Lorg/bukkit/plugin/java/JavaPlugin;
                  // 11: ifnull 51
                  // 14: getstatic de/maxzwo/tpodcore/MiniSkin625.plugin Lorg/bukkit/plugin/java/JavaPlugin;
                  // 17: invokevirtual org/bukkit/plugin/java/JavaPlugin.isEnabled ()Z
                  // 1a: ifeq 51
                  // 1d: aload 5
                  // 1f: bipush 1
                  // 20: aaload
                  // 21: astore 7
                  // 23: aload 7
                  // 25: instanceof org/bukkit/entity/Player
                  // 28: ifeq 51
                  // 2b: aload 7
                  // 2d: checkcast org/bukkit/entity/Player
                  // 30: astore 6
                  // 32: aload 6
                  // 34: invokeinterface org/bukkit/entity/Player.getUniqueId ()Ljava/util/UUID; 1
                  // 39: aload 0
                  // 3a: invokeinterface org/bukkit/entity/Player.getUniqueId ()Ljava/util/UUID; 1
                  // 3f: invokevirtual java/util/UUID.equals (Ljava/lang/Object;)Z
                  // 42: ifeq 51
                  // 45: aload 6
                  // 47: aload 1
                  // 48: aload 2
                  // 49: invokedynamic run (Lorg/bukkit/entity/Player;Lde/maxzwo/tpodcore/MiniSkin625$Session;Ljava/lang/String;)Lde/maxzwo/tpodcore/SpecialRewards576$Task; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ ()V, de/maxzwo/tpodcore/MiniSkin625.lambda$dialog$1 (Lorg/bukkit/entity/Player;Lde/maxzwo/tpodcore/MiniSkin625$Session;Ljava/lang/String;)V, ()V ]
                  // 4e: invokestatic de/maxzwo/tpodcore/SpecialRewards576.later (Lde/maxzwo/tpodcore/SpecialRewards576$Task;)V
                  // 51: aconst_null
                  // 52: areturn
                  // 53: aload 4
                  // 55: invokevirtual java/lang/reflect/Method.getName ()Ljava/lang/String;
                  // 58: astore 6
                  // 5a: bipush -1
                  // 5b: istore 7
                  // 5d: aload 6
                  // 5f: invokevirtual java/lang/String.hashCode ()I
                  // 62: lookupswitch 57 2 -1295482945 43 147696667 26
                  // 7c: aload 6
                  // 7e: ldc_w "hashCode"
                  // 81: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
                  // 84: ifeq 9b
                  // 87: bipush 0
                  // 88: istore 7
                  // 8a: goto 9b
                  // 8d: aload 6
                  // 8f: ldc_w "equals"
                  // 92: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
                  // 95: ifeq 9b
                  // 98: bipush 1
                  // 99: istore 7
                  // 9b: iload 7
                  // 9d: lookupswitch 56 2 0 27 1 37
                  // b8: aload 3
                  // b9: invokestatic java/lang/System.identityHashCode (Ljava/lang/Object;)I
                  // bc: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer;
                  // bf: goto d8
                  // c2: aload 3
                  // c3: aload 5
                  // c5: bipush 0
                  // c6: aaload
                  // c7: if_acmpne ce
                  // ca: bipush 1
                  // cb: goto cf
                  // ce: bipush 0
                  // cf: invokestatic java/lang/Boolean.valueOf (Z)Ljava/lang/Boolean;
                  // d2: goto d8
                  // d5: ldc_w "TPoD MiniMe skin selection"
                  // d8: areturn
               }
            );
            Object var11 = Settings503.stat("net.kyori.adventure.text.event.ClickCallback$Options", "builder");
            Settings503.call(var11, "uses", 1);
            Settings503.call(var11, "lifetime", Duration.ofMinutes(5L));
            var8 = Settings503.stat("io.papermc.paper.registry.data.dialog.action.DialogAction", "customClick", var10, Settings503.call(var11, "build"));
         }

         var2.add(
            Settings503.stat(
               "io.papermc.paper.registry.data.dialog.ActionButton",
               "create",
               var7,
               Pets608.text(var5 ? "&cBereits freigeschaltet" : "&bKlicke, um diesen MiniMe-Skin freizuschalten."),
               220,
               var8
            )
         );
      }

      Enum var12 = Enum.valueOf((Class<Enum>)Class.forName("io.papermc.paper.registry.data.dialog.DialogBase$DialogAfterAction"), "CLOSE");
      Object var13 = Settings503.stat(
         "io.papermc.paper.registry.data.dialog.DialogBase",
         "create",
         Pets608.text("&fWähle einen Skin aus..."),
         null,
         true,
         false,
         var12,
         List.of(),
         List.of()
      );
      Object var14 = Settings503.stat(
         "io.papermc.paper.registry.data.dialog.type.DialogType",
         "multiAction",
         var2,
         Settings503.stat(
            "io.papermc.paper.registry.data.dialog.ActionButton", "create", Pets608.text("&7Abbrechen"), Pets608.text("&7Auswahl schließen."), 150, null
         ),
         2
      );
      Consumer var15 = var2x -> {
         try {
            Object var3 = Settings503.call(var2x, "empty");
            Settings503.call(var3, "base", var13);
            Settings503.call(var3, "type", var14);
         } catch (Exception var4x) {
            throw new IllegalStateException(var4x);
         }
      };
      return Settings503.stat("io.papermc.paper.dialog.Dialog", "create", var15);
   }

   static void open(Player var0, int var1) throws Exception {
      MiniSkin625.Session var2 = begin(var0, var1);
      if (var2 != null) {
         Settings503.call(var0, "showDialog", dialog(var0, var2));
      }
   }

   static boolean redeem(Player var0, UUID var1, String var2) throws Exception {
      MiniSkin625.Session var3 = sessions.get(var0.getUniqueId());
      if (var3 == null || !var3.token().equals(var1) || var3.until() < System.currentTimeMillis() || !var0.isOnline() || !CHOICES.contains(var2)) {
         return false;
      }

      if (owned(var0.getUniqueId(), var2)) {
         Pets608.no(var0);
         return false;
      }

      ItemStack var4 = var0.getInventory().getItem(var3.slot());
      if (!voucher(var4) || !var4.isSimilar(var3.sample())) {
         sessions.remove(var0.getUniqueId(), var3);
         Pets608.no(var0);
         return false;
      }

      if (data.contains("pending." + var0.getUniqueId())) {
         return false;
      }

      sessions.remove(var0.getUniqueId(), var3);
      String var5 = pending(var0.getUniqueId());
      data.set(var5 + "skin", var2);
      data.set(var5 + "slot", var3.slot());
      data.set(var5 + "before-amount", var4.getAmount());
      data.set(var5 + "sample", var3.sample());

      try {
         save();
      } catch (Exception var7) {
         data.set("pending." + var0.getUniqueId(), null);
         throw var7;
      }

      finish(var0, true);
      return true;
   }

   static void finish(Player var0, boolean var1) throws Exception {
      UUID var2 = var0.getUniqueId();
      String var3 = pending(var2);
      String var4 = data.getString(var3 + "skin", "");
      if (!CHOICES.contains(var4)) {
         throw new IllegalStateException("Ungültige MiniMe-Freischaltung");
      }

      int var5 = data.getInt(var3 + "slot", -1);
      int var6 = data.getInt(var3 + "before-amount", 0);
      ItemStack var7 = data.getItemStack(var3 + "sample");
      ItemStack var8 = var5 >= 0 && var5 <= 40 ? var0.getInventory().getItem(var5) : null;
      if (var7 != null && var6 >= 1 && var5 >= 0 && var5 <= 40) {
         boolean var9 = var8 != null && var8.isSimilar(var7);
         if (var9 && var8.getAmount() == var6) {
            var0.getInventory().setItem(var5, var6 == 1 ? null : var8.asQuantity(var6 - 1));
            var0.saveData();
         } else if ((var6 != 1 || var8 != null && !var8.getType().isAir()) && (!var9 || var8.getAmount() != var6 - 1)) {
            throw new IllegalStateException("MiniMe-Gutschein wurde während einer offenen Freischaltung verändert");
         }

         if (!owned(var2, var4) && LuxuryAccounts582.data.getString(Pets608.prefs(var2) + "skins.mini_me", "steve").equals(var4)) {
            Pets608.set(var2, "pet-settings.skins.mini_me", "steve");
         }

         ArrayList var10 = new ArrayList(data.getStringList(root(var2)));
         ArrayList var11 = new ArrayList(var10);
         if (!var11.contains(var4)) {
            var11.add(var4);
         }

         Map var12 = data.getConfigurationSection("pending." + var2).getValues(false);
         data.set(root(var2), var11);
         data.set("pending." + var2, null);

         try {
            save();
         } catch (Exception var14) {
            data.set(root(var2), var10);
            data.createSection("pending." + var2, var12);
            throw var14;
         }

         if (var1 && var0.isOnline()) {
            var0.playSound(var0.getLocation(), "entity.player.levelup", 0.85F, 1.0F);
            SpecialRewards576.title(var0, "&a✔", "&aMiniMe-Skin freigeschaltet! &8» " + color(var4) + name(var4));
         }
      } else {
         throw new IllegalStateException("Unvollständige MiniMe-Freischaltung");
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void use(PlayerInteractEvent var1) {
      if (var1.getAction().isRightClick() && var1.getHand() == EquipmentSlot.HAND && voucher(var1.getItem())) {
         var1.setCancelled(true);
         var1.setUseInteractedBlock(Result.DENY);

         try {
            open(var1.getPlayer(), var1.getPlayer().getInventory().getHeldItemSlot());
         } catch (Exception var3) {
            plugin.getLogger().log(Level.WARNING, "MiniMe Skin Auswahl", var3);
            Pets608.no(var1.getPlayer());
         }
      }
   }

   @EventHandler(priority = EventPriority.MONITOR)
   public void join(PlayerJoinEvent var1) {
      if (data.contains("pending." + var1.getPlayer().getUniqueId())) {
         Bukkit.getScheduler().runTask(plugin, () -> {
            try {
               finish(var1.getPlayer(), true);
            } catch (Exception var2) {
               plugin.getLogger().log(Level.WARNING, "Offene MiniMe-Freischaltung " + var1.getPlayer().getUniqueId(), var2);
            }
         });
      }
   }

   @EventHandler
   public void quit(PlayerQuitEvent var1) {
      sessions.remove(var1.getPlayer().getUniqueId());
   }

   static Object plain(Object var0) {
      if (!(var0 instanceof ConfigurationSection var1)) {
         if (var0 instanceof Map var5) {
            LinkedHashMap var6 = new LinkedHashMap();
            var5.forEach((var1x, var2x) -> var6.put(var1x.toString(), plain(var2x)));
            return var6;
         } else {
            return var0;
         }
      } else {
         LinkedHashMap var2 = new LinkedHashMap();

         for (String var4 : var1.getKeys(false)) {
            var2.put(var4, plain(var1.get(var4)));
         }

         return var2;
      }
   }

   static void migrateCrate() throws Exception {
      CrateEngine556.Type var0 = CrateEngine556.type("Expert");
      if (var0 == null) {
         throw new IllegalStateException("Expert-Crate fehlt");
      }

      YamlConfiguration var1 = var0.cfg;
      var1.set("items.minime_skin_choice", item());
      String var2 = "tpod_minime_skin_choice";
      if (!var1.contains("rewards." + var2)) {
         LinkedHashMap var3 = new LinkedHashMap();
         var3.put("rarity", "MYSTISCH");
         var3.put("weight", var0.rewards.stream().filter(var0x -> var0x.rarity.equals("MYSTISCH")).mapToDouble(var0x -> var0x.weight).findFirst().orElse(10.0));
         var3.put("display", Map.of("material", "custom:minime_skin_choice", "amount", 1));
         var3.put("items", List.of(Map.of("material", "custom:minime_skin_choice", "amount", 1)));
         var3.put("coins", 0);
         var3.put("keys", Map.of());
         var3.put("commands", List.of());
         var3.put("permissions-deny", List.of());
         var3.put("maximum-wins", -1);
         var1.createSection("rewards." + var2, var3);
      }

      ConfigurationSection var12 = var1.getConfigurationSection("rewards");
      ArrayList var4 = new ArrayList(var12.getKeys(false));
      String var5 = var4.stream().filter(var0x -> var0x.contains("high_heels")).findFirst().orElse(null);
      String var6 = var4.stream().filter(var0x -> var0x.contains("shadow_lance")).findFirst().orElse(null);
      HashSet var7 = new HashSet<>(List.of(var2));
      if (var5 != null) {
         var7.add(var5);
      }

      if (var6 != null) {
         var7.add(var6);
      }

      LinkedHashMap var8 = new LinkedHashMap();
      boolean var9 = false;

      for (String var11 : var4) {
         if (!var7.contains(var11)) {
            var8.put(var11, plain(var12.get(var11)));
            if (var11.contains("disco_leggings")) {
               if (var5 != null) {
                  var8.put(var5, plain(var12.get(var5)));
               }

               var8.put(var2, plain(var12.get(var2)));
               if (var6 != null) {
                  var8.put(var6, plain(var12.get(var6)));
               }

               var9 = true;
            }
         }
      }

      if (!var9) {
         if (var5 != null) {
            var8.put(var5, plain(var12.get(var5)));
         }

         var8.put(var2, plain(var12.get(var2)));
         if (var6 != null) {
            var8.put(var6, plain(var12.get(var6)));
         }
      }

      var1.set("rewards", null);
      var1.createSection("rewards", var8);
      LuxuryAccounts582.atomic(var1, plugin.getDataFolder().toPath().resolve("crates/Expert.yml"));
      CrateEngine556.types.put(var0.id, new CrateEngine556.Type(var0.id, var1));
   }

   static void close() {
      sessions.clear();
      if (listener != null) {
         HandlerList.unregisterAll(listener);
      }

      listener = null;
      data = null;
      plugin = null;
   }

   static void install(JavaPlugin var0) throws Exception {
      if (listener == null) {
         plugin = var0;
         path = var0.getDataFolder().toPath().resolve("minime-skins.yml");
         data = YamlConfiguration.loadConfiguration(path.toFile());
         data.options()
            .setHeader(
               List.of(
                  "MiniMe: Standard-Steve ist immer frei. Weitere Skins werden mit einem Crate-Auswahlitem freigeschaltet.",
                  "Offene Freischaltungen werden beim nächsten Beitritt wieder aufgenommen."
               )
            );
         data.set("version", 1);
         save();
         migrateCrate();
         listener = new MiniSkin625();
         Bukkit.getPluginManager().registerEvents(listener, var0);
      }
   }

   record Session(UUID token, int slot, ItemStack sample, long until) {
   }
}
