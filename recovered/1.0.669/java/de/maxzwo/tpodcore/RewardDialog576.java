/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  de.maxzwo.tpodcore.ProxyGuard497
 *  de.maxzwo.tpodcore.SpecialRewards576
 *  de.maxzwo.tpodcore.Vote552
 *  org.bukkit.entity.Player
 */
package de.maxzwo.tpodcore;

import de.maxzwo.tpodcore.ProxyGuard497;
import de.maxzwo.tpodcore.SpecialRewards576;
import de.maxzwo.tpodcore.Vote552;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import org.bukkit.entity.Player;

final class RewardDialog576 {
    static final Map<UUID, UUID> sessions = new HashMap<UUID, UUID>();

    RewardDialog576() {
    }

    static void cancel(Player player, UUID uUID) {
        if (sessions.remove(player.getUniqueId(), uUID)) {
            SpecialRewards576.headRequests.remove(player.getUniqueId());
            SpecialRewards576.fetching.remove(player.getUniqueId());
        }
    }

    static void open(Player player, String string, String string2, int n, Answer answer) throws Exception {
        RewardDialog576.build(player, string, string2, n, answer, false);
    }

    static void openClosable(Player player, String string, String string2, int n, Answer answer) throws Exception {
        RewardDialog576.build(player, string, string2, n, answer, true);
    }

    static void build(Player player, String string, String string2, int n, Answer answer, boolean bl) throws Exception {
        Object object2;
        Consumer<Object> consumer;
        UUID uUID = UUID.randomUUID();
        sessions.put(player.getUniqueId(), uUID);
        Class<?> clazz = Class.forName("io.papermc.paper.registry.data.dialog.action.DialogActionCallback");
        Object object4 = ProxyGuard497.create((ClassLoader)clazz.getClassLoader(), (Class[])new Class[]{clazz}, (object, method, objectArray) -> {
            if (method.getName().equals("accept")) {
                Player player2;
                Object object2 = objectArray[1];
                if (object2 instanceof Player && (player2 = (Player)object2).getUniqueId().equals(player.getUniqueId())) {
                    object2 = (String)Vote552.call((Object)objectArray[0], (String)"getText", (Object[])new Object[]{"value"});
                    SpecialRewards576.later(() -> RewardDialog576.lambda$build$0(player2, uUID, answer, (String)object2));
                }
                return null;
            }
            return switch (method.getName()) {
                case "hashCode" -> System.identityHashCode(object);
                case "equals" -> object == objectArray[0];
                default -> "TPoD special item dialog";
            };
        });
        Object object5 = Vote552.stat((String)"net.kyori.adventure.text.event.ClickCallback$Options", (String)"builder", (Object[])new Object[0]);
        Vote552.call((Object)object5, (String)"uses", (Object[])new Object[]{1});
        Vote552.call((Object)object5, (String)"lifetime", (Object[])new Object[]{Duration.ofMinutes(5L)});
        Object object6 = Vote552.stat((String)"io.papermc.paper.registry.data.dialog.action.DialogAction", (String)"customClick", (Object[])new Object[]{object4, Vote552.call((Object)object5, (String)"build", (Object[])new Object[0])});
        Object object7 = Vote552.stat((String)"io.papermc.paper.registry.data.dialog.ActionButton", (String)"create", (Object[])new Object[]{SpecialRewards576.text((String)"&aBest\u00e4tigen"), null, 220, object6});
        Object object8 = Vote552.stat((String)"io.papermc.paper.registry.data.dialog.input.DialogInput", (String)"text", (Object[])new Object[]{"value", 220, SpecialRewards576.text((String)"&fEingabe"), true, string2, n, null});
        Object obj = Enum.valueOf(Class.forName("io.papermc.paper.registry.data.dialog.DialogBase$DialogAfterAction"), "CLOSE");
        Object object9 = Vote552.stat((String)"io.papermc.paper.registry.data.dialog.DialogBase", (String)"create", (Object[])new Object[]{SpecialRewards576.text((String)string), null, true, false, obj, List.of(), List.of(object8)});
        if (bl) {
            consumer = ProxyGuard497.create((ClassLoader)clazz.getClassLoader(), (Class[])new Class[]{clazz}, (object, method, objectArray) -> {
                if (method.getName().equals("accept")) {
                    Player player2;
                    Object object2 = objectArray[1];
                    if (object2 instanceof Player && (player2 = (Player)object2).getUniqueId().equals(player.getUniqueId())) {
                        SpecialRewards576.later(() -> RewardDialog576.cancel(player2, uUID));
                    }
                    return null;
                }
                return switch (method.getName()) {
                    case "hashCode" -> System.identityHashCode(object);
                    case "equals" -> object == objectArray[0];
                    default -> "TPoD dialog close";
                };
            });
            Object object10 = Vote552.stat((String)"net.kyori.adventure.text.event.ClickCallback$Options", (String)"builder", (Object[])new Object[0]);
            Vote552.call((Object)object10, (String)"uses", (Object[])new Object[]{1});
            Vote552.call((Object)object10, (String)"lifetime", (Object[])new Object[]{Duration.ofMinutes(5L)});
            Object object11 = Vote552.stat((String)"io.papermc.paper.registry.data.dialog.action.DialogAction", (String)"customClick", (Object[])new Object[]{consumer, Vote552.call((Object)object10, (String)"build", (Object[])new Object[0])});
            Object object12 = Vote552.stat((String)"io.papermc.paper.registry.data.dialog.ActionButton", (String)"create", (Object[])new Object[]{SpecialRewards576.text((String)"&cSchlie\u00dfen"), null, 220, object11});
            object2 = Vote552.stat((String)"io.papermc.paper.registry.data.dialog.type.DialogType", (String)"multiAction", (Object[])new Object[]{List.of(object7), object12, 1});
        } else {
            object2 = Vote552.stat((String)"io.papermc.paper.registry.data.dialog.type.DialogType", (String)"notice", (Object[])new Object[]{object7});
        }
        consumer = object3 -> {
            try {
                Object object4 = Vote552.call((Object)object3, (String)"empty", (Object[])new Object[0]);
                Vote552.call((Object)object4, (String)"base", (Object[])new Object[]{object9});
                Vote552.call((Object)object4, (String)"type", (Object[])new Object[]{object2});
            }
            catch (Exception exception) {
                throw new IllegalStateException(exception);
            }
        };
        Vote552.call((Object)player, (String)"showDialog", (Object[])new Object[]{Vote552.stat((String)"io.papermc.paper.dialog.Dialog", (String)"create", (Object[])new Object[]{consumer})});
    }

    private static /* synthetic */ void lambda$build$0(Player player, UUID uUID, Answer answer, String string) throws Exception {
        if (!player.isOnline() || !uUID.equals(sessions.get(player.getUniqueId()))) {
            return;
        }
        sessions.remove(player.getUniqueId());
        answer.accept(string == null ? "" : string);
    }

    static interface Answer {
        public void accept(String var1) throws Exception;
    }
}

