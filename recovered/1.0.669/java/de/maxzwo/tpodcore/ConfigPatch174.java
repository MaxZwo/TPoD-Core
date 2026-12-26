package de.maxzwo.tpodcore;

import java.util.List;

public final class ConfigPatch174 {
   private ConfigPatch174() {
   }

   public static void start(Object var0) {
      try {
         Object var1 = Reflect168.config(var0);
         if (var1 == null) {
            return;
         }

         boolean var2 = bool(Reflect168.call(var1, "getBoolean", "internal.migrations.1_0_174"));
         if (var2) {
            return;
         }

         for (String var4 : List.of("commands.tpa.buttons", "commands.tpahere.buttons")) {
            set(var1, var4 + ".prefix", "  &8» ");
            set(var1, var4 + ".gap", " ");
            set(var1, var4 + ".left-bracket", "&8<&a");
            set(var1, var4 + ".left-deny-bracket", "&8<&c");
            set(var1, var4 + ".right-bracket", "&8>");
            set(var1, var4 + ".accept-text", "&aANNEHMEN");
            set(var1, var4 + ".deny-text", "&cABLEHNEN");
            set(var1, var4 + ".fallback", "  &8» &8<&aANNEHMEN&8> &8<&cABLEHNEN&8>");
         }

         set(var1, "cmi-replacement.tpa.warmup-seconds", 0);
         set(var1, "cmi-replacement.tpa.cancel-on-move", false);
         set(var1, "commands.tpaccept.messages.warmup", "");
         set(var1, "lobby-showcases.beacon-stand-y-offset", -1.84375);
         set(var1, "lobby-showcases.glass-stand-y-offset", -1.21875);
         set(var1, "config-version", 33);
         set(var1, "internal.migrations.1_0_174", true);
         Reflect168.call(var0, "saveConfig");
         CoreSystems168.log("[174] Config-Migration angewendet (TPA sofort + Rangfarben/Buttons, Vitrinen +2.5 Pixel).");
      } catch (Throwable var5) {
         CoreSystems168.log("[174] Config-Migration Fehler: " + CoreSystems168.root(var5));
      }
   }

   private static void set(Object var0, String var1, Object var2) throws Exception {
      Reflect168.call(var0, "set", var1, var2);
   }

   private static boolean bool(Object var0) {
      return var0 instanceof Boolean var1 && var1;
   }
}
