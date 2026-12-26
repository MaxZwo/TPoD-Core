package de.maxzwo.tpodcore;
import org.bukkit.entity.Player;
final class PetSounds609 {
 static boolean recorded(Player p){return MenuSkin557.active(p);}
 static void click(Player p){if(recorded(p))p.playSound(p.getLocation(),"tpod:pet.click",.35f,1f);else p.playSound(p.getLocation(),"ui.button.click",.35f,.8f);}
 static void favorite(Player p,boolean selected){if(recorded(p))p.playSound(p.getLocation(),selected?"tpod:pet.favorite_on":"tpod:pet.favorite_off",.035f,1f);else p.playSound(p.getLocation(),"block.note_block.harp",.12f,selected?1.2f:.9f);}
 static void toggle(Player p,boolean active,boolean disguise){if(!active){p.playSound(p.getLocation(),"block.fire.extinguish",.65f,1f);return;}if(recorded(p))p.playSound(p.getLocation(),disguise?"tpod:pet.transform":active?"tpod:pet.favorite_off":"tpod:pet.favorite_on",disguise?.045f:.035f,1f);else p.playSound(p.getLocation(),"block.note_block.harp",.12f,active?1.1f:.9f);}
}
