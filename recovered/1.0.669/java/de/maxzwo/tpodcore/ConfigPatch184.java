package de.maxzwo.tpodcore;

public final class ConfigPatch184 {
   private ConfigPatch184() {
   }

   public static synchronized void start(Object var0) throws Exception {
      Object var1 = Reflect168.call(var0, "getConfig");
      set(var1, "commands.tpa.messages.denied-sender", "%prefix% %target% &ehat deine Teleportanfrage &eabgelehnt&e.");
      set(var1, "commands.tpa.messages.denied-target", "%prefix% &eDu hast die Teleportanfrage von %player% &eabgelehnt&e.");
      set(var1, "commands.tpahere.messages.denied-sender", "%prefix% %target% &ehat deine Teleportanfrage &eabgelehnt&e.");
      set(var1, "commands.tpahere.messages.denied-target", "%prefix% &eDu hast die Teleportanfrage von %player% &eabgelehnt&e.");
      set(var1, "commands.tpa.messages.accepted-sender", "%prefix% %target% &ehat deine Teleportanfrage &eangenommen&e.");
      set(var1, "commands.tpa.messages.accepted-target", "%prefix% &eDu hast die Teleportanfrage von %player% &eangenommen&e.");
      set(var1, "commands.tpahere.messages.accepted-sender", "%prefix% %target% &ehat deine Teleportanfrage &eangenommen&e.");
      set(var1, "commands.tpahere.messages.accepted-target", "%prefix% &eDu hast die Teleportanfrage von %player% &eangenommen&e.");

      try {
         Reflect168.call(var0, "saveConfig");
      } catch (Throwable var3) {
      }
   }

   private static void set(Object var0, String var1, Object var2) throws Exception {
      Reflect168.call(var0, "set", var1, var2);
   }
}
