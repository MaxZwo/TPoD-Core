import org.objectweb.asm.*;import java.nio.file.*;import java.util.*;import java.util.zip.*;
public class Patch532{
 static final String P="de/maxzwo/tpodcore/";static int rows;
 public static void main(String[]a)throws Exception{try(ZipFile z=new ZipFile(a[0])){for(String n:List.of("Modify382","Modify383","RankBadges490","CommandBook481")){
  ClassReader cr=new ClassReader(z.getInputStream(z.getEntry(P+n+".class")).readAllBytes());ClassWriter cw=new ClassWriter(ClassWriter.COMPUTE_MAXS);
  cr.accept(new ClassVisitor(Opcodes.ASM9,cw){public MethodVisitor visitMethod(int acc,String name,String desc,String sig,String[]ex){MethodVisitor base=super.visitMethod(acc,name,desc,sig,ex);
   if(n.startsWith("Modify")&&name.equals("actionbar")&&desc.equals("(Ljava/lang/Object;Ljava/lang/String;)V")){
    base.visitCode();base.visitVarInsn(Opcodes.ALOAD,0);base.visitVarInsn(Opcodes.ALOAD,1);base.visitMethodInsn(Opcodes.INVOKESTATIC,P+"Stream532","modifyTitle",desc,false);base.visitInsn(Opcodes.RETURN);base.visitMaxs(2,2);base.visitEnd();return null;
   }
   return new MethodVisitor(Opcodes.ASM9,base){boolean entryCast,row;int entrySlot=-1;
    public void visitTypeInsn(int op,String type){entryCast=op==Opcodes.CHECKCAST&&type.equals(P+"CommandBook481$Entry");super.visitTypeInsn(op,type);}
    public void visitVarInsn(int op,int var){if(entryCast&&op==Opcodes.ASTORE){entrySlot=var;entryCast=false;}super.visitVarInsn(op,var);}
    public void visitInvokeDynamicInsn(String m,String d,Handle h,Object...args){if(n.equals("CommandBook481")&&name.equals("commandPages"))for(Object value:args)if(value instanceof String&&((String)value).contains("► &0&o/"))row=true;super.visitInvokeDynamicInsn(m,d,h,args);}
    public void visitMethodInsn(int op,String owner,String m,String d,boolean itf){if(row&&owner.equals(P+"CommandBook481")&&m.equals("comp")){if(entrySlot<0)throw new IllegalStateException("Entry local missing");super.visitInsn(Opcodes.POP);super.visitVarInsn(Opcodes.ALOAD,entrySlot);super.visitMethodInsn(Opcodes.INVOKESTATIC,P+"CommandArrow532","row","(L"+P+"CommandBook481$Entry;)Ljava/lang/Object;",false);row=false;rows++;return;}super.visitMethodInsn(op,owner,m,d,itf);}
    public void visitInsn(int op){if(n.equals("RankBadges490")&&name.equals("chatPrefix")&&op==Opcodes.ARETURN){super.visitVarInsn(Opcodes.ALOAD,0);super.visitMethodInsn(Opcodes.INVOKESTATIC,P+"Stream532","chatName","(Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/String;",false);}super.visitInsn(op);}
   };}},0);Path out=Path.of(a[1],P+n+".class");Files.createDirectories(out.getParent());Files.write(out,cw.toByteArray());System.out.println("Patched "+n);
 }}if(rows!=1)throw new IllegalStateException("Expected one book row, got "+rows);}
}
