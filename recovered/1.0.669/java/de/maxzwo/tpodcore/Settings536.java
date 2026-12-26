package de.maxzwo.tpodcore;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.Consumer;

public final class Settings536 {
   public static SettingsMenu503.Field color(Object var0, String var1, String var2) {
      LinkedHashMap var3 = new LinkedHashMap();

      for (String var5 : PlayerSystems479.RANKS.subList(0, PlayerSystems479.rank(var0) + 1)) {
         var3.put(var5, RankColor446.color(var5) + RankCommands.display(var5) + " Farbe");
      }

      var3.put("own", RankColor446.color(PlayerSystems479.group(var0)) + "Eigene Rangfarbe");
      return new SettingsMenu503.Field(var1, var2, var3);
   }

   public static void show(Object var0, String var1) throws Exception {
      if (var1.equals("Premium Einstellungen") && PlayerSystems479.rank(var0) < 2) {
         var1 = "Deine Einstellungen";
      }

      if (var1.equals("Deine Einstellungen")) {
         ArrayList var12 = new ArrayList<>(List.of("Allgemeines", "Musik & Töne", "Chat", "Tabliste", "Visuelles", "Privatsphäre"));
         if (PlayerSystems479.rank(var0) >= 2) {
            var12.add("Premium Einstellungen");
         }

         int var14 = var12.stream().mapToInt(SettingsMenu503::width).max().orElse(160);
         ArrayList var15 = new ArrayList();

         for (String var21 : var12) {
            var15.add(Dialogs501.button(var21.equals("Premium Einstellungen") ? "&6⚡ " + var21 : var21, var14, Dialogs501.action(var0, () -> {
               try {
                  show(var0, var21);
               } catch (Exception var3x) {
                  PlayerSystems479.error(var3x);
               }
            })));
         }

         Object var18 = Settings503.stat(
            "io.papermc.paper.registry.data.dialog.type.DialogType", "multiAction", var15, Dialogs501.button("Schließen", var14, null), 2
         );
         showInputs(var0, var1, List.of(), var18, List.of());
      } else {
         ArrayList var2 = new ArrayList<>(SettingsMenu503.fields(var0, var1));
         if (var1.equals("Musik & Töne")) {
            var2.removeIf(var0x -> var0x.key().equals("pet-sound"));
            LinkedHashMap var3 = new LinkedHashMap();
            var3.put("true", "&aAktiviert");
            var3.put("false", "&cDeaktiviert");
            var3.put("own", "&eNur eigene");
            var2.add(new SettingsMenu503.Field("pet-sound", "Haustiertöne (Legacy-Töne)", var3));
         }

         ArrayList var13 = new ArrayList();
         LinkedHashMap var4 = new LinkedHashMap();
         int var5 = 180;

         for (SettingsMenu503.Field var7 : var2) {
            for (String var9 : var7.options().values()) {
               var5 = Math.max(var5, SettingsMenu503.width(var7.label() + ": " + var9));
            }
         }

         var5 = Math.min(420, var5);

         for (SettingsMenu503.Field var22 : var2) {
            String var24 = var22.key().equals("trade") ? Boolean.toString(Settings503.trade(var0)) : Settings503.get(var0, var22.key());
            if (!var22.options().containsKey(var24)) {
               var24 = var22.options().containsKey("own") ? "own" : var22.options().keySet().iterator().next();
            }

            var4.put(var22.key(), var24);
            ArrayList var25 = new ArrayList();

            for (Entry var11 : var22.options().entrySet()) {
               var25.add(
                  Settings503.stat(
                     "io.papermc.paper.registry.data.dialog.input.SingleOptionDialogInput$OptionEntry",
                     "create",
                     var11.getKey(),
                     Format532.component(var22.label() + ": " + (String)var11.getValue()),
                     ((String)var11.getKey()).equals(var24)
                  )
               );
            }

            var13.add(
               Settings503.stat(
                  "io.papermc.paper.registry.data.dialog.input.DialogInput",
                  "singleOption",
                  SettingsMenu503.inputKey(var22.key()),
                  var5,
                  var25,
                  Format532.component(""),
                  false
               )
            );
         }

         Object var20 = Dialogs501.button("Zurück zur Übersicht", 180, saveAction(var0, var2, var4));
         Object var23 = Settings503.stat("io.papermc.paper.registry.data.dialog.type.DialogType", "notice", var20);
         showInputs(
            var0, var1, var2.isEmpty() ? List.of(Dialogs501.body("&7Hier sind aktuell keine weiteren Einstellungen verfügbar.", 300)) : List.of(), var23, var13
         );
      }
   }

   static Object saveAction(Object var0, List<SettingsMenu503.Field> var1, Map<String, String> var2) throws Exception {
      UUID var3 = Settings503.id(var0);
      Object var4 = PlayerSystems479.proxy(
         "io.papermc.paper.registry.data.dialog.action.DialogActionCallback",
         (var4x, var5x, var6) -> {
            if (!var5x.getName().equals("accept")) {
               return PlayerSystems479.objectMethod(var4x, var5x, var6);
            }

            if (!var3.equals(Settings503.id(var6[1]))) {
               return null;
            }

            Object var7 = var6[0];
            LinkedHashMap var8 = new LinkedHashMap();

            for (SettingsMenu503.Field var10 : var1) {
               String var11 = (String)Settings503.call(var7, "getText", SettingsMenu503.inputKey(var10.key()));
               int var12 = var10.key().equals("nightvision")
                  ? 3
                  : (Set.of("auto-fly", "glow", "glow-color", "arrows", "arrow-color").contains(var10.key()) ? 2 : 0);
               if (var11 != null
                  && var10.options().containsKey(var11)
                  && !var11.equals(var2.get(var10.key()))
                  && PlayerSystems479.rank(var0) >= var12
                  && (!var10.key().endsWith("-color") || var11.equals("own") || PlayerSystems479.RANKS.indexOf(var11) <= PlayerSystems479.rank(var0))) {
                  var8.put(var10.key(), var11);
               }
            }

            PlayerSystems479.later(() -> {
               try {
                  if (!Boolean.TRUE.equals(Settings503.call(var0, "isOnline"))) {
                     return;
                  }

                  if (!var8.isEmpty()) {
                     Settings503.apply(var0, var8);
                     if (var8.containsKey("trade")) {
                        Settings503.call(var0, Settings503.on(var0, "trade") ? "removeScoreboardTag" : "addScoreboardTag", "tpodcore_tradechat_off");
                     }

                     if (var8.containsKey("recipes")) {
                        PlayerEffects503.recipes(var0);
                     }

                     if (var8.containsKey("nightvision")) {
                        PlayerEffects503.power(var0, "nightvision", true);
                     }

                     if (var8.containsKey("glow") || var8.containsKey("glow-color")) {
                        PlayerEffects503.power(var0, "glow", var8.containsKey("glow"));
                     }

                     if (var8.containsKey("auto-fly")) {
                        PlayerEffects503.flightContext.remove(var3);
                        if (Settings503.on(var0, "auto-fly")) {
                           PlayerEffects503.autoFly(var0);
                        }
                     }

                     if (var8.containsKey("friend-tab")) {
                        FriendPresentation483.refresh();
                     }
                  }

                  show(var0, "Deine Einstellungen");
               } catch (Exception var4xx) {
                  PlayerSystems479.error(var4xx);
               }
            });
            return null;
         }
      );
      Object var5 = Settings503.stat("net.kyori.adventure.text.event.ClickCallback$Options", "builder");
      Settings503.call(var5, "uses", 1);
      Settings503.call(var5, "lifetime", Duration.ofMinutes(30L));
      return Settings503.stat("io.papermc.paper.registry.data.dialog.action.DialogAction", "customClick", var4, Settings503.call(var5, "build"));
   }

   public static void showInputs(Object var0, String var1, List<Object> var2, Object var3, List<Object> var4) throws Exception {
      Enum var5 = Enum.valueOf((Class<Enum>)Class.forName("io.papermc.paper.registry.data.dialog.DialogBase$DialogAfterAction"), "CLOSE");
      Object var6 = Settings503.stat(
         "io.papermc.paper.registry.data.dialog.DialogBase", "create", Format532.component(var1), null, true, false, var5, var2, var4
      );
      Consumer var7 = var2x -> {
         try {
            Object var3x = Settings503.call(var2x, "empty");
            Settings503.call(var3x, "base", var6);
            Settings503.call(var3x, "type", var3);
         } catch (Exception var4x) {
            throw new IllegalStateException(var4x);
         }
      };
      Settings503.call(var0, "showDialog", Settings503.stat("io.papermc.paper.dialog.Dialog", "create", var7));
   }
}
