package de.maxzwo.tpodcore;
import net.kyori.adventure.text.*;import org.bukkit.NamespacedKey;
public final class CrateText570 {static Component withCoin(Component c,String font){return CrateNames609.rewrite(c.replaceText(TextReplacementConfig.builder().matchLiteral("⛂").replacement(Component.text("⛂").font(NamespacedKey.fromString(font))).build()));}static Component plainCoin(Component c){return withCoin(c,"tpod:plain");}static Component crateCoin(Component c){return withCoin(c,"tpod:interface");}}
