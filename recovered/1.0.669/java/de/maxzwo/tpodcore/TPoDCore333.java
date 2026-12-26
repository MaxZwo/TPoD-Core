package de.maxzwo.tpodcore;

import java.lang.reflect.Method;

public class TPoDCore333 extends TPoDCore332 {
   @Override
   public void onEnable() {
      super.onEnable();
      this.enforceSpawn();
      this.scheduleSpawnEnforce(20L);
      this.scheduleSpawnEnforce(100L);
   }

   private void enforceSpawn() {
      this.enforceSpawnConfig();
      this.enforceLobbyWorldSpawn();
   }

   private void enforceSpawnConfig() {
      try {
         Object var1 = GuiSkin490.invoke(this.getClass().getMethod("getConfig"), this, new Object[0]);
         Method var2 = var1.getClass().getMethod("set", String.class, Object.class);
         GuiSkin490.invoke(var2, var1, new Object[]{"spawn.world", "Lobby"});
         GuiSkin490.invoke(var2, var1, new Object[]{"spawn.x", 0.5});
         GuiSkin490.invoke(var2, var1, new Object[]{"spawn.y", 64.0});
         GuiSkin490.invoke(var2, var1, new Object[]{"spawn.z", 0.5});
         GuiSkin490.invoke(var2, var1, new Object[]{"spawn.yaw", 0.0});
         GuiSkin490.invoke(var2, var1, new Object[]{"spawn.pitch", 0.0});
         GuiSkin490.invoke(this.getClass().getMethod("saveConfig"), this, new Object[0]);
      } catch (Throwable var3) {
      }
   }

   private void enforceLobbyWorldSpawn() {
      try {
         Class var1 = Class.forName("org.bukkit.Bukkit");
         Object var2 = GuiSkin490.invoke(var1.getMethod("getWorld", String.class), null, new Object[]{"Lobby"});
         if (var2 == null) {
            return;
         }

         try {
            Method var3 = var2.getClass().getMethod("setSpawnLocation", int.class, int.class, int.class, float.class);
            GuiSkin490.invoke(var3, var2, new Object[]{0, 64, 0, 0.0F});
         } catch (NoSuchMethodException var5) {
            Method var4 = var2.getClass().getMethod("setSpawnLocation", int.class, int.class, int.class);
            GuiSkin490.invoke(var4, var2, new Object[]{0, 64, 0});
         }
      } catch (Throwable var6) {
      }
   }

   private void scheduleSpawnEnforce(long var1) {
      try {
         Class var3 = Class.forName("org.bukkit.Bukkit");
         Object var4 = GuiSkin490.invoke(var3.getMethod("getScheduler"), null, new Object[0]);
         Runnable var5 = this::enforceSpawn;

         for (Method var9 : var4.getClass().getMethods()) {
            if (var9.getName().equals("runTaskLater") && var9.getParameterCount() == 3) {
               Class[] var10 = var9.getParameterTypes();
               if (Runnable.class.isAssignableFrom(var10[1]) && var10[2] == long.class && var10[0].isInstance(this)) {
                  GuiSkin490.invoke(var9, var4, new Object[]{this, var5, var1});
                  return;
               }
            }
         }
      } catch (Throwable var11) {
      }
   }
}
