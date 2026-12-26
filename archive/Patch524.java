import org.objectweb.asm.*;import java.nio.file.*;import java.util.*;import java.util.zip.*;
public class Patch524 {
 static final String P="de/maxzwo/tpodcore/",S=P+"Staff524";
 public static void main(String[]a)throws Exception{try(ZipFile z=new ZipFile(a[0])){for(String n:List.of("SettingsMenu503","PlayerEffects503","Settings503","ResourcePack490")){
  ClassReader cr=new ClassReader(z.getInputStream(z.getEntry(P+n+".class")).readAllBytes());ClassWriter cw=new ClassWriter(ClassWriter.COMPUTE_MAXS);
  cr.accept(new ClassVisitor(Opcodes.ASM9,cw){public MethodVisitor visitMethod(int access,String name,String desc,String sig,String[]exceptions){MethodVisitor base=super.visitMethod(access,name,desc,sig,exceptions);
   if(n.equals("ResourcePack490")&&name.equals("currentPack")){
    base.visitCode();base.visitVarInsn(Opcodes.ALOAD,0);base.visitMethodInsn(Opcodes.INVOKESTATIC,S,"currentPack","(Ljava/lang/Object;)Z",false);base.visitInsn(Opcodes.IRETURN);base.visitMaxs(1,1);base.visitEnd();return null;
   }
   return new MethodVisitor(Opcodes.ASM9,base){int singletons;
    public void visitLdcInsn(Object v){super.visitLdcInsn(n.equals("SettingsMenu503")&&name.equals("show")&&v.equals("Fertig")?"Zurück":v);}
    public void visitMethodInsn(int op,String owner,String method,String d,boolean itf){
     if(n.equals("SettingsMenu503")&&name.equals("show")){
      if(owner.equals(P+"SettingsMenu503")&&method.equals("saveAction")){super.visitInsn(Opcodes.POP);super.visitInsn(Opcodes.ICONST_1);}
      if(owner.equals("java/util/List")&&method.equals("of")&&d.equals("(Ljava/lang/Object;)Ljava/util/List;")&&singletons++==0){super.visitInsn(Opcodes.POP);super.visitMethodInsn(op,owner,method,"()Ljava/util/List;",itf);return;}
     }
     if((n.equals("PlayerEffects503")&&name.equals("power")||n.equals("Settings503")&&name.equals("tagColor"))&&owner.equals(P+"Settings503")&&method.equals("on")){super.visitMethodInsn(op,S,"on",d,itf);return;}
     super.visitMethodInsn(op,owner,method,d,itf);
    }
   };}},0);Path out=Path.of(a[1],P+n+".class");Files.createDirectories(out.getParent());Files.write(out,cw.toByteArray());System.out.println("Patched "+n);
 }} }
}
