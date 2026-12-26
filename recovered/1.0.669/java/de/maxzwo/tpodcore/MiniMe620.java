/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  de.maxzwo.tpodcore.BeginnerItems577
 *  de.maxzwo.tpodcore.LuxuryAccounts582
 *  de.maxzwo.tpodcore.PetSounds609
 *  de.maxzwo.tpodcore.PetVisual608
 *  de.maxzwo.tpodcore.Pets608
 *  de.maxzwo.tpodcore.ProxyGuard497
 *  de.maxzwo.tpodcore.Settings503
 *  de.maxzwo.tpodcore.SpecialRewards576
 *  net.kyori.adventure.key.Key
 *  net.kyori.adventure.text.Component
 *  net.kyori.adventure.text.TextComponent
 *  net.kyori.adventure.text.format.NamedTextColor
 *  net.kyori.adventure.text.format.TextColor
 *  net.kyori.adventure.text.format.TextDecoration
 *  org.bukkit.Bukkit
 *  org.bukkit.NamespacedKey
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.event.inventory.InventoryDragEvent
 *  org.bukkit.inventory.Inventory
 *  org.bukkit.inventory.InventoryHolder
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 *  org.bukkit.plugin.Plugin
 */
package de.maxzwo.tpodcore;

import de.maxzwo.tpodcore.BeginnerItems577;
import de.maxzwo.tpodcore.LuxuryAccounts582;
import de.maxzwo.tpodcore.MiniSkin625;
import de.maxzwo.tpodcore.PetSounds609;
import de.maxzwo.tpodcore.PetVisual608;
import de.maxzwo.tpodcore.Pets608;
import de.maxzwo.tpodcore.ProxyGuard497;
import de.maxzwo.tpodcore.Settings503;
import de.maxzwo.tpodcore.SpecialRewards576;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

final class MiniMe620
implements Listener {
    static final List<String> SKINS = List.of("steve", "jotebu", "maxzwo", "bella1904");
    static final Map<UUID, Long> nextSpeech = new HashMap<UUID, Long>();
    static final Map<String, List<String>> PHRASES = Map.of("jotebu", List.of("Ich behalte das Netzwerk im Blick.", "Heute bauen wir etwas Gro\u00dfes!", "Eine gute Idee verdient einen ersten Block."), "maxzwo", List.of("Ich mag Gold und K\u00e4se!", "Ein Zombie mit gro\u00dfen Pl\u00e4nen!", "Zusammen machen wir TPoD noch sch\u00f6ner."), "bella1904", List.of("Ich passe auf, dass hier alles rundl\u00e4uft.", "Auch Admins brauchen manchmal eine Pause.", "Ein freundliches Hallo macht den Tag sch\u00f6ner."));

    MiniMe620() {
    }

    static String name(UUID uUID) {
        return switch (MiniMe620.selected(uUID)) {
            case "bella1904" -> "Bella1904";
            case "jotebu" -> "Jotebu";
            case "maxzwo" -> "MaxZwo";
            default -> "Steve";
        };
    }

    static String selected(UUID uUID) {
        return MiniMe620.variant(uUID, "");
    }

    static String variant(UUID uUID, String string) {
        if (string.equals("normal")) {
            return "steve";
        }
        if (SKINS.contains(string)) {
            return string;
        }
        String string2 = LuxuryAccounts582.data.getString(Pets608.prefs((UUID)uUID) + "skins.mini_me", "steve");
        return SKINS.contains(string2) && MiniSkin625.owned(uUID, string2) ? string2 : "steve";
    }

    static String label(String string) {
        return switch (string) {
            case "bella1904" -> "&cAdmin &8\u00bb &fBella1904";
            case "jotebu" -> "&3Inhaber &8\u00bb &fJotebu";
            case "maxzwo" -> "&3Inhaber &8\u00bb &fMaxZwo";
            default -> "&fSteve";
        };
    }

    static ItemStack item(UUID uUID, String string) {
        String string2 = MiniMe620.variant(uUID, string);
        ItemStack itemStack = BeginnerItems577.named((String)"PAPER", (String)"&bMiniMe", (String[])new String[0]);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setItemModel(NamespacedKey.minecraft((String)("tpod/pets/mini_me/" + string2)));
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }

    static Component face(String string) {
        return ((TextComponent)((TextComponent)((TextComponent)Component.text((String)"\uf600").font(Key.key((String)("tpod:minime_" + string)))).decoration(TextDecoration.ITALIC, false)).decoration(TextDecoration.BOLD, false)).color((TextColor)NamedTextColor.WHITE);
    }

    static Object dialog(Player player) throws Exception {
        Object object2;
        Object object4;
        ArrayList<Object> arrayList = new ArrayList<Object>();
        for (String object42 : SKINS) {
            boolean object7 = MiniSkin625.owned(player.getUniqueId(), object42);
            object4 = (TextComponent)((TextComponent)((TextComponent)Component.empty().append(MiniMe620.face(object42))).append((Component)Component.space())).append(Pets608.text((String)(object42.equals("steve") ? "&bSteve" : MiniSkin625.color(object42) + MiniSkin625.name(object42))));
            object2 = null;
            if (object7) {
                Class<?> clazz = Class.forName("io.papermc.paper.registry.data.dialog.action.DialogActionCallback");
                Object object5 = ProxyGuard497.create((ClassLoader)clazz.getClassLoader(), (Class[])new Class[]{clazz}, (object, method, objectArray) -> {
                    if (method.getName().equals("accept")) {
                        Player player2;
                        Object object2 = objectArray[1];
                        if (object2 instanceof Player && (player2 = (Player)object2).getUniqueId().equals(player.getUniqueId())) {
                            SpecialRewards576.later(() -> MiniMe620.select(player2, object42));
                        }
                        return null;
                    }
                    return switch (method.getName()) {
                        case "hashCode" -> System.identityHashCode(object);
                        case "equals" -> object == objectArray[0];
                        default -> "TPoD MiniMe skin selection";
                    };
                });
                Object object6 = Settings503.stat((String)"net.kyori.adventure.text.event.ClickCallback$Options", (String)"builder", (Object[])new Object[0]);
                Settings503.call((Object)object6, (String)"uses", (Object[])new Object[]{1});
                Settings503.call((Object)object6, (String)"lifetime", (Object[])new Object[]{Duration.ofMinutes(5L)});
                object2 = Settings503.stat((String)"io.papermc.paper.registry.data.dialog.action.DialogAction", (String)"customClick", (Object[])new Object[]{object5, Settings503.call((Object)object6, (String)"build", (Object[])new Object[0])});
            }
            arrayList.add(Settings503.stat((String)"io.papermc.paper.registry.data.dialog.ActionButton", (String)"create", (Object[])new Object[]{object4, Pets608.text((String)(object7 ? "&cBereits in deinem Besitz!\n&7Klicke, um diesen Skin auszuw\u00e4hlen." : "&cNicht in deinem Besitz!")), 220, object2}));
        }
        Iterator<String> iterator = Enum.valueOf(Class.forName("io.papermc.paper.registry.data.dialog.DialogBase$DialogAfterAction"), "CLOSE");
        Object object7 = Settings503.stat((String)"io.papermc.paper.registry.data.dialog.DialogBase", (String)"create", (Object[])new Object[]{Pets608.text((String)"&fW\u00e4hle einen Skin aus..."), null, true, false, iterator, List.of(), List.of()});
        Object object8 = Settings503.stat((String)"io.papermc.paper.registry.data.dialog.ActionButton", (String)"create", (Object[])new Object[]{Pets608.text((String)"&7Abbrechen"), Pets608.text((String)"&7Auswahl schlie\u00dfen."), 150, null});
        object4 = Settings503.stat((String)"io.papermc.paper.registry.data.dialog.type.DialogType", (String)"multiAction", (Object[])new Object[]{arrayList, object8, 2});
        object2 = object3 -> {
            try {
                Object object4 = Settings503.call((Object)object3, (String)"empty", (Object[])new Object[0]);
                Settings503.call((Object)object4, (String)"base", (Object[])new Object[]{object42});
                Settings503.call((Object)object4, (String)"type", (Object[])new Object[]{object2});
            }
            catch (Exception exception) {
                throw new IllegalStateException(exception);
            }
        };
        return Settings503.stat((String)"io.papermc.paper.dialog.Dialog", (String)"create", (Object[])new Object[]{object2});
    }

    static void menu(Player player) {
        try {
            player.closeInventory();
            Settings503.call((Object)player, (String)"showDialog", (Object[])new Object[]{MiniMe620.dialog(player)});
        }
        catch (Exception exception) {
            Pets608.error((Player)player, (Exception)exception);
        }
    }

    static void select(Player player, String string) throws Exception {
        if (!(player.isOnline() && SKINS.contains(string) && MiniSkin625.owned(player.getUniqueId(), string))) {
            return;
        }
        Pets608.set((UUID)player.getUniqueId(), (String)"pet-settings.skins.mini_me", (Object)string);
        PetVisual608.clear((UUID)player.getUniqueId());
        PetSounds609.click((Player)player);
    }

    @EventHandler(priority=EventPriority.HIGHEST)
    public void click(InventoryClickEvent inventoryClickEvent) {
        InventoryHolder inventoryHolder = inventoryClickEvent.getView().getTopInventory().getHolder();
        if (!(inventoryHolder instanceof Menu)) {
            return;
        }
        Menu menu = (Menu)inventoryHolder;
        inventoryClickEvent.setCancelled(true);
        Object object = inventoryClickEvent.getWhoClicked();
        if (!(object instanceof Player) || !(inventoryHolder = (Player)object).getUniqueId().equals(menu.owner) || inventoryClickEvent.getRawSlot() < 0 || inventoryClickEvent.getRawSlot() >= 27) {
            return;
        }
        try {
            if (inventoryClickEvent.getRawSlot() == 0) {
                Pets608.details((Player)inventoryHolder, (String)"mini_me");
                return;
            }
            object = menu.actions.get(inventoryClickEvent.getRawSlot());
            if (object == null) {
                return;
            }
            if (!MiniSkin625.owned(inventoryHolder.getUniqueId(), (String)object)) {
                Pets608.no((Player)inventoryHolder);
                return;
            }
            Pets608.set((UUID)inventoryHolder.getUniqueId(), (String)"pet-settings.skins.mini_me", (Object)object);
            PetVisual608.clear((UUID)inventoryHolder.getUniqueId());
            PetSounds609.click((Player)inventoryHolder);
            MiniMe620.menu((Player)inventoryHolder);
        }
        catch (Exception exception) {
            Pets608.error((Player)inventoryHolder, (Exception)exception);
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST)
    public void drag(InventoryDragEvent inventoryDragEvent) {
        if (inventoryDragEvent.getView().getTopInventory().getHolder() instanceof Menu) {
            inventoryDragEvent.setCancelled(true);
        }
    }

    static void cycle(Player player, int n) throws Exception {
        String string2 = MiniMe620.selected(player.getUniqueId());
        List<String> list = SKINS.stream().filter(string -> MiniSkin625.owned(player.getUniqueId(), string)).toList();
        if (list.size() < 2) {
            Pets608.no((Player)player);
            return;
        }
        String string3 = list.get(Math.floorMod(list.indexOf(string2) + n, list.size()));
        Pets608.set((UUID)player.getUniqueId(), (String)"pet-settings.skins.mini_me", (Object)string3);
        PetVisual608.clear((UUID)player.getUniqueId());
        PetSounds609.click((Player)player);
        Pets608.details((Player)player, (String)"mini_me");
    }

    static void say(Player player) {
        UUID uUID = player.getUniqueId();
        String string = MiniMe620.selected(uUID);
        if (!(Pets608.selected((UUID)uUID).equals("mini_me") && PHRASES.containsKey(string) && PetVisual608.followers.containsKey(uUID))) {
            nextSpeech.remove(uUID);
            return;
        }
        long l = System.currentTimeMillis();
        if (!nextSpeech.containsKey(uUID)) {
            nextSpeech.put(uUID, l + 180000L + (long)ThreadLocalRandom.current().nextInt(180000));
            return;
        }
        if (l < nextSpeech.get(uUID)) {
            return;
        }
        nextSpeech.put(uUID, l + 180000L + (long)ThreadLocalRandom.current().nextInt(180000));
        List<String> list = PHRASES.get(string);
        Component component = MiniMe620.face(string);
        player.sendMessage(Pets608.text((String)"&bMiniMe &8| ").append(component).append(Pets608.text((String)(" " + MiniSkin625.color(string) + MiniMe620.name(uUID) + "&f: " + list.get(ThreadLocalRandom.current().nextInt(list.size()))))));
    }

    static void install() throws Exception {
        MiniSkin625.install(Pets608.plugin);
        Bukkit.getPluginManager().registerEvents((Listener)new MiniMe620(), (Plugin)Pets608.plugin);
    }

    static class Menu
    implements InventoryHolder {
        Inventory inv;
        UUID owner;
        Map<Integer, String> actions = new HashMap<Integer, String>();

        Menu() {
        }

        public Inventory getInventory() {
            return this.inv;
        }
    }
}

