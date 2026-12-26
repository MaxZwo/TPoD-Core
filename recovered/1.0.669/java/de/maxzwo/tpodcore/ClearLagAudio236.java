package de.maxzwo.tpodcore;

public final class ClearLagAudio236 {
   private static final String SOUND = "BLOCK_NOTE_BLOCK_CHIME";

   private ClearLagAudio236() {
   }

   public static void start(Object var0) {
      ClearLagSoundCompat234.play(var0, "BLOCK_NOTE_BLOCK_CHIME", 1.0F, 1.2F);
   }

   public static void countdown(Object var0, int var1) {
      float var2;
      switch (var1) {
         case 1:
            var2 = 1.7F;
            break;
         case 2:
            var2 = 1.5F;
            break;
         case 3:
            var2 = 1.3F;
            break;
         case 4:
            var2 = 1.1F;
            break;
         case 5:
            var2 = 0.9F;
            break;
         default:
            return;
      }

      ClearLagSoundCompat234.play(var0, "BLOCK_NOTE_BLOCK_CHIME", 1.0F, var2);
   }

   public static void finish(Object var0) {
      ClearLagSoundCompat234.play(var0, "BLOCK_NOTE_BLOCK_CHIME", 1.0F, 1.6F);

      try {
         SchedulerCompat.runTaskLater(var0, () -> ClearLagSoundCompat234.play(var0, "BLOCK_NOTE_BLOCK_CHIME", 1.0F, 2.0F), 3L);
      } catch (Throwable var2) {
         ClearLagSoundCompat234.play(var0, "BLOCK_NOTE_BLOCK_CHIME", 1.0F, 2.0F);
      }
   }
}
