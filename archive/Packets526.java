package de.maxzwo.tpodcore;
/** Use Minecraft's wire codec instead of ProtocolLib's empty-instance/field cloners. */
public final class Packets526 {
 static final String CONTAINER="com.comphenix.protocol.events.PacketContainer";
 static Object c(Object o,String m,Object...a)throws Exception{return Settings503.call(o,m,a);}
 static Object decode(Object type,Object buffer)throws Exception{
  Object handle=Settings503.stat(CONTAINER,"deserializeFromBuffer",type,buffer);
  return Settings503.stat(CONTAINER,"fromPacket",handle);
 }
 public static Object copy(Object packet,Object type)throws Exception{
  Object buffer=c(packet,"serializeToBuffer");
  try{return decode(type,buffer);}finally{c(buffer,"release");}
 }
 public static Object mount(Object type,int entityId,int[] passengers)throws Exception{
  Object buffer=Settings503.stat(CONTAINER,"createPacketBuffer");
  try{c(buffer,"writeVarInt",entityId);c(buffer,"writeVarInt",passengers.length);for(int id:passengers)c(buffer,"writeVarInt",id);return decode(type,buffer);}finally{c(buffer,"release");}
 }
}
