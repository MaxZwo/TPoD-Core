package de.maxzwo.tpodcore;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.time.Duration;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class RuntimeFix232 {
   private static Object plugin;
   private static final Set<String> ping59 = ConcurrentHashMap.newKeySet();
   private static final List<Object> keep = new ArrayList<>();

   private RuntimeFix232() {
   }

   public static void start(Object var0) {
      plugin = var0;

      try {
         RuntimeFix138.start(var0);
      } catch (Throwable var5) {
         log("alter Start", var5);
      }

      try {
         applyReferenceSoundConfig();
      } catch (Throwable var4) {
         log("Sound-Config", var4);
      }

      try {
         repairClearLagSpawnListener();
      } catch (Throwable var3) {
         log("ClearLag Spawn-Listener", var3);
      }

      try {
         SchedulerCompat.runTaskTimer(var0, RuntimeFix232::tick, 1L, 2L);
         info("[237] ClearLag: 20er-Bossbar aktiv; kein zusaetzlicher Ping bei 59 Sekunden.");
      } catch (Throwable var2) {
         log("Timer", var2);
      }
   }

   private static void tick() {
      try {
         forceSegmentedBossBar();
      } catch (Throwable var1) {
      }
   }

   private static void applyReferenceSoundConfig() throws Exception {
      Object var0 = GuiSkin490.invoke(plugin.getClass().getMethod("getConfig"), plugin, new Object[0]);
      Method var1 = var0.getClass().getMethod("set", String.class, Object.class);
      GuiSkin490.invoke(var1, var0, new Object[]{"clearlag.sounds.minute-warning.sound", "BLOCK_NOTE_BLOCK_CHIME"});
      GuiSkin490.invoke(var1, var0, new Object[]{"clearlag.sounds.minute-warning.volume", 1.0});
      GuiSkin490.invoke(var1, var0, new Object[]{"clearlag.sounds.minute-warning.pitch", 1.2});
      GuiSkin490.invoke(var1, var0, new Object[]{"clearlag.sounds.countdown.sound", "BLOCK_NOTE_BLOCK_CHIME"});
      GuiSkin490.invoke(var1, var0, new Object[]{"clearlag.sounds.countdown.volume", 1.0});
      GuiSkin490.invoke(var1, var0, new Object[]{"clearlag.sounds.countdown.pitch-5", 0.9});
      GuiSkin490.invoke(var1, var0, new Object[]{"clearlag.sounds.countdown.pitch-4", 1.1});
      GuiSkin490.invoke(var1, var0, new Object[]{"clearlag.sounds.countdown.pitch-3", 1.3});
      GuiSkin490.invoke(var1, var0, new Object[]{"clearlag.sounds.countdown.pitch-2", 1.5});
      GuiSkin490.invoke(var1, var0, new Object[]{"clearlag.sounds.countdown.pitch-1", 1.7});
      GuiSkin490.invoke(var1, var0, new Object[]{"clearlag.sounds.finish.first-sound", "BLOCK_NOTE_BLOCK_CHIME"});
      GuiSkin490.invoke(var1, var0, new Object[]{"clearlag.sounds.finish.first-volume", 1.0});
      GuiSkin490.invoke(var1, var0, new Object[]{"clearlag.sounds.finish.first-pitch", 1.6});
      GuiSkin490.invoke(var1, var0, new Object[]{"clearlag.sounds.finish.second-sound", "BLOCK_NOTE_BLOCK_CHIME"});
      GuiSkin490.invoke(var1, var0, new Object[]{"clearlag.sounds.finish.second-volume", 1.0});
      GuiSkin490.invoke(var1, var0, new Object[]{"clearlag.sounds.finish.second-pitch", 2.0});
      List var2 = List.of(
         "&a\ud83c\udf37 &8| &fDu brauchst neue &aRessourcen &ffür deine Projekte? Ab in die Farmwelt &8» &a/farmwelt",
         "&b✦ &8| &fHol dir tägliche &bkostenlose Belohnungen &8» &b/vote"
      );
      GuiSkin490.invoke(var1, var0, new Object[]{"befehleregeln.automessages.messages", var2});

      try {
         GuiSkin490.invoke(plugin.getClass().getMethod("saveConfig"), plugin, new Object[0]);
      } catch (Throwable var4) {
      }
   }

   private static void forceSegmentedBossBar() throws Exception {
      Class var0 = Class.forName("de.maxzwo.tpodcore.ClearLagModule", true, plugin.getClass().getClassLoader());
      Field var1 = var0.getDeclaredField("bossBar");
      var1.setAccessible(true);
      Object var2 = var1.get(null);
      if (var2 != null) {
         Class var3 = Class.forName("org.bukkit.boss.BarStyle", true, plugin.getClass().getClassLoader());
         Enum var4 = Enum.valueOf(var3.asSubclass(Enum.class), "SEGMENTED_20");
         Method var5 = var2.getClass().getMethod("setStyle", var3);
         Object var6 = GuiSkin490.invoke(var2.getClass().getMethod("getStyle"), var2, new Object[0]);
         if (!String.valueOf(var6).equals("SEGMENTED_20")) {
            GuiSkin490.invoke(var5, var2, new Object[]{var4});
         }
      }
   }

   private static void pingAt59() throws Exception {
      Class var0 = Class.forName("de.maxzwo.tpodcore.ClearLagModule", true, plugin.getClass().getClassLoader());
      ZonedDateTime var1 = ZonedDateTime.now();
      checkTime(var0, "manualClearTime", var1, "manual");
      checkTime(var0, "nextAutoClear", var1, "auto");
   }

   private static void checkTime(Class<?> var0, String var1, ZonedDateTime var2, String var3) throws Exception {
      Field var4 = var0.getDeclaredField(var1);
      var4.setAccessible(true);
      if (var4.get(null) instanceof ZonedDateTime var6) {
         long var7 = Duration.between(var2, var6).toMillis();
         if (var7 > 58000L && var7 <= 59000L) {
            String var9 = var3 + ":" + var6.toInstant().toEpochMilli();
            if (ping59.add(var9)) {
               playPing(var0);
               if (ping59.size() > 20) {
                  ping59.removeIf(var1x -> !var1x.equals(var9));
               }
            }
         }
      }
   }

   private static void playPing(Class<?> var0) {
      try {
         Method var1 = var0.getDeclaredMethod("playSoundAll", String.class, float.class, float.class);
         var1.setAccessible(true);
         GuiSkin490.invoke(var1, null, new Object[]{"BLOCK_NOTE_BLOCK_CHIME", 1.0F, 1.2F});
      } catch (Throwable var4) {
         try {
            Method var2 = var0.getDeclaredMethod("playConfigured", String.class, float.class);
            var2.setAccessible(true);
            GuiSkin490.invoke(var2, null, new Object[]{"minute-warning", 1.2F});
         } catch (Throwable var3) {
         }
      }
   }

   private static void repairClearLagSpawnListener() throws Exception {
      ClassLoader var0 = plugin.getClass().getClassLoader();
      Class var1 = Class.forName("org.bukkit.event.entity.CreatureSpawnEvent", true, var0);
      Class var2 = Class.forName("org.bukkit.event.entity.EntitySpawnEvent", true, var0);
      Class var3 = Class.forName("org.bukkit.event.Listener", true, var0);
      Class var4 = Class.forName("org.bukkit.plugin.EventExecutor", true, var0);
      Class var5 = Class.forName("org.bukkit.event.EventPriority", true, var0);
      Object var6 = GuiSkin490.invoke(var2.getMethod("getHandlerList"), null, new Object[0]);
      Object[] var7 = (Object[])GuiSkin490.invoke(var6.getClass().getMethod("getRegisteredListeners"), var6, new Object[0]);
      Method var8 = var6.getClass().getMethod("unregister", var3);

      for (Object var12 : var7) {
         try {
            Object var13 = GuiSkin490.invoke(var12.getClass().getMethod("getPlugin"), var12, new Object[0]);
            Object var14 = GuiSkin490.invoke(var12.getClass().getMethod("getListener"), var12, new Object[0]);
            if (var13 == plugin && Proxy.isProxyClass(var14.getClass())) {
               GuiSkin490.invoke(var8, var6, new Object[]{var14});
            }
         } catch (Throwable var20) {
         }
      }

      InvocationHandler var21 = (var0x, var1x, var2x) -> objectMethod(var0x, var1x, var2x);
      Object var22 = SafeProxy329.newProxyInstance(var0, new Class[]{var3}, var21);
      Object var23 = SafeProxy329.newProxyInstance(var0, new Class[]{var4}, (var1x, var2x, var3x) -> {
         if (var2x.getName().equals("execute") && var3x != null && var3x.length == 2) {
            Object var4x = var3x[1];
            if (var1.isInstance(var4x)) {
               invokeCreatureSpawn(var4x);
            }

            return null;
         } else {
            return objectMethod(var1x, var2x, var3x);
         }
      });
      keep.add(var22);
      keep.add(var23);
      Class var24 = Class.forName("org.bukkit.Bukkit", true, var0);
      Object var25 = GuiSkin490.invoke(var24.getMethod("getPluginManager"), null, new Object[0]);
      Enum var26 = Enum.valueOf(var5.asSubclass(Enum.class), "NORMAL");
      Method var15 = null;

      for (Method var19 : var25.getClass().getMethods()) {
         if (var19.getName().equals("registerEvent") && var19.getParameterCount() == 6) {
            var15 = var19;
            break;
         }
      }

      if (var15 == null) {
         throw new NoSuchMethodException("registerEvent/6");
      }

      GuiSkin490.invoke(var15, var25, new Object[]{var1, var22, var26, var23, plugin, false});
   }

   private static Object objectMethod(Object var0, Method var1, Object[] var2) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.RuntimeException: invalid constant type: Ljava/io/Serializable; with value TPoD-ClearLag-233-Proxy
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
      // 0c: lookupswitch 81 3 -1776922004 68 -1295482945 36 147696667 52
      // 30: aload 3
      // 31: ldc_w "equals"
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
      // 51: ldc_w "toString"
      // 54: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
      // 57: ifeq 5d
      // 5a: bipush 2
      // 5b: istore 4
      // 5d: iload 4
      // 5f: tableswitch 69 0 2 25 53 63
      // 78: aload 2
      // 79: ifnull 8d
      // 7c: aload 2
      // 7d: arraylength
      // 7e: bipush 1
      // 7f: if_icmpne 8d
      // 82: aload 0
      // 83: aload 2
      // 84: bipush 0
      // 85: aaload
      // 86: if_acmpne 8d
      // 89: bipush 1
      // 8a: goto 8e
      // 8d: bipush 0
      // 8e: invokestatic java/lang/Boolean.valueOf (Z)Ljava/lang/Boolean;
      // 91: goto a5
      // 94: aload 0
      // 95: invokestatic java/lang/System.identityHashCode (Ljava/lang/Object;)I
      // 98: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer;
      // 9b: goto a5
      // 9e: ldc_w "TPoD-ClearLag-233-Proxy"
      // a1: goto a5
      // a4: aconst_null
      // a5: areturn
   }

   private static void invokeCreatureSpawn(Object var0) {
      try {
         Class var1 = Class.forName("de.maxzwo.tpodcore.ClearLagModule", true, plugin.getClass().getClassLoader());
         Method var2 = var1.getDeclaredMethod("onCreatureSpawn", Object.class);
         var2.setAccessible(true);
         GuiSkin490.invoke(var2, null, new Object[]{var0});
      } catch (Throwable var3) {
         log("Spawn-Ei Markierung", var3);
      }
   }

   private static void info(String var0) {
      try {
         Object var1 = GuiSkin490.invoke(plugin.getClass().getMethod("getLogger"), plugin, new Object[0]);
         GuiSkin490.invoke(var1.getClass().getMethod("info", String.class), var1, new Object[]{var0});
      } catch (Throwable var2) {
      }
   }

   private static void log(String var0, Throwable var1) {
      try {
         Object var2 = GuiSkin490.invoke(plugin.getClass().getMethod("getLogger"), plugin, new Object[0]);
         GuiSkin490.invoke(var2.getClass().getMethod("warning", String.class), var2, new Object[]{"[TPoD-Core] [233] Fehler bei " + var0 + ": " + var1});
      } catch (Throwable var3) {
      }
   }
}
