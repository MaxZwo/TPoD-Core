package de.maxzwo.tpodcore;

public final class WorldAlias {
   private WorldAlias() {
   }

   public static String display(String var0) {
      if (var0 == null) {
         return Presentation606.worldName("");
      }

      switch (var0) {
         case "Lobby":
            return Presentation606.worldName("Spawn");
         case "PVP":
            return Presentation606.worldName("PVP");
         case "CBSMALL":
            return Presentation606.worldName("Plot Aqua Klein");
         case "CBBIG":
            return Presentation606.worldName("Plot Aqua Groß");
         case "Farmwelt":
         case "Farmwelt_nether":
         case "Farmwelt_the_end":
            return Presentation606.worldName("Farmwelt");
         case "Ikea":
            return Presentation606.worldName("Spawn");
         case "SurvivalWelt":
            return Presentation606.worldName("Survival");
         case "SurvivalWelt_nether":
            return Presentation606.worldName("Nether");
         case "SurvivalWelt_the_end":
            return Presentation606.worldName("Ende");
         default:
            return Presentation606.worldName(var0);
      }
   }
}
