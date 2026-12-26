package de.maxzwo.tpodcore;

import org.bukkit.entity.Player;

final class PetSounds609 {
   static boolean recorded(Player var0) {
      return MenuSkin557.active(var0);
   }

   static void click(Player var0) {
      if (recorded(var0)) {
         var0.playSound(var0.getLocation(), "tpod:pet.click", 0.35F, 1.0F);
      } else {
         var0.playSound(var0.getLocation(), "ui.button.click", 0.35F, 0.8F);
      }
   }

   static void favorite(Player var0, boolean var1) {
      if (recorded(var0)) {
         var0.playSound(var0.getLocation(), var1 ? "tpod:pet.favorite_on" : "tpod:pet.favorite_off", 0.035F, 1.0F);
      } else {
         var0.playSound(var0.getLocation(), "block.note_block.harp", 0.12F, var1 ? 1.2F : 0.9F);
      }
   }

   static void toggle(Player var0, boolean var1, boolean var2) {
      if (!var1) {
         var0.playSound(var0.getLocation(), "block.fire.extinguish", 0.65F, 1.0F);
      } else {
         if (recorded(var0)) {
            var0.playSound(
               var0.getLocation(), var2 ? "tpod:pet.transform" : (var1 ? "tpod:pet.favorite_off" : "tpod:pet.favorite_on"), var2 ? 0.045F : 0.035F, 1.0F
            );
         } else {
            var0.playSound(var0.getLocation(), "block.note_block.harp", 0.12F, var1 ? 1.1F : 0.9F);
         }
      }
   }
}
