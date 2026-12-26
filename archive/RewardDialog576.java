package de.maxzwo.tpodcore;
import java.time.Duration;import java.util.*;import java.util.function.*;import org.bukkit.entity.Player;
import static de.maxzwo.tpodcore.Vote552.call;import static de.maxzwo.tpodcore.Vote552.stat;
/** Per-player, one-use callbacks; all mutations are marshalled onto the server thread. */
final class RewardDialog576 {
 interface Answer{void accept(String value)throws Exception;}
 static final Map<UUID,UUID> sessions=new HashMap<>();
 static void cancel(Player p,UUID token){if(sessions.remove(p.getUniqueId(),token)){SpecialRewards576.headRequests.remove(p.getUniqueId());SpecialRewards576.fetching.remove(p.getUniqueId());}}
 static void open(Player player,String title,String initial,int max,Answer answer)throws Exception{
  build(player,title,initial,max,answer,false);
 }
 static void openClosable(Player player,String title,String initial,int max,Answer answer)throws Exception{build(player,title,initial,max,answer,true);}
 static void build(Player player,String title,String initial,int max,Answer answer,boolean closable)throws Exception{
  UUID token=UUID.randomUUID();sessions.put(player.getUniqueId(),token);
  Class<?> callback=Class.forName("io.papermc.paper.registry.data.dialog.action.DialogActionCallback");
  Object cb=ProxyGuard497.create(callback.getClassLoader(),new Class[]{callback},(o,m,args)->{if(m.getName().equals("accept")){if(args[1] instanceof Player p&&p.getUniqueId().equals(player.getUniqueId())){String text=(String)call(args[0],"getText","value");SpecialRewards576.later(()->{if(!p.isOnline()||!token.equals(sessions.get(p.getUniqueId())))return;sessions.remove(p.getUniqueId());answer.accept(text==null?"":text);});}return null;}return switch(m.getName()){case "hashCode"->System.identityHashCode(o);case "equals"->o==args[0];default->"TPoD special item dialog";};});
  Object options=stat("net.kyori.adventure.text.event.ClickCallback$Options","builder");call(options,"uses",1);call(options,"lifetime",Duration.ofMinutes(5));Object action=stat("io.papermc.paper.registry.data.dialog.action.DialogAction","customClick",cb,call(options,"build"));Object button=stat("io.papermc.paper.registry.data.dialog.ActionButton","create",SpecialRewards576.text("&aBestätigen"),null,220,action);
  Object input=stat("io.papermc.paper.registry.data.dialog.input.DialogInput","text","value",220,SpecialRewards576.text("&fEingabe"),true,initial,max,null);
  Object after=Enum.valueOf((Class)Class.forName("io.papermc.paper.registry.data.dialog.DialogBase$DialogAfterAction"),"CLOSE");Object base=stat("io.papermc.paper.registry.data.dialog.DialogBase","create",SpecialRewards576.text(title),null,true,false,after,List.of(),List.of(input));Object type;if(closable){Object cancel=ProxyGuard497.create(callback.getClassLoader(),new Class[]{callback},(o,m,args)->{if(m.getName().equals("accept")){if(args[1] instanceof Player p&&p.getUniqueId().equals(player.getUniqueId()))SpecialRewards576.later(()->cancel(p,token));return null;}return switch(m.getName()){case "hashCode"->System.identityHashCode(o);case "equals"->o==args[0];default->"TPoD dialog close";};});Object cancelOptions=stat("net.kyori.adventure.text.event.ClickCallback$Options","builder");call(cancelOptions,"uses",1);call(cancelOptions,"lifetime",Duration.ofMinutes(5));Object cancelAction=stat("io.papermc.paper.registry.data.dialog.action.DialogAction","customClick",cancel,call(cancelOptions,"build"));Object close=stat("io.papermc.paper.registry.data.dialog.ActionButton","create",SpecialRewards576.text("&cSchließen"),null,220,cancelAction);type=stat("io.papermc.paper.registry.data.dialog.type.DialogType","multiAction",List.of(button),close,1);}else type=stat("io.papermc.paper.registry.data.dialog.type.DialogType","notice",button);
  Consumer<Object> build=b->{try{Object empty=call(b,"empty");call(empty,"base",base);call(empty,"type",type);}catch(Exception e){throw new IllegalStateException(e);}};call(player,"showDialog",stat("io.papermc.paper.dialog.Dialog","create",build));
 }
}
