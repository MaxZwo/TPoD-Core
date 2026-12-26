package de.maxzwo.tpodcore;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import org.bukkit.entity.Player;

final class RewardDialog576 {
   static final Map<UUID, UUID> sessions = new HashMap<>();

   static void cancel(Player var0, UUID var1) {
      if (sessions.remove(var0.getUniqueId(), var1)) {
         SpecialRewards576.headRequests.remove(var0.getUniqueId());
         SpecialRewards576.fetching.remove(var0.getUniqueId());
      }
   }

   static void open(Player var0, String var1, String var2, int var3, RewardDialog576.Answer var4) throws Exception {
      build(var0, var1, var2, var3, var4, false);
   }

   static void openClosable(Player var0, String var1, String var2, int var3, RewardDialog576.Answer var4) throws Exception {
      build(var0, var1, var2, var3, var4, true);
   }

   static void build(Player var0, String var1, String var2, int var3, RewardDialog576.Answer var4, boolean var5) throws Exception {
      UUID var6 = UUID.randomUUID();
      sessions.put(var0.getUniqueId(), var6);
      Class var7 = Class.forName("io.papermc.paper.registry.data.dialog.action.DialogActionCallback");
      Object var8 = ProxyGuard497.create(
         var7.getClassLoader(),
         new Class[]{var7},
         (var3x, var4x, var5x) -> {
            // $VF: Couldn't be decompiled
            // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
            // java.lang.RuntimeException: invalid constant type: Ljava/io/Serializable; with value TPoD special item dialog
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
            // 05: ldc "accept"
            // 07: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
            // 0a: ifeq 5d
            // 0d: aload 5
            // 0f: bipush 1
            // 10: aaload
            // 11: astore 7
            // 13: aload 7
            // 15: instanceof org/bukkit/entity/Player
            // 18: ifeq 5b
            // 1b: aload 7
            // 1d: checkcast org/bukkit/entity/Player
            // 20: astore 6
            // 22: aload 6
            // 24: invokeinterface org/bukkit/entity/Player.getUniqueId ()Ljava/util/UUID; 1
            // 29: aload 0
            // 2a: invokeinterface org/bukkit/entity/Player.getUniqueId ()Ljava/util/UUID; 1
            // 2f: invokevirtual java/util/UUID.equals (Ljava/lang/Object;)Z
            // 32: ifeq 5b
            // 35: aload 5
            // 37: bipush 0
            // 38: aaload
            // 39: ldc_w "getText"
            // 3c: bipush 1
            // 3d: anewarray 4
            // 40: dup
            // 41: bipush 0
            // 42: ldc "value"
            // 44: aastore
            // 45: invokestatic de/maxzwo/tpodcore/Vote552.call (Ljava/lang/Object;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/Object;
            // 48: checkcast java/lang/String
            // 4b: astore 7
            // 4d: aload 6
            // 4f: aload 1
            // 50: aload 2
            // 51: aload 7
            // 53: invokedynamic run (Lorg/bukkit/entity/Player;Ljava/util/UUID;Lde/maxzwo/tpodcore/RewardDialog576$Answer;Ljava/lang/String;)Lde/maxzwo/tpodcore/SpecialRewards576$Task; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ ()V, de/maxzwo/tpodcore/RewardDialog576.lambda$build$0 (Lorg/bukkit/entity/Player;Ljava/util/UUID;Lde/maxzwo/tpodcore/RewardDialog576$Answer;Ljava/lang/String;)V, ()V ]
            // 58: invokestatic de/maxzwo/tpodcore/SpecialRewards576.later (Lde/maxzwo/tpodcore/SpecialRewards576$Task;)V
            // 5b: aconst_null
            // 5c: areturn
            // 5d: aload 4
            // 5f: invokevirtual java/lang/reflect/Method.getName ()Ljava/lang/String;
            // 62: astore 6
            // 64: bipush -1
            // 65: istore 7
            // 67: aload 6
            // 69: invokevirtual java/lang/String.hashCode ()I
            // 6c: lookupswitch 59 2 -1295482945 45 147696667 28
            // 88: aload 6
            // 8a: ldc_w "hashCode"
            // 8d: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
            // 90: ifeq a7
            // 93: bipush 0
            // 94: istore 7
            // 96: goto a7
            // 99: aload 6
            // 9b: ldc_w "equals"
            // 9e: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
            // a1: ifeq a7
            // a4: bipush 1
            // a5: istore 7
            // a7: iload 7
            // a9: lookupswitch 56 2 0 27 1 37
            // c4: aload 3
            // c5: invokestatic java/lang/System.identityHashCode (Ljava/lang/Object;)I
            // c8: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer;
            // cb: goto e4
            // ce: aload 3
            // cf: aload 5
            // d1: bipush 0
            // d2: aaload
            // d3: if_acmpne da
            // d6: bipush 1
            // d7: goto db
            // da: bipush 0
            // db: invokestatic java/lang/Boolean.valueOf (Z)Ljava/lang/Boolean;
            // de: goto e4
            // e1: ldc_w "TPoD special item dialog"
            // e4: areturn
         }
      );
      Object var9 = Vote552.stat("net.kyori.adventure.text.event.ClickCallback$Options", "builder");
      Vote552.call(var9, "uses", 1);
      Vote552.call(var9, "lifetime", Duration.ofMinutes(5L));
      Object var10 = Vote552.stat("io.papermc.paper.registry.data.dialog.action.DialogAction", "customClick", var8, Vote552.call(var9, "build"));
      Object var11 = Vote552.stat("io.papermc.paper.registry.data.dialog.ActionButton", "create", SpecialRewards576.text("&aBestätigen"), null, 220, var10);
      Object var12 = Vote552.stat(
         "io.papermc.paper.registry.data.dialog.input.DialogInput", "text", "value", 220, SpecialRewards576.text("&fEingabe"), true, var2, var3, null
      );
      Enum var13 = Enum.valueOf((Class<Enum>)Class.forName("io.papermc.paper.registry.data.dialog.DialogBase$DialogAfterAction"), "CLOSE");
      Object var14 = Vote552.stat(
         "io.papermc.paper.registry.data.dialog.DialogBase", "create", SpecialRewards576.text(var1), null, true, false, var13, List.of(), List.of(var12)
      );
      Object var15;
      if (var5) {
         Object var16 = ProxyGuard497.create(
            var7.getClassLoader(),
            new Class[]{var7},
            (var2x, var3x, var4x) -> {
               // $VF: Couldn't be decompiled
               // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
               // java.lang.RuntimeException: invalid constant type: Ljava/io/Serializable; with value TPoD dialog close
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
               // 04: ldc "accept"
               // 06: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
               // 09: ifeq 41
               // 0c: aload 4
               // 0e: bipush 1
               // 0f: aaload
               // 10: astore 6
               // 12: aload 6
               // 14: instanceof org/bukkit/entity/Player
               // 17: ifeq 3f
               // 1a: aload 6
               // 1c: checkcast org/bukkit/entity/Player
               // 1f: astore 5
               // 21: aload 5
               // 23: invokeinterface org/bukkit/entity/Player.getUniqueId ()Ljava/util/UUID; 1
               // 28: aload 0
               // 29: invokeinterface org/bukkit/entity/Player.getUniqueId ()Ljava/util/UUID; 1
               // 2e: invokevirtual java/util/UUID.equals (Ljava/lang/Object;)Z
               // 31: ifeq 3f
               // 34: aload 5
               // 36: aload 1
               // 37: invokedynamic run (Lorg/bukkit/entity/Player;Ljava/util/UUID;)Lde/maxzwo/tpodcore/SpecialRewards576$Task; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ ()V, de/maxzwo/tpodcore/RewardDialog576.lambda$build$2 (Lorg/bukkit/entity/Player;Ljava/util/UUID;)V, ()V ]
               // 3c: invokestatic de/maxzwo/tpodcore/SpecialRewards576.later (Lde/maxzwo/tpodcore/SpecialRewards576$Task;)V
               // 3f: aconst_null
               // 40: areturn
               // 41: aload 3
               // 42: invokevirtual java/lang/reflect/Method.getName ()Ljava/lang/String;
               // 45: astore 5
               // 47: bipush -1
               // 48: istore 6
               // 4a: aload 5
               // 4c: invokevirtual java/lang/String.hashCode ()I
               // 4f: lookupswitch 56 2 -1295482945 42 147696667 25
               // 68: aload 5
               // 6a: ldc_w "hashCode"
               // 6d: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
               // 70: ifeq 87
               // 73: bipush 0
               // 74: istore 6
               // 76: goto 87
               // 79: aload 5
               // 7b: ldc_w "equals"
               // 7e: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
               // 81: ifeq 87
               // 84: bipush 1
               // 85: istore 6
               // 87: iload 6
               // 89: lookupswitch 56 2 0 27 1 37
               // a4: aload 2
               // a5: invokestatic java/lang/System.identityHashCode (Ljava/lang/Object;)I
               // a8: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer;
               // ab: goto c4
               // ae: aload 2
               // af: aload 4
               // b1: bipush 0
               // b2: aaload
               // b3: if_acmpne ba
               // b6: bipush 1
               // b7: goto bb
               // ba: bipush 0
               // bb: invokestatic java/lang/Boolean.valueOf (Z)Ljava/lang/Boolean;
               // be: goto c4
               // c1: ldc_w "TPoD dialog close"
               // c4: areturn
            }
         );
         Object var17 = Vote552.stat("net.kyori.adventure.text.event.ClickCallback$Options", "builder");
         Vote552.call(var17, "uses", 1);
         Vote552.call(var17, "lifetime", Duration.ofMinutes(5L));
         Object var18 = Vote552.stat("io.papermc.paper.registry.data.dialog.action.DialogAction", "customClick", var16, Vote552.call(var17, "build"));
         Object var19 = Vote552.stat("io.papermc.paper.registry.data.dialog.ActionButton", "create", SpecialRewards576.text("&cSchließen"), null, 220, var18);
         var15 = Vote552.stat("io.papermc.paper.registry.data.dialog.type.DialogType", "multiAction", List.of(var11), var19, 1);
      } else {
         var15 = Vote552.stat("io.papermc.paper.registry.data.dialog.type.DialogType", "notice", var11);
      }

      Consumer var20 = var2x -> {
         try {
            Object var3x = Vote552.call(var2x, "empty");
            Vote552.call(var3x, "base", var14);
            Vote552.call(var3x, "type", var15);
         } catch (Exception var4x) {
            throw new IllegalStateException(var4x);
         }
      };
      Vote552.call(var0, "showDialog", Vote552.stat("io.papermc.paper.dialog.Dialog", "create", var20));
   }

   interface Answer {
      void accept(String var1) throws Exception;
   }
}
