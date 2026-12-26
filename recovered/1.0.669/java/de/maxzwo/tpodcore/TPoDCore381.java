package de.maxzwo.tpodcore;

public class TPoDCore381 extends TPoDCore367 {
   @Override
   public void onEnable() {
      super.onEnable();
      WorldGuardQuietPatch.install(this);
   }
}
