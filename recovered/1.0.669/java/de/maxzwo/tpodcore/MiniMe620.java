package de.maxzwo.tpodcore;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

final class MiniMe620 implements Listener {
   static final List<String> SKINS = List.of("steve", "jotebu", "maxzwo", "bella1904");
   static final Map<UUID, Long> nextSpeech = new HashMap<>();
   static final Map<String, List<String>> PHRASES = Map.of(
      "jotebu",
      List.of("Ich behalte das Netzwerk im Blick.", "Heute bauen wir etwas Großes!", "Eine gute Idee verdient einen ersten Block."),
      "maxzwo",
      List.of("Ich mag Gold und Käse!", "Ein Zombie mit großen Plänen!", "Zusammen machen wir TPoD noch schöner."),
      "bella1904",
      List.of("Ich passe auf, dass hier alles rundläuft.", "Auch Admins brauchen manchmal eine Pause.", "Ein freundliches Hallo macht den Tag schöner.")
   );

   static String name(UUID var0) {
      return switch (selected(var0)) {
         case "bella1904" -> "Bella1904";
         case "jotebu" -> "Jotebu";
         case "maxzwo" -> "MaxZwo";
         default -> "Steve";
      };
   }

   static String selected(UUID var0) {
      return variant(var0, "");
   }

   static String variant(UUID var0, String var1) {
      if (var1.equals("normal")) {
         return "steve";
      }

      if (SKINS.contains(var1)) {
         return var1;
      }

      String var2 = LuxuryAccounts582.data.getString(Pets608.prefs(var0) + "skins.mini_me", "steve");
      return SKINS.contains(var2) && MiniSkin625.owned(var0, var2) ? var2 : "steve";
   }

   static String label(String var0) {
      return switch (var0) {
         case "bella1904" -> "&cAdmin &8» &fBella1904";
         case "jotebu" -> "&3Inhaber &8» &fJotebu";
         case "maxzwo" -> "&3Inhaber &8» &fMaxZwo";
         default -> "&fSteve";
      };
   }

   static ItemStack item(UUID var0, String var1) {
      String var2 = variant(var0, var1);
      ItemStack var3 = BeginnerItems577.named("PAPER", "&bMiniMe");
      ItemMeta var4 = var3.getItemMeta();
      var4.setItemModel(NamespacedKey.minecraft("tpod/pets/mini_me/" + var2));
      var3.setItemMeta(var4);
      return var3;
   }

   static Component face(String var0) {
      return ((TextComponent)((TextComponent)((TextComponent)Component.text("\uf600").font(Key.key("tpod:minime_" + var0)))
               .decoration(TextDecoration.ITALIC, false))
            .decoration(TextDecoration.BOLD, false))
         .color(NamedTextColor.WHITE);
   }

   static Object dialog(Player var0) throws Exception {
      ArrayList var1 = new ArrayList();

      for (String var3 : SKINS) {
         boolean var4 = MiniSkin625.owned(var0.getUniqueId(), var3);
         TextComponent var5 = (TextComponent)((TextComponent)((TextComponent)Component.empty().append(face(var3))).append(Component.space()))
            .append(Pets608.text(var3.equals("steve") ? "&bSteve" : MiniSkin625.color(var3) + MiniSkin625.name(var3)));
         Object var6 = null;
         if (var4) {
            Class var7 = Class.forName("io.papermc.paper.registry.data.dialog.action.DialogActionCallback");
            Object var8 = ProxyGuard497.create(
               var7.getClassLoader(),
               new Class[]{var7},
               (var2, var3x, var4x) -> {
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
                  // 00: aload 3
                  // 01: invokevirtual java/lang/reflect/Method.getName ()Ljava/lang/String;
                  // 04: ldc_w "accept"
                  // 07: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
                  // 0a: ifeq 42
                  // 0d: aload 4
                  // 0f: bipush 1
                  // 10: aaload
                  // 11: astore 6
                  // 13: aload 6
                  // 15: instanceof org/bukkit/entity/Player
                  // 18: ifeq 40
                  // 1b: aload 6
                  // 1d: checkcast org/bukkit/entity/Player
                  // 20: astore 5
                  // 22: aload 5
                  // 24: invokeinterface org/bukkit/entity/Player.getUniqueId ()Ljava/util/UUID; 1
                  // 29: aload 0
                  // 2a: invokeinterface org/bukkit/entity/Player.getUniqueId ()Ljava/util/UUID; 1
                  // 2f: invokevirtual java/util/UUID.equals (Ljava/lang/Object;)Z
                  // 32: ifeq 40
                  // 35: aload 5
                  // 37: aload 1
                  // 38: invokedynamic run (Lorg/bukkit/entity/Player;Ljava/lang/String;)Lde/maxzwo/tpodcore/SpecialRewards576$Task; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ ()V, de/maxzwo/tpodcore/MiniMe620.lambda$dialog$1 (Lorg/bukkit/entity/Player;Ljava/lang/String;)V, ()V ]
                  // 3d: invokestatic de/maxzwo/tpodcore/SpecialRewards576.later (Lde/maxzwo/tpodcore/SpecialRewards576$Task;)V
                  // 40: aconst_null
                  // 41: areturn
                  // 42: aload 3
                  // 43: invokevirtual java/lang/reflect/Method.getName ()Ljava/lang/String;
                  // 46: astore 5
                  // 48: bipush -1
                  // 49: istore 6
                  // 4b: aload 5
                  // 4d: invokevirtual java/lang/String.hashCode ()I
                  // 50: lookupswitch 59 2 -1295482945 45 147696667 28
                  // 6c: aload 5
                  // 6e: ldc_w "hashCode"
                  // 71: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
                  // 74: ifeq 8b
                  // 77: bipush 0
                  // 78: istore 6
                  // 7a: goto 8b
                  // 7d: aload 5
                  // 7f: ldc_w "equals"
                  // 82: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
                  // 85: ifeq 8b
                  // 88: bipush 1
                  // 89: istore 6
                  // 8b: iload 6
                  // 8d: lookupswitch 56 2 0 27 1 37
                  // a8: aload 2
                  // a9: invokestatic java/lang/System.identityHashCode (Ljava/lang/Object;)I
                  // ac: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer;
                  // af: goto c8
                  // b2: aload 2
                  // b3: aload 4
                  // b5: bipush 0
                  // b6: aaload
                  // b7: if_acmpne be
                  // ba: bipush 1
                  // bb: goto bf
                  // be: bipush 0
                  // bf: invokestatic java/lang/Boolean.valueOf (Z)Ljava/lang/Boolean;
                  // c2: goto c8
                  // c5: ldc_w "TPoD MiniMe skin selection"
                  // c8: areturn
               }
            );
            Object var9 = Settings503.stat("net.kyori.adventure.text.event.ClickCallback$Options", "builder");
            Settings503.call(var9, "uses", 1);
            Settings503.call(var9, "lifetime", Duration.ofMinutes(5L));
            var6 = Settings503.stat("io.papermc.paper.registry.data.dialog.action.DialogAction", "customClick", var8, Settings503.call(var9, "build"));
         }

         var1.add(
            Settings503.stat(
               "io.papermc.paper.registry.data.dialog.ActionButton",
               "create",
               var5,
               Pets608.text(var4 ? "&cBereits in deinem Besitz!\n&7Klicke, um diesen Skin auszuwählen." : "&cNicht in deinem Besitz!"),
               220,
               var6
            )
         );
      }

      Enum var10 = Enum.valueOf((Class<Enum>)Class.forName("io.papermc.paper.registry.data.dialog.DialogBase$DialogAfterAction"), "CLOSE");
      Object var11 = Settings503.stat(
         "io.papermc.paper.registry.data.dialog.DialogBase",
         "create",
         Pets608.text("&fWähle einen Skin aus..."),
         null,
         true,
         false,
         var10,
         List.of(),
         List.of()
      );
      Object var12 = Settings503.stat(
         "io.papermc.paper.registry.data.dialog.ActionButton", "create", Pets608.text("&7Abbrechen"), Pets608.text("&7Auswahl schließen."), 150, null
      );
      Object var13 = Settings503.stat("io.papermc.paper.registry.data.dialog.type.DialogType", "multiAction", var1, var12, 2);
      Consumer var14 = var2 -> {
         try {
            Object var3x = Settings503.call(var2, "empty");
            Settings503.call(var3x, "base", var11);
            Settings503.call(var3x, "type", var13);
         } catch (Exception var4x) {
            throw new IllegalStateException(var4x);
         }
      };
      return Settings503.stat("io.papermc.paper.dialog.Dialog", "create", var14);
   }

   static void menu(Player var0) {
      try {
         var0.closeInventory();
         Settings503.call(var0, "showDialog", dialog(var0));
      } catch (Exception var2) {
         Pets608.error(var0, var2);
      }
   }

   static void select(Player var0, String var1) throws Exception {
      if (var0.isOnline() && SKINS.contains(var1) && MiniSkin625.owned(var0.getUniqueId(), var1)) {
         Pets608.set(var0.getUniqueId(), "pet-settings.skins.mini_me", var1);
         PetVisual608.clear(var0.getUniqueId());
         PetSounds609.click(var0);
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void click(InventoryClickEvent var1) {
      if (var1.getView().getTopInventory().getHolder() instanceof MiniMe620.Menu var2) {
         var1.setCancelled(true);
         if (var1.getWhoClicked() instanceof Player var6 && var6.getUniqueId().equals(var2.owner) && var1.getRawSlot() >= 0 && var1.getRawSlot() < 27) {
            try {
               if (var1.getRawSlot() == 0) {
                  Pets608.details(var6, "mini_me");
                  return;
               }

               String var7 = var2.actions.get(var1.getRawSlot());
               if (var7 == null) {
                  return;
               }

               if (!MiniSkin625.owned(var6.getUniqueId(), var7)) {
                  Pets608.no(var6);
                  return;
               }

               Pets608.set(var6.getUniqueId(), "pet-settings.skins.mini_me", var7);
               PetVisual608.clear(var6.getUniqueId());
               PetSounds609.click(var6);
               menu(var6);
            } catch (Exception var5) {
               Pets608.error(var6, var5);
            }
         }
      }
   }

   @EventHandler(priority = EventPriority.HIGHEST)
   public void drag(InventoryDragEvent var1) {
      if (var1.getView().getTopInventory().getHolder() instanceof MiniMe620.Menu) {
         var1.setCancelled(true);
      }
   }

   static void cycle(Player var0, int var1) throws Exception {
      String var2 = selected(var0.getUniqueId());
      List var3 = SKINS.stream().filter(var1x -> MiniSkin625.owned(var0.getUniqueId(), var1x)).toList();
      if (var3.size() < 2) {
         Pets608.no(var0);
      } else {
         String var4 = (String)var3.get(Math.floorMod(var3.indexOf(var2) + var1, var3.size()));
         Pets608.set(var0.getUniqueId(), "pet-settings.skins.mini_me", var4);
         PetVisual608.clear(var0.getUniqueId());
         PetSounds609.click(var0);
         Pets608.details(var0, "mini_me");
      }
   }

   static void say(Player var0) {
      UUID var1 = var0.getUniqueId();
      String var2 = selected(var1);
      if (Pets608.selected(var1).equals("mini_me") && PHRASES.containsKey(var2) && PetVisual608.followers.containsKey(var1)) {
         long var3 = System.currentTimeMillis();
         if (!nextSpeech.containsKey(var1)) {
            nextSpeech.put(var1, var3 + 180000L + ThreadLocalRandom.current().nextInt(180000));
         } else if (var3 >= nextSpeech.get(var1)) {
            nextSpeech.put(var1, var3 + 180000L + ThreadLocalRandom.current().nextInt(180000));
            List var5 = PHRASES.get(var2);
            Component var6 = face(var2);
            var0.sendMessage(
               Pets608.text("&bMiniMe &8| ")
                  .append(var6)
                  .append(
                     Pets608.text(" " + MiniSkin625.color(var2) + name(var1) + "&f: " + (String)var5.get(ThreadLocalRandom.current().nextInt(var5.size())))
                  )
            );
         }
      } else {
         nextSpeech.remove(var1);
      }
   }

   static void install() throws Exception {
      MiniSkin625.install(Pets608.plugin);
      Bukkit.getPluginManager().registerEvents(new MiniMe620(), Pets608.plugin);
   }

   static class Menu implements InventoryHolder {
      Inventory inv;
      UUID owner;
      Map<Integer, String> actions = new HashMap<>();

      public Inventory getInventory() {
         return this.inv;
      }
   }
}
