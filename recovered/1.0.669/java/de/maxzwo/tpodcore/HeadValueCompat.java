package de.maxzwo.tpodcore;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;

public final class HeadValueCompat {
   private HeadValueCompat() {
   }

   public static void apply(Object var0, String var1) {
      if (var0 != null && var1 != null && !var1.isBlank()) {
         try {
            String var2 = looksLikeUrl(var1.trim()) ? normalizeUrl(var1.trim()) : extractUrl(var1.trim());
            if (var2 == null || var2.isBlank()) {
               throw new IllegalStateException("Keine Texture-URL im HeadValue gefunden");
            }

            ClassLoader var3 = var0.getClass().getClassLoader();
            Class var4 = Class.forName("org.bukkit.Bukkit", true, var3);
            Class var5 = Class.forName("org.bukkit.profile.PlayerProfile", true, var3);
            Class var6 = Class.forName("org.bukkit.profile.PlayerTextures", true, var3);
            Class var7 = Class.forName("org.bukkit.inventory.meta.SkullMeta", true, var3);
            Class var8 = Class.forName("org.bukkit.inventory.meta.ItemMeta", true, var3);
            Object var9 = createProfile(var4);
            if (var9 == null) {
               throw new IllegalStateException("Bukkit.createPlayerProfile/createProfile nicht verfügbar");
            }

            Method var10 = var5.getMethod("getTextures");
            Object var11 = GuiSkin490.invoke(var10, var9, new Object[0]);
            Method var12 = var6.getMethod("setSkin", URL.class);
            GuiSkin490.invoke(var12, var11, new Object[]{new URL(var2)});

            try {
               Method var13 = var5.getMethod("setTextures", var6);
               GuiSkin490.invoke(var13, var9, new Object[]{var11});
            } catch (NoSuchMethodException var21) {
            }

            Method var24 = var0.getClass().getMethod("getItemMeta");
            Object var14 = GuiSkin490.invoke(var24, var0, new Object[0]);
            if (var14 == null || !var7.isInstance(var14)) {
               throw new IllegalStateException("ItemMeta ist kein SkullMeta");
            }

            boolean var15 = false;

            for (String var19 : new String[]{"setOwnerProfile", "setPlayerProfile"}) {
               try {
                  Method var20 = var7.getMethod(var19, var5);
                  GuiSkin490.invoke(var20, var14, new Object[]{var9});
                  var15 = true;
                  break;
               } catch (NoSuchMethodException var22) {
               }
            }

            if (!var15) {
               throw new IllegalStateException("SkullMeta Profile-Setter nicht gefunden");
            }

            Method var25 = var0.getClass().getMethod("setItemMeta", var8);
            GuiSkin490.invoke(var25, var0, new Object[]{var14});
         } catch (Throwable var23) {
            LogBridge380.ERR.println("[TPoD-Core] [260] HeadValue Fehler: " + root(var23));
         }
      }
   }

   private static Object createProfile(Class<?> var0) throws Exception {
      UUID var1 = UUID.randomUUID();

      for (String var5 : new String[]{"createPlayerProfile", "createProfile"}) {
         try {
            Method var9 = var0.getMethod(var5, UUID.class, String.class);
            return GuiSkin490.invoke(var9, null, new Object[]{var1, "tpod_head"});
         } catch (NoSuchMethodException var8) {
            try {
               Method var6 = var0.getMethod(var5, UUID.class);
               return GuiSkin490.invoke(var6, null, new Object[]{var1});
            } catch (NoSuchMethodException var7) {
            }
         }
      }

      return null;
   }

   private static boolean looksLikeUrl(String var0) {
      return var0.startsWith("http://") || var0.startsWith("https://");
   }

   private static String normalizeUrl(String var0) {
      return var0.startsWith("http://textures.minecraft.net/")
         ? "https://textures.minecraft.net/" + var0.substring("http://textures.minecraft.net/".length())
         : var0;
   }

   private static String extractUrl(String var0) {
      try {
         String var1 = new String(Base64.getDecoder().decode(var0), StandardCharsets.UTF_8);
         int var2 = var1.indexOf("\"url\"");
         if (var2 < 0) {
            return null;
         }

         var2 = var1.indexOf(58, var2);
         int var3 = var1.indexOf(34, var2 + 1);
         int var4 = var1.indexOf(34, var3 + 1);
         return var3 >= 0 && var4 >= 0 ? normalizeUrl(var1.substring(var3 + 1, var4).replace("\\/", "/")) : null;
      } catch (Throwable var5) {
         return null;
      }
   }

   private static String root(Throwable var0) {
      while (var0 instanceof InvocationTargetException && ((InvocationTargetException)var0).getTargetException() != null) {
         var0 = ((InvocationTargetException)var0).getTargetException();
      }

      while (var0.getCause() != null && var0.getCause() != var0) {
         var0 = var0.getCause();
      }

      return var0.getClass().getSimpleName() + ": " + var0.getMessage();
   }
}
