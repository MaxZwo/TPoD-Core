package de.maxzwo.tpodcore;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.DialogBase.DialogAfterAction;
import io.papermc.paper.registry.data.dialog.DialogRegistryEntry.Builder;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.body.ItemDialogBody;
import io.papermc.paper.registry.data.dialog.body.PlainMessageDialogBody;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import io.papermc.paper.registry.data.dialog.type.NoticeType;
import java.util.List;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

final class CaseView586 {
   static void open(Player var0, Showcases582.Case var1) throws Exception {
      if (var1.item != null) {
         ItemStack var2 = var1.item.clone();
         Component var3 = var1.item == null
            ? SpecialRewards576.text("&fVitrine")
            : (var2.getItemMeta().displayName() != null ? var2.getItemMeta().displayName() : SpecialRewards576.text("&6" + GermanItems563.name(var2)));
         PlainMessageDialogBody var4 = DialogBody.plainMessage(SpecialRewards576.text(var1.description.isBlank() ? " " : var1.description), 300);
         ItemDialogBody var5 = DialogBody.item(var2, var4, false, false, 16, 16);
         DialogBase var6 = DialogBase.create(var3, null, true, false, DialogAfterAction.CLOSE, List.of(var5), List.of());
         NoticeType var7 = DialogType.notice(ActionButton.create(SpecialRewards576.text("&7Schließen"), null, 220, null));
         var0.showDialog(Dialog.create(var2x -> ((Builder)var2x.empty()).base(var6).type(var7)));
      }
   }
}
