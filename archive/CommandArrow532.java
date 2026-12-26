package de.maxzwo.tpodcore;
public final class CommandArrow532 {
 public static Object row(CommandBook481.Entry entry)throws Exception{
  int rank=Math.max(0,Math.min(PlayerSystems479.RANKS.size()-1,CommandBook481.minimum(entry.command())));
  String group=PlayerSystems479.RANKS.get(rank);Object arrow=Format532.component((rank==4?"&s":rank==6?"&h":rank==7?"&e":entry.color())+"►");
  Object hover=Settings503.stat("net.kyori.adventure.text.event.HoverEvent","showText",Format532.component((rank==7?"&6Jr&eSupporter":rank==9?"&eSupporter&6+":rank==11?"&5Moderator&d+":RankColor446.color(group)+RankCommands.display(group))));
  arrow=Settings503.call(arrow,"hoverEvent",hover);
  Object root=Settings503.call(Format532.component(""),"append",arrow);
  return Settings503.call(root,"append",Format532.component(" &0&o/"+entry.display()));
 }
}
