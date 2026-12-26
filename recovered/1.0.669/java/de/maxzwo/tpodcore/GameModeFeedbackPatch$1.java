package de.maxzwo.tpodcore;

import org.bukkit.GameMode;

// $VF: synthetic class
class GameModeFeedbackPatch$1 {
   static {
      try {
         $SwitchMap$org$bukkit$GameMode[GameMode.CREATIVE.ordinal()] = 1;
      } catch (NoSuchFieldError var3) {
      }

      try {
         $SwitchMap$org$bukkit$GameMode[GameMode.ADVENTURE.ordinal()] = 2;
      } catch (NoSuchFieldError var2) {
      }

      try {
         $SwitchMap$org$bukkit$GameMode[GameMode.SPECTATOR.ordinal()] = 3;
      } catch (NoSuchFieldError var1) {
      }
   }
}
