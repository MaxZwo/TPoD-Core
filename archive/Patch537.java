import org.objectweb.asm.*;import java.nio.file.*;import java.util.*;import java.util.zip.*;import java.io.*;
public class Patch537 {
 static final String P="de/maxzwo/tpodcore/";
 static void delegate(MethodVisitor b,String owner,String name,String desc,int...slots){b.visitCode();for(int slot:slots)b.visitVarInsn(Opcodes.ALOAD,slot);b.visitMethodInsn(Opcodes.INVOKESTATIC,P+owner,name,desc,false);b.visitInsn(desc.endsWith("Z")?Opcodes.IRETURN:Opcodes.RETURN);b.visitMaxs(5,5);b.visitEnd();}
 public static void main(String[]a)throws Exception{try(ZipFile z=new ZipFile(a[0])){
 for(String n:List.of("TPoDCore419","Runtime501","ModifyStatus413")){ClassReader cr=new ClassReader(z.getInputStream(z.getEntry(P+n+".class")).readAllBytes());ClassWriter cw=new ClassWriter(ClassWriter.COMPUTE_MAXS);
 cr.accept(new ClassVisitor(Opcodes.ASM9,cw){public MethodVisitor visitMethod(int ac,String name,String desc,String sig,String[]ex){return new MethodVisitor(Opcodes.ASM9,super.visitMethod(ac,name,desc,sig,ex)){
 public void visitCode(){super.visitCode();if(n.equals("TPoDCore419")&&name.equals("onDisable"))super.visitMethodInsn(Opcodes.INVOKESTATIC,P+"Pulse537","shutdown","()V",false);}
 public void visitLdcInsn(Object value){if(n.equals("Runtime501")&&value.equals("conif"))value="tpod_removed_conif";super.visitLdcInsn(value);}
 public void visitInsn(int op){if(n.equals("TPoDCore419")&&name.equals("onEnable")&&op==Opcodes.RETURN){super.visitVarInsn(Opcodes.ALOAD,0);super.visitMethodInsn(Opcodes.INVOKESTATIC,P+"Fixes537","install","(Ljava/lang/Object;)V",false);}if(n.equals("ModifyStatus413")&&name.equals("value")&&op==Opcodes.ARETURN){super.visitVarInsn(Opcodes.ALOAD,0);super.visitMethodInsn(Opcodes.INVOKESTATIC,P+"Fixes537","modify","(Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/String;",false);}super.visitInsn(op);}
 };}},0);Path dest=Path.of(a[1],P+n+".class");Files.createDirectories(dest.getParent());Files.write(dest,cw.toByteArray());}
 byte[] module=z.getInputStream(z.getEntry("modules/usershop-integrated.jar")).readAllBytes();try(ZipInputStream in=new ZipInputStream(new ByteArrayInputStream(module));ZipOutputStream out=new ZipOutputStream(Files.newOutputStream(Path.of(a[2])))){ZipEntry e;while((e=in.getNextEntry())!=null){String n=e.getName();byte[]data=in.readAllBytes();if(n.endsWith(".class")){ClassReader cr=new ClassReader(data);ClassWriter cw=new ClassWriter(ClassWriter.COMPUTE_MAXS);String cls=n.substring(n.lastIndexOf('/')+1).replace(".class","");cr.accept(new ClassVisitor(Opcodes.ASM9,cw){public MethodVisitor visitMethod(int ac,String m,String d,String s,String[]ex){MethodVisitor b=super.visitMethod(ac,m,d,s,ex);
 if((cls.equals("ShopListener")||cls.equals("SignalSignListener"))&&m.equals("onInteract"))b.visitAnnotation("Lorg/bukkit/event/EventHandler;",true).visitEnd();
 if(cls.equals("SignalSignListener")&&m.equals("action")){delegate(b,"Fixes537","created","(Ljava/lang/Object;Ljava/lang/String;)V",1,2);return null;}
 if(cls.equals("SignalSignManager")&&m.equals("hasValidOutput")){delegate(b,"Pulse537","valid","(Ljava/lang/Object;)Z",1);return null;}
 if(cls.equals("SignalSignManager")&&m.equals("pulseRedstone")){delegate(b,"Pulse537","pulse","(Ljava/lang/Object;)Z",1);return null;}
 return b;
 }},0);data=cw.toByteArray();}out.putNextEntry(new ZipEntry(n));out.write(data);out.closeEntry();}}
 }}
}
