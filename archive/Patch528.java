import org.objectweb.asm.*;import java.nio.file.*;import java.util.*;import java.util.zip.*;
public class Patch528{
 static final String P="de/maxzwo/tpodcore/",S=P+"Staff528";
 public static void main(String[]a)throws Exception{try(ZipFile z=new ZipFile(a[0])){for(String n:List.of("PlayerEffects503","RankBadges490","SettingsMenu503")){
  ClassReader cr=new ClassReader(z.getInputStream(z.getEntry(P+n+".class")).readAllBytes());ClassWriter cw=new ClassWriter(ClassWriter.COMPUTE_MAXS);
  cr.accept(new ClassVisitor(Opcodes.ASM9,cw){public MethodVisitor visitMethod(int acc,String name,String desc,String sig,String[]ex){return new MethodVisitor(Opcodes.ASM9,super.visitMethod(acc,name,desc,sig,ex)){
   public void visitLdcInsn(Object value){super.visitLdcInsn(n.equals("SettingsMenu503")&&name.equals("show")&&"Zurück".equals(value)?"Zurück zur Übersicht":value);}
   public void visitInsn(int op){if(n.equals("PlayerEffects503")&&name.equals("power")&&op==Opcodes.RETURN){super.visitVarInsn(Opcodes.ALOAD,0);super.visitVarInsn(Opcodes.ALOAD,1);super.visitMethodInsn(Opcodes.INVOKESTATIC,S,"finish","(Ljava/lang/Object;Ljava/lang/String;)V",false);}super.visitInsn(op);}
   public void visitMethodInsn(int op,String owner,String m,String d,boolean itf){
    if(n.equals("PlayerEffects503")&&name.equals("power")&&owner.equals(P+n)&&m.equals("call")){super.visitMethodInsn(op,S,m,d,itf);return;}
    if(n.equals("RankBadges490")&&name.equals("refresh")&&owner.equals(P+n)&&m.equals("active")){super.visitMethodInsn(op,S,"badgesReady",d,itf);return;}
    super.visitMethodInsn(op,owner,m,d,itf);
   }
  };}},0);Path out=Path.of(a[1],P+n+".class");Files.createDirectories(out.getParent());Files.write(out,cw.toByteArray());System.out.println("Patched "+n);
 }}}
}
