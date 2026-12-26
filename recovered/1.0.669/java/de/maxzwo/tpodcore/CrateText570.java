package de.maxzwo.tpodcore;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextReplacementConfig;
import org.bukkit.NamespacedKey;

public final class CrateText570 {
   static Component withCoin(Component var0, String var1) {
      return CrateNames609.rewrite(
         var0.replaceText(
            (TextReplacementConfig)TextReplacementConfig.builder()
               .matchLiteral("⛂")
               .replacement(Component.text("⛂").font(NamespacedKey.fromString(var1)))
               .build()
         )
      );
   }

   static Component plainCoin(Component var0) {
      return withCoin(var0, "tpod:plain");
   }

   static Component crateCoin(Component var0) {
      return withCoin(var0, "tpod:interface");
   }
}
