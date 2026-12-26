package de.maxzwo.tpodcore;
import java.util.*;import org.bukkit.*;import org.bukkit.inventory.*;
/** Full poses in one ItemDisplay keep shoulders, head and limbs on the same client interpolation. */
final class MiniFrames633{
 static boolean enabled(){try(var in=PetVisual608.plugin.getResource("menus557-pack.sha1")){return in!=null&&PetVisual608.plugin.getConfig().getString("resource-pack.sha1","").equalsIgnoreCase(new String(in.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8).trim());}catch(Exception ex){return false;}}
 static String pose(PetVisual608.Body body){if(body.headPitch<-.28)body.headFrame=2;else if(body.headPitch>.28)body.headFrame=0;else if(Math.abs(body.headPitch)<.12)body.headFrame=1;int head=body.headFrame;if(body.seatBlend>.01)return "sit_"+Math.min(8,(int)Math.round(body.seatBlend*8))+"_h"+head;double neutral=Math.rint(body.walkPhase/Math.PI)*Math.PI;double phase=neutral+(body.walkPhase-neutral)*Math.min(1,body.walkWeight);int frame=body.walkWeight>.03?Math.floorMod((int)Math.round(phase/(Math.PI*2)*16),16):0;return "walk_"+frame+"_h"+head;}
 static void position(PetVisual608.Body body){String pose=pose(body);String path="tpod/pet_bones/mini_me/"+(body.skin.isEmpty()?"steve":body.skin)+"/poses/"+pose;var current=body.item.getItemStack();if(current.hasItemMeta()&&NamespacedKey.minecraft(path).equals(current.getItemMeta().getItemModel()))return;ItemStack item=new ItemStack(Material.PAPER);var meta=item.getItemMeta();meta.setItemModel(NamespacedKey.minecraft(path));meta.setHideTooltip(true);item.setItemMeta(meta);body.item.setItemStack(item);}
}
