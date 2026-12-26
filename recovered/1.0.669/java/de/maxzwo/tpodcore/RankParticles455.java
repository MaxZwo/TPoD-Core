package de.maxzwo.tpodcore;

import java.lang.reflect.Method;

public final class RankParticles455 {
   public static Object spawn(Object var0, String var1, Object[] var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      Class var3 = Class.forName("org.bukkit.Location");
      Class var4 = Class.forName("org.bukkit.Particle");
      Object var5 = GuiSkin490.invoke(var3.getMethod("clone"), var2[1], new Object[0]);
      GuiSkin490.invoke(var3.getMethod("add", double.class, double.class, double.class), var5, new Object[]{0.0, 1.0, 0.0});
      Method var6 = Class.forName("org.bukkit.World")
         .getMethod("spawnParticle", var4, var3, int.class, double.class, double.class, double.class, double.class, Object.class, boolean.class);
      return GuiSkin490.invoke(var6, var0, new Object[]{var2[0], var5, var2[2], var2[3], var2[4], var2[5], var2[6], null, true});
   }
}
