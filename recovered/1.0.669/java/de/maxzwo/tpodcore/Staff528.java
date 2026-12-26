package de.maxzwo.tpodcore;

public final class Staff528 {
   private static final float NORMAL_NAME_TRANSLATION = 0.275F;

   static Object c(Object var0, String var1, Object... var2) throws Exception {
      return Settings503.call(var0, var1, var2);
   }

   public static boolean useLabel(Object var0) {
      return var0 == null || !Staff523.active(var0) && !Stream532.active(var0) && (!Settings503.on(var0, "glow") || PlayerSystems479.rank(var0) < 2)
         ? PvpCombat598.glowLabel(false, var0)
         : PvpCombat598.glowLabel(true, var0);
   }

   public static boolean badgesReady(Object var0) {
      return ResourcePack490.enabled() && Boolean.TRUE.equals(ResourcePack490.value("rank-badges", true)) && !ResourcePack490.text("url", "").isBlank();
   }

   public static void position(Object var0, Object var1) throws Exception {
      Object var2 = c(var0, "getTransformation");
      Object var3 = c(var2, "getTranslation");
      c(var3, "set", 0.0F, Stream532.mode(var1) ? 0.225F : 0.275F, 0.0F);
      c(var0, "setTransformation", var2);
   }

   public static void prepare(Object var0) throws Exception {
      if (useLabel(var0)) {
         Staff524.refresh();
         Staff523.label(var0, Staff523.players());
      }
   }

   public static Object call(Object var0, String var1, Object[] var2) throws Exception {
      if (var1.equals("setGlowing") && var2.length == 1) {
         if (Boolean.TRUE.equals(var2[0])) {
            RankBadges490.refresh();
            prepare(var0);
            if (!Boolean.TRUE.equals(c(var0, "isGlowing"))) {
               Staff529.queue(var0);
               return null;
            }
         } else {
            Staff529.cancel(var0);
         }
      }

      return c(var0, var1, var2);
   }

   public static void finish(Object var0, String var1) throws Exception {
      if (var1.equals("glow")) {
         if (!useLabel(var0)) {
            Staff523.removeLabel(Staff523.id(var0));
         }
      }
   }

   public static void install() throws Exception {
      PlayerSystems479.event("org.bukkit.event.player.PlayerJoinEvent", var0 -> {
         try {
            Object var1 = c(var0, "getPlayer");
            c(var1, "setGlowing", false);
            Staff524.refresh();
            RankBadges490.refresh();
            PlayerEffects503.power(var1, "glow", false);
         } catch (Exception var2) {
            PlayerSystems479.error(var2);
         }
      });
   }
}
