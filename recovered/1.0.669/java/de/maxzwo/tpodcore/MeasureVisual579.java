package de.maxzwo.tpodcore;

import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

final class MeasureVisual579 {
   static SelectionVisualizer332 renderer;
   static final Map<UUID, Long> expires = new HashMap<>();
   static Constructor<?> boundsCtor;
   static Constructor<?> visualCtor;
   static Method createLabels;
   static Method removeVisual;
   static Method draw;
   static Field labels;
   static final Map<UUID, Object> active = new HashMap<>();
   static final Map<UUID, List<Integer>> positions = new HashMap<>();

   static void setup() throws ReflectiveOperationException {
      if (renderer == null) {
         renderer = new SelectionVisualizer332(BeginnerSystems577.owner);
         Class var0 = Class.forName("de.maxzwo.tpodcore.SelectionVisualizer332$Bounds");
         Class var1 = Class.forName("de.maxzwo.tpodcore.SelectionVisualizer332$Visual");
         boundsCtor = var0.getDeclaredConstructor(World.class, int.class, int.class, int.class, int.class, int.class, int.class);
         visualCtor = var1.getDeclaredConstructor(SelectionVisualizer332.class, var0);
         createLabels = var1.getDeclaredMethod("createLabels", Player.class);
         removeVisual = var1.getDeclaredMethod("remove");
         draw = SelectionVisualizer332.class.getDeclaredMethod("draw", Player.class, var0);
         labels = var1.getDeclaredField("labels");

         for (AccessibleObject var3 : List.of(boundsCtor, visualCtor, createLabels, removeVisual, draw, labels)) {
            var3.setAccessible(true);
         }
      }
   }

   static void touch(Player var0) {
      expires.put(var0.getUniqueId(), System.currentTimeMillis() + 150000L);
   }

   static void show(Player var0, Location var1, Location var2) {
      if (expires.getOrDefault(var0.getUniqueId(), 0L) <= System.currentTimeMillis()) {
         clear(var0.getUniqueId());
         BeginnerSystems577.measures.remove(var0.getUniqueId());
      } else if (var1 != null && var2 != null && var1.getWorld() == var2.getWorld() && var1.getWorld() == var0.getWorld()) {
         try {
            setup();
            List var3 = List.of(
               var1.getWorld().getUID().hashCode(),
               Math.min(var1.getBlockX(), var2.getBlockX()),
               Math.min(var1.getBlockY(), var2.getBlockY()),
               Math.min(var1.getBlockZ(), var2.getBlockZ()),
               Math.max(var1.getBlockX(), var2.getBlockX()),
               Math.max(var1.getBlockY(), var2.getBlockY()),
               Math.max(var1.getBlockZ(), var2.getBlockZ())
            );
            Object var4 = boundsCtor.newInstance(var1.getWorld(), var3.get(1), var3.get(2), var3.get(3), var3.get(4), var3.get(5), var3.get(6));
            if (!var3.equals(positions.get(var0.getUniqueId()))) {
               long var5 = expires.getOrDefault(var0.getUniqueId(), System.currentTimeMillis() + 150000L);
               clear(var0.getUniqueId());
               expires.put(var0.getUniqueId(), var5);
               Object var7 = visualCtor.newInstance(renderer, var4);
               active.put(var0.getUniqueId(), var7);
               positions.put(var0.getUniqueId(), var3);
               createLabels.invoke(var7, var0);

               for (Object var9 : (List)labels.get(var7)) {
                  Entity var10 = (Entity)var9;
                  var10.setPersistent(false);
                  var10.setVisibleByDefault(false);
                  var0.showEntity(BeginnerSystems577.owner, var10);
               }
            }

            draw.invoke(renderer, var0, var4);
         } catch (ReflectiveOperationException var11) {
            clear(var0.getUniqueId());
            throw new IllegalStateException("Maßband-Auswahl konnte nicht dargestellt werden", var11);
         }
      } else {
         clear(var0.getUniqueId());
      }
   }

   static void clear(UUID var0) {
      Object var1 = active.remove(var0);
      positions.remove(var0);
      expires.remove(var0);
      if (var1 != null) {
         try {
            removeVisual.invoke(var1);
         } catch (ReflectiveOperationException var3) {
            throw new IllegalStateException(var3);
         }
      }
   }

   static void close() {
      for (UUID var1 : new ArrayList<>(active.keySet())) {
         clear(var1);
      }

      renderer = null;
   }
}
