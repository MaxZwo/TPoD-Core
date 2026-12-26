package de.maxzwo.tpodcore;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class SettingsMenu503 {
   static LinkedHashMap<String, String> options(String... var0) {
      LinkedHashMap var1 = new LinkedHashMap();

      for (byte var2 = 0; var2 < var0.length; var2 += 2) {
         var1.put(var0[var2], var0[var2 + 1]);
      }

      return var1;
   }

   static String inputKey(String var0) {
      return var0.replace('-', '_');
   }

   static SettingsMenu503.Field toggle(String var0, String var1) {
      return new SettingsMenu503.Field(var0, var1, options("true", "&aAktiviert", "false", "&cDeaktiviert"));
   }

   static SettingsMenu503.Field tones(String var0, String var1) {
      return new SettingsMenu503.Field(
         var0, var1, options("bass", "&aBass Sound", "guitar", "&5Gitarren Sound", "bell", "&eGlocken Sound", "chime", "&6Klingeln Sound")
      );
   }

   static SettingsMenu503.Field privacy(String var0, String var1) {
      return new SettingsMenu503.Field(var0, var1, options("all", "&aJeder Spieler", "friends", "&6Nur Freunde", "none", "&cNiemand"));
   }

   static SettingsMenu503.Field color(Object var0, String var1, String var2) {
      return Settings536.color(var0, var1, var2);
   }

   static int width(String var0) {
      String var1 = var0.replaceAll("(?i)(?:[&§]x(?:[&§][0-9a-f]){6})|(?:[&§]#[0-9a-f]{6})|(?:[&§][0-9a-fk-orx])", "");
      int var2 = 0;
      char[] var6;
      int var5 = (var6 = var1.toCharArray()).length;

      for (int var4 = 0; var4 < var5; var4++) {
         char var3 = var6[var4];
         var2 += CommandBook481.glyph(var3);
      }

      return var2 + 22;
   }

   static Object nav(Object var0, String var1, int var2) throws Exception {
      return Dialogs501.button(var1, var2, Dialogs501.action(var0, () -> {
         try {
            if (Boolean.TRUE.equals(Settings503.call(var0, "isOnline"))) {
               show(var0, var1.replace("&6⚡ ", ""));
            }
         } catch (Exception var3) {
            PlayerSystems479.error(var3);
         }
      }));
   }

   static List<SettingsMenu503.Field> fields(Object var0, String var1) {
      ArrayList var2 = new ArrayList();
      String var3 = var1;
      switch (var1.hashCode()) {
         case -830636750:
            if (var3.equals("Tabliste")) {
               var2.add(toggle("friend-tab", Features542.friendLabel(var0)));
            }
            break;
         case -736410358:
            if (var3.equals("Allgemeines")) {
               var2.add(toggle("auto-fly", "Automatische /fly-Aktivierung"));
               var2.add(new SettingsMenu503.Field("recipes", "Rezeptebuch", options("true", "&aAlle freischalten", "false", "&6Selbst erspielen")));
               var2.add(new SettingsMenu503.Field("offline-skin", "Offline-Freunde-Darstellung", options("true", "&eSkinkopf", "false", "&cSkelettkopf")));
            }
            break;
         case -83242124:
            if (var3.equals("Premium Einstellungen") && PlayerSystems479.rank(var0) >= 2) {
               if (PlayerSystems479.rank(var0) >= 3) {
                  var2.add(toggle("nightvision", "Nachtsicht (/nightvision)"));
               }

               var2.add(toggle("glow", "Leuchten (/glow)"));
               var2.add(color(var0, "glow-color", "Leuchten-Farbe"));
               var2.add(toggle("arrows", "Farbige Partikel an geschossenen Pfeilen"));
               var2.add(color(var0, "arrow-color", "Farbe der Partikel an Pfeilen"));
            }
            break;
         case 2099064:
            if (var3.equals("Chat")) {
               var2.add(toggle("smileys", "Server-Smileys im Chat anwenden"));
               var2.add(toggle("automessages", "Automessages anzeigen"));
               var2.add(
                  new SettingsMenu503.Field(
                     "mentions",
                     "Eigenen Namen bei Erwähnung hervorheben",
                     options("all", "&aAktiviert", "friends", "&6Nur bei Freunden", "none", "&cDeaktiviert")
                  )
               );
               var2.add(toggle("trade", "Handelschat"));
               var2.add(toggle("friend-chat", Features542.friendLabel(var0)));
               var2.add(toggle("friend-notices", "Freunde betreten/verlassen: Nachricht"));
            }
            break;
         case 883810694:
            if (var3.equals("Musik & Töne")) {
               var2.add(toggle("mention-sound", "Ton bei Chaterwähnung"));
               var2.add(tones("mention-tone", "Ton Auswahl (Chaterwähnung)"));
               var2.add(toggle("msg-sound", "Ton bei /msg"));
               var2.add(tones("msg-tone", "Ton Auswahl (/msg)"));
               var2.add(toggle("clearlag-sound", "Clearlag Ton"));
               var2.add(toggle("pet-sound", "Haustier Töne"));
               var2.add(toggle("legacy-sound", "Legacy Töne"));
            }
            break;
         case 1581577806:
            if (var3.equals("Privatsphäre")) {
               for (String var4 : List.of("msg", "pay", "mail", "tpa")) {
                  var2.add(privacy(var4, (var4.equals("tpa") ? "/tpa & /tpahere" : "/" + var4) + " erlauben von"));
               }

               var2.add(toggle("friend-requests", "Freundschaftsanfragen erhalten"));
               var2.add(new SettingsMenu503.Field("hide-money", "Kontostand in der Sidebar", options("false", "&cNicht verstecken", "true", "&7Versteckt")));
            }
      }

      return (List<SettingsMenu503.Field>)Shoulder637.fields(var2, var1);
   }

   static Object saveAction(Object var0, List<SettingsMenu503.Field> var1, Map<String, String> var2, boolean var3) throws Exception {
      UUID var4 = Settings503.id(var0);
      Object var5 = PlayerSystems479.proxy(
         "io.papermc.paper.registry.data.dialog.action.DialogActionCallback",
         (var5x, var6x, var7) -> {
            if (!var6x.getName().equals("accept")) {
               return PlayerSystems479.objectMethod(var5x, var6x, var7);
            }

            if (!var4.equals(Settings503.id(var7[1]))) {
               return null;
            }

            Object var8 = var7[0];
            PlayerSystems479.later(
               () -> {
                  try {
                     if (!Boolean.TRUE.equals(Settings503.call(var0, "isOnline"))) {
                        return;
                     }

                     LinkedHashMap var6xx = new LinkedHashMap();

                     for (SettingsMenu503.Field var7x : var1) {
                        String var9 = (String)Settings503.call(var8, "getText", inputKey(var7x.key));
                        if (var9 != null && var7x.options.containsKey(var9) && !var9.equals(var2.get(var7x.key))) {
                           int var10 = var7x.key.equals("nightvision")
                              ? 3
                              : (Set.of("auto-fly", "glow", "glow-color", "arrows", "arrow-color").contains(var7x.key) ? 2 : 0);
                           if (PlayerSystems479.rank(var0) < var10) {
                              PlayerSystems479.msg(
                                 var0,
                                 "&cDu benötigst mindestens " + RankRules485.arrow(var10) + RankCommands.display(PlayerSystems479.RANKS.get(var10)) + "&c."
                              );
                           } else if (!var7x.key.endsWith("-color")
                              || var9.equals("own")
                              || PlayerSystems479.RANKS.indexOf(var9) <= PlayerSystems479.rank(var0)) {
                              var6xx.put(var7x.key, var9);
                           }
                        }
                     }

                     if (!var6xx.isEmpty()) {
                        Settings503.apply(var0, var6xx);
                        if (var6xx.containsKey("trade")) {
                           Settings503.call(var0, Settings503.on(var0, "trade") ? "removeScoreboardTag" : "addScoreboardTag", "tpodcore_tradechat_off");
                        }

                        if (var6xx.containsKey("recipes")) {
                           PlayerEffects503.recipes(var0);
                        }

                        if (var6xx.containsKey("nightvision")) {
                           PlayerEffects503.power(var0, "nightvision", true);
                        }

                        if (var6xx.containsKey("glow") || var6xx.containsKey("glow-color")) {
                           PlayerEffects503.power(var0, "glow", var6xx.containsKey("glow"));
                        }

                        if (var6xx.containsKey("auto-fly")) {
                           PlayerEffects503.flightContext.remove(var4);
                           if (Settings503.on(var0, "auto-fly")) {
                              PlayerEffects503.autoFly(var0);
                           }
                        }

                        if (var6xx.containsKey("friend-tab")) {
                           FriendPresentation483.refresh();
                        }
                     }

                     if (var3) {
                        show(var0, "Deine Einstellungen");
                     }
                  } catch (Exception var11) {
                     PlayerSystems479.error(var11);
                     PlayerSystems479.msg(var0, "&cDie Einstellungen konnten nicht übernommen werden.");
                  }
               }
            );
            return null;
         }
      );
      Object var6 = Settings503.stat("net.kyori.adventure.text.event.ClickCallback$Options", "builder");
      Settings503.call(var6, "uses", 1);
      Settings503.call(var6, "lifetime", Duration.ofMinutes(30L));
      return Settings503.stat("io.papermc.paper.registry.data.dialog.action.DialogAction", "customClick", var5, Settings503.call(var6, "build"));
   }

   public static void show(Object var0, String var1) throws Exception {
      Settings536.show(var0, var1);
   }

   record Field(String key, String label, LinkedHashMap<String, String> options) {
   }
}
