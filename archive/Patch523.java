import org.objectweb.asm.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
public class Patch523 {
 static final String P="de/maxzwo/tpodcore/",S=P+"Staff523";
 static final String CALL="(Ljava/lang/Object;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/Object;";
 public static void main(String[]args)throws Exception{
  try(ZipFile zip=new ZipFile(args[0])){Enumeration<? extends ZipEntry> es=zip.entries();while(es.hasMoreElements()){
   ZipEntry e=es.nextElement();String n=e.getName();if(!n.startsWith(P)||!n.endsWith(".class"))continue;
   byte[] bytes=zip.getInputStream(e).readAllBytes();ClassReader cr=new ClassReader(bytes);ClassWriter cw=new ClassWriter(ClassWriter.COMPUTE_MAXS);final boolean[] changed={false};
   cr.accept(new ClassVisitor(Opcodes.ASM9,cw){public MethodVisitor visitMethod(int acc,String name,String desc,String sig,String[]ex){MethodVisitor mv=super.visitMethod(acc,name,desc,sig,ex);return new MethodVisitor(Opcodes.ASM9,mv){
    public void visitInsn(int op){
     if(n.equals(P+"Systems517.class")&&name.equals("install")&&op==Opcodes.RETURN){super.visitVarInsn(Opcodes.ALOAD,0);super.visitMethodInsn(Opcodes.INVOKESTATIC,S,"install","(Ljava/lang/Object;)V",false);changed[0]=true;}
     super.visitInsn(op);
    }
    public void visitCode(){super.visitCode();if(n.equals(P+"Settings503.class")&&name.equals("allowed")&&desc.equals("(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;Z)Z")){
      super.visitVarInsn(Opcodes.ALOAD,0);super.visitVarInsn(Opcodes.ALOAD,1);super.visitVarInsn(Opcodes.ILOAD,3);super.visitMethodInsn(Opcodes.INVOKESTATIC,S,"denied","(Ljava/lang/Object;Ljava/lang/Object;Z)Z",false);Label l=new Label();super.visitJumpInsn(Opcodes.IFEQ,l);super.visitInsn(Opcodes.ICONST_0);super.visitInsn(Opcodes.IRETURN);super.visitLabel(l);super.visitFrame(Opcodes.F_SAME,0,null,0,null);changed[0]=true;
    }if(n.equals(P+"GuiSkin490.class")&&name.equals("invoke")&&desc.equals("(Ljava/lang/reflect/Method;Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;")){
      super.visitVarInsn(Opcodes.ALOAD,1);super.visitVarInsn(Opcodes.ALOAD,0);super.visitMethodInsn(Opcodes.INVOKEVIRTUAL,"java/lang/reflect/Method","getName","()Ljava/lang/String;",false);super.visitVarInsn(Opcodes.ALOAD,2);super.visitMethodInsn(Opcodes.INVOKESTATIC,S,"blockShow","(Ljava/lang/Object;Ljava/lang/String;[Ljava/lang/Object;)Z",false);Label l=new Label();super.visitJumpInsn(Opcodes.IFEQ,l);super.visitInsn(Opcodes.ACONST_NULL);super.visitInsn(Opcodes.ARETURN);super.visitLabel(l);super.visitFrame(Opcodes.F_SAME,0,null,0,null);changed[0]=true;
    }if(n.equals(P+"Friends481.class")&&name.equals("presence")){
      super.visitVarInsn(Opcodes.ALOAD,0);super.visitMethodInsn(Opcodes.INVOKESTATIC,S,"presenceAllowed","(Ljava/lang/Object;)Z",false);Label l=new Label();super.visitJumpInsn(Opcodes.IFNE,l);super.visitInsn(Opcodes.RETURN);super.visitLabel(l);super.visitFrame(Opcodes.F_SAME,0,null,0,null);changed[0]=true;
    }}
    public void visitMethodInsn(int op,String owner,String method,String d,boolean itf){
     super.visitMethodInsn(op,owner,method,d,itf);
     if(n.equals(P+"Friends481.class")&&Set.of("command","showList","open","friendHead","detail").contains(name)&&owner.equals(P+"Friends481")&&method.equals("online")){
      super.visitVarInsn(Opcodes.ALOAD,0);super.visitMethodInsn(Opcodes.INVOKESTATIC,S,"visible","(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;",false);changed[0]=true;
     }
     if(n.equals(P+"Runtime501.class")&&name.equals("list")&&op==Opcodes.INVOKESTATIC&&method.equals("stat")){
      super.visitVarInsn(Opcodes.ALOAD,0);super.visitMethodInsn(Opcodes.INVOKESTATIC,S,"filter","(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;",false);changed[0]=true;
     }
    }
   };}},0);
   if(changed[0]){Path out=Path.of(args[1],n);Files.createDirectories(out.getParent());Files.write(out,cw.toByteArray());System.out.println(n);}
  }}
 }
}
