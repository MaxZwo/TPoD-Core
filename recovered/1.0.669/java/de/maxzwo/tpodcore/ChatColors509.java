package de.maxzwo.tpodcore;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Map.Entry;

public final class ChatColors509 {
   static Object defaults;
   static final Properties heads = new Properties();

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   static {
      try {
         Throwable var0 = null;
         Object var1 = null;

         try {
            InputStream var2 = ChatColors509.class.getResourceAsStream("/chat-heads509.properties");

            try {
               if (var2 != null) {
                  heads.load(var2);
               }
            } finally {
               if (var2 != null) {
                  var2.close();
               }
            }
         } catch (Throwable var10) {
            if (var0 == null) {
               var0 = var10;
            } else if (var0 != var10) {
               var0.addSuppressed(var10);
            }

            throw var0;
         }
      } catch (Exception var11) {
         PlayerSystems479.error(var11);
      }
   }

   static Object call(Object var0, String var1, Object... var2) throws Exception {
      return Settings503.call(var0, var1, var2);
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   static Object defaults() throws Exception {
      if (defaults == null) {
         Throwable var0 = null;
         Object var1 = null;

         try {
            InputStream var2 = ChatColors509.class.getResourceAsStream("/chatcolors509-defaults.yml");

            try {
               defaults = Settings503.stat(
                  "org.bukkit.configuration.file.YamlConfiguration", "loadConfiguration", new InputStreamReader(var2, StandardCharsets.UTF_8)
               );
            } finally {
               if (var2 != null) {
                  var2.close();
               }
            }
         } catch (Throwable var8) {
            if (var0 == null) {
               var0 = var8;
            } else if (var0 != var8) {
               var0.addSuppressed(var8);
            }

            throw var0;
         }
      }

      return defaults;
   }

   public static void prepare(Object var0) throws Exception {
      Object var1 = call(var0, "getConfig");
      boolean var2 = false;

      for (Entry var3 : ((Map)call(defaults(), "getValues", true)).entrySet()) {
         String var5 = var3.getKey().toString();
         if (!var5.equals("befehle-regeln.chatcolors.items.s")
            && !var5.startsWith("befehle-regeln.chatcolors.items.s.")
            && !Boolean.TRUE.equals(call(defaults(), "isConfigurationSection", var5))
            && !Boolean.TRUE.equals(call(var1, "isSet", var5))) {
            call(var1, "set", var5, var3.getValue());
            var2 = true;
         }
      }

      for (String var11 : heads.stringPropertyNames()) {
         if (!var11.equals("s")) {
            String var13 = "befehle-regeln.chatcolors.items." + var11;
            String var6 = "";

            for (String var7 : List.of("head-value", "headvalue", "value", "texture-url")) {
               String var9 = String.valueOf(call(var1, "get", var13 + "." + var7, ""));
               if (!Ui501.textureUrl(var9).isEmpty()) {
                  var6 = var9;
                  break;
               }
            }

            if (var6.isEmpty()) {
               var6 = heads.getProperty(var11);
            }

            String var14 = canonical(var6);
            if (!var14.equals(String.valueOf(call(var1, "get", var13 + ".head-value", "")))) {
               call(var1, "set", var13 + ".head-value", var14);
               var2 = true;
            }

            String var15 = Ui501.textureUrl(var14);
            if (!var15.equals(String.valueOf(call(var1, "get", var13 + ".texture-url", "")))) {
               call(var1, "set", var13 + ".texture-url", var15);
               var2 = true;
            }

            if (!(call(var1, "get", var13 + ".slot", -1) instanceof Number var10 && var10.intValue() >= 0 && var10.intValue() < 54)) {
               call(var1, "set", var13 + ".slot", call(defaults(), "get", var13 + ".slot"));
               var2 = true;
            }
         }
      }

      if (Boolean.TRUE.equals(call(var1, "isSet", "befehle-regeln.chatcolors.items.s"))) {
         call(var1, "set", "befehle-regeln.chatcolors.items.s", null);
         var2 = true;
      }

      if (var2) {
         call(var0, "saveConfig");
      }
   }

   public static boolean hidden(Object var0, String var1) {
      try {
         return var1.equalsIgnoreCase("s") || String.valueOf(call(var0, "get", "befehle-regeln.chatcolors.items." + var1 + ".code", "")).equalsIgnoreCase("&s");
      } catch (Exception var2) {
         return var1.equalsIgnoreCase("s");
      }
   }

   public static void extra(Object var0) {
   }

   public static Object previewCall(Object var0, String var1, Object[] var2) throws Exception {
      return var1.equals("isOp") ? Boolean.TRUE : call(var0, var1, var2);
   }

   public static String canonical(String var0) {
      String var1 = Ui501.textureUrl(var0).replace("https://", "http://");
      return var1.isEmpty()
         ? ""
         : Base64.getEncoder().encodeToString(("{\"textures\":{\"SKIN\":{\"url\":\"" + var1 + "\"}}}").getBytes(StandardCharsets.UTF_8));
   }

   public static boolean open(Object var0) {
      try {
         if (!Class.forName("org.bukkit.entity.Player").isInstance(var0)) {
            PlayerSystems479.msg(var0, "&cDieser Befehl ist nur im Spiel verfügbar.");
            return true;
         }

         Method var1 = ChatColors249.class.getDeclaredMethod("openMenu", Object.class);
         var1.setAccessible(true);
         var1.invoke(null, var0);
      } catch (Exception var2) {
         PlayerSystems479.error(var2);
         PlayerSystems479.msg(var0, "&cDas Chatfarben-Menü konnte nicht geöffnet werden.");
      }

      return true;
   }
}
