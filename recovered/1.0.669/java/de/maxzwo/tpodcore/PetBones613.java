package de.maxzwo.tpodcore;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.logging.Level;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.entity.ItemDisplay.ItemDisplayTransform;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;

final class PetBones613 {
   static final Map<String, List<PetBones613.Bone>> specs = new HashMap<>();
   static boolean loaded;

   static void load() {
      if (!loaded) {
         loaded = true;

         try (InputStream var0 = PetVisual608.plugin.getResource("pets613-bones.json")) {
            JsonObject var1 = JsonParser.parseReader(new InputStreamReader(var0, StandardCharsets.UTF_8)).getAsJsonObject();

            for (Entry var3 : var1.entrySet()) {
               ArrayList var4 = new ArrayList();

               for (JsonElement var6 : ((JsonElement)var3.getValue()).getAsJsonArray()) {
                  JsonArray var7 = var6.getAsJsonArray();
                  var4.add(
                     new PetBones613.Bone(
                        var7.get(0).getAsFloat(),
                        var7.get(1).getAsFloat(),
                        var7.get(2).getAsFloat(),
                        var7.get(3).getAsFloat(),
                        var7.get(4).getAsFloat(),
                        var7.get(5).getAsFloat(),
                        var7.size() > 6 ? var7.get(6).getAsString() : "z",
                        var7.size() > 7 && var7.get(7).getAsBoolean()
                     )
                  );
               }

               specs.put((String)var3.getKey(), var4);
            }
         } catch (Exception var10) {
            PetVisual608.plugin.getLogger().log(Level.WARNING, "Haustier-Modellteile", var10);
         }
      }
   }

   static ItemStack model(String var0) {
      ItemStack var1 = new ItemStack(Material.PAPER);
      ItemMeta var2 = var1.getItemMeta();
      var2.setItemModel(NamespacedKey.minecraft("tpod/pet_bones/" + var0));
      var1.setItemMeta(var2);
      return var1;
   }

   static String modelBase(PetVisual608.Body var0) {
      return var0.id.equals("mini_me") ? "mini_me/" + (var0.skin.isEmpty() ? "steve" : var0.skin) : var0.id;
   }

   static void create(Player var0, PetVisual608.Body var1, Location var2) {
      load();
      if (var1.id.equals("mini_me") && MiniFrames633.enabled()) {
         var1.wholeMini = true;
         MiniFrames633.position(var1);
      } else if (specs.containsKey(var1.id) && (var1.skin.isEmpty() || var1.id.equals("mini_me"))) {
         try {
            label73: {
               try (InputStream var3 = PetVisual608.plugin.getResource("menus557-pack.sha1")) {
                  String var4 = new String(var3.readAllBytes(), StandardCharsets.UTF_8).trim();
                  if (PetVisual608.plugin.getConfig().getString("resource-pack.sha1", "").equalsIgnoreCase(var4)) {
                     break label73;
                  }
               }

               return;
            }
         } catch (Exception var8) {
            return;
         }

         var1.item.setItemStack(model(modelBase(var1) + "/body"));
         var1.item.setTeleportDuration(2);

         for (int var9 = 0; var9 < specs.get(var1.id).size(); var9++) {
            int var10 = var9;
            ItemDisplay var5 = (ItemDisplay)var2.getWorld().spawn(var2, ItemDisplay.class, var2x -> {
               var2x.setPersistent(false);
               var2x.setInvulnerable(true);
               var2x.setGravity(false);
               var2x.setItemStack(model(modelBase(var1) + "/" + var10));
               var2x.setItemDisplayTransform(ItemDisplayTransform.NONE);
               var2x.setTeleportDuration(2);
               var2x.setInterpolationDuration(2);
               var2x.setViewRange(1.0F);
               var2x.addScoreboardTag("tpod_pet608");
            });
            var1.bones.add(var5);
         }

         position(var1, var2);
      }
   }

   static Transformation pose(Pets608.Pet var0, boolean var1, PetBones613.Bone var2, double var3) {
      return pose(var0, var1, var2, var3, 1.0);
   }

   static Transformation pose(Pets608.Pet var0, boolean var1, PetBones613.Bone var2, double var3, double var5) {
      float var7 = PetVisual608.scale(var0, var1);
      Vector3f var8 = new Vector3f((8.0F - var2.x) / 16.0F, (var2.y - 8.0F) / 16.0F, (8.0F - var2.z) / 16.0F);
      float var9 = (float)(Math.sin(var3 * var2.frequency) * var2.amplitude * var2.sign * var5 * (var2.axis.equals("y") ? 1 : -1));
      Quaternionf var10 = new Quaternionf();
      if (var2.axis.equals("x")) {
         var10.rotateX(var9);
      } else if (var2.axis.equals("y")) {
         var10.rotateY(var9);
      } else {
         var10.rotateZ(var9);
      }

      Vector3f var11 = new Vector3f(var8)
         .sub(var10.transform(new Vector3f(var8)))
         .mul(var7)
         .add((var0.cx() - 8.0F) / 16.0F * var7, (8.0F - var0.minY()) / 16.0F * var7, (var0.cz() - 8.0F) / 16.0F * var7);
      return new Transformation(var11, var10, new Vector3f(var7), new Quaternionf());
   }

   static void position(PetVisual608.Body var0, Location var1) {
      if (var0.wholeMini) {
         MiniFrames633.position(var0);
      } else if (!var0.bones.isEmpty()) {
         Pets608.Pet var2 = Pets608.pets.get(var0.id);
         List var3 = specs.get(var0.id);

         for (int var4 = 0; var4 < var0.bones.size(); var4++) {
            ItemDisplay var5 = var0.bones.get(var4);
            Location var6 = var1.clone();
            if (var0.id.equals("flying_jack")) {
               var6.setPitch(12.0F);
            }

            var5.teleport(var6);
            var5.setInterpolationDelay(0);
            PetBones613.Bone var7 = (PetBones613.Bone)var3.get(var4);
            double var8 = var7.walking ? var0.walkPhase / var7.frequency : (PetVisual608.time - var0.started) / 20.0;
            if (var0.id.equals("mini_me") && (var4 == 4 || var0.seatBlend > 0.0)) {
               double var10 = var4 == 4 ? var0.headPitch : (var4 >= 2 ? (Math.PI / 2) * var0.seatBlend : 0.2 * var0.seatBlend);
               PetBones613.Bone var12 = new PetBones613.Bone(var7.x, var7.y, var7.z, 1.0F, (float)var10, 1.0F, "x", false);
               var5.setTransformation(pose(var2, var0.morph, var12, -Math.PI / 2, 1.0));
            } else {
               var5.setTransformation(pose(var2, var0.morph, var7, var8, (var7.walking ? var0.walkWeight : 1.0) * PetMotion637.gain(var0, var4)));
            }
         }
      }
   }

   record Bone(float x, float y, float z, float sign, float amplitude, float frequency, String axis, boolean walking) {
   }
}
