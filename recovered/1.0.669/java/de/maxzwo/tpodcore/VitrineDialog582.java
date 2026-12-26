/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  de.maxzwo.tpodcore.ProxyGuard497
 *  de.maxzwo.tpodcore.Showcases582
 *  de.maxzwo.tpodcore.Showcases582$Case
 *  de.maxzwo.tpodcore.SpecialRewards576
 *  de.maxzwo.tpodcore.Vote552
 *  org.bukkit.entity.Player
 */
package de.maxzwo.tpodcore;

import de.maxzwo.tpodcore.ProxyGuard497;
import de.maxzwo.tpodcore.RewardDialog576;
import de.maxzwo.tpodcore.Showcases582;
import de.maxzwo.tpodcore.SpecialRewards576;
import de.maxzwo.tpodcore.Vote552;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import org.bukkit.entity.Player;

final class VitrineDialog582 {
    VitrineDialog582() {
    }

    static void open(Player player, Showcases582.Case case_) throws Exception {
        Object object2;
        Object object4;
        if (!Showcases582.allowed((Player)player, (Showcases582.Case)case_)) {
            return;
        }
        UUID uUID = UUID.randomUUID();
        RewardDialog576.sessions.put(player.getUniqueId(), uUID);
        Class<?> clazz = Class.forName("io.papermc.paper.registry.data.dialog.action.DialogActionCallback");
        Object object5 = Vote552.stat((String)"net.kyori.adventure.text.event.ClickCallback$Options", (String)"builder", (Object[])new Object[0]);
        Vote552.call((Object)object5, (String)"uses", (Object[])new Object[]{1});
        Vote552.call((Object)object5, (String)"lifetime", (Object[])new Object[]{Duration.ofMinutes(5L)});
        Object object6 = Vote552.call((Object)object5, (String)"build", (Object[])new Object[0]);
        ArrayList<Object> arrayList = new ArrayList<Object>();
        for (boolean obj : new boolean[]{false, true}) {
            object4 = ProxyGuard497.create((ClassLoader)clazz.getClassLoader(), (Class[])new Class[]{clazz}, (object, method, objectArray) -> {
                if (method.getName().equals("accept")) {
                    Player player2;
                    Object object2 = objectArray[1];
                    if (object2 instanceof Player && (player2 = (Player)object2).getUniqueId().equals(player.getUniqueId())) {
                        object2 = (String)Vote552.call((Object)objectArray[0], (String)"getText", (Object[])new Object[]{"description"});
                        Boolean bl2 = (Boolean)Vote552.call((Object)objectArray[0], (String)"getBoolean", (Object[])new Object[]{"label"});
                        SpecialRewards576.later(() -> VitrineDialog582.lambda$open$1(player, uUID, case_, bl, (String)object2, bl2));
                    }
                    return null;
                }
                return switch (method.getName()) {
                    case "hashCode" -> System.identityHashCode(object);
                    case "equals" -> object == objectArray[0];
                    default -> "TPoD Vitrine";
                };
            });
            object2 = Vote552.stat((String)"io.papermc.paper.registry.data.dialog.action.DialogAction", (String)"customClick", (Object[])new Object[]{object4, object6});
            arrayList.add(Vote552.stat((String)"io.papermc.paper.registry.data.dialog.ActionButton", (String)"create", (Object[])new Object[]{SpecialRewards576.text((String)(obj ? "&cVitrine aufheben" : "&aSpeichern")), null, 150, object2}));
        }
        Object object7 = Vote552.stat((String)"io.papermc.paper.registry.data.dialog.input.DialogInput", (String)"bool", (Object[])new Object[]{"label", SpecialRewards576.text((String)"&fHologramm anzeigen"), case_.label, "true", "false"});
        Object object8 = Vote552.stat((String)"io.papermc.paper.registry.data.dialog.input.TextDialogInput$MultilineOptions", (String)"create", (Object[])new Object[]{null, 200});
        Object object9 = Vote552.stat((String)"io.papermc.paper.registry.data.dialog.input.DialogInput", (String)"text", (Object[])new Object[]{"description", 300, SpecialRewards576.text((String)"&fVitrine Beschreibung"), true, case_.description, 600, object8});
        Object obj = Enum.valueOf(Class.forName("io.papermc.paper.registry.data.dialog.DialogBase$DialogAfterAction"), "CLOSE");
        object4 = Vote552.stat((String)"io.papermc.paper.registry.data.dialog.DialogBase", (String)"create", (Object[])new Object[]{SpecialRewards576.text((String)"&eVitrine Einstellungen"), null, true, false, obj, List.of(), List.of(object7, object9)});
        object2 = Vote552.stat((String)"io.papermc.paper.registry.data.dialog.type.DialogType", (String)"multiAction", (Object[])new Object[]{arrayList, null, 2});
        Consumer<Object> consumer = object3 -> {
            try {
                Object object4 = Vote552.call((Object)object3, (String)"empty", (Object[])new Object[0]);
                Vote552.call((Object)object4, (String)"base", (Object[])new Object[]{object4});
                Vote552.call((Object)object4, (String)"type", (Object[])new Object[]{object2});
            }
            catch (Exception exception) {
                throw new IllegalStateException(exception);
            }
        };
        Vote552.call((Object)player, (String)"showDialog", (Object[])new Object[]{Vote552.stat((String)"io.papermc.paper.dialog.Dialog", (String)"create", (Object[])new Object[]{consumer})});
    }

    private static /* synthetic */ void lambda$open$1(Player player, UUID uUID, Showcases582.Case case_, boolean bl, String string, Boolean bl2) throws Exception {
        if (!(player.isOnline() && uUID.equals(RewardDialog576.sessions.get(player.getUniqueId())) && Showcases582.cases.get(case_.key()) == case_ && Showcases582.allowed((Player)player, (Showcases582.Case)case_))) {
            return;
        }
        RewardDialog576.sessions.remove(player.getUniqueId());
        if (bl) {
            Showcases582.remove((Player)player, (Showcases582.Case)case_);
            return;
        }
        String string2 = case_.description;
        boolean bl3 = case_.label;
        case_.description = string == null ? "" : string.substring(0, Math.min(600, string.length()));
        case_.label = Boolean.TRUE.equals(bl2);
        try {
            Showcases582.save();
        }
        catch (Exception exception) {
            case_.description = string2;
            case_.label = bl3;
            throw exception;
        }
        Showcases582.refresh((Showcases582.Case)case_);
        player.playSound(player.getLocation(), "block.anvil.use", 1.0f, 1.0f);
    }
}

