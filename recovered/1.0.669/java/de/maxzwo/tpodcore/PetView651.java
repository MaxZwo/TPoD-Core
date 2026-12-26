package de.maxzwo.tpodcore;

final class PetView651 {
   static float offset(String var0) {
      return var0.equals("mr_blop") ? -90.0F : 0.0F;
   }

   static float logicalYaw(PetVisual608.Body var0) {
      return var0.item.getLocation().getYaw() - offset(var0.id);
   }
}
