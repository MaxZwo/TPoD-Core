package de.maxzwo.tpodcore;
import com.google.gson.*;import java.util.*;import java.nio.charset.StandardCharsets;import org.bukkit.*;import org.bukkit.entity.Player;import org.bukkit.inventory.*;import org.bukkit.inventory.meta.*;import org.bukkit.potion.*;import net.kyori.adventure.text.*;import net.kyori.adventure.text.format.*;import net.kyori.adventure.text.serializer.legacy.*;
/** Reference components bypass crate-name rewriting; provider ids retain durable ownership. */
final class PassiveViews634 {
 static final LegacyComponentSerializer LEGACY=LegacyComponentSerializer.builder().character('&').hexColors().build();
 static JsonObject definitions;
 static JsonObject definition(String id){if(definitions==null)try(var in=Pets608.plugin.getResource("pets608.json")){definitions=JsonParser.parseReader(new java.io.InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonObject("effects");}catch(Exception ex){throw new IllegalStateException("Passive definitions",ex);}return definitions.getAsJsonObject(id);}
 static Component text(String line){return LEGACY.deserialize("&f"+line).decoration(TextDecoration.ITALIC,false);}
 static List<String> lore(Player p,Pets608.Effect effect){JsonObject def=definition(effect.id());List<String> out=new ArrayList<>(effect.description());int level=PetPassives608.level(p.getUniqueId(),effect.id());
 if(def.has("values")){out.add("");out.add(" &8► &7Effekt Werte:");JsonArray values=def.getAsJsonArray("values");for(int n=0;n<values.size();n++){boolean selected=level>0&&Math.min(level,values.size())==n+1;String value=values.get(n).getAsString();out.add("  "+(selected?"&a► &#46AB30":"&8• &7")+"Level "+Pets608.roman(n+1)+"&7: "+(value.startsWith("&")?"":"&b")+value);}}
 out.add(def.has("values")?" ":"");out.add(" &8[&e⭐&8] &7Haustiere, die diese");out.add("      &7Passive besitzen:");List<String> providers=new ArrayList<>();if(def.has("providers")){for(var entry:def.getAsJsonArray("providers")){var pet=Pets608.pets.get(entry.getAsString());if(pet!=null)providers.add(pet.name());}}else for(var pet:Pets608.pets.values())if(pet.effects().contains(effect.id()))providers.add(pet.name());out.add("    &8» "+String.join("&f, ",providers));
 if(!effect.dependency().isEmpty()){out.add(" ");out.add(" &8► &6Noch nicht aktiv:");out.add("   &7"+effect.dependency()+" folgt später.");}
 else if(level>0&&PetPassives608.TOGGLES.contains(effect.id())){out.add(" ");out.add(" &8► &7Klicke hier, um diese Fähigkeit");out.add("   &7zu "+(PetPassives608.toggled(p.getUniqueId(),effect.id())?"&cdeaktivieren":"&aaktivieren")+"&7!");}
 return out;}
 static ItemStack item(Player p,Pets608.Effect effect){JsonObject def=definition(effect.id());List<String> lore=lore(p,effect);ItemStack result=new ItemStack(Material.valueOf(effect.material()));
 if(effect.id().endsWith("_luck"))try{result=Crates555.crateItem(p,effect.id().substring(0,effect.id().length()-5),effect.name(),List.of());}catch(Exception ignored){}
 if(def.has("head")){result=new ItemStack(Material.PLAYER_HEAD);SkullMeta skull=(SkullMeta)result.getItemMeta();var profile=Bukkit.createProfile(UUID.nameUUIDFromBytes(def.get("head").getAsString().getBytes(StandardCharsets.UTF_8)));profile.setProperty(new com.destroystokyo.paper.profile.ProfileProperty("textures",def.get("head").getAsString()));skull.setPlayerProfile(profile);result.setItemMeta(skull);}
 var meta=result.getItemMeta();if(meta instanceof PotionMeta potion&&def.has("potion"))potion.setBasePotionType(PotionType.valueOf(def.get("potion").getAsString().toUpperCase(Locale.ROOT)));
 meta.displayName(text(effect.name()));meta.lore(lore.stream().map(PassiveViews634::text).toList());meta.setEnchantmentGlintOverride(false);meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES,ItemFlag.HIDE_ENCHANTS,ItemFlag.HIDE_ADDITIONAL_TOOLTIP);result.setItemMeta(meta);return result;}
}
