package de.maxzwo.tpodcore;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class BefehleSystem171 {
   private static Object plugin;
   private static Object executor;

   private BefehleSystem171() {
   }

   public static synchronized void start(Object var0) throws Exception {
      plugin = var0;
      Object var1 = Reflect168.call(plugin, "getCommand", "command");
      if (var1 != null) {
         ClassLoader var2 = plugin.getClass().getClassLoader();
         Class var3 = Class.forName("org.bukkit.command.CommandExecutor", true, var2);
         executor = SafeProxy329.newProxyInstance(
            var2,
            new Class[]{var3},
            (var0x, var1x, var2x) -> {
               // $VF: Couldn't be decompiled
               // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
               // java.lang.RuntimeException: invalid constant type: Ljava/io/Serializable; with value TPoD-Befehle-Executor-173
               //   at org.jetbrains.java.decompiler.modules.decompiler.exps.ConstExprent.toJava(ConstExprent.java:364)
               //   at org.jetbrains.java.decompiler.modules.decompiler.exps.SwitchExprent.toJava(SwitchExprent.java:152)
               //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.getCastedExprent(ExprProcessor.java:1054)
               //   at org.jetbrains.java.decompiler.modules.decompiler.exps.ExitExprent.toJava(ExitExprent.java:85)
               //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.listToJava(ExprProcessor.java:925)
               //   at org.jetbrains.java.decompiler.modules.decompiler.stats.BasicBlockStatement.toJava(BasicBlockStatement.java:87)
               //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.jmpWrapper(ExprProcessor.java:860)
               //   at org.jetbrains.java.decompiler.modules.decompiler.stats.SequenceStatement.toJava(SequenceStatement.java:107)
               //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.jmpWrapper(ExprProcessor.java:860)
               //   at org.jetbrains.java.decompiler.modules.decompiler.stats.IfStatement.toJava(IfStatement.java:238)
               //   at org.jetbrains.java.decompiler.modules.decompiler.stats.RootStatement.toJava(RootStatement.java:36)
               //   at org.jetbrains.java.decompiler.main.ClassWriter.methodLambdaToJava(ClassWriter.java:1017)
               //
               // Bytecode:
               // 000: aload 1
               // 001: invokevirtual java/lang/reflect/Method.getDeclaringClass ()Ljava/lang/Class;
               // 004: ldc java/lang/Object
               // 006: if_acmpne 0ac
               // 009: aload 1
               // 00a: invokevirtual java/lang/reflect/Method.getName ()Ljava/lang/String;
               // 00d: astore 3
               // 00e: bipush -1
               // 00f: istore 4
               // 011: aload 3
               // 012: invokevirtual java/lang/String.hashCode ()I
               // 015: lookupswitch 80 3 -1776922004 35 -1295482945 67 147696667 51
               // 038: aload 3
               // 039: ldc_w "toString"
               // 03c: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
               // 03f: ifeq 065
               // 042: bipush 0
               // 043: istore 4
               // 045: goto 065
               // 048: aload 3
               // 049: ldc_w "hashCode"
               // 04c: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
               // 04f: ifeq 065
               // 052: bipush 1
               // 053: istore 4
               // 055: goto 065
               // 058: aload 3
               // 059: ldc_w "equals"
               // 05c: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
               // 05f: ifeq 065
               // 062: bipush 2
               // 063: istore 4
               // 065: iload 4
               // 067: tableswitch 67 0 2 25 31 41
               // 080: ldc_w "TPoD-Befehle-Executor-173"
               // 083: goto 0ab
               // 086: aload 0
               // 087: invokestatic java/lang/System.identityHashCode (Ljava/lang/Object;)I
               // 08a: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer;
               // 08d: goto 0ab
               // 090: aload 0
               // 091: aload 2
               // 092: ifnonnull 099
               // 095: aconst_null
               // 096: goto 09c
               // 099: aload 2
               // 09a: bipush 0
               // 09b: aaload
               // 09c: if_acmpne 0a3
               // 09f: bipush 1
               // 0a0: goto 0a4
               // 0a3: bipush 0
               // 0a4: invokestatic java/lang/Boolean.valueOf (Z)Ljava/lang/Boolean;
               // 0a7: goto 0ab
               // 0aa: aconst_null
               // 0ab: areturn
               // 0ac: ldc_w "onCommand"
               // 0af: aload 1
               // 0b0: invokevirtual java/lang/reflect/Method.getName ()Ljava/lang/String;
               // 0b3: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
               // 0b6: ifeq 0c3
               // 0b9: aload 2
               // 0ba: ifnull 0c3
               // 0bd: aload 2
               // 0be: arraylength
               // 0bf: bipush 1
               // 0c0: if_icmpge 0cb
               // 0c3: aload 1
               // 0c4: invokevirtual java/lang/reflect/Method.getReturnType ()Ljava/lang/Class;
               // 0c7: invokestatic de/maxzwo/tpodcore/BefehleSystem171.defaultValue (Ljava/lang/Class;)Ljava/lang/Object;
               // 0ca: areturn
               // 0cb: aload 2
               // 0cc: bipush 0
               // 0cd: aaload
               // 0ce: astore 3
               // 0cf: aload 3
               // 0d0: invokestatic de/maxzwo/tpodcore/BefehleSystem171.isPlayer (Ljava/lang/Object;)Z
               // 0d3: ifne 0e2
               // 0d6: aload 3
               // 0d7: ldc_w "&cDieser Befehl ist nur für Spieler."
               // 0da: invokestatic de/maxzwo/tpodcore/Reflect168.send (Ljava/lang/Object;Ljava/lang/String;)V
               // 0dd: bipush 1
               // 0de: invokestatic java/lang/Boolean.valueOf (Z)Ljava/lang/Boolean;
               // 0e1: areturn
               // 0e2: aload 3
               // 0e3: invokestatic de/maxzwo/tpodcore/BefehleSystem171.openBook (Ljava/lang/Object;)V
               // 0e6: goto 0ff
               // 0e9: astore 4
               // 0eb: aload 3
               // 0ec: ldc_w "&cDas Befehlsbuch konnte nicht geöffnet werden."
               // 0ef: invokestatic de/maxzwo/tpodcore/Reflect168.send (Ljava/lang/Object;Ljava/lang/String;)V
               // 0f2: aload 4
               // 0f4: invokestatic de/maxzwo/tpodcore/BefehleSystem171.root (Ljava/lang/Throwable;)Ljava/lang/String;
               // 0f7: invokedynamic makeConcatWithConstants (Ljava/lang/String;)Ljava/lang/String; bsm=java/lang/invoke/StringConcatFactory.makeConcatWithConstants (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ "Befehlsbuch Fehler: \u0001" ]
               // 0fc: invokestatic de/maxzwo/tpodcore/BefehleSystem171.log (Ljava/lang/String;)V
               // 0ff: bipush 1
               // 100: invokestatic java/lang/Boolean.valueOf (Z)Ljava/lang/Boolean;
               // 103: areturn
               // try (84 -> 86): 87 java/lang/Throwable
            }
         );
         Reflect168.call(var1, "setExecutor", executor);
         log("[173] /command + /befehle dynamisch gebunden; /gamemode und /gm werden ausgefiltert.");
      }
   }

   private static boolean isPlayer(Object var0) {
      try {
         Class var1 = Class.forName("org.bukkit.entity.Player", true, plugin.getClass().getClassLoader());
         return var1.isInstance(var0);
      } catch (Throwable var2) {
         return false;
      }
   }

   private static void openBook(Object var0) throws Exception {
      ClassLoader var1 = plugin.getClass().getClassLoader();
      Class var2 = Class.forName("org.bukkit.Material", true, var1);
      Enum var3 = Enum.valueOf(var2.asSubclass(Enum.class), "WRITTEN_BOOK");
      Class var4 = Class.forName("org.bukkit.inventory.ItemStack", true, var1);
      Object var5 = var4.getConstructor(var2).newInstance(var3);
      Object var6 = Reflect168.call(var5, "getItemMeta");
      Object var7 = Reflect168.call(plugin, "getConfig");
      String var8 = cfgString(var7, "befehle-regeln.commands-book.title", "Befehle");
      String var9 = cfgString(var7, "befehle-regeln.commands-book.author", "Server");
      Reflect168.call(var6, "setTitle", Reflect168.color(var8));
      Reflect168.call(var6, "setAuthor", Reflect168.color(var9));
      List var10 = collectCommandLines(var7);
      int var11 = var10.size();
      int var12 = cfgInt(var7, "befehle-regeln.commands-book.lines-per-page", 12);
      int var13 = Math.max(1, var12 - 2);
      String var14 = findFirstHeader(var7);
      if (var14 == null || var14.isBlank()) {
         var14 = cfgString(var7, "befehle-regeln.commands-book.header", "&9&lAlle Befehle &8<Zahl>");
      }

      var14 = withCount(var14, var11);
      String var15 = findSeparator(var7);
      if (var15 == null || var15.isBlank()) {
         var15 = "&0˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗˗";
      }

      ArrayList var16 = new ArrayList();
      if (var10.isEmpty()) {
         var16.add(Reflect168.color(var14 + "\n\n&cKeine Einträge gefunden."));
      } else {
         int var17 = 0;

         for (int var18 = 0; var17 < var10.size(); var18++) {
            int var19 = Math.min(var10.size(), var17 + var13);
            StringBuilder var20 = new StringBuilder();
            var20.append(Reflect168.color(var18 == 0 ? var14 : var15)).append('\n').append('\n');

            for (int var21 = var17; var21 < var19; var21++) {
               if (var21 > var17) {
                  var20.append('\n');
               }

               var20.append(Reflect168.color((String)var10.get(var21)));
            }

            var16.add(var20.toString());
            var17 += var13;
         }
      }

      Reflect168.call(var6, "addPage", (Object)var16.toArray(new String[0]));
      Reflect168.call(var5, "setItemMeta", var6);
      Reflect168.call(var0, "openBook", var5);
   }

   private static List<String> collectCommandLines(Object var0) {
      ArrayList var1 = new ArrayList();

      for (int var2 = 1; var2 <= 100; var2++) {
         Object var3;
         try {
            var3 = Reflect168.call(var0, "getStringList", "befehle-regeln.commands-book.pages.page-" + var2);
         } catch (Throwable var9) {
            break;
         }

         if (var3 instanceof List var4 && !var4.isEmpty()) {
            for (Object var6 : var4) {
               String var7 = String.valueOf(var6);
               if (looksLikeCommandLine(var7) && !isGamemodeLine(var7)) {
                  var1.add(var7);
               }
            }
         } else if (var2 != 1) {
            break;
         }
      }

      if (var1.isEmpty()) {
         try {
            if (Reflect168.call(var0, "getStringList", "befehle-regeln.commands-book.commands") instanceof List var11) {
               String var12 = cfgString(var0, "befehle-regeln.commands-book.command-prefix", "► ");

               for (Object var14 : var11) {
                  String var15 = String.valueOf(var14).trim();
                  if (!var15.isEmpty() && !isGamemodeCommand(var15)) {
                     var1.add("&9" + var12 + "&0&o" + var15);
                  }
               }
            }
         } catch (Throwable var8) {
         }
      }

      return var1;
   }

   private static boolean looksLikeCommandLine(String var0) {
      String var1 = stripLegacy(var0).trim();
      int var2 = var1.indexOf(47);
      return var2 < 0 ? false : var2 <= 6;
   }

   private static boolean isGamemodeLine(String var0) {
      String var1 = stripLegacy(var0).toLowerCase(Locale.ROOT).trim();
      int var2 = var1.indexOf(47);
      if (var2 < 0) {
         return false;
      }

      String var3 = var1.substring(var2).trim();
      return isGamemodeCommand(var3);
   }

   private static boolean isGamemodeCommand(String var0) {
      String var1 = var0.toLowerCase(Locale.ROOT).trim();
      if (var1.startsWith("/gamemode")) {
         return var1.length() == 9 || isBoundary(var1.charAt(9));
      } else {
         return !var1.startsWith("/gm") ? false : var1.length() == 3 || isBoundary(var1.charAt(3));
      }
   }

   private static boolean isBoundary(char var0) {
      return Character.isWhitespace(var0) || "|,;:)]}>".indexOf(var0) >= 0;
   }

   private static String findFirstHeader(Object var0) {
      try {
         Object var1 = Reflect168.call(var0, "getStringList", "befehle-regeln.commands-book.pages.page-1");
         if (var1 instanceof List) {
            for (Object var4 : (List)var1) {
               String var5 = String.valueOf(var4);
               if (stripLegacy(var5).toLowerCase(Locale.ROOT).contains("alle befehle")) {
                  return var5;
               }
            }
         }
      } catch (Throwable var6) {
      }

      return null;
   }

   private static String findSeparator(Object var0) {
      for (int var1 = 2; var1 <= 20; var1++) {
         try {
            Object var2 = Reflect168.call(var0, "getStringList", "befehle-regeln.commands-book.pages.page-" + var1);
            if (var2 instanceof List) {
               for (Object var5 : (List)var2) {
                  String var6 = String.valueOf(var5);
                  String var7 = stripLegacy(var6).trim();
                  if (!var7.isEmpty() && var7.indexOf(47) < 0) {
                     return var6;
                  }
               }
            }
         } catch (Throwable var8) {
         }
      }

      return null;
   }

   private static String withCount(String var0, int var1) {
      String var2 = var0.replace("<Zahl>", "<" + var1 + ">").replace("<zahl>", "<" + var1 + ">");
      return var2.replaceFirst("<\\d+>", "<" + var1 + ">");
   }

   private static String stripLegacy(String var0) {
      return var0 == null ? "" : var0.replaceAll("(?i)[&§][0-9A-FK-ORX]", "");
   }

   private static String cfgString(Object var0, String var1, String var2) {
      try {
         Object var3 = Reflect168.call(var0, "getString", var1, var2);
         return var3 == null ? var2 : String.valueOf(var3);
      } catch (Throwable var6) {
         try {
            Object var4 = Reflect168.call(var0, "getString", var1);
            return var4 == null ? var2 : String.valueOf(var4);
         } catch (Throwable var5) {
            return var2;
         }
      }
   }

   private static int cfgInt(Object var0, String var1, int var2) {
      try {
         return Reflect168.call(var0, "getInt", var1, var2) instanceof Number var4 ? var4.intValue() : var2;
      } catch (Throwable var5) {
         return var2;
      }
   }

   private static Object defaultValue(Class<?> var0) {
      if (!var0.isPrimitive()) {
         return null;
      } else if (var0 == boolean.class) {
         return false;
      } else if (var0 == char.class) {
         return '\u0000';
      } else if (var0 == byte.class) {
         return (byte)0;
      } else if (var0 == short.class) {
         return (short)0;
      } else if (var0 == int.class) {
         return 0;
      } else if (var0 == long.class) {
         return 0L;
      } else if (var0 == float.class) {
         return 0.0F;
      } else {
         return var0 == double.class ? 0.0 : null;
      }
   }

   private static String root(Throwable var0) {
      Throwable var1 = var0;

      while (var1.getCause() != null && var1.getCause() != var1) {
         var1 = var1.getCause();
      }

      return var1.getClass().getSimpleName() + (var1.getMessage() == null ? "" : ": " + var1.getMessage());
   }

   private static void log(String var0) {
      try {
         Object var1 = Reflect168.call(plugin, "getLogger");
         Reflect168.call(var1, "info", var0);
      } catch (Throwable var2) {
         LogBridge380.OUT.println("[TPoD-Core] " + var0);
      }
   }
}
