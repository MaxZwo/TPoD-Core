package de.maxzwo.tpodcore;

import java.lang.reflect.Method;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;

public final class RtpPlaceholderBridge extends PlaceholderExpansion {
   private final Object plugin;

   public RtpPlaceholderBridge(Object var1) {
      this.plugin = var1;
   }

   public String getIdentifier() {
      return "rtpsystem";
   }

   public String getAuthor() {
      return "Zwoyczyk";
   }

   public String getVersion() {
      return "1.0.226";
   }

   public boolean persist() {
      return true;
   }

   public boolean canRegister() {
      return true;
   }

   public String onRequest(OfflinePlayer var1, String var2) {
      if (var2 == null) {
         return null;
      } else if (eq(var2, "reset") || eq(var2, "reset_time")) {
         return this.getResetTime();
      } else if (eq(var2, "players") || eq(var2, "farmwelt_players")) {
         return this.getFarmworldPlayersText();
      } else if (eq(var2, "tab_players") || eq(var2, "tab_farmwelt")) {
         return String.valueOf(this.getFarmworldPlayerCount());
      } else if (eq(var2, "tab_builder_welt")) {
         return String.valueOf(this.countWorlds("Builder_Welt"));
      } else if (eq(var2, "tab_cbbig")) {
         return String.valueOf(this.countWorlds("CBBIG"));
      } else if (eq(var2, "tab_cbsmall")) {
         return String.valueOf(this.countWorlds("CBSMALL"));
      } else if (eq(var2, "tab_lobby") || eq(var2, "tab_ikea")) {
         return String.valueOf(this.countWorlds("Lobby", "lobby", "Ikea", "ikea"));
      } else if (eq(var2, "tab_pvp")) {
         return String.valueOf(this.countWorlds("PVP", "pvp"));
      } else if (eq(var2, "tab_world")) {
         return String.valueOf(this.countWorlds("world", "world_nether", "world_the_end"));
      } else if (eq(var2, "tab_world_overworld")) {
         return String.valueOf(this.countWorlds("world"));
      } else if (eq(var2, "tab_world_nether")) {
         return String.valueOf(this.countWorlds("world_nether"));
      } else {
         return eq(var2, "tab_world_end") ? String.valueOf(this.countWorlds("world_the_end")) : null;
      }
   }

   private static boolean eq(String var0, String var1) {
      return var0.equalsIgnoreCase(var1);
   }

   private String getFarmworldPlayersText() {
      int var1 = this.getFarmworldPlayerCount();
      return var1 == 1 ? "1 Spieler" : var1 + " Spieler";
   }

   private int getFarmworldPlayerCount() {
      HashSet var1 = new HashSet();

      for (String var5 : new String[]{"worlds.overworld", "worlds.nether", "worlds.end"}) {
         for (Object var7 : this.getMapList(var5)) {
            if (var7 instanceof Map var8) {
               Object var9 = var8.get("world");
               if (var9 != null) {
                  this.addPlayers(var1, String.valueOf(var9));
               }
            }
         }
      }

      return var1.size();
   }

   private int countWorlds(String... var1) {
      HashSet var2 = new HashSet();

      for (String var6 : var1) {
         this.addPlayers(var2, var6);
      }

      return var2.size();
   }

   private void addPlayers(Set<UUID> var1, String var2) {
      try {
         Object var3 = call(this.plugin, "getServer");
         Object var4 = call(var3, "getWorld", var2);
         if (var4 == null) {
            return;
         }

         Object var5 = call(var4, "getPlayers");
         if (!(var5 instanceof Iterable)) {
            return;
         }

         for (Object var8 : (Iterable)var5) {
            if (call(var8, "getUniqueId") instanceof UUID var10) {
               var1.add(var10);
            }
         }
      } catch (Throwable var11) {
      }
   }

   private List<?> getMapList(String var1) {
      try {
         Object var2 = call(this.plugin, "getConfig");
         if (call(var2, "getMapList", var1) instanceof List var4) {
            return var4;
         }
      } catch (Throwable var5) {
      }

      return Collections.emptyList();
   }

   private int getInt(String var1, int var2) {
      try {
         Object var3 = call(this.plugin, "getConfig");
         if (call(var3, "getInt", var1, var2) instanceof Number var5) {
            return var5.intValue();
         }
      } catch (Throwable var6) {
      }

      return var2;
   }

   private String getResetTime() {
      LocalDateTime var1 = LocalDateTime.now();
      int var2 = Math.max(1, Math.min(28, this.getInt("farmworld.reset.day", 1)));
      int var3 = Math.max(0, Math.min(23, this.getInt("farmworld.reset.hour", 23)));
      int var4 = Math.max(0, Math.min(59, this.getInt("farmworld.reset.minute", 59)));
      YearMonth var5 = YearMonth.from(var1);
      LocalDateTime var6 = var5.atDay(Math.min(var2, var5.lengthOfMonth())).atTime(var3, var4);
      if (!var6.isAfter(var1)) {
         var5 = var5.plusMonths(1L);
         var6 = var5.atDay(Math.min(var2, var5.lengthOfMonth())).atTime(var3, var4);
      }

      long var7 = Math.max(0L, Duration.between(var1, var6).toMinutes());
      long var9 = var7 / 1440L;
      long var11 = var7 % 1440L;
      long var13 = var11 / 60L;
      long var15 = var11 % 60L;
      return var7 >= 1440L
         ? var9 + (var9 == 1L ? " Tag" : " Tage") + " " + var13 + (var13 == 1L ? " Stunde" : " Stunden")
         : var13 + (var13 == 1L ? " Stunde" : " Stunden") + " " + var15 + (var15 == 1L ? " Minute" : " Minuten");
   }

   private static Object call(Object var0, String var1, Object... var2) throws Exception {
      var2 = FriendChat482.before(var0, var1, var2);
      if (var0 == null) {
         return null;
      }

      Method var3 = null;

      label41:
      for (Method var7 : var0.getClass().getMethods()) {
         if (var7.getName().equals(var1) && var7.getParameterCount() == var2.length) {
            Class[] var8 = var7.getParameterTypes();

            for (int var9 = 0; var9 < var8.length; var9++) {
               if (var2[var9] != null) {
                  Class var10 = wrap(var8[var9]);
                  if (!var10.isInstance(var2[var9])) {
                     continue label41;
                  }
               }
            }

            var3 = var7;
            break;
         }
      }

      if (var3 == null) {
         throw new NoSuchMethodException(var0.getClass().getName() + "." + var1);
      } else {
         return GuiSkin490.invoke(var3, var0, var2);
      }
   }

   private static Class<?> wrap(Class<?> var0) {
      if (!var0.isPrimitive()) {
         return var0;
      } else if (var0 == int.class) {
         return Integer.class;
      } else if (var0 == long.class) {
         return Long.class;
      } else if (var0 == boolean.class) {
         return Boolean.class;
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
}
