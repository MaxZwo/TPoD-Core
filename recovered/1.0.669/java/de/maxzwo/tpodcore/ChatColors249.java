package de.maxzwo.tpodcore;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;

public final class ChatColors249 {
   private static final ThreadLocal<Set<Character>> ALLOWED = ThreadLocal.withInitial(HashSet::new);
   private static final Map<Character, String> MAP = new LinkedHashMap<>();
   private static final List<Object> KEEP = new ArrayList<>();
   private static Object plugin;
   private static boolean started;

   private ChatColors249() {
   }

   public static synchronized void start(Object var0) {
      if (!started) {
         plugin = var0;

         try {
            forceBundledChatColorConfig();
         } catch (Throwable var6) {
            log("HeadValue config migration: " + root(var6));
         }

         try {
            registerModernContext();
         } catch (Throwable var5) {
            log("Modern chat marker: " + root(var5));
         }

         try {
            registerLegacyContext();
         } catch (Throwable var4) {
            log("Legacy chat marker: " + root(var4));
         }

         try {
            registerSign();
         } catch (Throwable var3) {
            log("Sign transform: " + root(var3));
         }

         try {
            registerChatColorCommand();
         } catch (Throwable var2) {
            log("ChatColor command: " + root(var2));
         }

         started = true;
      }
   }

   private static void forceBundledChatColorConfig() {
   }

   public static String replaceSmileys(String var0) {
      var0 = ChatSmileysSystem170.replaceSmileys(var0);
      if (var0 == null) {
         return null;
      }

      for (Entry var2 : MAP.entrySet()) {
         String var3 = "\ue000" + var2.getKey() + "\ue001";
         var0 = var0.replace(var3, legacyHex((String)var2.getValue()));
      }

      return var0;
   }

   private static String replaceCode(String var0, char var1, String var2) {
      var0 = var0.replace("&" + var1, var2);
      return var0.replace("&" + Character.toUpperCase(var1), var2);
   }

   private static String legacyHex(String var0) {
      StringBuilder var1 = new StringBuilder("§x");

      for (char var5 : var0.toCharArray()) {
         var1.append('§').append(var5);
      }

      return var1.toString();
   }

   private static String color(String var0) {
      if (var0 == null) {
         return "";
      }

      for (int var1 = 0; var1 + 7 < var0.length(); var1++) {
         if (var0.charAt(var1) == '&' && var0.charAt(var1 + 1) == '#') {
            String var2 = var0.substring(var1 + 2, var1 + 8);
            if (var2.matches("[0-9A-Fa-f]{6}")) {
               var0 = var0.substring(0, var1) + legacyHex(var2.toUpperCase(Locale.ROOT)) + var0.substring(var1 + 8);
               var1 += 13;
            }
         }
      }

      return var0.replace('&', '§');
   }

   private static void registerModernContext() throws Exception {
      register("io.papermc.paper.event.player.AsyncChatEvent", "LOWEST", var0 -> {
         Object var1 = callPublic(var0, "io.papermc.paper.event.player.AsyncChatEvent", "getPlayer");
         Object var2 = callPublic(var0, "io.papermc.paper.event.player.AsyncChatEvent", "message");
         if (var2 != null) {
            String var3 = componentToPlain(var2);
            String var4 = markAllowedCodes(var3, var1);
            if (!var4.equals(var3)) {
               ClassLoader var5 = plugin.getClass().getClassLoader();
               Class var6 = Class.forName("net.kyori.adventure.text.Component", true, var5);
               Object var7 = GuiSkin490.invoke(var6.getMethod("text", String.class), null, new Object[]{var4});
               callPublic(var0, "io.papermc.paper.event.player.AsyncChatEvent", "message", var7);
            }
         }
      });
   }

   private static void registerLegacyContext() throws Exception {
      register("org.bukkit.event.player.AsyncPlayerChatEvent", "LOWEST", var0 -> {
         Object var1 = callPublic(var0, "org.bukkit.event.player.AsyncPlayerChatEvent", "getPlayer");
         Object var2 = callPublic(var0, "org.bukkit.event.player.AsyncPlayerChatEvent", "getMessage");
         if (var2 != null) {
            String var3 = String.valueOf(var2);
            String var4 = markAllowedCodes(var3, var1);
            if (!var4.equals(var3)) {
               callPublic(var0, "org.bukkit.event.player.AsyncPlayerChatEvent", "setMessage", var4);
            }
         }
      });
   }

   private static String markAllowedCodes(String var0, Object var1) throws Exception {
      if (var0 == null) {
         return null;
      }

      String var2 = var0;
      boolean var3 = Boolean.TRUE.equals(call(var1, "isOp"));

      for (Entry var5 : MAP.entrySet()) {
         char var6 = (Character)var5.getKey();
         if (var3 || Boolean.TRUE.equals(call(var1, "hasPermission", "tpodcore.chatcolor." + var6))) {
            String var7 = "\ue000" + var6 + "\ue001";
            var2 = var2.replace("&" + var6, var7).replace("&" + Character.toUpperCase(var6), var7);
         }
      }

      return var2;
   }

   private static Set<Character> allowedCodes(Object var0) throws Exception {
      HashSet var1 = new HashSet();
      boolean var2 = Boolean.TRUE.equals(call(var0, "isOp"));

      for (char var4 : MAP.keySet()) {
         if (var2 || Boolean.TRUE.equals(call(var0, "hasPermission", "tpodcore.chatcolor." + var4))) {
            var1.add(var4);
         }
      }

      return var1;
   }

   private static String translateAllAllowed(String var0, Object var1) throws Exception {
      if (var0 == null) {
         return null;
      }

      String var2 = var0;
      boolean var3 = Boolean.TRUE.equals(call(var1, "isOp"));

      for (Entry var5 : MAP.entrySet()) {
         char var6 = (Character)var5.getKey();
         if (var3 || Boolean.TRUE.equals(call(var1, "hasPermission", "tpodcore.chatcolor." + var6))) {
            var2 = replaceCode(var2, var6, legacyHex((String)var5.getValue()));
         }
      }

      String var7 = "0123456789abcdeflmnor";

      for (int var8 = 0; var8 < var7.length(); var8++) {
         char var9 = var7.charAt(var8);
         if (var3 || Boolean.TRUE.equals(call(var1, "hasPermission", "tpodcore.chatcolor." + var9))) {
            var2 = var2.replace("&" + var9, "§" + var9).replace("&" + Character.toUpperCase(var9), "§" + var9);
         }
      }

      return var2;
   }

   private static void registerLegacyChatTransform() throws Exception {
      register("org.bukkit.event.player.AsyncPlayerChatEvent", "HIGHEST", var0 -> {
         Object var1 = call(var0, "getPlayer");
         Object var2 = call(var0, "getMessage");
         if (var2 != null) {
            String var3 = translateAllAllowed(String.valueOf(var2), var1);
            call(var0, "setMessage", var3);
         }
      });
   }

   private static Object plainSerializer() throws Exception {
      Class var0 = Class.forName("net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer", true, plugin.getClass().getClassLoader());
      return GuiSkin490.invoke(var0.getMethod("plainText"), null, new Object[0]);
   }

   private static Object legacySerializer() throws Exception {
      Class var0 = Class.forName("net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer", true, plugin.getClass().getClassLoader());
      return GuiSkin490.invoke(var0.getMethod("legacySection"), null, new Object[0]);
   }

   private static String componentToPlain(Object var0) throws Exception {
      ClassLoader var1 = plugin.getClass().getClassLoader();
      Class var2 = Class.forName("net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer", true, var1);
      Class var3 = Class.forName("net.kyori.adventure.text.Component", true, var1);
      Object var4 = GuiSkin490.invoke(var2.getMethod("plainText"), null, new Object[0]);
      Method var5 = var2.getMethod("serialize", var3);
      return String.valueOf(GuiSkin490.invoke(var5, var4, new Object[]{var0}));
   }

   private static Object legacyToComponent(String var0) throws Exception {
      ClassLoader var1 = plugin.getClass().getClassLoader();
      Class var2 = Class.forName("net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer", true, var1);
      Object var3 = GuiSkin490.invoke(var2.getMethod("legacySection"), null, new Object[0]);
      Method var4 = var2.getMethod("deserialize", String.class);
      return GuiSkin490.invoke(var4, var3, new Object[]{var0});
   }

   private static void registerAdventureChatTransform() throws Exception {
      register("io.papermc.paper.event.player.AsyncChatEvent", "HIGHEST", var0 -> {
         Object var1 = call(var0, "getPlayer");
         Object var2 = call(var0, "message");
         if (var2 != null) {
            String var3 = componentToPlain(var2);
            String var4 = translateAllAllowed(var3, var1);
            if (!var4.equals(var3)) {
               Object var5 = legacyToComponent(var4);
               call(var0, "message", var5);
            }
         }
      });
   }

   private static void registerSign() throws Exception {
      register("org.bukkit.event.block.SignChangeEvent", "HIGHEST", var0 -> {
         Object var1 = call(var0, "getPlayer");

         for (int var2 = 0; var2 < 4; var2++) {
            boolean var3 = false;

            try {
               Object var4 = call(var0, "line", var2);
               if (var4 != null) {
                  String var5 = componentToPlain(var4);
                  String var6 = translateAllAllowed(var5, var1);
                  if (!var6.equals(var5)) {
                     call(var0, "line", var2, legacyToComponent(var6));
                  }

                  var3 = true;
               }
            } catch (Throwable var8) {
            }

            if (!var3) {
               try {
                  Object var9 = call(var0, "getLine", var2);
                  String var10 = var9 == null ? null : String.valueOf(var9);
                  if (var10 != null) {
                     var10 = translateAllAllowed(var10, var1);
                     call(var0, "setLine", var2, var10);
                  }
               } catch (Throwable var7) {
               }
            }
         }
      });
   }

   private static void registerChatColorCommand() throws Exception {
      register("org.bukkit.event.player.PlayerCommandPreprocessEvent", "LOWEST", var0 -> {
         String var1 = String.valueOf(call(var0, "getMessage"));
         String var2 = var1.trim().toLowerCase(Locale.ROOT);
         if (var2.equals("/chatcolores") || var2.equals("/chatcolors")) {
            call(var0, "setCancelled", true);
            Object var3 = call(var0, "getPlayer");
            openMenu(var3);
         }
      });
   }

   private static void openMenu(Object var0) throws Exception {
      ChatColors509.prepare(plugin);
      ClassLoader var1 = plugin.getClass().getClassLoader();
      Object var2 = call(plugin, "getConfig");
      String var3 = cfgString(var2, "befehle-regeln.chatcolors.title", "&8Chatfarben");
      Class var4 = Class.forName("de.maxzwo.befehleregeln.gui.ChatColorMenuHolder", true, var1);
      Object var5 = var4.getConstructor().newInstance();
      Class var6 = Class.forName("org.bukkit.inventory.InventoryHolder", true, var1);
      Class var7 = Class.forName("org.bukkit.Bukkit", true, var1);
      Object var8 = GuiSkin490.invoke(var7.getMethod("createInventory", var6, int.class, String.class), null, new Object[]{var5, 54, color(var3)});
      call(var5, "setInventory", var8);
      String var9 = cfgString(var2, "befehle-regeln.chatcolors.filler.material", "WHITE_STAINED_GLASS_PANE");
      String var10 = cfgString(var2, "befehle-regeln.chatcolors.filler.name", " ");
      Object var11 = makeSimpleItem(var1, var9, color(var10));

      for (int var12 = 0; var12 <= 3; var12++) {
         invSet(var8, var12, var11);
      }

      for (int var24 = 5; var24 <= 8; var24++) {
         invSet(var8, var24, var11);
      }

      String var25 = cfgString(var2, "befehle-regeln.chatcolors.minecraft-info-item.material", "CREEPER_BANNER_PATTERN");
      int var13 = cfgInt(var2, "befehle-regeln.chatcolors.minecraft-info-item.slot", 4);
      String var14 = cfgString(var2, "befehle-regeln.chatcolors.minecraft-info-item.name", "&2Minecraft Farben");
      Object var15 = makeSimpleItem(var1, var25, color(var14));
      if (var13 >= 0 && var13 < 54) {
         invSet(var8, var13, var15);
      }

      String[] var16 = new String[]{
         "black",
         "dark_blue",
         "dark_green",
         "dark_aqua",
         "dark_red",
         "dark_purple",
         "gold",
         "gray",
         "dark_gray",
         "blue",
         "green",
         "aqua",
         "red",
         "light_purple",
         "yellow",
         "white",
         "l",
         "m",
         "n",
         "o",
         "r"
      };

      for (String var20 : var16) {
         addConfiguredItem(var2, var8, var0, var20, false);
      }

      Object var26 = makeSimpleItem(var1, "PURPLE_STAINED_GLASS_PANE", " ");

      for (int var27 = 36; var27 <= 39; var27++) {
         invSet(var8, var27, var26);
      }

      for (int var28 = 41; var28 <= 44; var28++) {
         invSet(var8, var28, var26);
      }

      Object var29 = makeSimpleItem(var1, "NETHER_STAR", color("&eTPoD Farben"));
      invSet(var8, 40, var29);
      String[] var30 = new String[]{"g", "h", "i", "j", "p", "q"};

      for (String var23 : var30) {
         addConfiguredItem(var2, var8, var0, var23, true);
      }

      Class var32 = Class.forName("org.bukkit.entity.Player", true, var1);
      Class var33 = Class.forName("org.bukkit.inventory.Inventory", true, var1);
      GuiSkin490.invoke(var32.getMethod("openInventory", var33), var0, new Object[]{var8});
      ChatColors509.extra(var0);
   }

   private static void addConfiguredItem(Object var0, Object var1, Object var2, String var3, boolean var4) throws Exception {
      if (!ChatColors509.hidden(var0, var3)) {
         String var5 = "befehle-regeln.chatcolors.items." + var3 + ".";
         int var6 = cfgInt(var0, var5 + "slot", -1);
         if (var6 >= 0 && var6 < 54) {
            String var7 = cfgString(var0, var5 + "permission", "");
            boolean var8 = Boolean.TRUE.equals(ChatColors509.previewCall(var2, "isOp", new Object[0]));
            if (!var4 || var8 || var7.isEmpty() || Boolean.TRUE.equals(ChatColors509.previewCall(var2, "hasPermission", new Object[]{var7}))) {
               String var9 = cfgString(var0, var5 + "head-value", "");
               if (var9.isBlank()) {
                  var9 = cfgString(var0, var5 + "headvalue", "");
               }

               if (var9.isBlank()) {
                  var9 = cfgString(var0, var5 + "value", "");
               }

               if (var9.isBlank()) {
                  var9 = cfgString(var0, var5 + "texture-url", "");
               }

               Object var10 = makeHead(plugin.getClass().getClassLoader(), var9);
               Object var11 = ChatColors509.previewCall(var10, "getItemMeta", new Object[0]);
               if (var11 != null) {
                  String var12 = cfgString(var0, var5 + "code", "");
                  String var13 = cfgString(var0, var5 + "example-text", "&fEinen wunderschönen Tag!");
                  String var14 = cfgString(var0, var5 + "apply-text", "&8[&e⭐&8] &7Anwendbar mit: &bHero");
                  String var15 = cfgString(var0, var5 + "hex", "");
                  var15 = ChatColorHexDisplayFix397.canonicalHex(var4, var12, var15);
                  if (var4 && var15.isBlank() && var12.length() == 2 && var12.charAt(0) == '&') {
                     var15 = MAP.get(Character.toLowerCase(var12.charAt(1)));
                  }

                  String var16;
                  if (var4 && !var15.isBlank() && var12.length() == 2 && var12.charAt(0) == '&') {
                     String var19 = var15.startsWith("#") ? var15.substring(1) : var15;
                     if (var19.matches("[0-9A-Fa-f]{6}")) {
                        var16 = "§7Chatcode: " + legacyHex(var19.toUpperCase(Locale.ROOT)) + var12;
                     } else {
                        var16 = "§7Chatcode: §f" + var12;
                     }
                  } else if (var12.length() == 2 && var12.charAt(0) == '&') {
                     char var17 = Character.toLowerCase(var12.charAt(1));
                     if ("0123456789abcdef".indexOf(var17) >= 0) {
                        var16 = "§7Chatcode: §" + var17 + var12;
                     } else {
                        var16 = "§7Chatcode: §f" + var12;
                     }
                  } else {
                     var16 = "§7Chatcode: §f" + var12;
                  }

                  ChatColors509.previewCall(var11, "setDisplayName", new Object[]{var16});
                  List var20 = Arrays.asList(color("&7Beispieltext: " + var13), "", color(var14));
                  ChatColors509.previewCall(var11, "setLore", new Object[]{var20});
                  ChatColors509.previewCall(var10, "setItemMeta", new Object[]{var11});
                  invSet(var1, var6, var10);
               }
            }
         }
      }
   }

   private static Object makeHead(ClassLoader var0, String var1) throws Exception {
      return Ui501.head(var1);
   }

   private static String decodeTextureUrl(String var0) {
      if (var0 != null && !var0.isBlank()) {
         String var1 = var0.trim();
         if (!var1.startsWith("http://") && !var1.startsWith("https://")) {
            try {
               String var2 = new String(Base64.getDecoder().decode(var1), StandardCharsets.UTF_8);
               int var3 = var2.indexOf("\"url\"");
               if (var3 < 0) {
                  return "";
               }

               var3 = var2.indexOf(58, var3);
               int var4 = var2.indexOf(34, var3 + 1);
               int var5 = var2.indexOf(34, var4 + 1);
               return var4 >= 0 && var5 >= 0
                  ? var2.substring(var4 + 1, var5)
                     .replace("\\/", "/")
                     .replace("http://textures.minecraft.net/", "https://textures.minecraft.net/")
                     .replace("texttures.minecraft.net", "textures.minecraft.net")
                     .replace("/textture/", "/texture/")
                  : "";
            } catch (Throwable var6) {
               return "";
            }
         } else {
            return var1.replace("http://textures.minecraft.net/", "https://textures.minecraft.net/")
               .replace("texttures.minecraft.net", "textures.minecraft.net")
               .replace("/textture/", "/texture/");
         }
      } else {
         return "";
      }
   }

   private static Object makeSimpleItem(ClassLoader var0, String var1, String var2) throws Exception {
      Class var3 = Class.forName("org.bukkit.Material", true, var0);

      Object var4;
      try {
         var4 = GuiSkin490.invoke(var3.getMethod("valueOf", String.class), null, new Object[]{var1});
      } catch (Throwable var8) {
         var4 = GuiSkin490.invoke(var3.getMethod("valueOf", String.class), null, new Object[]{"PLAYER_HEAD"});
      }

      Class var5 = Class.forName("org.bukkit.inventory.ItemStack", true, var0);
      Object var6 = var5.getConstructor(var3).newInstance(var4);
      Object var7 = call(var6, "getItemMeta");
      TooltipCompat.hideIfPane(var7, var1);
      if (var7 != null) {
         call(var7, "setDisplayName", var2);
         call(var6, "setItemMeta", var7);
      }

      return GuiSkin490.icon(var6, "de/maxzwo/tpodcore/ChatColors249", -1);
   }

   private static void invSet(Object var0, int var1, Object var2) throws Exception {
      ClassLoader var3 = plugin.getClass().getClassLoader();
      Class var4 = Class.forName("org.bukkit.inventory.Inventory", true, var3);
      Class var5 = Class.forName("org.bukkit.inventory.ItemStack", true, var3);
      GuiSkin490.invoke(var4.getMethod("setItem", int.class, var5), var0, new Object[]{var1, var2});
   }

   private static String cfgString(Object var0, String var1, String var2) {
      try {
         Object var3 = call(var0, "getString", var1, var2);
         return var3 == null ? var2 : String.valueOf(var3);
      } catch (Throwable var4) {
         return var2;
      }
   }

   private static int cfgInt(Object var0, String var1, int var2) {
      try {
         Object var3 = call(var0, "getInt", var1, var2);
         return var3 instanceof Number ? ((Number)var3).intValue() : var2;
      } catch (Throwable var4) {
         return var2;
      }
   }

   private static void register(String var0, String var1, ChatColors249.Fn var2) throws Exception {
      ClassLoader var3 = plugin.getClass().getClassLoader();
      Class var4 = Class.forName(var0, true, var3);
      Class var5 = Class.forName("org.bukkit.event.Listener", true, var3);
      Class var6 = Class.forName("org.bukkit.plugin.EventExecutor", true, var3);
      Class var7 = Class.forName("org.bukkit.event.EventPriority", true, var3);
      Object var8 = SafeProxy329.newProxyInstance(var3, new Class[]{var5}, (var0x, var1x, var2x) -> obj(var0x, var1x, var2x));
      Object var9 = SafeProxy329.newProxyInstance(var3, new Class[]{var6}, (var1x, var2x, var3x) -> {
         if (var2x.getName().equals("execute")) {
            var2.run(var3x[1]);
            return null;
         } else {
            return obj(var1x, var2x, var3x);
         }
      });
      KEEP.add(var8);
      KEEP.add(var9);
      Object var10 = GuiSkin490.invoke(Class.forName("org.bukkit.Bukkit", true, var3).getMethod("getPluginManager"), null, new Object[0]);
      Method var11 = null;

      for (Method var15 : var10.getClass().getMethods()) {
         if (var15.getName().equals("registerEvent") && var15.getParameterCount() == 6) {
            var11 = var15;
            break;
         }
      }

      Enum var16 = Enum.valueOf(var7.asSubclass(Enum.class), var1);
      GuiSkin490.invoke(var11, var10, new Object[]{var4, var8, var16, var9, plugin, false});
   }

   private static Object obj(Object var0, Method var1, Object[] var2) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.RuntimeException: invalid constant type: Ljava/io/Serializable; with value ChatColors249
      //   at org.jetbrains.java.decompiler.modules.decompiler.exps.ConstExprent.toJava(ConstExprent.java:364)
      //   at org.jetbrains.java.decompiler.modules.decompiler.exps.SwitchExprent.toJava(SwitchExprent.java:152)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.getCastedExprent(ExprProcessor.java:1054)
      //   at org.jetbrains.java.decompiler.modules.decompiler.exps.ExitExprent.toJava(ExitExprent.java:85)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.listToJava(ExprProcessor.java:925)
      //   at org.jetbrains.java.decompiler.modules.decompiler.stats.BasicBlockStatement.toJava(BasicBlockStatement.java:87)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.jmpWrapper(ExprProcessor.java:860)
      //   at org.jetbrains.java.decompiler.modules.decompiler.stats.SequenceStatement.toJava(SequenceStatement.java:107)
      //   at org.jetbrains.java.decompiler.modules.decompiler.stats.RootStatement.toJava(RootStatement.java:36)
      //   at org.jetbrains.java.decompiler.main.ClassWriter.writeMethod(ClassWriter.java:1351)
      //
      // Bytecode:
      // 00: aload 1
      // 01: invokevirtual java/lang/reflect/Method.getName ()Ljava/lang/String;
      // 04: astore 3
      // 05: bipush -1
      // 06: istore 4
      // 08: aload 3
      // 09: invokevirtual java/lang/String.hashCode ()I
      // 0c: lookupswitch 81 3 -1776922004 36 -1295482945 68 147696667 52
      // 30: aload 3
      // 31: ldc_w "toString"
      // 34: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // 37: ifeq 5d
      // 3a: bipush 0
      // 3b: istore 4
      // 3d: goto 5d
      // 40: aload 3
      // 41: ldc_w "hashCode"
      // 44: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // 47: ifeq 5d
      // 4a: bipush 1
      // 4b: istore 4
      // 4d: goto 5d
      // 50: aload 3
      // 51: ldc_w "equals"
      // 54: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // 57: ifeq 5d
      // 5a: bipush 2
      // 5b: istore 4
      // 5d: iload 4
      // 5f: tableswitch 67 0 2 25 31 41
      // 78: ldc_w "ChatColors249"
      // 7b: goto a3
      // 7e: aload 0
      // 7f: invokestatic java/lang/System.identityHashCode (Ljava/lang/Object;)I
      // 82: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer;
      // 85: goto a3
      // 88: aload 0
      // 89: aload 2
      // 8a: ifnonnull 91
      // 8d: aconst_null
      // 8e: goto 94
      // 91: aload 2
      // 92: bipush 0
      // 93: aaload
      // 94: if_acmpne 9b
      // 97: bipush 1
      // 98: goto 9c
      // 9b: bipush 0
      // 9c: invokestatic java/lang/Boolean.valueOf (Z)Ljava/lang/Boolean;
      // 9f: goto a3
      // a2: aconst_null
      // a3: areturn
   }

   private static Object callPublic(Object var0, String var1, String var2, Object... var3) throws Exception {
      ClassLoader var4 = plugin.getClass().getClassLoader();
      Class var5 = Class.forName(var1, true, var4);
      Method var6 = null;

      label37:
      for (Method var10 : var5.getMethods()) {
         if (var10.getName().equals(var2) && var10.getParameterCount() == var3.length) {
            Class[] var11 = var10.getParameterTypes();

            for (int var12 = 0; var12 < var11.length; var12++) {
               if (var3[var12] != null && !wrap(var11[var12]).isAssignableFrom(var3[var12].getClass())) {
                  continue label37;
               }
            }

            var6 = var10;
            break;
         }
      }

      if (var6 == null) {
         throw new NoSuchMethodException(var1 + "." + var2);
      } else {
         return GuiSkin490.invoke(var6, var0, var3);
      }
   }

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      Method var3 = null;

      label56:
      for (Method var7 : var0.getClass().getMethods()) {
         if (var7.getName().equals(var1) && var7.getParameterCount() == var2.length) {
            Class[] var8 = var7.getParameterTypes();

            for (int var9 = 0; var9 < var8.length; var9++) {
               if (var2[var9] != null) {
                  Class var10 = wrap(var8[var9]);
                  if (!var10.isAssignableFrom(var2[var9].getClass())) {
                     continue label56;
                  }
               }
            }

            var3 = var7;
            break;
         }
      }

      if (var3 == null) {
         throw new NoSuchMethodException(var0.getClass() + "." + var1);
      }

      try {
         return GuiSkin490.invoke(var3, var0, var2);
      } catch (IllegalAccessException var12) {
         for (Class var17 : var0.getClass().getInterfaces()) {
            try {
               Method var18 = var17.getMethod(var1, var3.getParameterTypes());
               return GuiSkin490.invoke(var18, var0, var2);
            } catch (NoSuchMethodException var11) {
            }
         }

         throw var12;
      }
   }

   private static Method findCompatible(Class<?> var0, String var1, Object[] var2) {
      for (Method var6 : var0.getMethods()) {
         if (var6.getName().equals(var1) && var6.getParameterCount() == var2.length) {
            Class[] var7 = var6.getParameterTypes();
            boolean var8 = true;

            for (int var9 = 0; var9 < var7.length; var9++) {
               if (var2[var9] != null) {
                  Class var10 = wrap(var7[var9]);
                  if (!var10.isAssignableFrom(var2[var9].getClass())) {
                     var8 = false;
                     break;
                  }
               }
            }

            if (var8) {
               return var6;
            }
         }
      }

      return null;
   }

   private static Class<?> wrap(Class<?> var0) {
      if (!var0.isPrimitive()) {
         return var0;
      } else if (var0 == int.class) {
         return Integer.class;
      } else if (var0 == boolean.class) {
         return Boolean.class;
      } else if (var0 == long.class) {
         return Long.class;
      } else if (var0 == double.class) {
         return Double.class;
      } else if (var0 == float.class) {
         return Float.class;
      } else if (var0 == short.class) {
         return Short.class;
      } else if (var0 == byte.class) {
         return Byte.class;
      } else {
         return var0 == char.class ? Character.class : var0;
      }
   }

   private static void log(String var0) {
      try {
         Object var1 = call(plugin, "getLogger");
         call(var1, "warning", "[263] ChatColors: " + var0);
      } catch (Throwable var2) {
      }
   }

   private static String root(Throwable var0) {
      while (var0 instanceof InvocationTargetException && ((InvocationTargetException)var0).getTargetException() != null) {
         var0 = ((InvocationTargetException)var0).getTargetException();
      }

      return var0.getClass().getSimpleName() + ": " + var0.getMessage();
   }

   static {
      MAP.put('g', "0088FF");
      MAP.put('h', "85D344");
      MAP.put('i', "5A0CEC");
      MAP.put('j', "E8CE9B");
      MAP.put('p', "712E36");
      MAP.put('q', "FC5E1F");
      MAP.put('s', "6340A3");
   }

   private interface Fn {
      void run(Object var1) throws Exception;
   }
}
