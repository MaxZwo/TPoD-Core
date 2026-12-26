package de.maxzwo.tpodcore;

import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Ui501 {
   static Object plugin;

   static Object call(Object var0, String var1, Object... var2) throws Exception {
      return RankCommands.call(var0, var1, var2);
   }

   static Object stat(String var0, String var1, Object... var2) throws Exception {
      return RankCommands.stat(var0, var1, var2);
   }

   static Object component(String var0) throws Exception {
      return RankCommands.component(var0.replace('&', '§'));
   }

   public static Object item(String var0, String var1, List<String> var2) throws Exception {
      Class var3 = Class.forName("org.bukkit.Material");
      Enum var4 = Enum.valueOf(var3, var0);
      Object var5 = Class.forName("org.bukkit.inventory.ItemStack").getConstructor(var3).newInstance(var4);
      Object var6 = call(var5, "getItemMeta");
      call(var6, "setDisplayName", var1.replace('&', '§'));
      if (!var2.isEmpty()) {
         call(var6, "setLore", var2.stream().map(var0x -> var0x.replace('&', '§')).toList());
      }

      if (var0.endsWith("GLASS_PANE")) {
         try {
            call(var6, "setHideTooltip", true);
         } catch (Exception var7) {
         }
      }

      call(var5, "setItemMeta", var6);
      return ItemRender609.object(var5);
   }

   public static String textureUrl(String var0) {
      String var1 = var0.trim();
      if (var1.matches("[0-9a-fA-F]{32,128}")) {
         return "https://textures.minecraft.net/texture/" + var1;
      }

      if (!var1.startsWith("http")) {
         try {
            var1 = new String(Base64.getDecoder().decode(var1), StandardCharsets.UTF_8);
         } catch (IllegalArgumentException var3) {
         }
      }

      var1 = var1.replace("texttures.minecraft.net", "textures.minecraft.net").replace("/textture/", "/texture/");
      Matcher var2 = Pattern.compile("https?://textures\\.minecraft\\.net/texture/[A-Za-z0-9]+").matcher(var1);
      return !var2.find() ? "" : var2.group().replace("http://", "https://");
   }

   public static Object head(String var0) throws Exception {
      Object var1 = item("PLAYER_HEAD", " ", List.of());
      String var2 = textureUrl(var0);
      if (var2.isEmpty()) {
         return var1;
      }

      Object var3 = stat("org.bukkit.Bukkit", "createPlayerProfile", UUID.nameUUIDFromBytes(var2.getBytes(StandardCharsets.UTF_8)), "TPoDHead");
      Object var4 = call(var3, "getTextures");
      call(var4, "setSkin", new URL(var2));
      call(var3, "setTextures", var4);
      Object var5 = call(var1, "getItemMeta");
      call(var5, "setOwnerProfile", var3);
      call(var1, "setItemMeta", var5);
      return var1;
   }

   public static Object flower(Object var0) throws Exception {
      String var1;
      String var10000;
      label45: {
         label44: {
            label43: {
               var1 = PlayerSystems479.group(var0);
               String var3 = var1;
               switch (var1.hashCode()) {
                  case -2016281658:
                     if (var3.equals("moderator+")) {
                        break label43;
                     }
                     break;
                  case -2004703995:
                     if (var3.equals("moderator")) {
                        break label43;
                     }
                     break;
                  case -679331409:
                     if (var3.equals("youtuber")) {
                        var10000 = "ROSE_BUSH";
                        break label45;
                     }
                     break;
                  case -80681014:
                     if (var3.equals("developer")) {
                        break label44;
                     }
                     break;
                  case 92668751:
                     if (var3.equals("admin")) {
                        break label44;
                     }
                     break;
                  case 1790934061:
                     if (var3.equals("streamer")) {
                        var10000 = "LILAC";
                        break label45;
                     }
                     break;
                  case 1946845937:
                     if (var3.equals("inhaber")) {
                        var10000 = "BLUE_ORCHID";
                        break label45;
                     }
               }

               var10000 = "DANDELION";
               break label45;
            }

            var10000 = "ALLIUM";
            break label45;
         }

         var10000 = "RED_TULIP";
      }

      String var2 = var10000;
      return item(var2, var1.equals("inhaber") ? "&4&lBlumenstrauß" : "&3&lTeamler Blumenstrauß", List.of());
   }

   static String cfg(String var0, String var1) {
      try {
         return String.valueOf(call(call(plugin, "getConfig"), "get", var0, var1));
      } catch (Exception var2) {
         return var1;
      }
   }

   static void perform(Object var0, String var1) throws Exception {
      call(var0, "closeInventory");
      call(var0, "performCommand", var1);
   }
}
