package de.maxzwo.tpodcore;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import org.bukkit.entity.Player;

final class VitrineDialog582 {
   static void open(Player var0, Showcases582.Case var1) throws Exception {
      if (Showcases582.allowed(var0, var1)) {
         UUID var2 = UUID.randomUUID();
         RewardDialog576.sessions.put(var0.getUniqueId(), var2);
         Class var3 = Class.forName("io.papermc.paper.registry.data.dialog.action.DialogActionCallback");
         Object var4 = Vote552.stat("net.kyori.adventure.text.event.ClickCallback$Options", "builder");
         Vote552.call(var4, "uses", 1);
         Vote552.call(var4, "lifetime", Duration.ofMinutes(5L));
         Object var5 = Vote552.call(var4, "build");
         ArrayList var6 = new ArrayList();

         for (boolean var10 : new boolean[]{false, true}) {
            Object var11 = ProxyGuard497.create(
               var3.getClassLoader(),
               new Class[]{var3},
               (var4x, var5x, var6x) -> {
                  // $VF: Couldn't be decompiled
                  // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
                  // java.lang.RuntimeException: invalid constant type: Ljava/io/Serializable; with value TPoD Vitrine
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
                  // 00: aload 5
                  // 02: invokevirtual java/lang/reflect/Method.getName ()Ljava/lang/String;
                  // 05: ldc "accept"
                  // 07: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
                  // 0a: ifeq 75
                  // 0d: aload 6
                  // 0f: bipush 1
                  // 10: aaload
                  // 11: astore 8
                  // 13: aload 8
                  // 15: instanceof org/bukkit/entity/Player
                  // 18: ifeq 73
                  // 1b: aload 8
                  // 1d: checkcast org/bukkit/entity/Player
                  // 20: astore 7
                  // 22: aload 7
                  // 24: invokeinterface org/bukkit/entity/Player.getUniqueId ()Ljava/util/UUID; 1
                  // 29: aload 0
                  // 2a: invokeinterface org/bukkit/entity/Player.getUniqueId ()Ljava/util/UUID; 1
                  // 2f: invokevirtual java/util/UUID.equals (Ljava/lang/Object;)Z
                  // 32: ifeq 73
                  // 35: aload 6
                  // 37: bipush 0
                  // 38: aaload
                  // 39: ldc "getText"
                  // 3b: bipush 1
                  // 3c: anewarray 4
                  // 3f: dup
                  // 40: bipush 0
                  // 41: ldc "description"
                  // 43: aastore
                  // 44: invokestatic de/maxzwo/tpodcore/Vote552.call (Ljava/lang/Object;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/Object;
                  // 47: checkcast java/lang/String
                  // 4a: astore 8
                  // 4c: aload 6
                  // 4e: bipush 0
                  // 4f: aaload
                  // 50: ldc "getBoolean"
                  // 52: bipush 1
                  // 53: anewarray 4
                  // 56: dup
                  // 57: bipush 0
                  // 58: ldc "label"
                  // 5a: aastore
                  // 5b: invokestatic de/maxzwo/tpodcore/Vote552.call (Ljava/lang/Object;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/Object;
                  // 5e: checkcast java/lang/Boolean
                  // 61: astore 9
                  // 63: aload 0
                  // 64: aload 1
                  // 65: aload 2
                  // 66: iload 3
                  // 67: aload 8
                  // 69: aload 9
                  // 6b: invokedynamic run (Lorg/bukkit/entity/Player;Ljava/util/UUID;Lde/maxzwo/tpodcore/Showcases582$Case;ZLjava/lang/String;Ljava/lang/Boolean;)Lde/maxzwo/tpodcore/SpecialRewards576$Task; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ ()V, de/maxzwo/tpodcore/VitrineDialog582.lambda$open$1 (Lorg/bukkit/entity/Player;Ljava/util/UUID;Lde/maxzwo/tpodcore/Showcases582$Case;ZLjava/lang/String;Ljava/lang/Boolean;)V, ()V ]
                  // 70: invokestatic de/maxzwo/tpodcore/SpecialRewards576.later (Lde/maxzwo/tpodcore/SpecialRewards576$Task;)V
                  // 73: aconst_null
                  // 74: areturn
                  // 75: aload 5
                  // 77: invokevirtual java/lang/reflect/Method.getName ()Ljava/lang/String;
                  // 7a: astore 7
                  // 7c: bipush -1
                  // 7d: istore 8
                  // 7f: aload 7
                  // 81: invokevirtual java/lang/String.hashCode ()I
                  // 84: lookupswitch 59 2 -1295482945 45 147696667 28
                  // a0: aload 7
                  // a2: ldc_w "hashCode"
                  // a5: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
                  // a8: ifeq bf
                  // ab: bipush 0
                  // ac: istore 8
                  // ae: goto bf
                  // b1: aload 7
                  // b3: ldc_w "equals"
                  // b6: invokevirtual java/lang/String.equals (Ljava/lang/Object;)Z
                  // b9: ifeq bf
                  // bc: bipush 1
                  // bd: istore 8
                  // bf: iload 8
                  // c1: lookupswitch 58 2 0 27 1 38
                  // dc: aload 4
                  // de: invokestatic java/lang/System.identityHashCode (Ljava/lang/Object;)I
                  // e1: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer;
                  // e4: goto fe
                  // e7: aload 4
                  // e9: aload 6
                  // eb: bipush 0
                  // ec: aaload
                  // ed: if_acmpne f4
                  // f0: bipush 1
                  // f1: goto f5
                  // f4: bipush 0
                  // f5: invokestatic java/lang/Boolean.valueOf (Z)Ljava/lang/Boolean;
                  // f8: goto fe
                  // fb: ldc_w "TPoD Vitrine"
                  // fe: areturn
               }
            );
            Object var12 = Vote552.stat("io.papermc.paper.registry.data.dialog.action.DialogAction", "customClick", var11, var5);
            var6.add(
               Vote552.stat(
                  "io.papermc.paper.registry.data.dialog.ActionButton",
                  "create",
                  SpecialRewards576.text(var10 ? "&cVitrine aufheben" : "&aSpeichern"),
                  null,
                  150,
                  var12
               )
            );
         }

         Object var14 = Vote552.stat(
            "io.papermc.paper.registry.data.dialog.input.DialogInput",
            "bool",
            "label",
            SpecialRewards576.text("&fHologramm anzeigen"),
            var1.label,
            "true",
            "false"
         );
         Object var15 = Vote552.stat("io.papermc.paper.registry.data.dialog.input.TextDialogInput$MultilineOptions", "create", null, 200);
         Object var16 = Vote552.stat(
            "io.papermc.paper.registry.data.dialog.input.DialogInput",
            "text",
            "description",
            300,
            SpecialRewards576.text("&fVitrine Beschreibung"),
            true,
            var1.description,
            600,
            var15
         );
         Enum var17 = Enum.valueOf((Class<Enum>)Class.forName("io.papermc.paper.registry.data.dialog.DialogBase$DialogAfterAction"), "CLOSE");
         Object var18 = Vote552.stat(
            "io.papermc.paper.registry.data.dialog.DialogBase",
            "create",
            SpecialRewards576.text("&eVitrine Einstellungen"),
            null,
            true,
            false,
            var17,
            List.of(),
            List.of(var14, var16)
         );
         Object var19 = Vote552.stat("io.papermc.paper.registry.data.dialog.type.DialogType", "multiAction", var6, null, 2);
         Consumer var13 = var2x -> {
            try {
               Object var3x = Vote552.call(var2x, "empty");
               Vote552.call(var3x, "base", var18);
               Vote552.call(var3x, "type", var19);
            } catch (Exception var4x) {
               throw new IllegalStateException(var4x);
            }
         };
         Vote552.call(var0, "showDialog", Vote552.stat("io.papermc.paper.dialog.Dialog", "create", var13));
      }
   }
}
