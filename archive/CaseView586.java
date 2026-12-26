package de.maxzwo.tpodcore;
import org.bukkit.entity.Player;import org.bukkit.inventory.ItemStack;import java.util.*;
import io.papermc.paper.dialog.Dialog;import io.papermc.paper.registry.data.dialog.*;import io.papermc.paper.registry.data.dialog.body.*;import io.papermc.paper.registry.data.dialog.type.*;
import static de.maxzwo.tpodcore.SpecialRewards576.*;
final class CaseView586 {
 static void open(Player p,Showcases582.Case c)throws Exception{if(c.item==null)return;ItemStack item=c.item.clone();var title=c.item==null?text("&fVitrine"):item.getItemMeta().displayName()!=null?item.getItemMeta().displayName():text("&6"+GermanItems563.name(item));PlainMessageDialogBody description=DialogBody.plainMessage(text(c.description.isBlank()?" ":c.description),300);ItemDialogBody body=DialogBody.item(item,description,false,false,16,16);var base=DialogBase.create(title,null,true,false,DialogBase.DialogAfterAction.CLOSE,List.of(body),List.of());var type=DialogType.notice(ActionButton.create(text("&7Schließen"),null,220,null));p.showDialog(Dialog.create(b->b.empty().base(base).type(type)));}
}
