import org.objectweb.asm.*;import java.nio.file.*;import java.util.*;import java.util.zip.*;
public class Patch542 implements Opcodes {
 static final String P="de/maxzwo/tpodcore/";static Map<String,Integer> counts=new TreeMap<>();static void hit(String s){counts.merge(s,1,Integer::sum);}
 static void delegate(MethodVisitor b,String owner,String name,String desc){b.visitCode();int slot=0;for(Type t:Type.getArgumentTypes(desc)){b.visitVarInsn(t.getOpcode(ILOAD),slot);slot+=t.getSize();}b.visitMethodInsn(INVOKESTATIC,P+owner,name,desc,false);b.visitInsn(Type.getReturnType(desc).getOpcode(IRETURN));b.visitMaxs(0,0);b.visitEnd();}
 public static void main(String[]a)throws Exception{Set<String> targets=Set.of("Moderation511","Fixes537","SettingsMenu503","BefehleRegelnLegacy","RuntimeFix238");try(ZipFile z=new ZipFile(a[0])){for(String target:targets){ClassWriter cw=new ClassWriter(ClassWriter.COMPUTE_MAXS);new ClassReader(z.getInputStream(z.getEntry(P+target+".class")).readAllBytes()).accept(new ClassVisitor(ASM9,cw){
 public MethodVisitor visitMethod(int ac,String n,String d,String sig,String[]ex){
  if(target.equals("Moderation511")&&Set.of("history","entry","deleteEntry","announce","colored","msg").contains(n)){MethodVisitor b=super.visitMethod(ac,n,d,sig,ex);delegate(b,"Moderation542",n,d);hit("moderation."+n);return null;}
  MethodVisitor base=super.visitMethod(ac,target.equals("Moderation511")&&n.equals("command")?"commandBefore542":n,d,sig,ex);
  return new MethodVisitor(ASM9,base){
   public void visitCode(){super.visitCode();if(target.equals("RuntimeFix238")&&n.equals("sendClickableTellrawLine")){visitVarInsn(ALOAD,0);visitMethodInsn(INVOKESTATIC,P+"Features542","allow","(Ljava/lang/Object;)Z",false);Label allowed=new Label();visitJumpInsn(IFNE,allowed);visitInsn(ICONST_1);visitInsn(IRETURN);visitLabel(allowed);visitFrame(F_SAME,0,null,0,null);hit("automessage.clickable");}}
   public void visitLdcInsn(Object value){if(target.equals("SettingsMenu503")&&n.equals("fields")&&value instanceof String&&((String)value).startsWith("Deine Freunde hervorheben")){super.visitVarInsn(ALOAD,0);super.visitMethodInsn(INVOKESTATIC,P+"Features542","friendLabel","(Ljava/lang/Object;)Ljava/lang/String;",false);hit("settings.heart");}else super.visitLdcInsn(value);}
   public void visitMethodInsn(int op,String owner,String name,String desc,boolean it){
    if(target.equals("BefehleRegelnLegacy")&&n.equals("sendRandomMessage")&&name.equals("sendMessage")&&desc.equals("(Ljava/lang/String;)V")){super.visitMethodInsn(INVOKESTATIC,P+"Features542","legacyAuto","(Ljava/lang/Object;Ljava/lang/String;)V",false);hit("automessage.legacy");return;}
    if(target.equals("RuntimeFix238")&&Set.of("broadcastNextNormal","broadcastPvp").contains(n)&&owner.equals(P+"RuntimeFix238")&&name.equals("send")){super.visitMethodInsn(INVOKESTATIC,P+"Features542","runtimeAuto",desc,false);hit("automessage.runtime");return;}
    super.visitMethodInsn(op,owner,name,desc,it);if(target.equals("Fixes537")&&n.equals("install")&&owner.equals(P+"Pulse537")&&name.equals("install")){super.visitVarInsn(ALOAD,0);super.visitMethodInsn(INVOKESTATIC,P+"Features542","install","(Ljava/lang/Object;)V",false);hit("features.install");}
   }
  };
 }
 public void visitEnd(){if(target.equals("Moderation511")){MethodVisitor b=super.visitMethod(ACC_PUBLIC|ACC_STATIC,"command","(Ljava/lang/Object;Ljava/lang/String;[Ljava/lang/String;)Z",null,null);delegate(b,"Moderation542","dispatch","(Ljava/lang/Object;Ljava/lang/String;[Ljava/lang/String;)Z");hit("moderation.command");}super.visitEnd();}
 },0);Path output=Path.of(a[1],P+target+".class");Files.createDirectories(output.getParent());Files.write(output,cw.toByteArray());}}
 for(String name:List.of("moderation.history","moderation.entry","moderation.deleteEntry","moderation.announce","moderation.colored","moderation.msg","moderation.command","features.install","automessage.clickable","automessage.legacy"))if(counts.getOrDefault(name,0)!=1)throw new AssertionError(name+" "+counts);if(counts.getOrDefault("settings.heart",0)!=2||counts.getOrDefault("automessage.runtime",0)<2)throw new AssertionError(counts);System.out.println(counts);
 }
}
