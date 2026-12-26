import org.objectweb.asm.*;import java.nio.file.*;import java.util.*;import java.util.zip.*;import java.io.*;
public class Patch536 {
 static final String P="de/maxzwo/tpodcore/";
 static void delegate(MethodVisitor v,String target,String name,String desc,int... slots){v.visitCode();for(int s:slots)v.visitVarInsn(Opcodes.ALOAD,s);v.visitMethodInsn(Opcodes.INVOKESTATIC,P+target,name,desc,false);v.visitInsn(desc.endsWith("V")?Opcodes.RETURN:desc.endsWith("Z")?Opcodes.IRETURN:Opcodes.ARETURN);v.visitMaxs(8,8);v.visitEnd();}
 public static void main(String[]a)throws Exception{
 try(ZipFile z=new ZipFile(a[0])){for(String n:List.of("TPoDCore419","SettingsMenu503","Dialogs501","RepairNotice520")){
  ClassReader cr=new ClassReader(z.getInputStream(z.getEntry(P+n+".class")).readAllBytes());ClassWriter cw=new ClassWriter(ClassWriter.COMPUTE_MAXS);
  cr.accept(new ClassVisitor(Opcodes.ASM9,cw){public MethodVisitor visitMethod(int ac,String name,String desc,String sig,String[]ex){MethodVisitor b=super.visitMethod(ac,name,desc,sig,ex);
   if(n.equals("SettingsMenu503")&&name.equals("show")){delegate(b,"Settings536","show",desc,0,1);return null;}
   if(n.equals("SettingsMenu503")&&name.equals("color")){delegate(b,"Settings536","color",desc,0,1,2);return null;}
   if(n.equals("Dialogs501")&&name.equals("showInputs")){delegate(b,"Settings536","showInputs",desc,0,1,2,3,4);return null;}
   return new MethodVisitor(Opcodes.ASM9,b){public void visitInsn(int op){if(n.equals("TPoDCore419")&&name.equals("onEnable")&&op==Opcodes.RETURN){super.visitVarInsn(Opcodes.ALOAD,0);super.visitMethodInsn(Opcodes.INVOKESTATIC,P+"Fixes536","install","(Ljava/lang/Object;)V",false);}super.visitInsn(op);}
    public void visitLdcInsn(Object value){if(n.equals("RepairNotice520")&&value instanceof String)value=((String)value).replace("&bⓘ","&b&lⓘ");super.visitLdcInsn(value);}
   };
  }},0);Path out=Path.of(a[1],P+n+".class");Files.createDirectories(out.getParent());Files.write(out,cw.toByteArray());
 }
 byte[] module=z.getInputStream(z.getEntry("modules/usershop-integrated.jar")).readAllBytes();try(ZipInputStream in=new ZipInputStream(new ByteArrayInputStream(module));ZipOutputStream out=new ZipOutputStream(Files.newOutputStream(Path.of(a[2])))){
  ZipEntry entry;while((entry=in.getNextEntry())!=null){String n=entry.getName();byte[]data=in.readAllBytes();if(n.endsWith(".class")){
   ClassReader cr=new ClassReader(data);ClassWriter cw=new ClassWriter(ClassWriter.COMPUTE_MAXS);String cls=n.substring(n.lastIndexOf('/')+1).replace(".class","");
   cr.accept(new ClassVisitor(Opcodes.ASM9,cw){public MethodVisitor visitMethod(int ac,String name,String desc,String sig,String[]ex){MethodVisitor b=super.visitMethod(ac,name,desc,sig,ex);
    if(cls.equals("ShopManager")&&name.equals("refreshSign")){delegate(b,"Shop536","refreshShop","(Ljava/lang/Object;Ljava/lang/Object;)V",0,1);return null;}
    if(cls.equals("ShopManager")&&name.equals("isShopWorking")){delegate(b,"Shop536","working","(Ljava/lang/Object;Ljava/lang/Object;)Z",0,1);return null;}
    if(cls.equals("ShopListener")&&name.equals("onInteract")){delegate(b,"Shop536","interactShop","(Ljava/lang/Object;Ljava/lang/Object;)V",0,1);return null;}
    if(cls.equals("SignalSignListener")&&name.equals("onInteract")){delegate(b,"Signals536","interact","(Ljava/lang/Object;Ljava/lang/Object;)V",0,1);return null;}
    if(cls.equals("SignalSignListener")&&(name.equals("onInventoryClick")||name.equals("onInventoryClose"))){b.visitCode();b.visitInsn(Opcodes.RETURN);b.visitMaxs(0,2);b.visitEnd();return null;}
    if(cls.equals("SignalSignManager")&&name.equals("trigger")){b.visitCode();b.visitVarInsn(Opcodes.ALOAD,0);b.visitVarInsn(Opcodes.ALOAD,1);b.visitVarInsn(Opcodes.ALOAD,2);b.visitVarInsn(Opcodes.ILOAD,3);b.visitMethodInsn(Opcodes.INVOKESTATIC,P+"Signals536","trigger","(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Z)Z",false);b.visitInsn(Opcodes.IRETURN);b.visitMaxs(4,4);b.visitEnd();return null;}
    if((cls.equals("ShopManager")&&name.equals("formatPrice"))||((cls.equals("SignalSignManager")||cls.equals("OfflineEarningsManager"))&&name.equals("format"))){b.visitCode();b.visitVarInsn(Opcodes.DLOAD,1);b.visitMethodInsn(Opcodes.INVOKESTATIC,P+"Shop536","number","(D)Ljava/lang/String;",false);b.visitInsn(Opcodes.ARETURN);b.visitMaxs(2,3);b.visitEnd();return null;}
    return new MethodVisitor(Opcodes.ASM9,b){public void visitInsn(int op){if(cls.equals("SignalSignManager")&&name.equals("refreshSign")&&op==Opcodes.RETURN){super.visitVarInsn(Opcodes.ALOAD,1);super.visitMethodInsn(Opcodes.INVOKESTATIC,P+"Signals536","refreshed","(Ljava/lang/Object;)V",false);}super.visitInsn(op);}public void visitMethodInsn(int op,String own,String m,String d,boolean itf){if(own.equals("java/lang/Double")&&m.equals("parseDouble")){super.visitMethodInsn(Opcodes.INVOKESTATIC,P+"Shop536","price",d,false);}else super.visitMethodInsn(op,own,m,d,itf);}};
   }},0);data=cw.toByteArray();}
   out.putNextEntry(new ZipEntry(n));out.write(data);out.closeEntry();
  }
 }
 }}
}
