package de.maxzwo.tpodcore;
final class PetView651 {
 static float offset(String id){return id.equals("mr_blop")?-90:0;}
 static float logicalYaw(PetVisual608.Body body){return body.item.getLocation().getYaw()-offset(body.id);}
}
